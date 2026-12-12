package com.example.itantra.semantic.model

enum class Intent {
    NORMAL_MESSAGE,
    REQUEST,
    RESPONSE,
    INFORMATION,
    LOCATION,
    STATUS,
    MEDICAL_EMERGENCY,
    FIRE_EMERGENCY,
    SECURITY_ALERT,
    EVACUATION,
    DISTRESS,
    ACKNOWLEDGEMENT,
    UNKNOWN
}

enum class Priority {
    LOW,
    NORMAL,
    HIGH,
    CRITICAL
}

enum class EntityType {
    PERSON,
    LOCATION,
    ORGANIZATION,
    MEDICAL_RESOURCE,
    VEHICLE,
    OBJECT,
    TIME,
    DATE,
    QUANTITY,
    ACTION
}