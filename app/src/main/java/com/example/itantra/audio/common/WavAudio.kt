package com.example.itantra.audio.common

import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

data class WavData(val samples: Array<FloatArray>, val sampleRate: Int, val sampleWidth: Int)

object WavAudio {
    fun read(file: File): WavData {
        try {
            DataInputStream(FileInputStream(file)).use { input ->
                require(readAscii(input, 4) == "RIFF") { "Not a RIFF WAV file" }
                input.readIntLE()
                require(readAscii(input, 4) == "WAVE") { "Not a WAVE file" }
                var channels = 0
                var sampleRate = 0
                var sampleWidth = 0
                var audioBytes: ByteArray? = null
                while (audioBytes == null) {
                    val id = readAscii(input, 4)
                    val size = input.readIntLE()
                    require(size >= 0) { "Invalid WAV chunk size" }
                    when (id) {
                        "fmt " -> {
                            val format = input.readShortLE()
                            channels = input.readShortLE()
                            sampleRate = input.readIntLE()
                            input.readIntLE()
                            input.readShortLE()
                            sampleWidth = input.readShortLE() / 8
                            require(format == 1) { "Only PCM WAV is supported" }
                            skipFully(input, size - 16)
                        }
                        "data" -> audioBytes = ByteArray(size).also { input.readFully(it) }
                        else -> skipFully(input, size)
                    }
                }
                require(channels > 0 && sampleRate > 0 && sampleWidth in 1..4) { "WAV must have valid channels, rate, and PCM width" }
                val bytes = audioBytes ?: ByteArray(0)
                val frameWidth = channels * sampleWidth
                require(bytes.size % frameWidth == 0) { "WAV data has incomplete frames" }
                val frames = Array(bytes.size / frameWidth) { FloatArray(channels) }
                var offset = 0
                for (frame in frames) for (channel in 0 until channels) {
                    frame[channel] = decodeSample(bytes, offset, sampleWidth)
                    offset += sampleWidth
                }
                return WavData(frames, sampleRate, sampleWidth)
            }
        } catch (error: Exception) {
            if (error is IllegalArgumentException) throw error
            throw IllegalArgumentException("Unable to read WAV file ${file.path}: ${error.message}", error)
        }
    }

    fun write(file: File, samples: FloatArray, sampleRate: Int = 16_000) {
        file.parentFile?.mkdirs()
        try {
            DataOutputStream(FileOutputStream(file)).use { output ->
                val dataSize = samples.size * 2
                output.writeAscii("RIFF")
                output.writeIntLE(36 + dataSize)
                output.writeAscii("WAVEfmt ")
                output.writeIntLE(16)
                output.writeShortLE(1)
                output.writeShortLE(1)
                output.writeIntLE(sampleRate)
                output.writeIntLE(sampleRate * 2)
                output.writeShortLE(2)
                output.writeShortLE(16)
                output.writeAscii("data")
                output.writeIntLE(dataSize)
                samples.forEach { sample -> output.writeShortLE((sample.coerceIn(-1f, 1f) * 32767f).toInt()) }
            }
        } catch (error: Exception) {
            throw IllegalArgumentException("Unable to write WAV file ${file.path}: ${error.message}", error)
        }
    }

    fun mono(data: WavData): FloatArray = FloatArray(data.samples.size) { index -> data.samples[index].average().toFloat() }

    fun resample(samples: FloatArray, sourceRate: Int, targetRate: Int): FloatArray {
        if (samples.isEmpty() || sourceRate == targetRate) return samples.copyOf()
        val length = maxOf(1, kotlin.math.round(samples.size.toDouble() * targetRate / sourceRate).toInt())
        return FloatArray(length) { index ->
            val position = index.toDouble() * (samples.size - 1) / (length - 1).coerceAtLeast(1)
            val low = position.toInt().coerceAtMost(samples.lastIndex)
            val high = (low + 1).coerceAtMost(samples.lastIndex)
            (samples[low] + (samples[high] - samples[low]) * (position - low)).toFloat()
        }
    }

    private fun decodeSample(bytes: ByteArray, offset: Int, width: Int): Float {
        val value = when (width) {
            1 -> (bytes[offset].toInt() and 0xff) - 128
            2 -> bytes[offset].toInt() or (bytes[offset + 1].toInt() shl 8)
            3 -> {
                var result = (bytes[offset].toInt() and 0xff) or ((bytes[offset + 1].toInt() and 0xff) shl 8) or ((bytes[offset + 2].toInt() and 0xff) shl 16)
                if (result and 0x800000 != 0) result -= 0x1000000
                result
            }
            else -> bytes[offset].toInt() or (bytes[offset + 1].toInt() shl 8) or ((bytes[offset + 2].toInt() shl 16)) or (bytes[offset + 3].toInt() shl 24)
        }
        return value.toFloat() / when (width) { 1 -> 128f; 2 -> 32768f; 3 -> 8388608f; else -> 2147483648f }
    }

    private fun readAscii(input: DataInputStream, length: Int) = ByteArray(length).also { input.readFully(it) }.toString(Charsets.US_ASCII)
    private fun skipFully(input: DataInputStream, count: Int) { if (count > 0) input.skipNBytes(count.toLong()) }
    private fun DataInputStream.readIntLE() = Integer.reverseBytes(readInt())
    private fun DataInputStream.readShortLE() = java.lang.Short.reverseBytes(readShort()).toInt()
    private fun DataOutputStream.writeIntLE(value: Int) = writeInt(Integer.reverseBytes(value))
    private fun DataOutputStream.writeShortLE(value: Int) = writeShort(java.lang.Short.reverseBytes(value.toShort()).toInt())
    private fun DataOutputStream.writeAscii(value: String) = write(value.toByteArray(Charsets.US_ASCII))
}