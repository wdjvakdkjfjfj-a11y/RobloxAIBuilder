package com.roblox.aibuilder

object ChatMessageUtils {

    fun isEmpty(text: String): Boolean {
        return text.isBlank()
    }

    fun normalize(text: String): String {
        return text.trim().replace(Regex("\\s+"), " ")
    }

    fun preview(text: String, maxLength: Int = 100): String {
        val clean = normalize(text)

        return if (clean.length > maxLength) {
            clean.take(maxLength) + "..."
        } else {
            clean
        }
    }

    fun wordCount(text: String): Int {
        return text.trim()
            .split(Regex("\\s+"))
            .count { it.isNotBlank() }
    }

    fun characterCount(text: String): Int {
        return text.length
    }
}
