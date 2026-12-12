package com.example.itantra.semantic.reconstructor

import com.example.itantra.semantic.model.EntityType
import com.example.itantra.semantic.model.Intent
import com.example.itantra.semantic.model.SemanticMessage

class MessageReconstructor {

    fun reconstruct(message: SemanticMessage): String {

        if (message.intent == Intent.ACKNOWLEDGEMENT) {
            return "Acknowledged."
        }

        val byType =
            message.entities.groupBy { it.type }

        fun first(type: EntityType): String? {
            return byType[type]
                ?.firstOrNull()
                ?.value
        }

        val location = first(EntityType.LOCATION)
        val action = first(EntityType.ACTION)
        val medical = first(EntityType.MEDICAL_RESOURCE)
        val obj = first(EntityType.OBJECT)
        val organization = first(EntityType.ORGANIZATION)
        val time = first(EntityType.TIME)

        return when (message.intent) {

            Intent.MEDICAL_EMERGENCY ->
                buildString {
                    append("Medical emergency")
                    if (medical != null) append(": $medical")
                    if (location != null) append(" at $location")
                    if (time != null) append(" $time")
                    append(".")
                }

            Intent.FIRE_EMERGENCY ->
                buildString {
                    append("Fire emergency")
                    if (location != null) append(" at $location")
                    if (time != null) append(" $time")
                    append(".")
                }

            Intent.SECURITY_ALERT ->
                buildString {
                    append("Security alert")
                    if (location != null) append(" at $location")
                    if (organization != null) {
                        append(". Contact $organization")
                    }
                    append(".")
                }

            Intent.EVACUATION ->
                buildString {
                    append("Evacuation order")
                    if (location != null) append(" from $location")
                    if (time != null) append(" $time")
                    append(".")
                }

            Intent.DISTRESS ->
                buildString {
                    append("Distress signal")
                    if (location != null) append(" at $location")
                    append(".")
                }

            Intent.REQUEST ->
                buildString {
                    append("Request")
                    if (action != null) append(": $action")
                    if (medical != null) append(" $medical")
                    if (obj != null) append(" $obj")
                    if (location != null) append(" at $location")
                    if (time != null) append(" $time")
                    append(".")
                }

            Intent.STATUS ->
                buildString {
                    append("Status update")
                    if (location != null) append(" at $location")
                    if (obj != null) append(": $obj")
                    append(".")
                }

            Intent.LOCATION ->
                "Location update${location?.let { ": $it" } ?: "."}"

            Intent.INFORMATION ->
                "Information: ${message.payload}"

            Intent.RESPONSE ->
                "Response: ${message.payload}"

            Intent.NORMAL_MESSAGE,
            Intent.UNKNOWN ->
                message.payload.ifBlank {
                    message.entities.joinToString(" ") {
                        it.value
                    }
                }
            Intent.ACKNOWLEDGEMENT -> {
                "Acknowledgement received"
            }
        }
    }
}