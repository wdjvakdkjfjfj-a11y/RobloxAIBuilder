
package com.roblox.aibuilder

import android.content.Context
import java.io.File

class RobloxBuildCoordinator(context: Context) {

    private val aiBuilder = RobloxAIBuildService(context)
    private val projectManager = RobloxProjectManager(context)

    fun build(
        request: String,
        projectName: String,
        onProgress: (String) -> Unit = {},
        onComplete: (Result<File>) -> Unit
    ) {

        if (request.isBlank()) {
            onComplete(
                Result.failure(
                    IllegalArgumentException(
                        "Vui lòng nhập yêu cầu."
                    )
                )
            )
            return
        }

        onProgress("Đang gửi yêu cầu đến AI...")

        aiBuilder.generateProject(request) { result ->

            result.fold(

                onSuccess = { groups ->

                    try {
                        onProgress("Đang kiểm tra dự án...")

                        projectManager.clearProject()

                        groups.forEachIndexed { index, group ->

                            val groupName = group.groupName
                                .ifBlank { "Group_${index + 1}" }

                            projectManager.addGroup(groupName)

                            group.files.forEach { file ->

                                val added = projectManager.addFile(
                                    groupName,
                                    file
                                )

                                check(added) {
                                    "File không hợp lệ: ${file.path}"
                                }
                            }
                        }

                        onProgress("Đang kiểm tra giới hạn code...")

                        val validation = projectManager.validate()

                        check(validation.success) {
                            validation.errors.joinToString("\n")
                        }

                        onProgress("Đang xuất dự án ZIP...")

                        val zip = projectManager.export(projectName)

                        check(zip != null && zip.exists()) {
                            "Không thể xuất file ZIP."
                        }

                        onProgress("Hoàn thành xuất dự án!")

                        onComplete(Result.success(zip!!))

                    } catch (e: Exception) {
                        onComplete(Result.failure(e))
                    }
                },

                onFailure = { error ->
                    onComplete(Result.failure(error))
                }
            )
        }
    }

    fun getGroupCount(): Int {
        return projectManager.getGroupCount()
    }

    fun getFileCount(): Int {
        return projectManager.getFileCount()
    }

    fun validateProject(): ProjectValidationResult {
        return projectManager.validate()
    }

    fun clearProject() {
        projectManager.clearProject()
    }

    fun close() {
        aiBuilder.close()
    }
}
