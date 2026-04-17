package com.soundsnap.feature.history

import com.soundsnap.domain.model.RecordingSession

/**
 * Sprint 5 item 5.3 — pure-function session-to-text exporter. No
 * Android deps so the logic is 100% unit-testable; the Compose side
 * wraps the produced String in a `ACTION_SEND` share intent.
 *
 * Uses a hand-rolled JSON writer (same pattern as the HomeScreenViewModel
 * transcript-segments fix from Sprint 4 blocker #1) so unit tests on the
 * host JVM don't hit the "org.json not mocked" wall.
 */
object SessionExporter {

    /** @return a JSON string representing the whole session row. */
    fun toJson(session: RecordingSession): String = buildString {
        append("{\n")
        writeField("id", session.id, last = false)
        writeField("start_time_epoch_ms", session.startTime, last = false)
        writeField("end_time_epoch_ms", session.endTime, last = false)
        writeField("duration_ms", session.durationMs, last = false)
        writeField("language", session.language, last = false)
        writeField("mic_sensitivity", session.micSensitivity.name, last = false)
        writeField("suggestion_count", session.suggestionCount, last = false)
        writeField("playback_count", session.playbackCount, last = false)
        writeField("transcript", session.transcript, last = false)
        writeField("notes", session.notes, last = false)
        // transcript_segments is already-serialized JSON; embed raw if present.
        val segments = session.transcriptSegments
        if (segments != null) {
            append("  \"transcript_segments\": ")
            append(segments.trim().ifEmpty { "null" })
            append("\n")
        } else {
            append("  \"transcript_segments\": null\n")
        }
        append("}")
    }

    /**
     * Concatenate the final transcript segments into a human-readable
     * transcript. Falls back to [RecordingSession.transcript] if no
     * segments are stored.
     */
    fun toPlainText(session: RecordingSession): String {
        val segments = session.transcriptSegments?.let { parseSegments(it) }
        if (!segments.isNullOrEmpty()) {
            return segments.joinToString("\n") { it.text.trim() }.trim()
        }
        return (session.transcript ?: "").trim()
    }

    /**
     * Minimal, forgiving parser for the SoundSnap transcript-segments
     * JSON written by `HomeScreenViewModel.serializeSegments`. Accepts
     * the schema `[{"startMs":<n>,"endMs":<n>,"text":"..."}, ...]` and
     * returns [TranscriptSegment]s in input order. Invalid JSON returns
     * an empty list — the caller falls back to the flat `transcript`
     * field.
     */
    private fun parseSegments(json: String): List<TranscriptSegment> {
        val trimmed = json.trim()
        if (trimmed.isEmpty() || trimmed == "null" || trimmed == "[]") return emptyList()
        if (!trimmed.startsWith("[") || !trimmed.endsWith("]")) return emptyList()

        val out = mutableListOf<TranscriptSegment>()
        var i = 1 // past '['
        while (i < trimmed.length - 1) {
            // Find the next object body.
            val objStart = trimmed.indexOf('{', i)
            if (objStart < 0) break
            val objEnd = matchingBrace(trimmed, objStart) ?: break
            val body = trimmed.substring(objStart + 1, objEnd)

            val startMs = extractNumber(body, "startMs")
            val endMs = extractNumber(body, "endMs")
            val text = extractString(body, "text")

            if (startMs != null && endMs != null && text != null) {
                out += TranscriptSegment(startMs, endMs, text)
            }
            i = objEnd + 1
        }
        return out
    }

    private fun matchingBrace(s: String, openIdx: Int): Int? {
        var depth = 0
        var inString = false
        var i = openIdx
        while (i < s.length) {
            val c = s[i]
            if (inString) {
                if (c == '\\' && i + 1 < s.length) { i += 2; continue }
                if (c == '"') inString = false
            } else {
                when (c) {
                    '"' -> inString = true
                    '{' -> depth++
                    '}' -> {
                        depth--
                        if (depth == 0) return i
                    }
                }
            }
            i++
        }
        return null
    }

    private fun extractNumber(body: String, key: String): Long? {
        val idx = body.indexOf("\"$key\"")
        if (idx < 0) return null
        val colon = body.indexOf(':', idx) + 1
        var j = colon
        while (j < body.length && body[j].isWhitespace()) j++
        val start = j
        while (j < body.length && (body[j].isDigit() || body[j] == '-')) j++
        return body.substring(start, j).toLongOrNull()
    }

    private fun extractString(body: String, key: String): String? {
        val idx = body.indexOf("\"$key\"")
        if (idx < 0) return null
        val firstQuote = body.indexOf('"', body.indexOf(':', idx) + 1)
        if (firstQuote < 0) return null
        val sb = StringBuilder()
        var j = firstQuote + 1
        while (j < body.length) {
            val c = body[j]
            if (c == '\\' && j + 1 < body.length) {
                when (body[j + 1]) {
                    'n' -> sb.append('\n')
                    'r' -> sb.append('\r')
                    't' -> sb.append('\t')
                    '"' -> sb.append('"')
                    '\\' -> sb.append('\\')
                    '/' -> sb.append('/')
                    else -> sb.append(body[j + 1])
                }
                j += 2
            } else if (c == '"') {
                return sb.toString()
            } else {
                sb.append(c)
                j++
            }
        }
        return null
    }

    private fun StringBuilder.writeField(key: String, value: Any?, last: Boolean) {
        append("  \"")
        append(key)
        append("\": ")
        when (value) {
            null -> append("null")
            is Number -> append(value.toString())
            is Boolean -> append(if (value) "true" else "false")
            else -> {
                append('"')
                append(escapeJsonString(value.toString()))
                append('"')
            }
        }
        if (!last) append(',')
        append('\n')
    }

    private fun escapeJsonString(s: String): String {
        val sb = StringBuilder(s.length + 2)
        for (c in s) {
            when (c) {
                '"' -> sb.append("\\\"")
                '\\' -> sb.append("\\\\")
                '\n' -> sb.append("\\n")
                '\r' -> sb.append("\\r")
                '\t' -> sb.append("\\t")
                '\b' -> sb.append("\\b")
                '\u000c' -> sb.append("\\f")
                else -> if (c.code < 0x20) sb.append("\\u%04x".format(c.code)) else sb.append(c)
            }
        }
        return sb.toString()
    }

    data class TranscriptSegment(val startMs: Long, val endMs: Long, val text: String)
}
