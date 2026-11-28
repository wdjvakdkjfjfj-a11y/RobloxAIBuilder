
package com.roblox.aibuilder

import android.content.Context
import android.os.Handler
import android.os.Looper
import org.json.JSONObject
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL
import java.io.OutputStreamWriter
import java.util.concurrent.Executors

data class RobloxAIConfig(
    val endpoint: String,
    val apiKey: String,
    val model: String
)

class RobloxAIClient(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("roblox_ai_config", Context.MODE_PRIVATE)

    private val executor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())

    fun saveConfig(config: RobloxAIConfig) {
        prefs.edit()
            .putString("endpoint", config.endpoint)
            .putString("api_key", config.apiKey)
            .putString("model", config.model)
            .apply()
    }

    fun getConfig(): RobloxAIConfig {
        return RobloxAIConfig(
            endpoint = prefs.getString(
                "endpoint",
                "https://api.openai.com/v1/chat/completions"
            ) ?: "",
            apiKey = prefs.getString("api_key", "") ?: "",
            model = prefs.getString(
                "model",
                "gpt-4o-mini"
            ) ?: ""
        )
    }

    fun generate(
        prompt: String,
        callback: (Result<String>) -> Unit
    ) {
        executor.execute {
            val result = try {
                Result.success(sendRequest(prompt))
            } catch (e: Exception) {
                Result.failure(e)
            }

            mainHandler.post {
                callback(result)
            }
        }
    }

    private fun sendRequest(prompt: String): String {

        val config = getConfig()

        require(config.apiKey.isNotBlank()) {
            "Chưa cấu hình API Key."
        }

        require(config.endpoint.startsWith("https://")) {
            "Endpoint phải sử dụng HTTPS."
        }

        val messages = JSONArray()
            .put(
                JSONObject()
                    .put("role", "system")
                    .put(
                        "content",
                        "You are a professional Roblox Luau developer."
                    )
            )
            .put(
                JSONObject()
                    .put("role", "user")
                    .put("content", prompt)
            )

        val body = JSONObject()
            .put("model", config.model)
            .put("messages", messages)
            .put("temperature", 0.4)

        val connection = URL(config.endpoint)
            .openConnection() as HttpURLConnection

        try {
            connection.requestMethod = "POST"
            connection.connectTimeout = 30000
            connection.readTimeout = 90000
            connection.doOutput = true

            connection.setRequestProperty(
                "Authorization",
                "Bearer ${config.apiKey}"
            )

            connection.setRequestProperty(
                "Content-Type",
                "application/json"
            )

            OutputStreamWriter(
                connection.outputStream,
                Charsets.UTF_8
            ).use {
                it.write(body.toString())
            }

            val status = connection.responseCode

            val stream = if (status in 200..299) {
                connection.inputStream
            } else {
                connection.errorStream
            } ?: throw IllegalStateException(
                "Máy chủ không trả dữ liệu. HTTP $status"
            )

            val response = stream.bufferedReader().use {
                it.readText()
            }

            if (status !in 200..299) {
                throw IllegalStateException(
                    "AI API lỗi HTTP $status: $response"
                )
            }

            val json = JSONObject(response)

            return json
                .getJSONArray("choices")
                .getJSONObject(0)
                .getJSONObject("message")
                .getString("content")

        } finally {
            connection.disconnect()
        }
    }

    fun shutdown() {
        executor.shutdown()
    }
}
