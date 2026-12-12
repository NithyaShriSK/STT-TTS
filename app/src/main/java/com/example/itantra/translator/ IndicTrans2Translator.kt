package com.example.itantra.translator

import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import android.content.Context
import android.util.Log
import java.io.File

class IndicTrans2Translator(
    private val context: Context
) {

    private val environment = OrtEnvironment.getEnvironment()

    private val encoderSession: OrtSession
    private val decoderSession: OrtSession
    private val decoderWithPastSession: OrtSession

    init {

        encoderSession = createSessionFromBytes(
            "indictrans2/encoder_model_repaired.onnx"
        )

        decoderSession = createExternalDataSession(
            "decoder_model_repaired.onnx"
        )

        decoderWithPastSession = createExternalDataSession(
            "decoder_with_past_model_repaired.onnx"
        )

        Log.d(
            "IndicTrans2",
            "All IndicTrans2 ONNX sessions created successfully"
        )
    }

    private fun createSessionFromBytes(
        modelPath: String
    ): OrtSession {

        Log.d(
            "IndicTrans2",
            "Loading model: $modelPath"
        )

        val modelBytes =
            context.assets
                .open(modelPath)
                .use { it.readBytes() }

        return environment.createSession(modelBytes)
    }

    private fun createExternalDataSession(
        modelFileName: String
    ): OrtSession {

        val modelDir = File(
            context.cacheDir,
            "indictrans2"
        )

        if (!modelDir.exists()) {
            modelDir.mkdirs()
        }

        val modelFile = File(
            modelDir,
            modelFileName
        )

        val sharedDataFile = File(
            modelDir,
            "decoder_shared.onnx.data"
        )

        Log.d(
            "IndicTrans2",
            "Preparing external-data model: $modelFileName"
        )

        if (!modelFile.exists()) {

            Log.d(
                "IndicTrans2",
                "Copying $modelFileName to cache"
            )

            context.assets
                .open("indictrans2/$modelFileName")
                .use { input ->
                    modelFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
        }

        if (!sharedDataFile.exists()) {

            Log.d(
                "IndicTrans2",
                "Copying decoder_shared.onnx.data to cache"
            )

            context.assets
                .open("indictrans2/decoder_shared.onnx.data")
                .use { input ->
                    sharedDataFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
        }

        Log.d(
            "IndicTrans2",
            "Creating session from file: ${modelFile.absolutePath}"
        )

        return environment.createSession(
            modelFile.absolutePath
        )
    }

    fun printModelInfo() {

        Log.d(
            "IndicTrans2",
            "ENCODER INPUTS: ${encoderSession.inputNames}"
        )

        Log.d(
            "IndicTrans2",
            "ENCODER OUTPUTS: ${encoderSession.outputNames}"
        )

        Log.d(
            "IndicTrans2",
            "DECODER INPUTS: ${decoderSession.inputNames}"
        )

        Log.d(
            "IndicTrans2",
            "DECODER OUTPUTS: ${decoderSession.outputNames}"
        )

        Log.d(
            "IndicTrans2",
            "DECODER_PAST INPUTS: ${decoderWithPastSession.inputNames}"
        )

        Log.d(
            "IndicTrans2",
            "DECODER_PAST OUTPUTS: ${decoderWithPastSession.outputNames}"
        )
    }

    fun close() {

        encoderSession.close()
        decoderSession.close()
        decoderWithPastSession.close()

        Log.d(
            "IndicTrans2",
            "All IndicTrans2 ONNX sessions closed"
        )
    }
}