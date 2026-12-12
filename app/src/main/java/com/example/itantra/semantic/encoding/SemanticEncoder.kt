package com.example.itantra.semantic.encoding

import com.example.itantra.semantic.model.SemanticMessage
import com.example.itantra.semantic.protocol.BinarySerializer

class SemanticEncoder {

    fun encode(message: SemanticMessage): ByteArray {
        return BinarySerializer.serialize(message)
    }
}