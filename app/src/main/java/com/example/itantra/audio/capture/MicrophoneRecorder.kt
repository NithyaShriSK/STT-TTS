package com.example.itantra.audio.capture
import com.example.itantra.audio.common.WavAudio

import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import java.io.File
import java.util.concurrent.Executors
import java.util.concurrent.Future


class MicrophoneError(message: String, cause: Throwable? = null) : RuntimeException(message, cause)

data class AudioCaptureConfig(val sampleRate: Int = 16_000, val channels: Int = 1, val blockDuration: Float = 0.1f) {
    init { require(sampleRate > 0 && channels > 0 && blockDuration > 0) }
}

class MicrophoneRecorder(private val config: AudioCaptureConfig = AudioCaptureConfig(), private val audioSource: Int = MediaRecorder.AudioSource.DEFAULT) {
    private var recorder: AudioRecord? = null
    private var captureTask: Future<*>? = null
    private val executor = Executors.newSingleThreadExecutor()
    private val blocks = mutableListOf<ShortArray>()

    fun startRecording() {
        check(recorder == null) { "Recording is already in progress" }
        val channelMask = if (config.channels == 1) AudioFormat.CHANNEL_IN_MONO else AudioFormat.CHANNEL_IN_STEREO
        val minimumBuffer = AudioRecord.getMinBufferSize(config.sampleRate, channelMask, AudioFormat.ENCODING_PCM_16BIT)
        if (minimumBuffer <= 0) throw MicrophoneError("Unable to determine microphone buffer size")
        try {
            val record = AudioRecord(audioSource, config.sampleRate, channelMask, AudioFormat.ENCODING_PCM_16BIT, maxOf(minimumBuffer, (config.sampleRate * config.blockDuration * config.channels * 2).toInt()))
            record.startRecording()
            if (record.recordingState != AudioRecord.RECORDSTATE_RECORDING) throw MicrophoneError("Unable to start microphone recording")
            blocks.clear()
            recorder = record
            captureTask = executor.submit {
                val buffer = ShortArray(maxOf(1, (config.sampleRate * config.blockDuration * config.channels).toInt()))
                while (recorder === record) {
                    val count = record.read(buffer, 0, buffer.size)
                    if (count > 0) synchronized(blocks) { blocks += buffer.copyOf(count) }
                }
            }
        } catch (error: Exception) {
            recorder?.release()
            recorder = null
            throw if (error is MicrophoneError) error else MicrophoneError("Unable to start microphone recording", error)
        }
    }

    fun stopRecording(): ShortArray {
        val record = recorder ?: throw MicrophoneError("Recording is not in progress")
        recorder = null
        try {
            record.stop()
            record.release()
            captureTask?.get()
            captureTask = null
        } catch (error: Exception) {
            throw MicrophoneError("Unable to stop microphone recording", error)
        }
        synchronized(blocks) {
            if (blocks.isEmpty()) throw MicrophoneError("The microphone returned no audio samples")
            return blocks.fold(ShortArray(0)) { result, block -> result + block }
        }
    }

    fun saveWav(samples: ShortArray, outputPath: File): File {
        val normalized = FloatArray(samples.size) { samples[it] / 32768f }
        WavAudio.write(outputPath, normalized, config.sampleRate)
        return outputPath
    }

    fun release() { recorder?.let { runCatching { it.stop() }; it.release() }; recorder = null; executor.shutdownNow() }
}