package com.soundsnap.data.db

import androidx.room.TypeConverter
import java.nio.ByteBuffer
import java.nio.ByteOrder

class Converters {

    @TypeConverter
    fun floatListToBytes(value: List<Float>?): ByteArray? {
        if (value == null) return null
        val buf = ByteBuffer.allocate(value.size * 4).order(ByteOrder.LITTLE_ENDIAN)
        value.forEach { buf.putFloat(it) }
        return buf.array()
    }

    @TypeConverter
    fun bytesToFloatList(bytes: ByteArray?): List<Float>? {
        if (bytes == null) return null
        val buf = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        val out = ArrayList<Float>(bytes.size / 4)
        while (buf.remaining() >= 4) out.add(buf.float)
        return out
    }
}

/**
 * Tags in blueprint §7.1 are stored as a simple CSV string in the `tags` column
 * (not JSON — keeps the LIKE substring-search query cheap). This codec splits /
 * joins on a comma, trimming whitespace.
 */
object TagsCodec {
    fun encode(tags: List<String>): String = tags.joinToString(separator = ",") { it.trim() }

    fun decode(raw: String): List<String> =
        if (raw.isBlank()) emptyList()
        else raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }
}
