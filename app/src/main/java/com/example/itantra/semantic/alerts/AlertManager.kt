package com.example.itantra.semantic.alerts

import com.example.itantra.semantic.model.Priority
import com.example.itantra.semantic.model.SemanticMessage

object AlertLevel {
    const val NORMAL_MESSAGE = "NORMAL_MESSAGE"
    const val PRIORITY_ALERT = "PRIORITY_ALERT"
    const val EMERGENCY_ALERT = "EMERGENCY_ALERT"
}

class AlertManager {

    private val criticalHandlers =
        mutableListOf<(SemanticMessage) -> Unit>()

    fun onCritical(handler: (SemanticMessage) -> Unit) {
        criticalHandlers.add(handler)
    }

    fun handle(message: SemanticMessage): String {
        return when (message.priority) {

            Priority.CRITICAL -> {
                criticalHandlers.forEach { handler ->
                    handler(message)
                }

                AlertLevel.EMERGENCY_ALERT
            }

            Priority.HIGH -> {
                AlertLevel.PRIORITY_ALERT
            }

            Priority.NORMAL,
            Priority.LOW -> {
                AlertLevel.NORMAL_MESSAGE
            }
        }
    }
}