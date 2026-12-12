package com.example.itantra.semantic.processor

import com.example.itantra.semantic.model.Entity
import com.example.itantra.semantic.model.EntityType

class EntityExtractor {

    private val wordRegex = Regex("[A-Za-z']+")

    fun extract(text: String): List<Entity> {

        val entities = mutableListOf<Entity>()
        val seen = mutableSetOf<Pair<EntityType, String>>()

        fun add(
            entityType: EntityType,
            value: String,
            dictionaryId: Int
        ) {
            val key = Pair(entityType, value)

            if (key !in seen) {
                entities.add(
                    Entity(
                        type = entityType,
                        value = value,
                        dictionaryId = dictionaryId
                    )
                )

                seen.add(key)
            }
        }

        for (match in wordRegex.findAll(text)) {

            val word = match.value.uppercase()

            // Locations
            if (word in Dictionaries.LOCATIONS) {
                add(
                    EntityType.LOCATION,
                    word,
                    Dictionaries.LOCATIONS[word]!!
                )
            }

            // Actions
            if (word in Dictionaries.ACTIONS) {
                val action = Dictionaries.ACTIONS[word]!!

                add(
                    EntityType.ACTION,
                    action.first,
                    action.second
                )
            }

            // Medical resources
            if (word in Dictionaries.MEDICAL_RESOURCES) {
                add(
                    EntityType.MEDICAL_RESOURCE,
                    word,
                    Dictionaries.MEDICAL_RESOURCES[word]!!
                )
            }

            // Organizations
            if (word in Dictionaries.ORGANIZATIONS) {
                add(
                    EntityType.ORGANIZATION,
                    word,
                    Dictionaries.ORGANIZATIONS[word]!!
                )
            }

            // Objects
            if (word in Dictionaries.OBJECT_TERMS) {
                add(
                    EntityType.OBJECT,
                    word,
                    Dictionaries.OBJECT_TERMS[word]!!
                )
            }

            // Time words
            if (word in Dictionaries.TIME_WORDS) {
                add(
                    EntityType.TIME,
                    word,
                    Dictionaries.TIME_WORDS[word]!!
                )
            }
        }

        return entities
    }
}