package com.roblox.aibuilder

class ChatHistory {

    private val messages = mutableListOf<ChatMessage>()

    fun add(message: ChatMessage) {
        if (!message.isEmpty()) {
            messages.add(message)
        }
    }

    fun getAll(): List<ChatMessage> {
        return messages.toList()
    }

    fun clear() {
        messages.clear()
    }

    fun count(): Int {
        return messages.size
    }

    fun getLast(): ChatMessage? {
        return messages.lastOrNull()
    }
}
