package com.roblox.aibuilder

class ChatFilter {

    fun filterEmpty(messages: List<ChatMessage>): List<ChatMessage> {
        return messages.filter { !it.isEmpty() }
    }

    fun filterByKeyword(
        messages: List<ChatMessage>,
        keyword: String
    ): List<ChatMessage> {
        if (keyword.isBlank()) return messages

        return messages.filter {
            it.toString().contains(keyword, ignoreCase = true)
        }
    }

    fun latest(messages: List<ChatMessage>, limit: Int): List<ChatMessage> {
        return messages.takeLast(limit.coerceAtLeast(0))
    }

    fun reverse(messages: List<ChatMessage>): List<ChatMessage> {
        return messages.reversed()
    }
}
