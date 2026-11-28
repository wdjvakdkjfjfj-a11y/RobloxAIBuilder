package com.roblox.aibuilder

class ChatValidator {

    fun isValid(message: ChatMessage): Boolean {
        return !message.isEmpty()
    }

    fun isValidText(text: String): Boolean {
        return text.isNotBlank()
    }

    fun isValidList(messages: List<ChatMessage>): Boolean {
        return messages.all { isValid(it) }
    }

    fun hasMessages(messages: List<ChatMessage>): Boolean {
        return messages.isNotEmpty()
    }

    fun validateKeyword(keyword: String): Boolean {
        return keyword.isNotBlank()
    }
}
