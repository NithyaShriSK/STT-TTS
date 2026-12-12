package com.example.itantra.translator

import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import android.content.Context
import android.util.Log

class TamilToEnglishTranslator(
    private val context: Context
) {

    private val environment = OrtEnvironment.getEnvironment()

    private val encoderSession: OrtSession
    private val decoderSession: OrtSession
    private val decoderWithPastSession: OrtSession

    private val sourceTokenizer =
        BpeTokenizer(
            context,
            "indictrans2/tokenizer_src.json"
        )

    private val targetTokenizer =
        BpeTokenizer(
            context,
            "indictrans2/tokenizer_tgt.json"
        )

    init {

        encoderSession = createEncoderSession()

        decoderSession = createExternalDataSession(
            "decoder_model_repaired.onnx"
        )

        decoderWithPastSession = createExternalDataSession(
            "decoder_with_past_model_repaired.onnx"
        )

        Log.d(
            "TamilToEnglish",
            "Tamil → English translator initialized"
        )
    }

    private fun createEncoderSession(): OrtSession {

        val modelDir =
            context.cacheDir.resolve("indictrans2")

        if (!modelDir.exists()) {
            modelDir.mkdirs()
        }

        val modelFile =
            modelDir.resolve("encoder_model_repaired.onnx")

        if (!modelFile.exists()) {

            context.assets
                .open("indictrans2/encoder_model_repaired.onnx")
                .use { input ->

                    modelFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
        }

        return environment.createSession(
            modelFile.absolutePath
        )
    }

    private fun createExternalDataSession(
        modelFileName: String
    ): OrtSession {

        val modelDir =
            context.cacheDir.resolve("indictrans2")

        if (!modelDir.exists()) {
            modelDir.mkdirs()
        }

        val modelFile =
            modelDir.resolve(modelFileName)

        val sharedDataFile =
            modelDir.resolve("decoder_shared.onnx.data")

        if (!modelFile.exists()) {

            context.assets
                .open("indictrans2/$modelFileName")
                .use { input ->

                    modelFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
        }

        if (!sharedDataFile.exists()) {

            context.assets
                .open("indictrans2/decoder_shared.onnx.data")
                .use { input ->

                    sharedDataFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
        }

        return environment.createSession(
            modelFile.absolutePath
        )
    }

    fun translate(tamilText: String): String {

        require(tamilText.isNotBlank()) {
            "Tamil text cannot be empty"
        }

        Log.d(
            "TamilToEnglish",
            "Input Tamil: $tamilText"
        )

        /*
         * IndicTrans2 input format:
         *
         * tam_Taml eng_Latn <sentence>
         */

        val sourceText =
            "tam_Taml eng_Latn $tamilText"

        val tokenIds =
            sourceTokenizer.encode(sourceText)

        Log.d(
            "TamilToEnglish",
            "Source token count: ${tokenIds.size}"
        )

        val attentionMask =
            LongArray(tokenIds.size) {
                1L
            }

        val encoderHiddenStates =
            runEncoder(
                tokenIds,
                attentionMask
            )

        val outputIds =
            runDecoder(
                encoderHiddenStates,
                attentionMask
            )

        val result =
            targetTokenizer.decode(outputIds)

        Log.d(
            "TamilToEnglish",
            "Output English: $result"
        )

        return result
    }

    private fun runEncoder(
        inputIds: LongArray,
        attentionMask: LongArray
    ): Array<Array<FloatArray>> {

        val inputIdsTensor =
            OnnxTensor.createTensor(
                environment,
                arrayOf(inputIds)
            )

        val attentionMaskTensor =
            OnnxTensor.createTensor(
                environment,
                arrayOf(attentionMask)
            )

        try {

            val inputs =
                mapOf(
                    "input_ids" to inputIdsTensor,
                    "attention_mask" to attentionMaskTensor
                )

            val result =
                encoderSession.run(inputs)

            try {

                val tensor =
                    result[0] as OnnxTensor

                @Suppress("UNCHECKED_CAST")
                return tensor.value as Array<Array<FloatArray>>

            } finally {

                result.close()
            }

        } finally {

            inputIdsTensor.close()
            attentionMaskTensor.close()
        }
    }

    private fun runDecoder(
        encoderHiddenStates: Array<Array<FloatArray>>,
        encoderAttentionMask: LongArray
    ): LongArray {

        val generated =
            mutableListOf<Long>()

        /*
         * <s> = 0
         * </s> = 2
         */

        var decoderInputIds =
            longArrayOf(0L)

        for (step in 0 until 128) {

            Log.d(
                "TamilToEnglish",
                "Decoder step: $step, sequence length: ${decoderInputIds.size}"
            )

            val decoderInputTensor =
                OnnxTensor.createTensor(
                    environment,
                    arrayOf(decoderInputIds)
                )

            val encoderMaskTensor =
                OnnxTensor.createTensor(
                    environment,
                    arrayOf(encoderAttentionMask)
                )

            val hiddenStatesTensor =
                OnnxTensor.createTensor(
                    environment,
                    encoderHiddenStates
                )

            try {

                val inputs =
                    mapOf(
                        "input_ids" to decoderInputTensor,
                        "encoder_attention_mask" to encoderMaskTensor,
                        "encoder_hidden_states" to hiddenStatesTensor
                    )

                val result =
                    decoderSession.run(inputs)

                try {

                    val logitsTensor =
                        result[0] as OnnxTensor

                    @Suppress("UNCHECKED_CAST")
                    val logits =
                        logitsTensor.value as Array<Array<FloatArray>>

                    /*
                     * logits shape:
                     *
                     * [batch][sequence][vocabulary]
                     *
                     * We need the logits for the LAST
                     * decoder position.
                     */

                    val lastPosition =
                        logits[0][logits[0].size - 1]

                    val nextToken =
                        argmax(lastPosition)

                    Log.d(
                        "TamilToEnglish",
                        "Decoder step $step → token $nextToken"
                    )

                    if (nextToken == 2L) {
                        break
                    }

                    generated.add(nextToken)

                    /*
                     * Feed the generated token back into
                     * the decoder on the next iteration.
                     */
                    decoderInputIds =
                        decoderInputIds + nextToken

                } finally {

                    result.close()
                }

            } finally {

                decoderInputTensor.close()
                encoderMaskTensor.close()
                hiddenStatesTensor.close()
            }
        }

        return generated.toLongArray()
    }

    private fun argmax(
        values: FloatArray
    ): Long {

        var bestIndex = 0
        var bestValue =
            Float.NEGATIVE_INFINITY

        for (i in values.indices) {

            if (values[i] > bestValue) {

                bestValue =
                    values[i]

                bestIndex =
                    i
            }
        }

        return bestIndex.toLong()
    }

    fun close() {

        encoderSession.close()
        decoderSession.close()
        decoderWithPastSession.close()

        Log.d(
            "TamilToEnglish",
            "Translator closed"
        )
    }
}