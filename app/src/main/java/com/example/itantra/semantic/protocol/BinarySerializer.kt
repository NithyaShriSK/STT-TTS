package com.example.itantra.semantic.protocol

import com.example.itantra.semantic.model.EntityType
import com.example.itantra.semantic.model.Intent
import com.example.itantra.semantic.model.Priority

object BinarySerializer {

    const val FLAG_ACK_REQUIRED = 0x01
    const val FLAG_ACK_PACKET = 0x02
    const val FLAG_FRAGMENTED = 0x04
    const val FLAG_EMERGENCY = 0x08
    const val FLAG_COMPRESSED = 0x10
    const val FLAG_RETRANSMISSION = 0x20

    private const val MAX_BYTE_LEN = 255

    private val intentList = Intent.entries
    private val priorityList = Priority.entries
    private val entityTypeList = EntityType.entries

    private fun truncateUtf8(text: String, maxBytes: Int): ByteArray {
        val encoded = text.toByteArray(Charsets.UTF_8)

        if (encoded.size <= maxBytes) {
            return encoded
        }

        var length = maxBytes

        while (length > 0) {
            try {
                return encoded.copyOf(length)
                    .toString(Charsets.UTF_8)
                    .toByteArray(Charsets.UTF_8)
            } catch (_: Exception) {
                length--
            }
        }

        return ByteArray(0)
    }

    fun serialize(message: com.example.itantra.semantic.model.SemanticMessage): ByteArray {

        val buffer = ArrayList<Byte>()

        var flags = 0

        if (message.requiresAck) {
            flags = flags or FLAG_ACK_REQUIRED
        }

        if (message.intent == Intent.ACKNOWLEDGEMENT) {
            flags = flags or FLAG_ACK_PACKET
        }

        if (message.priority == Priority.CRITICAL) {
            flags = flags or FLAG_EMERGENCY
        }

        buffer.add((message.version and 0xFF).toByte())
        buffer.add(flags.toByte())

        buffer.add(intentList.indexOf(message.intent).toByte())
        buffer.add(priorityList.indexOf(message.priority).toByte())

        buffer.add(((message.messageId shr 8) and 0xFF).toByte())
        buffer.add((message.messageId and 0xFF).toByte())

        buffer.add((message.sequenceNumber and 0xFF).toByte())

        val languageCode =
            if (message.sourceLanguage == "ta") 1 else 0

        buffer.add(languageCode.toByte())

        buffer.add((message.entities.size and 0xFF).toByte())

        for (entity in message.entities) {

            buffer.add(
                entityTypeList.indexOf(entity.type).toByte()
            )

            buffer.add(
                (entity.dictionaryId and 0xFF).toByte()
            )

            if (entity.dictionaryId != 0) {

                buffer.add(0)

            } else {

                val valueBytes =
                    truncateUtf8(entity.value, MAX_BYTE_LEN)

                buffer.add(valueBytes.size.toByte())

                valueBytes.forEach {
                    buffer.add(it)
                }
            }
        }

        val payloadBytes =
            truncateUtf8(message.payload, MAX_BYTE_LEN)

        buffer.add(payloadBytes.size.toByte())

        payloadBytes.forEach {
            buffer.add(it)
        }

        val body = buffer.toByteArray()

        val crc = CRC16.compute(body)

        buffer.add(((crc shr 8) and 0xFF).toByte())
        buffer.add((crc and 0xFF).toByte())

        return buffer.toByteArray()
    }
}