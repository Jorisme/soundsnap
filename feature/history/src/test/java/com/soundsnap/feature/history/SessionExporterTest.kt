package com.soundsnap.feature.history

import com.soundsnap.domain.model.MicSensitivity
import com.soundsnap.domain.model.RecordingSession
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionExporterTest {

    private fun sampleSession(
        transcript: String? = "hello world",
        transcriptSegments: String? = null,
    ): RecordingSession = RecordingSession(
        id = 42L,
        startTime = 1_700_000_000_000L,
        endTime = 1_700_000_060_000L,
        durationMs = 60_000L,
        transcript = transcript,
        transcriptSegments = transcriptSegments,
        suggestionCount = 3,
        playbackCount = 1,
        notes = null,
        language = "nl-NL",
        micSensitivity = MicSensitivity.MEDIUM,
        exported = false,
    )

    @Test
    fun toJson_containsAllExpectedFields() {
        val json = SessionExporter.toJson(sampleSession())

        assertTrue(json.contains("\"id\": 42"))
        assertTrue(json.contains("\"duration_ms\": 60000"))
        assertTrue(json.contains("\"language\": \"nl-NL\""))
        assertTrue(json.contains("\"mic_sensitivity\": \"MEDIUM\""))
        assertTrue(json.contains("\"suggestion_count\": 3"))
        assertTrue(json.contains("\"playback_count\": 1"))
        assertTrue(json.contains("\"transcript\": \"hello world\""))
        assertTrue(json.contains("\"transcript_segments\": null"))
    }

    @Test
    fun toJson_embedsAlreadySerializedSegments_verbatim() {
        val segmentsJson = """[{"startMs":0,"endMs":100,"text":"hoi"}]"""
        val json = SessionExporter.toJson(sampleSession(transcriptSegments = segmentsJson))
        assertTrue(
            "raw segments JSON must appear verbatim, not re-quoted",
            json.contains("\"transcript_segments\": $segmentsJson"),
        )
    }

    @Test
    fun toJson_escapesSpecialCharactersInTranscript() {
        val tricky = "line1\nline2\twith \"quotes\" and \\backslash"
        val json = SessionExporter.toJson(sampleSession(transcript = tricky))
        assertTrue(json.contains("\"transcript\": \"line1\\nline2\\twith \\\"quotes\\\" and \\\\backslash\""))
    }

    @Test
    fun toJson_nullFields_renderAsJsonNull() {
        val json = SessionExporter.toJson(sampleSession(transcript = null))
        assertTrue(json.contains("\"transcript\": null"))
    }

    @Test
    fun toPlainText_fromTranscriptSegments_joinsOnePerLine() {
        val segmentsJson = """[
            {"startMs":0,"endMs":1000,"text":"eerste zin"},
            {"startMs":1000,"endMs":2000,"text":"tweede zin"}
        ]""".trimIndent()
        val text = SessionExporter.toPlainText(
            sampleSession(transcript = "ignored", transcriptSegments = segmentsJson),
        )
        assertEquals("eerste zin\ntweede zin", text)
    }

    @Test
    fun toPlainText_fallsBackToFlatTranscript_whenSegmentsAbsent() {
        val text = SessionExporter.toPlainText(
            sampleSession(transcript = "  flat transcript  ", transcriptSegments = null),
        )
        assertEquals("flat transcript", text)
    }

    @Test
    fun toPlainText_fallsBackToFlat_whenSegmentsJsonMalformed() {
        val text = SessionExporter.toPlainText(
            sampleSession(transcript = "fallback wins", transcriptSegments = "{not valid}"),
        )
        assertEquals("fallback wins", text)
    }

    @Test
    fun toPlainText_returnsEmpty_whenBothSourcesAreEmpty() {
        val text = SessionExporter.toPlainText(
            sampleSession(transcript = "", transcriptSegments = "[]"),
        )
        assertEquals("", text)
    }

    @Test
    fun toPlainText_handlesEscapedNewlinesInSegments() {
        val segmentsJson = """[{"startMs":0,"endMs":1,"text":"has a \"quote\" in it"}]"""
        val text = SessionExporter.toPlainText(sampleSession(transcriptSegments = segmentsJson))
        assertEquals("has a \"quote\" in it", text)
    }

    @Test
    fun toJson_outputIsLexicallyValidJson_viaStructuralChecks() {
        // The project avoids org.json on the JVM; do structural sanity instead.
        val json = SessionExporter.toJson(sampleSession())
        assertTrue("must start with {", json.trim().startsWith("{"))
        assertTrue("must end with }", json.trim().endsWith("}"))
        // No trailing comma before the closing brace.
        val penultimate = json.trim().trimEnd('}').trim().last()
        assertFalse("JSON spec forbids trailing commas", penultimate == ',')
    }
}
