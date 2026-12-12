package com.example.itantra

import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import android.content.Context
import android.util.Log

class IndicTrans2EncoderTest(
    private val context: Context
) {

    private val environment = OrtEnvironment.getEnvironment()
    private val session: OrtSession

    init {
        val modelBytes =
            context.assets.open("indictrans2/encoder_model_repaired.onnx").readBytes()

        session = environment.createSession(modelBytes)
        Log.d("IndicTrans2Test", "Encoder model loaded successfully")
    }

    fun test() {
        try {
            // Small dummy input only to verify that ONNX Runtime
            // can execute the IndicTrans2 encoder.
            val inputIds = arrayOf(
                longArrayOf(4L, 16L, 1L, 2L)
            )

            val attentionMask = arrayOf(
                longArrayOf(1L, 1L, 1L, 1L)
            )

            val inputIdsTensor = OnnxTensor.createTensor(
                environment,
                inputIds
            )

            val attentionMaskTensor = OnnxTensor.createTensor(
                environment,
                attentionMask
            )

            val inputs = mapOf(
                "input_ids" to inputIdsTensor,
                "attention_mask" to attentionMaskTensor
            )

            session.use { result ->
                val output = result.run(inputs)

                val hiddenState = output[0].value as Array<*>

                Log.d(
                    "IndicTrans2Test",
                    "Encoder execution SUCCESS. Output type: ${hiddenState::class.java}"
                )

                output.close()
            }

            inputIdsTensor.close()
            attentionMaskTensor.close()

        } catch (e: Exception) {
            Log.e(
                "IndicTrans2Test",
                "Encoder execution FAILED",
                e
            )
        }
    }
}