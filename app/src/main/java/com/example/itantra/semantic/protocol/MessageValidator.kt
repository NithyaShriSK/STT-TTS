package com.example.itantra.semantic.protocol

import com.example.itantra.semantic.model.SemanticMessage

class ValidationException(message: String) : Exception(message)

class MessageValidator {

    private val seenIds =
        mutableSetOf<Pair<Int, Int>>()

    fun validate(packet: ByteArray): Boolean {

        if (packet.size < 2) {
            throw ValidationException(
                "Packet too short to contain CRC"
            )
        }

        val body =
            packet.copyOfRange(0, packet.size - 2)

        val expectedCrc =
            ((packet[packet.size - 2].toInt() and 0xFF) shl 8) or
                    (packet[packet.size - 1].toInt() and 0xFF)

        val actualCrc =
            CRC16.compute(body)

        if (expectedCrc != actualCrc) {
            throw ValidationException(
                "CRC mismatch"
            )
        }

        return true
    }

    fun isDuplicate(message: SemanticMessage): Boolean {

        val key =
            Pair(
                message.messageId,
                message.sequenceNumber
            )

        if (key in seenIds) {
            return true
        }

        seenIds.add(key)

        return false
    }

    fun reset() {
        seenIds.clear()
    }
}