package com.example.itantra.semantic.processor

import com.example.itantra.semantic.model.Intent
import com.example.itantra.semantic.model.Priority
import com.example.itantra.semantic.model.SemanticMessage
import java.util.concurrent.atomic.AtomicInteger

class MessageProcessor {

    private val intentExtractor = IntentExtractor()
    private val entityExtractor = EntityExtractor()

    private val idCounter = AtomicInteger(1)
    private val sequenceCounter = AtomicInteger(0)

    private val templateCoveredIntents = setOf(
        Intent.MEDICAL_EMERGENCY,
        Intent.FIRE_EMERGENCY,
        Intent.SECURITY_ALERT,
        Intent.EVACUATION,
        Intent.DISTRESS,
        Intent.REQUEST,
        Intent.STATUS,
        Intent.LOCATION,
        Intent.ACKNOWLEDGEMENT
    )

    fun process(text: String): SemanticMessage {

        val (intent, priority) = intentExtractor.extract(text)

        val entities = entityExtractor.extract(text)

        val payload = if (
            intent in templateCoveredIntents && entities.isNotEmpty()
        ) {
            ""
        } else {
            text.trim().take(255)
        }

        val requiresAck =
            priority == Priority.HIGH ||
                    priority == Priority.CRITICAL

        return SemanticMessage(
            version = 1,
            messageId = idCounter.getAndIncrement() and 0xFFFF,
            sequenceNumber = sequenceCounter.getAndIncrement() and 0xFF,
            intent = intent,
            priority = priority,
            sourceLanguage = "en",
            targetLanguage = "en",
            entities = entities,
            payload = payload,
            requiresAck = requiresAck,
            timestamp = System.currentTimeMillis() / 1000L
        )
    }
}