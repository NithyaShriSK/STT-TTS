package com.example.itantra.semantic.protocol

import com.example.itantra.semantic.model.Entity
import com.example.itantra.semantic.model.EntityType
import com.example.itantra.semantic.model.Intent
import com.example.itantra.semantic.model.Priority
import com.example.itantra.semantic.model.SemanticMessage
import com.example.itantra.semantic.processor.Dictionaries

class PacketFormatException(message: String) : Exception(message)

object BinaryDeserializer {

    private const val HEADER_LEN = 9

    private fun readByte(
        packet: ByteArray,
        offset: IntArray
    ): Int {

        if (offset[0] >= packet.size) {
            throw PacketFormatException(
                "Packet truncated while parsing"
            )
        }

        return packet[offset[0]++].toInt() and 0xFF
    }

    fun deserialize(packet: ByteArray): SemanticMessage {

        if (packet.size < HEADER_LEN + 2) {
            throw PacketFormatException(
                "Packet too short: ${packet.size} bytes"
            )
        }

        val offset = intArrayOf(0)

        val version = readByte(packet, offset)
        val flags = readByte(packet, offset)
        val intentIndex = readByte(packet, offset)
        val priorityIndex = readByte(packet, offset)

        val messageId =
            (readByte(packet, offset) shl 8) or
                    readByte(packet, offset)

        val sequence = readByte(packet, offset)
        val languageCode = readByte(packet, offset)
        val entityCount = readByte(packet, offset)

        if (intentIndex >= Intent.entries.size) {
            throw PacketFormatException(
                "Unknown intent index $intentIndex"
            )
        }

        if (priorityIndex >= Priority.entries.size) {
            throw PacketFormatException(
                "Unknown priority index $priorityIndex"
            )
        }

        val entities = mutableListOf<Entity>()

        repeat(entityCount) {

            val typeIndex = readByte(packet, offset)
            val dictionaryId = readByte(packet, offset)
            val valueLength = readByte(packet, offset)

            if (typeIndex >= EntityType.entries.size) {
                throw PacketFormatException(
                    "Unknown entity type index $typeIndex"
                )
            }

            val entityType = EntityType.entries[typeIndex]

            val value: String

            if (valueLength > 0) {

                if (offset[0] + valueLength > packet.size) {
                    throw PacketFormatException(
                        "Packet truncated while reading entity"
                    )
                }

                value = packet
                    .copyOfRange(
                        offset[0],
                        offset[0] + valueLength
                    )
                    .toString(Charsets.UTF_8)

                offset[0] += valueLength

            } else {

                value =
                    Dictionaries.REVERSE_BY_TYPE[
                        entityType
                    ]?.get(dictionaryId)
                        ?: throw PacketFormatException(
                            "No dictionary entry for $entityType id $dictionaryId"
                        )
            }

            entities.add(
                Entity(
                    type = entityType,
                    value = value,
                    dictionaryId = dictionaryId
                )
            )
        }

        val payloadLength = readByte(packet, offset)

        if (offset[0] + payloadLength > packet.size) {
            throw PacketFormatException(
                "Packet truncated while reading payload"
            )
        }

        val payload =
            packet.copyOfRange(
                offset[0],
                offset[0] + payloadLength
            ).toString(Charsets.UTF_8)

        val sourceLanguage =
            if (languageCode == 1) "ta" else "en"

        return SemanticMessage(
            version = version,
            messageId = messageId,
            sequenceNumber = sequence,
            intent = Intent.entries[intentIndex],
            priority = Priority.entries[priorityIndex],
            sourceLanguage = sourceLanguage,
            targetLanguage = "en",
            entities = entities,
            payload = payload,
            requiresAck =
                (flags and BinarySerializer.FLAG_ACK_REQUIRED) != 0
        )
    }
}