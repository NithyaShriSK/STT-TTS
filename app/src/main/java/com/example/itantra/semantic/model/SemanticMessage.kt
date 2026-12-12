package com.example.itantra.semantic.model

data class SemanticMessage(
    val version: Int = 1,
    val messageId: Int = 0,
    val sequenceNumber: Int = 0,
    val intent: Intent = Intent.UNKNOWN,
    val priority: Priority = Priority.NORMAL,
    val sourceLanguage: String = "en",
    val targetLanguage: String = "en",
    val entities: List<Entity> = emptyList(),
    val payload: String = "",
    val requiresAck: Boolean = false,
    val timestamp: Long = System.currentTimeMillis() / 1000L
)