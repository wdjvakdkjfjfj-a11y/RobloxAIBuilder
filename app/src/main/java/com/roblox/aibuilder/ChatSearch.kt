package com.roblox.aibuilder

class ChatSearch {

    fun search(
        messages: List<ChatMessage>,
        keyword: String
    ): List<ChatMessage> {

        if (keyword.isBlank()) {
            return emptyList()
        }

        return messages.filter { message ->
            message.toString().contains(
                keyword,
                ignoreCase = true
            )
        }
    }

    fun countResults(
        messages: List<ChatMessage>,
        keyword: String
    ): Int {
        return search(messages, keyword).size
    }

    fun hasResults(
        messages: List<ChatMessage>,
        keyword: String
    ): Boolean {
        return search(messages, keyword).isNotEmpty()
    }
}
