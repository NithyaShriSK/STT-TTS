package com.example.itantra.semantic

import com.example.itantra.semantic.encoding.SemanticDecoder
import com.example.itantra.semantic.encoding.SemanticEncoder
import com.example.itantra.semantic.model.SemanticMessage
import com.example.itantra.semantic.processor.MessageProcessor
import com.example.itantra.semantic.reconstructor.MessageReconstructor
import com.example.itantra.semantic.translation.TamilToEnglishTranslator

class SemanticCommunication {

    private val processor = MessageProcessor()
    private val encoder = SemanticEncoder()
    private val decoder = SemanticDecoder()
    private val reconstructor = MessageReconstructor()
    private val tamilTranslator = TamilToEnglishTranslator()

    fun process(
        text: String,
        sourceLang: String = "en"
    ): SemanticMessage {

        var processedText = text

        if (sourceLang == "ta") {
            processedText = tamilTranslator.translate(text)
        }

        val message = processor.process(processedText)

        return message.copy(
            sourceLanguage = sourceLang
        )
    }

    fun encode(
        message: SemanticMessage
    ): ByteArray {
        return encoder.encode(message)
    }

    fun decode(
        packet: ByteArray
    ): SemanticMessage {
        return decoder.decode(packet)
    }

    fun reconstruct(
        message: SemanticMessage
    ): String {
        return reconstructor.reconstruct(message)
    }

    fun isDuplicate(
        message: SemanticMessage
    ): Boolean {
        return decoder.isDuplicate(message)
    }

    fun processAndEncode(
        text: String,
        sourceLang: String = "en"
    ): SemanticResult {

        val message = process(
            text = text,
            sourceLang = sourceLang
        )

        val packet = encode(message)

        return SemanticResult(
            message = message,
            packet = packet,
            reconstructedText = reconstruct(message)
        )
    }

    fun decodeAndReconstruct(
        packet: ByteArray
    ): String {

        val message = decode(packet)

        return reconstruct(message)
    }
}