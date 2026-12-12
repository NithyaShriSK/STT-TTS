package com.itantra.audio.noise_suppression

import com.example.itantra.audio.common.WavAudio
import java.io.File
import kotlin.math.sqrt

data class NoiseSuppressionMetadata(val sampleRate: Int, val channels: Int, val sampleWidth: Int, val duration: Float, val rms: Float, val peak: Float, val outputPath: File)

class NoiseSuppressor(private val targetSampleRate: Int = 16_000, private val noiseReduction: Float = 1f, private val spectralFloor: Float = 0.5f, frameDurationMs: Float = 20f, hopDurationMs: Float = 10f) {
    private val frameSize = maxOf(2, kotlin.math.round(targetSampleRate * frameDurationMs / 1000f).toInt())
    private val hopSize = maxOf(1, kotlin.math.round(targetSampleRate * hopDurationMs / 1000f).toInt())

    init {
        require(targetSampleRate > 0 && noiseReduction in 0f..2f && spectralFloor > 0f && spectralFloor <= 1f && frameDurationMs > 0 && hopDurationMs > 0 && hopSize <= frameSize)
    }

    fun processFile(inputPath: File, outputPath: File = File("recordings/denoised/wp22_denoised.wav")): NoiseSuppressionMetadata {
        require(inputPath.canonicalFile != outputPath.canonicalFile) { "outputPath must not overwrite inputPath" }
        val input = WavAudio.read(inputPath)
        val source = WavAudio.resample(WavAudio.mono(input), input.sampleRate, targetSampleRate)
        val denoised = suppress(source)
        WavAudio.write(outputPath, denoised, targetSampleRate)
        val peak = denoised.maxOfOrNull { kotlin.math.abs(it) } ?: 0f
        val rms = if (denoised.isEmpty()) 0f else sqrt(denoised.map { it * it.toDouble() }.average()).toFloat()
        return NoiseSuppressionMetadata(targetSampleRate, 1, 2, denoised.size / targetSampleRate.toFloat(), rms, peak, outputPath)
    }

    private fun suppress(samples: FloatArray): FloatArray {
        if (samples.isEmpty()) return FloatArray(0)
        val frameCount = maxOf(1, kotlin.math.ceil(maxOf(0, samples.size - frameSize).toDouble() / hopSize).toInt() + 1)
        val noiseFrames = maxOf(1, frameCount / 5)
        val energies = FloatArray(frameCount) { frame -> frameEnergy(samples, frame * hopSize) }
        val noise = energies.sorted().take(noiseFrames).average().toFloat()
        val output = samples.copyOf()
        for (frame in 0 until frameCount) {
            val gain = if (energies[frame] <= noise * 1.5f) spectralFloor else (1f - noiseReduction * noise / energies[frame]).coerceIn(spectralFloor, 1f)
            val start = frame * hopSize
            for (index in start until minOf(start + frameSize, output.size)) output[index] *= gain
        }
        return output
    }

    private fun frameEnergy(samples: FloatArray, start: Int): Float {
        val end = minOf(start + frameSize, samples.size)
        if (end <= start) return 0f
        var sum = 0.0
        for (index in start until end) sum += samples[index] * samples[index]
        return (sum / (end - start)).toFloat()
    }
}