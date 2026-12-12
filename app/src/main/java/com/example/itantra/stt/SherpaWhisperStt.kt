package com.example.itantra.stt

import android.content.Context
import com.k2fsa.sherpa.onnx.OfflineModelConfig
import com.k2fsa.sherpa.onnx.OfflineRecognizer
import com.k2fsa.sherpa.onnx.OfflineRecognizerConfig
import com.k2fsa.sherpa.onnx.OfflineWhisperModelConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class SherpaWhisperStt(private val context: Context) {

    private var recognizer: OfflineRecognizer? = null

    @Volatile
    private var isInitialized = false

    /**
     * Initializes the ONNX model files asynchronously off the main thread.
     */
    suspend fun initModel(languageCode: String = "ta") = withContext(Dispatchers.IO) {
        if (isInitialized) return@withContext

        // Copy models from assets to app local storage
        val encoderPath = copyAssetToInternalStorage("small-encoder.onnx")
        val decoderPath = copyAssetToInternalStorage("small-decoder.onnx")
        val tokensPath = copyAssetToInternalStorage("tokens.txt")

        val whisperConfig = OfflineWhisperModelConfig(
            encoder = encoderPath,
            decoder = decoderPath,
            language = languageCode, // Explicit language forcing ("ta", "hi", "te", etc.)
            task = "transcribe"
        )

        val modelConfig = OfflineModelConfig(
            whisper = whisperConfig,
            tokens = tokensPath,
            numThreads = 2, // 2 threads optimized for low/mid-range Android CPUs
            provider = "cpu"
        )

        val config = OfflineRecognizerConfig(modelConfig = modelConfig)
        recognizer = OfflineRecognizer(config = config)
        isInitialized = true
    }

    /**
     * Transcribes 16kHz PCM16 byte data directly (Pass raw bytes recorded from Mic/PTT).
     */
    suspend fun transcribe(pcmBytes: ByteArray): String {
        val floatSamples = AudioUtils.pcm16ToFloatArray(pcmBytes)
        return transcribe(floatSamples)
    }

    /**
     * Transcribes normalized FloatArray audio samples [-1.0f, 1.0f].
     */
    suspend fun transcribe(floatSamples: FloatArray, sampleRate: Int = 16000): String = withContext(Dispatchers.Default) {
        val currentRecognizer = recognizer ?: return@withContext "Error: STT Model not initialized"

        if (floatSamples.isEmpty()) return@withContext ""

        // 1. Pad audio array to full 30-second Whisper window (30 * 16000 = 480,000 samples)
        // This prevents decoder truncation on non-Latin scripts like Tamil.
        val targetSamples = 30 * sampleRate
        val paddedAudio = FloatArray(targetSamples)
        val copyLength = minOf(floatSamples.size, targetSamples)
        System.arraycopy(floatSamples, 0, paddedAudio, 0, copyLength)

        // 2. Stream audio to Sherpa-ONNX
        val stream = currentRecognizer.createStream()
        stream.acceptWaveform(paddedAudio, sampleRate)

        // 3. Decode
        currentRecognizer.decode(stream)
        val result = currentRecognizer.getResult(stream)

        // Clean up stream native reference
        stream.release()

        return@withContext result.text.trim()
    }

    private fun copyAssetToInternalStorage(filename: String): String {
        val file = File(context.filesDir, filename)
        if (file.exists() && file.length() > 0) {
            return file.absolutePath
        }

        context.assets.open(filename).use { inputStream ->
            FileOutputStream(file).use { outputStream ->
                inputStream.copyTo(outputStream)
            }
        }
        return file.absolutePath
    }

    fun release() {
        recognizer?.release()
        recognizer = null
        isInitialized = false
    }
}