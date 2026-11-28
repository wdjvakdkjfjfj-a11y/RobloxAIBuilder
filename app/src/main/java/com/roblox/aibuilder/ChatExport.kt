package com.roblox.aibuilder

class ChatExport {

    fun exportText(messages: List<ChatMessage>): String {
        if (messages.isEmpty()) {
            return "Chưa có lịch sử trò chuyện."
        }

        return buildString {
            messages.forEachIndexed { index, message ->
                appendLine("Tin nhắn ${index + 1}")
                appendLine(message.toString())
                appendLine("--------------------")
            }
        }
    }

    fun exportCount(messages: List<ChatMessage>): Int {
        return messages.size
    }

    fun isEmpty(messages: List<ChatMessage>): Boolean {
        return messages.isEmpty()
    }
}
