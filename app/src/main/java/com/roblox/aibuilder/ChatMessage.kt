package com.roblox.aibuilder

data class ChatMessage(
    val text: String,
    val isUser: Boolean,
    val imageBase64: String? = null,
    val timestamp: Long = System.currentTimeMillis()
) {
    fun hasImage(): Boolean {
        return !imageBase64.isNullOrBlank()
    }

    fun isEmpty(): Boolean {
        return text.isBlank() && !hasImage()
    }
}
