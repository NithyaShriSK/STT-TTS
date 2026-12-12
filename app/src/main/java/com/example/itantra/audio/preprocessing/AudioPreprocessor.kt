package com.itantra.audio.preprocessing

import java.io.File
import kotlin.math.sqrt
import com.example.itantra.audio.common.WavAudio

data class PreprocessingMetadata(val sampleRate: Int, val channels: Int, val rms: Float, val peak: Float, val clippingDetected: Boolean, val outputPath: File)

class AudioPreprocessor(val targetSampleRate: Int = 16_000, val normalizationPeak: Float = 0.95f) {
    init {
        require(targetSampleRate > 0) { "targetSampleRate must be greater than zero" }
        require(normalizationPeak > 0f && normalizationPeak <= 1f) { "normalizationPeak must be greater than zero and at most one" }
    }

    fun processFile(inputPath: File, outputPath: File = File("recordings/processed/sample_asr.wav")): PreprocessingMetadata {
        val input = WavAudio.read(inputPath)
        val clipping = input.samples.any { frame -> frame.any { kotlin.math.abs(it) >= 1f } }
        val mono = WavAudio.resample(WavAudio.mono(input), input.sampleRate, targetSampleRate)
        val mean = if (mono.isEmpty()) 0f else mono.average().toFloat()
        val centered = FloatArray(mono.size) { mono[it] - mean }
        val inputPeak = centered.maxOfOrNull { kotlin.math.abs(it) } ?: 0f
        if (inputPeak > 0f) for (index in centered.indices) centered[index] = (centered[index] * normalizationPeak / inputPeak).coerceIn(-1f, 1f)
        WavAudio.write(outputPath, centered, targetSampleRate)
        val outputPeak = centered.maxOfOrNull { kotlin.math.abs(it) } ?: 0f
        val rms = if (centered.isEmpty()) 0f else sqrt(centered.map { it * it.toDouble() }.average()).toFloat()
        return PreprocessingMetadata(targetSampleRate, 1, rms, outputPeak, clipping, outputPath)
    }
}