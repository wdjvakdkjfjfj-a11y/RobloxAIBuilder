package com.roblox.aibuilder

import android.content.Context
import android.content.SharedPreferences
import java.util.concurrent.Executors

object ChatController {
    private val executor = Executors.newSingleThreadExecutor()

    private lateinit var prefs: SharedPreferences

    fun init(context: Context) {
        prefs = context.getSharedPreferences(
            "RobloxAIBuilder",
            Context.MODE_PRIVATE
        )
    }

    fun saveKey(key: String) {
        prefs.edit().putString("api_key", key).apply()
    }

    fun getKey(): String {
        return prefs.getString("api_key", "") ?: ""
    }

    fun clearHistory() {
        prefs.edit().remove("history").apply()
    }

    fun send(
        question: String,
        image: String? = null,
        callback: (String) -> Unit
    ) {
        executor.execute {
            val result = ApiClient.ask(
                getKey(),
                question,
                image
            )

            android.os.Handler(
                android.os.Looper.getMainLooper()
            ).post {
                callback(result)
            }
        }
    }
}
