package com.roblox.aibuilder

data class ProjectValidationResult(
    val success: Boolean,
    val errors: List<String>,
    val warnings: List<String>,
    val totalFiles: Int,
    val totalGroups: Int
)

class RobloxProjectValidator {

    fun validate(
        groups: List<RobloxCodeGroup>
    ): ProjectValidationResult {

        val errors = mutableListOf<String>()
        val warnings = mutableListOf<String>()

        val allFiles = groups.flatMap { it.files }

        if (groups.isEmpty()) {
            errors.add("Dự án chưa có nhóm code.")
        }

        if (allFiles.isEmpty()) {
            errors.add("Dự án chưa có file.")
        }

        val paths = mutableSetOf<String>()

        allFiles.forEach { file ->

            if (file.fileName.isBlank()) {
                errors.add("Có file chưa đặt tên.")
            }

            if (file.path.isBlank()) {
                errors.add("Có file chưa có đường dẫn.")
            }

            if (file.code.isBlank()) {
                warnings.add(
                    "File ${file.fileName} đang trống."
                )
            }

            if (
                file.path.contains("..") ||
                file.path.startsWith("/")
            ) {
                errors.add(
                    "Đường dẫn không an toàn: ${file.path}"
                )
            }

            if (!paths.add(file.path)) {
                errors.add(
                    "Trùng đường dẫn: ${file.path}"
                )
            }

            if (!RobloxBuildRules.isLuaFileValid(file)) {
                errors.add(
                    "${file.fileName} vượt quá 300 dòng."
                )
            }
        }

        return ProjectValidationResult(
            success = errors.isEmpty(),
            errors = errors.distinct(),
            warnings = warnings,
            totalFiles = allFiles.size,
            totalGroups = groups.size
        )
    }
}
