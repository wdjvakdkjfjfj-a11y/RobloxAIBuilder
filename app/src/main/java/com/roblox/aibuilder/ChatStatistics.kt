package com.roblox.aibuilder

data class ChatStatistics(
    val totalMessages: Int,
    val validMessages: Int,
    val emptyMessages: Int,
    val latestMessage: ChatMessage?
)

class ChatStatisticsManager {

    fun calculate(
        messages: List<ChatMessage>
    ): ChatStatistics {

        val valid = messages.count {
            !it.isEmpty()
        }

        return ChatStatistics(
            totalMessages = messages.size,
            validMessages = valid,
            emptyMessages = messages.size - valid,
            latestMessage = messages.lastOrNull()
        )
    }

    fun getSummary(
        messages: List<ChatMessage>
    ): String {

        val stats = calculate(messages)

        return """
            Tổng tin nhắn: ${stats.totalMessages}
            Tin nhắn hợp lệ: ${stats.validMessages}
            Tin nhắn trống: ${stats.emptyMessages}
        """.trimIndent()
    }
}
