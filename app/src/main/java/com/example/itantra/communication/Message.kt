package com.example.itantra.communication

/**
 * Data model for chat messages.
 */
data class Message(
    val text: String,
    val time: String,
    val isSent: Boolean
)