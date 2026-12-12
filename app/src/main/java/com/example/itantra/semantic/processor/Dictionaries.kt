package com.example.itantra.semantic.processor

import com.example.itantra.semantic.model.EntityType

object Dictionaries {

    // Locations
    val LOCATIONS = mapOf(
        "ALPHA" to 1,
        "BRAVO" to 2,
        "CHARLIE" to 3,
        "DELTA" to 4,
        "ECHO" to 5,
        "CHENNAI" to 10,
        "BASE" to 11,
        "CAMP" to 12,
        "ZONE" to 13,
        "SECTOR" to 14
    )

    // Actions
    val ACTIONS = mapOf(
        "SEND" to Pair("SEND", 1),
        "EVACUATE" to Pair("EVACUATION", 2),
        "HELP" to Pair("HELP", 3),
        "MOVE" to Pair("MOVE", 4),
        "STOP" to Pair("STOP", 5),
        "GO" to Pair("GO", 6),
        "COME" to Pair("COME", 7),
        "WAIT" to Pair("WAIT", 8),
        "REPORT" to Pair("REPORT", 9),
        "ASSIST" to Pair("ASSIST", 10)
    )

    // Medical resources
    val MEDICAL_RESOURCES = mapOf(
        "AMBULANCE" to 1,
        "DOCTOR" to 2,
        "NURSE" to 3,
        "MEDICINE" to 4,
        "STRETCHER" to 5,
        "OXYGEN" to 6,
        "BANDAGE" to 7,
        "FIRST_AID" to 8
    )

    // Organizations
    val ORGANIZATIONS = mapOf(
        "POLICE" to 1,
        "ARMY" to 2,
        "FIRE_DEPARTMENT" to 3,
        "RESCUE_TEAM" to 4
    )

    // Objects / resources / hazards / status
    val OBJECT_TERMS = mapOf(
        "WATER" to 1,
        "FOOD" to 2,
        "FUEL" to 3,
        "SHELTER" to 4,
        "BLANKET" to 5,
        "FIRE" to 6,
        "FLOOD" to 7,
        "EARTHQUAKE" to 8,
        "SAFE" to 9,
        "DANGER" to 10,
        "DISTRESS" to 11
    )

    // Time words
    val TIME_WORDS = mapOf(
        "IMMEDIATELY" to 1,
        "NOW" to 2,
        "URGENTLY" to 3,
        "ASAP" to 4,
        "SOON" to 5,
        "TODAY" to 6
    )

    // Reverse lookups used during decoding
    val REVERSE_BY_TYPE: Map<EntityType, Map<Int, String>> = mapOf(
        EntityType.LOCATION to LOCATIONS.entries.associate { it.value to it.key },

        EntityType.ACTION to ACTIONS.values.associate { it.second to it.first },

        EntityType.MEDICAL_RESOURCE to
                MEDICAL_RESOURCES.entries.associate { it.value to it.key },

        EntityType.ORGANIZATION to
                ORGANIZATIONS.entries.associate { it.value to it.key },

        EntityType.OBJECT to
                OBJECT_TERMS.entries.associate { it.value to it.key },

        EntityType.TIME to
                TIME_WORDS.entries.associate { it.value to it.key }
    )
}