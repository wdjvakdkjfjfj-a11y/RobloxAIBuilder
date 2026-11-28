package com.roblox.aibuilder

data class RobloxCodeFile(
    val fileName: String,
    val path: String,
    val code: String
)

data class RobloxCodeGroup(
    val groupName: String,
    val files: List<RobloxCodeFile>
)

data class RobloxBuildReport(
    val totalGroups: Int,
    val totalFiles: Int,
    val validFiles: Int,
    val invalidFiles: List<String>
)

object RobloxBuildRules {

    const val MAX_LUA_LINES = 300

    // Không giới hạn số nhóm
    fun allowUnlimitedGroups(): Boolean = true

    // Không giới hạn code Android APK
    fun allowUnlimitedAndroidCode(): Boolean = true

    // Đếm số dòng code
    fun countLines(code: String): Int {
        val normalized = code.replace("\r\n", "\n")
            .trimEnd('\n', '\r')

        return if (normalized.isEmpty()) {
            0
        } else {
            normalized.count { it == '\n' } + 1
        }
    }

    // Kiểm tra giới hạn file Lua
    fun isLuaFileValid(file: RobloxCodeFile): Boolean {
        if (!file.fileName.endsWith(".lua", true)) {
            return true
        }

        return countLines(file.code) <= MAX_LUA_LINES
    }

    // Kiểm tra toàn bộ dự án
    fun validate(
        groups: List<RobloxCodeGroup>
    ): RobloxBuildReport {

        val allFiles = groups.flatMap { it.files }

        val invalid = allFiles.filter {
            !isLuaFileValid(it)
        }.map {
            it.path
        }

        return RobloxBuildReport(
            totalGroups = groups.size,
            totalFiles = allFiles.size,
            validFiles = allFiles.size - invalid.size,
            invalidFiles = invalid
        )
    }

    // Hướng dẫn AI tạo dự án
    fun buildPrompt(request: String): String {

        return """
            Bạn là Roblox AI Builder chuyên nghiệp.

            NHIỆM VỤ:
            $request

            QUY TẮC BẮT BUỘC:

            1. Tạo đầy đủ chức năng được yêu cầu.
            2. Không giới hạn tổng số dòng code.
            3. Không giới hạn số nhóm.
            4. Mỗi file Lua tối đa 300 dòng.
            5. Nếu code dài, chia thành nhiều file.
            6. Chia nhóm theo chức năng.
            7. Không sử dụng require.
            8. Không xóa tính năng để giảm số dòng.
            9. Các file phải tương thích và kết nối đúng.
            10. Đặt tên file rõ ràng.
            11. Hướng dẫn vị trí đặt từng Script.
            12. Kiểm tra lỗi trước khi xuất dự án.

            CẤU TRÚC KẾT QUẢ:

            GROUP 1:
            - File 1
            - File 2

            GROUP 2:
            - File 1
            - File 2

            Tiếp tục tạo nhóm cho đến khi hoàn thành
            toàn bộ yêu cầu.

            Chỉ xuất dự án khi đã kiểm tra giới hạn
            300 dòng cho từng file Lua.
        """.trimIndent()
    }
}
