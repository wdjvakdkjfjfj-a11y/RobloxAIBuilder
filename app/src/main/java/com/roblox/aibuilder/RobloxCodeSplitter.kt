package com.roblox.aibuilder

class RobloxCodeSplitter {

    fun split(
        code: String,
        baseName: String
    ): List<RobloxCodeFile> {

        if (code.isBlank()) return emptyList()

        val lines = code
            .replace("\r\n", "\n")
            .split("\n")

        val chunks = lines.chunked(
            RobloxBuildRules.MAX_LUA_LINES
        )

        return chunks.mapIndexed { index, chunk ->

            val fileName = "${baseName}_${index + 1}.lua"

            RobloxCodeFile(
                fileName = fileName,
                path = fileName,
                code = chunk.joinToString("\n")
            )
        }
    }

    fun isSplitRequired(code: String): Boolean {
        return RobloxBuildRules.countLines(code) >
                RobloxBuildRules.MAX_LUA_LINES
    }

    fun getRequiredFileCount(code: String): Int {
        val total = RobloxBuildRules.countLines(code)

        if (total == 0) return 0

        return (
            total + RobloxBuildRules.MAX_LUA_LINES - 1
        ) / RobloxBuildRules.MAX_LUA_LINES
    }
}
