package com.example.itantra.stt

import java.nio.ByteBuffer
import java.nio.ByteOrder

object AudioUtils {

    /**
     * Converts raw 16-bit PCM Byte array (little-endian) into FloatArray scaled [-1.0f, 1.0f].
     */
    fun pcm16ToFloatArray(pcmBytes: ByteArray): FloatArray {
        val shortBuffer = ByteBuffer.wrap(pcmBytes)
            .order(ByteOrder.LITTLE_ENDIAN)
            .asShortBuffer()

        val floats = FloatArray(shortBuffer.remaining())
        for (i in floats.indices) {
            floats[i] = shortBuffer.get(i) / 32768.0f
        }
        return floats
    }
}