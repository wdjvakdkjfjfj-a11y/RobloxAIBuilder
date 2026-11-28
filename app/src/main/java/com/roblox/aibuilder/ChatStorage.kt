package com.roblox.aibuilder

import android.content.Context

class ChatStorage(context: Context) {

    private val preferences = context.getSharedPreferences(
        "roblox_ai_chat",
        Context.MODE_PRIVATE
    )

    fun save(data: String) {
        preferences.edit()
            .putString("chat_history", data)
            .apply()
    }

    fun load(): String {
        return preferences.getString(
            "chat_history",
            ""
        ) ?: ""
    }

    fun clear() {
        preferences.edit()
            .remove("chat_history")
            .apply()
    }

    fun exists(): Boolean {
        return preferences.contains("chat_history")
    }
}
