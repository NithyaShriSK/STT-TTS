package com.itantra.audio.segmentation

import com.example.itantra.audio.common.WavAudio
import com.itantra.audio.vad.VADResult
import java.io.File

data class ExtractedSpeechSegment(val index: Int, val startTime: Float, val endTime: Float, val outputPath: File) { val duration: Float get() = endTime - startTime }

class SpeechSegmenter(private val minimumSegmentDuration: Float = 0.1f, private val sampleRate: Int = 16_000) {
    init { require(minimumSegmentDuration > 0 && sampleRate > 0) }

    fun segmentFile(inputPath: File, vadResult: VADResult, outputDir: File = File("recordings/segments")): List<ExtractedSpeechSegment> {
        val data = WavAudio.read(inputPath)
        require(data.sampleRate == sampleRate && data.sampleWidth == 2 && data.samples.all { it.size == 1 }) { "Speech segmentation requires a 16 kHz mono PCM16 WAV file" }
        require(vadResult.sampleRate == sampleRate) { "VAD result must use $sampleRate Hz audio, received ${vadResult.sampleRate} Hz" }
        val samples = FloatArray(data.samples.size) { data.samples[it][0] }
        val duration = samples.size / sampleRate.toFloat()
        val result = mutableListOf<ExtractedSpeechSegment>()
        outputDir.mkdirs()
        for (region in vadResult.segments) {
            val begin = region.startTime.coerceIn(0f, duration)
            val end = region.endTime.coerceIn(0f, duration)
            if (end <= begin || end - begin < minimumSegmentDuration) continue
            val startSample = kotlin.math.round(begin * sampleRate).toInt()
            val endSample = kotlin.math.round(end * sampleRate).toInt().coerceAtMost(samples.size)
            if (endSample <= startSample) continue
            val index = result.size + 1
            val output = File(outputDir, "segment_${index.toString().padStart(3, '0')}.wav")
            WavAudio.write(output, samples.copyOfRange(startSample, endSample), sampleRate)
            result += ExtractedSpeechSegment(index, startSample / sampleRate.toFloat(), endSample / sampleRate.toFloat(), output)
        }
        return result
    }
}