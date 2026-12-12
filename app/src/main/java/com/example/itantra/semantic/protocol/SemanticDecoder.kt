package com.example.itantra.semantic.encoding

import com.example.itantra.semantic.model.SemanticMessage
import com.example.itantra.semantic.protocol.BinaryDeserializer
import com.example.itantra.semantic.protocol.MessageValidator

class SemanticDecoder {

    private val validator = MessageValidator()

    fun decode(packet: ByteArray): SemanticMessage {

        validator.validate(packet)

        return BinaryDeserializer.deserialize(packet)
    }

    fun isDuplicate(message: SemanticMessage): Boolean {
        return validator.isDuplicate(message)
    }
}