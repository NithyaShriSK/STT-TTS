package com.itantra.audio.vad

import com.example.itantra.audio.common.WavAudio
import java.io.File
import kotlin.math.ceil
import kotlin.math.sqrt

data class VADFrame(val startTime: Float, val endTime: Float, val rms: Float, val isSpeech: Boolean)
data class SpeechSegment(val startTime: Float, val endTime: Float) { val duration: Float get() = endTime - startTime }
data class VADResult(val sampleRate: Int, val frames: List<VADFrame>, val segments: List<SpeechSegment>) { val speechDetected: Boolean get() = segments.isNotEmpty() }

class VoiceActivityDetector(
    private val frameDurationMs: Float = 30f,
    private val energyThreshold: Float = 0.02f,
    private val minSpeechDurationMs: Float = 120f,
    private val minSilenceDurationMs: Float = 120f,
    private val sampleRate: Int = 16_000,
) {
    private val frameSize: Int
        get() = maxOf(1, kotlin.math.round(sampleRate * frameDurationMs / 1000f).toInt())

    init {
        require(frameDurationMs > 0 && energyThreshold >= 0 && minSpeechDurationMs > 0 && minSilenceDurationMs > 0 && sampleRate > 0)
    }

    fun detectFile(inputPath: File): VADResult {
        val data = WavAudio.read(inputPath)
        require(data.sampleRate == sampleRate && data.samples.all { it.size == 1 } && data.sampleWidth == 2) { "VAD requires a 16 kHz mono PCM16 WAV file" }
        return detect(FloatArray(data.samples.size) { data.samples[it][0] }, data.sampleRate)
    }

    fun detect(samples: FloatArray, actualSampleRate: Int = sampleRate): VADResult {
        require(actualSampleRate == sampleRate) { "VAD expects $sampleRate Hz audio, received $actualSampleRate Hz" }
        require(samples.all { it.isFinite() }) { "VAD samples must be finite" }
        val ranges = mutableListOf<IntRange>()
        val rms = mutableListOf<Float>()
        var start = 0
        while (start < samples.size) {
            val end = minOf(start + frameSize, samples.size)
            val range = start until end
            ranges += range
            rms += sqrt(range.map { samples[it].toDouble() * samples[it] }.average()).toFloat()
            start = end
        }
        val flags = applyDurationConstraints(rms.map { it >= energyThreshold })
        val frames = ranges.indices.map { VADFrame(ranges[it].first / actualSampleRate.toFloat(), (ranges[it].last + 1) / actualSampleRate.toFloat(), rms[it], flags[it]) }
        val segments = mutableListOf<SpeechSegment>()
        var index = 0
        while (index < flags.size) {
            if (!flags[index]) { index++; continue }
            val begin = index
            while (index < flags.size && flags[index]) index++
            segments += SpeechSegment(ranges[begin].first / actualSampleRate.toFloat(), (ranges[index - 1].last + 1) / actualSampleRate.toFloat())
        }
        return VADResult(actualSampleRate, frames, segments)
    }

    private fun applyDurationConstraints(input: List<Boolean>): MutableList<Boolean> {
        val flags = input.toMutableList()
        val minimumSpeech = maxOf(1, ceil(minSpeechDurationMs / frameDurationMs).toInt())
        val minimumSilence = maxOf(1, ceil(minSilenceDurationMs / frameDurationMs).toInt())
        var index = 0
        while (index < flags.size) {
            var end = index + 1
            while (end < flags.size && flags[end] == flags[index]) end++
            if (flags[index] && end - index < minimumSpeech) for (i in index until end) flags[i] = false
            index = end
        }
        index = 0
        while (index < flags.size) {
            var end = index + 1
            while (end < flags.size && !flags[end]) end++
            if (end - index < minimumSilence && index > 0 && end < flags.size && flags[index - 1] && flags[end]) for (i in index until end) flags[i] = true
            index = end
        }
        return flags
    }
}