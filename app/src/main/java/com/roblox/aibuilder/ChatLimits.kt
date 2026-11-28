package com.roblox.aibuilder

object ChatLimits {

    const val MAX_MESSAGE_LENGTH = 10000
    const val MAX_HISTORY_SIZE = 500
    const val MAX_SEARCH_LENGTH = 200
    const val DEFAULT_PAGE_SIZE = 30

    fun isMessageAllowed(text: String): Boolean {
        return text.isNotBlank() &&
                text.length <= MAX_MESSAGE_LENGTH
    }

    fun isHistoryFull(count: Int): Boolean {
        return count >= MAX_HISTORY_SIZE
    }

    fun remainingSlots(count: Int): Int {
        return (MAX_HISTORY_SIZE - count).coerceAtLeast(0)
    }

    fun trimMessage(text: String): String {
        return text.trim().take(MAX_MESSAGE_LENGTH)
    }
}
