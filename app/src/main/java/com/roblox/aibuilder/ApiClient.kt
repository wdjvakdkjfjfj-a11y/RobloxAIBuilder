
package com.roblox.aibuilder

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object ApiClient {
    private val models = listOf(
        "gemini-3.8-flash",
        "gemini-3.1-flash-lite"
    )

    private const val SYSTEM = """
Bạn là Roblox AI Builder.
Trả lời hoàn toàn bằng tiếng Việt.
Chuyên tạo map và vật thể Roblox bằng Luau.
Tuyệt đối không dùng require() hoặc ModuleScript.
Mỗi script tối đa 300 dòng.
Script dài phải chia thành các nhóm riêng.
Ghi tên nhóm, loại script và nơi đặt.
Ưu tiên map đẹp, chi tiết, tối ưu điện thoại.
Part tĩnh phải Anchored = true.
Tạo hoặc làm mới Folder GeneratedMap.
Không bịa Asset ID.
Khi sửa lỗi phải trả script hoàn chỉnh.
Giải thích ngắn gọn nguyên nhân lỗi.
"""

    fun ask(
        apiKey: String,
        question: String,
        imageBase64: String? = null,
        mimeType: String = "image/jpeg"
    ): String {
        if (apiKey.isBlank()) {
            return "Bạn chưa nhập Gemini API Key."
        }

        for (model in models) {
            for (attempt in 1..2) {
                try {
                    val url = URL(
                        "https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent"
                    )

                    val conn = url.openConnection()
                        as HttpURLConnection

                    conn.requestMethod = "POST"
                    conn.connectTimeout = 20000
                    conn.readTimeout = 60000
                    conn.doOutput = true

                    conn.setRequestProperty(
                        "x-goog-api-key", apiKey
                    )
                    conn.setRequestProperty(
                        "Content-Type", "application/json"
                    )

                    val parts = org.json.JSONArray()

                    parts.put(
                        JSONObject().put("text", question)
                    )

                    if (!imageBase64.isNullOrBlank()) {
                        parts.put(
                            JSONObject()
                                .put("inlineData",
                                    JSONObject()
                                        .put("mimeType", mimeType)
                                        .put("data", imageBase64)
                                )
                        )
                    }

                    val body = JSONObject()
                        .put("system_instruction",
                            JSONObject().put(
                                "parts",
                                org.json.JSONArray().put(
                                    JSONObject().put("text", SYSTEM)
                                )
                            )
                        )
                        .put("contents",
                            org.json.JSONArray().put(
                                JSONObject()
                                    .put("role", "user")
                                    .put("parts", parts)
                            )
                        )

                    conn.outputStream.use {
                        it.write(body.toString().toByteArray())
                    }

                    val status = conn.responseCode
                    val stream = if (status in 200..299) {
                        conn.inputStream
                    } else {
                        conn.errorStream
                    }

                    val result = stream.bufferedReader().use {
                        it.readText()
                    }

                    conn.disconnect()

                    if (status == 429 || status == 503) {
                        Thread.sleep(1200)
                        continue
                    }

                    if (status !in 200..299) {
                        continue
                    }

                    val json = JSONObject(result)
                    val text = json
                        .getJSONArray("candidates")
                        .getJSONObject(0)
                        .getJSONObject("content")
                        .getJSONArray("parts")
                        .getJSONObject(0)
                        .optString("text")

                    if (text.isNotBlank()) return text

                } catch (e: Exception) {
                    if (attempt == 2) continue
                }
            }
        }

        return "Gemini hiện không phản hồi. " +
            "Hãy kiểm tra API Key, mạng Internet " +
            "hoặc hạn mức miễn phí."
    }
}
