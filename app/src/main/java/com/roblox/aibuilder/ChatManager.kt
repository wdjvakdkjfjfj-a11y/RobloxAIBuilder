package com.roblox.aibuilder

class ChatManager {

    private val history = ChatHistory()
    private val search = ChatSearch()
    private val export = ChatExport()

    fun addMessage(message: ChatMessage) {
        history.add(message)
    }

    fun getMessages(): List<ChatMessage> {
        return history.getAll()
    }

    fun searchMessages(keyword: String): List<ChatMessage> {
        return search.search(
            history.getAll(),
            keyword
        )
    }

    fun exportMessages(): String {
        return export.exportText(
            history.getAll()
        )
    }

    fun clearMessages() {
        history.clear()
    }

    fun getMessageCount(): Int {
        return history.count()
    }

    fun getLastMessage(): ChatMessage? {
        return history.getLast()
    }
}
