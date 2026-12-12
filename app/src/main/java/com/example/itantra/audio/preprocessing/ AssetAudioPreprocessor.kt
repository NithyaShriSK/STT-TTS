package com.itantra.audio.preprocessing

import android.content.Context
import java.io.File


class AssetAudioPreprocessor(private val context: Context, private val preprocessor: AudioPreprocessor = AudioPreprocessor()) {
    fun processAsset(assetPath: String, outputName: String = File(assetPath).nameWithoutExtension + "_asr.wav"): PreprocessingMetadata {
        require(assetPath.endsWith(".wav", ignoreCase = true)) { "Only WAV assets are supported" }
        val inputFile = File.createTempFile("audio_input_", ".wav", context.cacheDir)
        return try {
            context.assets.open(assetPath).use { input -> inputFile.outputStream().use { output -> input.copyTo(output) } }
            val outputFile = File(context.filesDir, "processed/$outputName")
            preprocessor.processFile(inputFile, outputFile)
        } finally {
            inputFile.delete()
        }
    }
}