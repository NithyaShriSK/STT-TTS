package com.example.itantra.semantic.model

data class Entity(
    val type: EntityType,
    val value: String,
    val dictionaryId: Int,
    val confidence: Float = 1.0f
)