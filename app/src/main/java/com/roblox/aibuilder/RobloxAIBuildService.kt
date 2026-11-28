
package com.roblox.aibuilder

import android.content.Context
import org.json.JSONObject

class RobloxAIBuildService(context: Context) {

    private val ai = RobloxAIClient(context)

    fun generateProject(
        request: String,
        callback: (Result<List<RobloxCodeGroup>>) -> Unit
    ) {

        if (request.isBlank()) {
            callback(
                Result.failure(
                    IllegalArgumentException("Yêu cầu không được để trống.")
                )
            )
            return
        }

        val prompt = """
            You are Roblox AI Builder.

            Build a complete Roblox project.

            USER REQUEST:
            $request

            RULES:
            - Unlimited total code lines.
            - Unlimited groups.
            - Maximum 300 lines per Lua file.
            - Never use require().
            - Divide large systems into multiple files.
            - Keep all files compatible.
            - Do not omit requested features.
            - Use valid Roblox Luau syntax.
            - Include correct file paths.
            - Do not split code in the middle of functions.
            - Make every file complete.

            RETURN ONLY VALID JSON:

            {
              "groups": [
                {
                  "name": "Core",
                  "files": [
                    {
                      "name": "Main.server.lua",
                      "path": "ServerScriptService/Main.server.lua",
                      "code": "print('Hello Roblox')"
                    }
                  ]
                }
              ]
            }

            No Markdown.
            No explanations outside JSON.
        """.trimIndent()

        ai.generate(prompt) { result ->

            result.fold(
                onSuccess = { content ->

                    try {
                        val clean = content.trim()
                            .removePrefix("```json")
                            .removePrefix("```")
                            .removeSuffix("```")
                            .trim()

                        val json = JSONObject(clean)
                        val jsonGroups = json.getJSONArray("groups")

                        val groups = mutableListOf<RobloxCodeGroup>()
                        val allPaths = mutableSetOf<String>()

                        for (i in 0 until jsonGroups.length()) {

                            val groupJson =
                                jsonGroups.getJSONObject(i)

                            val groupName =
                                groupJson.getString("name")

                            val jsonFiles =
                                groupJson.getJSONArray("files")

                            val files = mutableListOf<RobloxCodeFile>()

                            for (j in 0 until jsonFiles.length()) {

                                val fileJson =
                                    jsonFiles.getJSONObject(j)

                                val name =
                                    fileJson.getString("name")

                                val path =
                                    fileJson.getString("path")

                                val code =
                                    fileJson.getString("code")

                                require(name.isNotBlank()) {
                                    "Tên file không hợp lệ."
                                }

                                require(path.isNotBlank()) {
                                    "Đường dẫn không hợp lệ."
                                }

                                require(
                                    !path.startsWith("/") &&
                                    !path.contains("\\") &&
                                    path.split("/").none {
                                        it == ".." || it.isBlank()
                                    }
                                ) {
                                    "Đường dẫn không an toàn: $path"
                                }

                                require(allPaths.add(path)) {
                                    "Trùng đường dẫn: $path"
                                }

                                require(
                                    !Regex(
                                        """\brequire\s*\("""
                                    ).containsMatchIn(code)
                                ) {
                                    "Phát hiện require() trong $name"
                                }

                                val file = RobloxCodeFile(
                                    fileName = name,
                                    path = path,
                                    code = code
                                )

                                require(
                                    RobloxBuildRules.isLuaFileValid(file)
                                ) {
                                    "$name vượt quá 300 dòng."
                                }

                                files.add(file)
                            }

                            groups.add(
                                RobloxCodeGroup(
                                    groupName = groupName,
                                    files = files
                                )
                            )
                        }

                        require(groups.isNotEmpty()) {
                            "AI chưa tạo nhóm code."
                        }

                        val report =
                            RobloxBuildRules.validate(groups)

                        require(report.invalidFiles.isEmpty()) {
                            "Dự án có file vượt giới hạn."
                        }

                        callback(Result.success(groups))

                    } catch (e: Exception) {
                        callback(Result.failure(e))
                    }
                },

                onFailure = {
                    callback(Result.failure(it))
                }
            )
        }
    }

    fun close() {
        ai.shutdown()
    }
}
