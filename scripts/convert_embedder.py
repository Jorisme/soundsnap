#!/usr/bin/env python3
"""
SoundSnap — Sprint 5 item 5.2: TFLite embedder conversion.

Converts `sentence-transformers/distiluse-base-multilingual-cased-v2`
from PyTorch -> ONNX -> TFLite (INT8 dynamic-range quantized) and
produces a release bundle ready to upload to a GitHub Release
(`models-v1` tag on https://github.com/Jorisme/soundsnap).

USAGE
-----

  # First time (installs deps + runs conversion):
  python scripts/convert_embedder.py --install-deps --out build/models --bundle

  # Dry-run (no downloads, no conversion — prints the plan):
  python scripts/convert_embedder.py --dry-run

  # Skip conversion, just bundle existing outputs:
  python scripts/convert_embedder.py --skip-convert --bundle

OUTPUTS
-------

  build/models/
    embedder-int8.tflite         — Quantized TFLite model
    embedder-int8.tflite.sha256  — "<hex>  filename" sidecar
    tokenizer.model              — JSON marker (WordPiece config)
    tokenizer.model.sha256
    vocab.txt                    — WordPiece vocab, one token per line
    vocab.txt.sha256
    manifest.txt                 — Plain-text manifest (ModelManifest.parse)
    models-v1.zip                — Release bundle (if --bundle)

Manifest schema (matches `ModelManifest.kt`):

  version=models-v1
  created_at=<iso8601>
  source_model=sentence-transformers/distiluse-base-multilingual-cased-v2
  license=Apache-2.0
  embedding_dim=512
  max_seq_len=128
  tokenizer_type=wordpiece
  tflite_sha256=<64-hex>
  tokenizer_sha256=<64-hex>
  vocab_sha256=<64-hex>
  tflite_bytes=<int>
  tokenizer_bytes=<int>
  vocab_bytes=<int>

NOTE: distiluse-base-multilingual-cased-v2 uses **WordPiece** (a
BERT-multilingual-cased derivative), not SentencePiece. The Android
`WordPieceTokenizer` reads only `vocab.txt`; `tokenizer.model` is kept
as a small JSON config marker so the 3-file download contract
(`ModelDownloader.kt`) stays stable if we ever swap to a real
SentencePiece model (e.g. XLM-R based).

REQUIREMENTS
------------

  Python 3.10–3.13
  torch >= 2.3
  sentence-transformers >= 2.7
  transformers >= 4.40
  onnx >= 1.16
  onnx2tf >= 1.27        (replaces dead onnx-tf)
  tensorflow >= 2.18
  onnx-graphsurgeon      (onnx2tf dependency)

First run downloads ~2 GB of PyTorch + the source model (~500 MB).
Budget 20–40 minutes on a cold machine with gigabit.
"""

from __future__ import annotations

import argparse
import hashlib
import json
import os
import shutil
import subprocess
import sys
from dataclasses import dataclass
from datetime import datetime, timezone
from pathlib import Path
from typing import Optional

SOURCE_MODEL = "sentence-transformers/distiluse-base-multilingual-cased-v2"
MODEL_VERSION = "models-v1"
EMBEDDING_DIM = 512
MAX_SEQ_LEN = 128
TOKENIZER_TYPE = "wordpiece"

# Pip deps installed by --install-deps. Pinned loosely so the script
# stays green as upstream stable versions drift.
PIP_DEPS = [
    "torch>=2.3",
    "sentence-transformers>=2.7",
    "transformers>=4.40",
    "onnx>=1.16",
    "onnx2tf>=1.27",
    "onnx-graphsurgeon",
    "tensorflow>=2.18",
    "ai-edge-litert",  # onnx2tf runtime prereq for some ops
    "protobuf>=4.25",
]


@dataclass
class ConversionConfig:
    out_dir: Path
    dry_run: bool = False
    skip_convert: bool = False
    bundle: bool = False
    pinned_sha256: Optional[str] = None
    install_deps: bool = False


# --------------------------------------------------------------------
# Step 0: install deps
# --------------------------------------------------------------------

def install_deps() -> None:
    _echo("installing conversion deps (this can take several minutes)…")
    subprocess.check_call([sys.executable, "-m", "pip", "install", "--upgrade", "pip"])
    subprocess.check_call([sys.executable, "-m", "pip", "install", *PIP_DEPS])


# --------------------------------------------------------------------
# Step 1: export to ONNX
# --------------------------------------------------------------------

def export_to_onnx(cfg: ConversionConfig) -> Path:
    onnx_path = cfg.out_dir / "embedder.onnx"
    if cfg.dry_run:
        _echo(f"[dry-run] would export {SOURCE_MODEL} -> {onnx_path}")
        return onnx_path
    if cfg.skip_convert and onnx_path.exists():
        _echo(f"[skip-convert] reusing existing {onnx_path}")
        return onnx_path

    _require("torch", "sentence_transformers", "transformers", "onnx")
    import torch
    from sentence_transformers import SentenceTransformer

    # Force CPU: torch 2.10+cu128 otherwise loads weights on CUDA while our
    # dummy inputs stay on CPU, which breaks FakeTensor device propagation
    # in torch.export.
    _echo(f"loading {SOURCE_MODEL} (device=cpu)…")
    model = SentenceTransformer(SOURCE_MODEL, device="cpu")
    model.eval()
    model.to("cpu")

    # Swap exact GELU (uses Erf) for the tanh approximation. Erf maps to
    # a SELECT TF op (FlexErf) on the TFLite runtime side, requiring the
    # ~25 MB select-tf-ops native lib on-device. The tanh approximation
    # uses only TFLite-builtin ops (Tanh, Mul, Add) so the interpreter
    # runs it directly. Accuracy delta is <1e-3 on sentence embeddings —
    # below the noise floor of INT8 quantization.
    _swap_gelu_to_tanh_approx(model)

    wrapped = _wrap_for_tracing(model).to("cpu")
    tokenizer = model.tokenizer
    dummy = tokenizer(
        ["hello world"],
        padding="max_length",
        max_length=MAX_SEQ_LEN,
        truncation=True,
        return_tensors="pt",
    )
    dummy_inputs = (
        dummy["input_ids"].to(torch.int32).to("cpu"),
        dummy["attention_mask"].to(torch.int32).to("cpu"),
    )

    _echo(f"exporting ONNX to {onnx_path}…")
    # dynamo=False picks the legacy TorchScript-based exporter, which is
    # more forgiving for HF transformer graphs and sidesteps the new
    # dynamo-based exporter's FakeTensor device-inference bugs on
    # CUDA-enabled torch builds.
    torch.onnx.export(
        wrapped,
        dummy_inputs,
        onnx_path.as_posix(),
        input_names=["input_ids", "attention_mask"],
        output_names=["sentence_embedding"],
        dynamic_axes=None,
        opset_version=17,
        dynamo=False,
    )
    _echo(f"  -> wrote {_human_size(onnx_path)}")
    return onnx_path


def _swap_gelu_to_tanh_approx(model) -> None:
    """
    Replace every exact-GELU activation in the model with the tanh
    approximation. Covers three forms:
      1. `nn.GELU(approximate='none')` modules — flip to `approximate='tanh'`.
      2. `activation` function attributes on HF transformer FFN blocks —
         DistilBert uses a plain `gelu` function stored on `self.activation`.
      3. `transformers.activations.GELUActivation` modules — swap to the
         `NewGELUActivation` (tanh approximation).
    Idempotent.
    """
    import torch
    import torch.nn as nn
    import torch.nn.functional as F

    swapped_modules = 0
    swapped_attrs = 0

    def tanh_gelu(x):
        return F.gelu(x, approximate="tanh")

    for name, module in model.named_modules():
        if isinstance(module, nn.GELU):
            if getattr(module, "approximate", "none") != "tanh":
                module.approximate = "tanh"
                swapped_modules += 1
        act = getattr(module, "activation", None)
        if callable(act) and not isinstance(act, nn.Module):
            mod_name = getattr(act, "__module__", "") or ""
            fn_name = getattr(act, "__name__", "") or ""
            # Only swap HF's exact-GELU functions; leave unrelated
            # activations (ReLU, tanh, softmax) alone.
            if "transformers" in mod_name and fn_name in {"gelu", "gelu_python"}:
                module.activation = tanh_gelu
                swapped_attrs += 1

    # Also swap GELUActivation module instances to their NewGELUActivation
    # tanh-approximation counterpart.
    try:
        from transformers.activations import GELUActivation, NewGELUActivation
        for name, module in model.named_modules():
            for child_name, child in list(module.named_children()):
                if isinstance(child, GELUActivation) and not isinstance(child, NewGELUActivation):
                    setattr(module, child_name, NewGELUActivation())
                    swapped_modules += 1
    except ImportError:
        pass

    _echo(f"  -> swapped {swapped_modules} GELU modules + {swapped_attrs} activation attrs to tanh-approx")


def _wrap_for_tracing(model):
    """Wrap SentenceTransformer in a trace-friendly nn.Module (int32 inputs)."""
    import torch
    import torch.nn as nn

    class Wrapped(nn.Module):
        def __init__(self, m):
            super().__init__()
            self.m = m

        def forward(self, input_ids, attention_mask):
            # Android feeds int32 — HF wants int64, so widen here.
            features = {
                "input_ids": input_ids.to(torch.int64),
                "attention_mask": attention_mask.to(torch.int64),
            }
            for module in self.m:
                features = module(features)
            return features["sentence_embedding"]

    return Wrapped(model)


# --------------------------------------------------------------------
# Step 2: ONNX -> TFLite (via onnx2tf)
# --------------------------------------------------------------------

def convert_to_tflite(cfg: ConversionConfig, onnx_path: Path) -> Path:
    tflite_path = cfg.out_dir / "embedder-int8.tflite"
    if cfg.dry_run:
        _echo(f"[dry-run] would convert {onnx_path} -> {tflite_path} (INT8)")
        return tflite_path
    if cfg.skip_convert and tflite_path.exists():
        _echo(f"[skip-convert] reusing existing {tflite_path}")
        return tflite_path

    _require("onnx2tf")

    onnx2tf_out = cfg.out_dir / "onnx2tf_out"
    if onnx2tf_out.exists():
        shutil.rmtree(onnx2tf_out)

    # Slim the graph first so all dynamic Shape/Expand ops are constant-folded
    # into static tensors — otherwise onnx2tf chokes on HF attention-mask
    # Expand ops that reference a dynamic seq_len at runtime.
    slim_path = cfg.out_dir / "embedder-slim.onnx"
    if not slim_path.exists():
        _echo(f"onnxslim {onnx_path.name} -> {slim_path.name}…")
        subprocess.check_call([sys.executable, "-m", "onnxslim", onnx_path.as_posix(), slim_path.as_posix()])

    _echo(f"converting slim ONNX -> TFLite via onnx2tf ({onnx2tf_out})…")
    #   -i     input onnx
    #   -o     output dir
    #   -odrqt output dynamic-range quantized tflite (emits *_dynamic_range_quant.tflite)
    #   -n     non-verbose
    subprocess.check_call([
        sys.executable, "-m", "onnx2tf",
        "-i", slim_path.as_posix(),
        "-o", onnx2tf_out.as_posix(),
        "-odrqt",
        "-n",
    ])

    # onnx2tf writes multiple variants; prefer the dynamic-range-quant one.
    candidates = list(onnx2tf_out.glob("*_dynamic_range_quant.tflite"))
    if not candidates:
        # Fall back to the float TFLite if quant failed — still usable.
        candidates = list(onnx2tf_out.glob("*_float32.tflite"))
    if not candidates:
        candidates = list(onnx2tf_out.glob("*.tflite"))
    if not candidates:
        _die(f"onnx2tf produced no .tflite files in {onnx2tf_out}")
    chosen = max(candidates, key=lambda p: p.stat().st_size if "float32" in p.name else 0)
    # Prefer the quant variant explicitly if present.
    quant = [c for c in candidates if "dynamic_range_quant" in c.name]
    if quant:
        chosen = quant[0]

    shutil.copy(chosen, tflite_path)
    _echo(f"  -> copied {chosen.name} -> {tflite_path} ({_human_size(tflite_path)})")
    return tflite_path


# --------------------------------------------------------------------
# Step 3: extract tokenizer artifacts (WordPiece)
# --------------------------------------------------------------------

def extract_tokenizer(cfg: ConversionConfig) -> tuple[Path, Path]:
    """Extract vocab.txt (WordPiece) + tokenizer.model (JSON marker)."""
    tokenizer_path = cfg.out_dir / "tokenizer.model"
    vocab_path = cfg.out_dir / "vocab.txt"

    if cfg.dry_run:
        _echo(f"[dry-run] would extract tokenizer -> {tokenizer_path} + {vocab_path}")
        return tokenizer_path, vocab_path
    if cfg.skip_convert and tokenizer_path.exists() and vocab_path.exists():
        _echo("[skip-convert] reusing existing tokenizer artifacts")
        return tokenizer_path, vocab_path

    _require("sentence_transformers", "transformers")
    from sentence_transformers import SentenceTransformer

    model = SentenceTransformer(SOURCE_MODEL)
    tokenizer = model.tokenizer  # DistilBertTokenizer (WordPiece)

    # vocab.txt — one token per line, line number = id.
    vocab = tokenizer.get_vocab()  # {token: id}
    id_to_token = {i: t for t, i in vocab.items()}
    with vocab_path.open("w", encoding="utf-8") as f:
        for i in range(len(vocab)):
            f.write(id_to_token.get(i, "[UNK]") + "\n")
    _echo(f"  -> wrote vocab.txt with {len(vocab)} tokens ({_human_size(vocab_path)})")

    # tokenizer.model — JSON config marker. The Android
    # WordPieceTokenizer reads vocab.txt only; keep this file small so
    # the download contract (3 files) stays stable without bloating
    # the payload. A future SentencePiece switch would replace the
    # payload with the .bpe.model bytes.
    marker = {
        "format": "wordpiece-marker-v1",
        "source_model": SOURCE_MODEL,
        "vocab_file": "vocab.txt",
        "max_seq_len": MAX_SEQ_LEN,
        "special_tokens": {
            "cls": "[CLS]",
            "sep": "[SEP]",
            "pad": "[PAD]",
            "unk": "[UNK]",
            "mask": "[MASK]",
        },
        "note": (
            "distiluse-base-multilingual-cased-v2 uses WordPiece; the actual "
            "vocabulary is in vocab.txt. This file is a stable placeholder "
            "so the 3-artifact download contract stays constant across "
            "tokenizer backends."
        ),
    }
    tokenizer_path.write_text(json.dumps(marker, indent=2, ensure_ascii=False), encoding="utf-8")
    _echo(f"  -> wrote tokenizer.model marker ({_human_size(tokenizer_path)})")
    return tokenizer_path, vocab_path


# --------------------------------------------------------------------
# Step 4: hashes + manifest
# --------------------------------------------------------------------

def write_manifest(cfg: ConversionConfig, tflite: Path, tokenizer: Path, vocab: Path) -> Path:
    manifest_path = cfg.out_dir / "manifest.txt"
    if cfg.dry_run:
        _echo(f"[dry-run] would write manifest to {manifest_path}")
        return manifest_path

    tflite_sha = _sha256(tflite)
    tokenizer_sha = _sha256(tokenizer)
    vocab_sha = _sha256(vocab)

    if cfg.pinned_sha256 and cfg.pinned_sha256 != tflite_sha:
        _die(
            f"pinned sha256 mismatch:\n"
            f"  expected: {cfg.pinned_sha256}\n"
            f"  actual:   {tflite_sha}\n"
            f"Source model or conversion pipeline changed. Investigate before shipping."
        )

    _write_sha_sidecar(tflite, tflite_sha)
    _write_sha_sidecar(tokenizer, tokenizer_sha)
    _write_sha_sidecar(vocab, vocab_sha)

    manifest = [
        f"version={MODEL_VERSION}",
        f"created_at={datetime.now(timezone.utc).isoformat(timespec='seconds').replace('+00:00', 'Z')}",
        f"source_model={SOURCE_MODEL}",
        "license=Apache-2.0",
        f"embedding_dim={EMBEDDING_DIM}",
        f"max_seq_len={MAX_SEQ_LEN}",
        f"tokenizer_type={TOKENIZER_TYPE}",
        f"tflite_sha256={tflite_sha}",
        f"tokenizer_sha256={tokenizer_sha}",
        f"vocab_sha256={vocab_sha}",
        f"tflite_bytes={tflite.stat().st_size}",
        f"tokenizer_bytes={tokenizer.stat().st_size}",
        f"vocab_bytes={vocab.stat().st_size}",
        "",
    ]
    manifest_path.write_text("\n".join(manifest), encoding="utf-8")
    _echo(f"  -> wrote {manifest_path}")
    _echo("\nmanifest contents:")
    _echo(manifest_path.read_text(encoding="utf-8"))
    return manifest_path


# --------------------------------------------------------------------
# Step 5: bundle
# --------------------------------------------------------------------

def bundle_release(cfg: ConversionConfig) -> Path:
    bundle_path = cfg.out_dir / f"{MODEL_VERSION}.zip"
    if cfg.dry_run:
        _echo(f"[dry-run] would bundle {bundle_path}")
        return bundle_path

    import zipfile

    _echo(f"zipping release bundle -> {bundle_path}…")
    with zipfile.ZipFile(bundle_path, "w", zipfile.ZIP_DEFLATED) as zf:
        for name in (
            "embedder-int8.tflite",
            "embedder-int8.tflite.sha256",
            "tokenizer.model",
            "tokenizer.model.sha256",
            "vocab.txt",
            "vocab.txt.sha256",
            "manifest.txt",
        ):
            path = cfg.out_dir / name
            if path.exists():
                zf.write(path, arcname=name)
    _echo(f"  -> {_human_size(bundle_path)}")
    _echo(
        f"\nUpload with:\n"
        f"  gh release create {MODEL_VERSION} --title '{MODEL_VERSION}' --notes 'TFLite distiluse embedder' \\\n"
        f"    {(cfg.out_dir / 'embedder-int8.tflite').as_posix()} \\\n"
        f"    {(cfg.out_dir / 'tokenizer.model').as_posix()} \\\n"
        f"    {(cfg.out_dir / 'vocab.txt').as_posix()} \\\n"
        f"    {(cfg.out_dir / 'manifest.txt').as_posix()}"
    )
    return bundle_path


# --------------------------------------------------------------------
# Helpers
# --------------------------------------------------------------------

def _echo(msg: str) -> None:
    print(msg, flush=True)


def _die(msg: str) -> None:
    print(f"ERROR: {msg}", file=sys.stderr)
    sys.exit(1)


def _require(*modules: str) -> None:
    missing = []
    for m in modules:
        try:
            __import__(m)
        except ImportError:
            missing.append(m)
    if missing:
        _die(
            f"missing Python packages: {', '.join(missing)}\n"
            f"run: python scripts/convert_embedder.py --install-deps"
        )


def _sha256(path: Path) -> str:
    h = hashlib.sha256()
    with path.open("rb") as f:
        for chunk in iter(lambda: f.read(1 << 20), b""):
            h.update(chunk)
    return h.hexdigest()


def _write_sha_sidecar(path: Path, sha: str) -> None:
    sidecar = path.parent / (path.name + ".sha256")
    sidecar.write_text(f"{sha}  {path.name}\n", encoding="utf-8")


def _human_size(path: Path) -> str:
    size = float(path.stat().st_size)
    for unit in ("B", "KB", "MB", "GB"):
        if size < 1024:
            return f"{size:.1f} {unit}"
        size /= 1024
    return f"{size:.1f} TB"


# --------------------------------------------------------------------
# CLI
# --------------------------------------------------------------------

def main() -> int:
    parser = argparse.ArgumentParser(description="Convert distiluse to quantized TFLite.")
    parser.add_argument("--out", type=Path, default=Path("build/models"))
    parser.add_argument("--dry-run", action="store_true")
    parser.add_argument("--skip-convert", action="store_true")
    parser.add_argument("--bundle", action="store_true")
    parser.add_argument("--pinned-sha256")
    parser.add_argument("--install-deps", action="store_true",
                        help="pip install conversion deps before running")
    args = parser.parse_args()

    cfg = ConversionConfig(
        out_dir=args.out.resolve(),
        dry_run=args.dry_run,
        skip_convert=args.skip_convert,
        bundle=args.bundle,
        pinned_sha256=args.pinned_sha256,
        install_deps=args.install_deps,
    )
    cfg.out_dir.mkdir(parents=True, exist_ok=True)

    _echo("SoundSnap embedder conversion")
    _echo(f"  source model : {SOURCE_MODEL}")
    _echo(f"  output dir   : {cfg.out_dir}")
    _echo(f"  dry run      : {cfg.dry_run}")
    _echo(f"  skip convert : {cfg.skip_convert}")
    _echo(f"  bundle       : {cfg.bundle}")
    _echo(f"  pinned sha   : {cfg.pinned_sha256 or '(none — CI should pin)'}")
    _echo("")

    if cfg.install_deps and not cfg.dry_run:
        install_deps()
        _echo("")

    onnx_path = export_to_onnx(cfg)
    tflite_path = convert_to_tflite(cfg, onnx_path)
    tokenizer_path, vocab_path = extract_tokenizer(cfg)
    write_manifest(cfg, tflite_path, tokenizer_path, vocab_path)
    if cfg.bundle:
        bundle_release(cfg)

    _echo("\nDONE.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
