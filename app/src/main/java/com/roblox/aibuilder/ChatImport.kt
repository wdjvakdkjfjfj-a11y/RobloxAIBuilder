package com.roblox.aibuilder

class ChatImport {

    fun validate(data: String): Boolean {
        return data.isNotBlank()
    }

    fun importText(data: String): List<String> {
        if (!validate(data)) {
            return emptyList()
        }

        return data.lines()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
    }

    fun getLineCount(data: String): Int {
        return if (data.isBlank()) {
            0
        } else {
            data.lines().size
        }
    }

    fun clearData(): String {
        return ""
    }

    fun getPreview(data: String): String {
        return data.take(500)
    }
}
