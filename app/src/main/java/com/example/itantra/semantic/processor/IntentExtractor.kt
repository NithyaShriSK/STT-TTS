package com.example.itantra.semantic.processor

import com.example.itantra.semantic.model.Intent
import com.example.itantra.semantic.model.Priority

class IntentExtractor {

    private data class Rule(
        val keywords: List<String>,
        val intent: Intent,
        val priority: Priority
    )

    private val rules = listOf(
        Rule(
            listOf(
                "ambulance", "medical emergency", "injured", "wounded",
                "casualty", "unconscious", "bleeding", "heart attack"
            ),
            Intent.MEDICAL_EMERGENCY,
            Priority.CRITICAL
        ),

        Rule(
            listOf(
                "fire emergency", "fire at", "on fire", "burning", "smoke"
            ),
            Intent.FIRE_EMERGENCY,
            Priority.CRITICAL
        ),

        Rule(
            listOf(
                "security alert", "intruder", "suspicious", "gunman", "bomb"
            ),
            Intent.SECURITY_ALERT,
            Priority.CRITICAL
        ),

        Rule(
            listOf("evacuate", "evacuation"),
            Intent.EVACUATION,
            Priority.CRITICAL
        ),

        Rule(
            listOf("help me", "sos", "trapped", "distress"),
            Intent.DISTRESS,
            Priority.CRITICAL
        ),

        Rule(
            listOf(
                "acknowledge", "acknowledged", "roger",
                "copy that", "received"
            ),
            Intent.ACKNOWLEDGEMENT,
            Priority.LOW
        ),

        Rule(
            listOf(
                "situation is safe", "all clear",
                "condition is", "status update", "safe at"
            ),
            Intent.STATUS,
            Priority.NORMAL
        ),

        Rule(
            listOf(
                "we need", "please send",
                "requesting", "require", "can you send"
            ),
            Intent.REQUEST,
            Priority.NORMAL
        ),

        Rule(
            listOf(
                "location", "coordinates", "position update"
            ),
            Intent.LOCATION,
            Priority.NORMAL
        ),

        Rule(
            listOf(
                "information", "fyi", "note that", "update:"
            ),
            Intent.INFORMATION,
            Priority.NORMAL
        )
    )

    private val securityFallback = listOf(
        "security alert",
        "police"
    )

    private val urgencyWords = listOf(
        "immediately",
        "urgent",
        "urgently",
        "asap",
        "right now"
    )

    fun extract(text: String): Pair<Intent, Priority> {

        val t = text.lowercase()

        var intent = Intent.NORMAL_MESSAGE
        var priority = Priority.NORMAL

        var matched = false

        for (rule in rules) {

            if (rule.keywords.any { keyword -> t.contains(keyword) }) {

                intent = rule.intent
                priority = rule.priority
                matched = true

                break
            }
        }

        if (!matched) {

            if (
                securityFallback.all { keyword -> t.contains(keyword) } ||
                t.contains("security alert")
            ) {
                intent = Intent.SECURITY_ALERT
                priority = Priority.CRITICAL

            } else if (t.trim().endsWith("?")) {

                intent = Intent.REQUEST
                priority = Priority.NORMAL
            }
        }

        priority = escalate(t, priority)

        return Pair(intent, priority)
    }

    private fun escalate(
        loweredText: String,
        priority: Priority
    ): Priority {

        if (urgencyWords.any { word ->
                loweredText.contains(word)
            }
        ) {

            if (priority.ordinal < Priority.HIGH.ordinal) {
                return Priority.HIGH
            }
        }

        return priority
    }
}