package com.soundsnap.data.library

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * JSON parsing test for the seed manifest. Uses `org.json` which is
 * bundled with the Android runtime but also available in host-JVM unit
 * tests via the Android test fixtures on KSP/AGP path.
 *
 * If `org.json.JSONObject` is missing on the host JVM, this test will
 * throw ClassNotFound — but in that case the parse-under-Robolectric
 * fallback is not worth wiring for sprint 2. We therefore keep this test
 * minimal and rely on the instrumented `LibrarySeederTest` for full
 * end-to-end coverage.
 */
class LibrarySeederParseTest {

    @Test
    fun parse_readsAllSeedClips() {
        val json = """
            {
              "clips": [
                { "id": "a", "title": "A", "description": "desc", "category": "MUSIC",
                  "tags": "x,y", "duration_ms": 1000, "file_path": "p/a.ogg",
                  "language": "en", "is_bundled": true, "checksum": "abc" },
                { "id": "b", "title": "B", "description": "",     "category": "SFX",
                  "tags": "z",   "duration_ms": 500,  "file_path": "p/b.ogg",
                  "language": "nl", "is_bundled": true, "checksum": "def" }
              ]
            }
        """.trimIndent()
        val entities = LibrarySeeder.parse(json)
        assertEquals(2, entities.size)
        val first = entities[0]
        assertEquals("A", first.title)
        assertEquals("MUSIC", first.category)
        assertEquals(1000, first.durationMs)
        assertEquals("x,y", first.tags)
        // blank description is mapped to null
        assertEquals(null, entities[1].description)
        // both must be bundled
        assertTrue(entities.all { it.isBundled })
    }

    @Test
    fun parse_invalidJson_returnsEmpty() {
        assertEquals(0, LibrarySeeder.parse("{ not json").size)
    }
}
