package com.example.itantra.semantic.storage

data class MessageRecord(
    val messageId: Int,
    val timestamp: Long,
    val sender: String,
    val receiver: String,
    val intent: String,
    val priority: String,
    val originalText: String,
    val reconstructedText: String,
    var deliveryStatus: String = "PENDING"
)