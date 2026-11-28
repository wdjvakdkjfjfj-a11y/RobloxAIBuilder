package com.roblox.aibuilder

import android.content.Context
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class RobloxProjectExporter(
    private val context: Context
) {

    fun export(
        groups: List<RobloxCodeGroup>,
        projectName: String
    ): File? {

        val report = RobloxBuildRules.validate(groups)

        if (report.invalidFiles.isNotEmpty()) {
            return null
        }

        return try {
            val safeName = projectName
                .replace(Regex("[^a-zA-Z0-9_-]"), "_")
                .ifBlank { "RobloxProject" }

            val output = File(
                context.cacheDir,
                "$safeName.zip"
            )

            ZipOutputStream(
                FileOutputStream(output)
            ).use { zip ->

                groups.forEachIndexed { index, group ->

                    group.files.forEach { file ->

                        val path = file.path
                            .replace("\\", "/")
                            .trimStart('/')

                        if (
                            path.isBlank() ||
                            path.split("/").any { it == ".." }
                        ) {
                            throw IllegalArgumentException(
                                "Đường dẫn file không hợp lệ"
                            )
                        }

                        val entryName =
                            "Group_${index + 1}/$path"

                        zip.putNextEntry(
                            ZipEntry(entryName)
                        )

                        zip.write(
                            file.code.toByteArray(Charsets.UTF_8)
                        )

                        zip.closeEntry()
                    }
                }

                val manifest = buildString {
                    appendLine("Roblox AI Builder")
                    appendLine("Project: $safeName")
                    appendLine("Groups: ${groups.size}")
                    appendLine("Files: ${report.totalFiles}")
                    appendLine("Lua limit: 300 lines per file")
                }

                zip.putNextEntry(
                    ZipEntry("PROJECT_INFO.txt")
                )

                zip.write(
                    manifest.toByteArray(Charsets.UTF_8)
                )

                zip.closeEntry()
            }

            output

        } catch (e: Exception) {
            null
        }
    }

    fun deleteExport(file: File): Boolean {
        return file.exists() && file.delete()
    }
}
