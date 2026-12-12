package com.example.itantra.semantic.storage

class MessageRepository {

    private val store = mutableMapOf<Int, MessageRecord>()

    fun save(record: MessageRecord) {
        store[record.messageId] = record
    }

    fun get(messageId: Int): MessageRecord? {
        return store[messageId]
    }

    fun updateStatus(
        messageId: Int,
        status: String
    ) {
        store[messageId]?.deliveryStatus = status
    }

    fun all(): List<MessageRecord> {
        return store.values.toList()
    }
}