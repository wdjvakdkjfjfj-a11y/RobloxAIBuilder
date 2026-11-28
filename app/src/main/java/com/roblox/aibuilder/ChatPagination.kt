package com.roblox.aibuilder

class ChatPagination {

    fun getPage(
        messages: List<ChatMessage>,
        page: Int,
        pageSize: Int = 30
    ): List<ChatMessage> {

        if (page < 0 || pageSize <= 0) {
            return emptyList()
        }

        val start = page * pageSize

        if (start >= messages.size) {
            return emptyList()
        }

        return messages
            .drop(start)
            .take(pageSize)
    }

    fun getTotalPages(
        messages: List<ChatMessage>,
        pageSize: Int = 30
    ): Int {

        if (pageSize <= 0) return 0

        return (messages.size + pageSize - 1) / pageSize
    }

    fun hasNextPage(
        messages: List<ChatMessage>,
        page: Int,
        pageSize: Int = 30
    ): Boolean {
        return page + 1 < getTotalPages(messages, pageSize)
    }
}
