package com.roblox.aibuilder

class ChatFormatter {

    fun format(message: ChatMessage): String {
        return message.toString().trim()
    }

    fun formatAll(messages: List<ChatMessage>): String {
        return messages.joinToString("\n\n") {
            format(it)
        }
    }

    fun formatNumber(count: Int): String {
        return "Tổng số tin nhắn: $count"
    }

    fun formatEmpty(): String {
        return "Chưa có tin nhắn nào."
    }

    fun formatTitle(): String {
        return "Roblox AI Builder - Chat History"
    }
}
