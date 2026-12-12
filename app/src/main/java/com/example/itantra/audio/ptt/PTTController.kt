
package com.example.itantra.audio.ptt

import android.content.Context
import com.example.itantra.audio.capture.MicrophoneRecorder

enum class PTTState {
    IDLE,
    RECORDING,
    PROCESSING,
    READY
}

class PTTController(
    context: Context
) {

    private val recorder = MicrophoneRecorder()

    var state: PTTState = PTTState.IDLE
        private set

    fun press(): PTTState {
        if (state == PTTState.RECORDING) {
            return state
        }

        if (state == PTTState.PROCESSING) {
            return state
        }

        try {
            recorder.startRecording()
            state = PTTState.RECORDING
        } catch (e: Exception) {
            state = PTTState.IDLE
            throw e
        }

        return state
    }

    fun release(): ByteArray {
        if (state != PTTState.RECORDING) {
            return ByteArray(0)
        }

        state = PTTState.PROCESSING

        return try {
            val samples = recorder.stopRecording()

            val pcmBytes = ByteArray(samples.size * 2)

            for (i in samples.indices) {
                val sample = samples[i].toInt()

                pcmBytes[i * 2] =
                    (sample and 0xFF).toByte()

                pcmBytes[i * 2 + 1] =
                    ((sample shr 8) and 0xFF).toByte()
            }

            state = PTTState.READY

            pcmBytes
        } catch (e: Exception) {
            state = PTTState.IDLE
            throw e
        }
    }

    fun reset() {
        state = PTTState.IDLE
    }

    fun releaseResources() {
        recorder.release()
        state = PTTState.IDLE
    }
}
