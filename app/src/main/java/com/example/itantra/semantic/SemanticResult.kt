package com.example.itantra.semantic

import com.example.itantra.semantic.model.SemanticMessage

data class SemanticResult(
    val message: SemanticMessage,
    val packet: ByteArray,
    val reconstructedText: String
)