package com.soundsnap.feature.settings

import android.content.Context

/**
 * FR-014 Sprint 5 item 5.6 — human-readable byte size. Rounds to one
 * decimal at KB+ scale. Kept locale-neutral: the size number uses the
 * device locale for decimal separator (comma for nl-NL), the unit
 * suffix comes from string resources so Dutch "KB" vs English "KB" can
 * diverge if desired.
 */
internal fun formatBytes(context: Context, bytes: Long): String {
    if (bytes < 0L) return formatBytes(context, 0L)
    return when {
        bytes < 1024L -> context.getString(R.string.set_bytes_b).let { "$bytes $it" }
        bytes < 1024L * 1024L -> {
            val kb = bytes.toDouble() / 1024.0
            val unit = context.getString(R.string.set_bytes_kb)
            "${"%.1f".format(kb)} $unit"
        }
        else -> {
            val mb = bytes.toDouble() / (1024.0 * 1024.0)
            val unit = context.getString(R.string.set_bytes_mb)
            "${"%.1f".format(mb)} $unit"
        }
    }
}
