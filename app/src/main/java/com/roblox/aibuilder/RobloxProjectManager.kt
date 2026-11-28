package com.roblox.aibuilder

import android.content.Context
import java.io.File

class RobloxProjectManager(
    context: Context
) {

    private val codeManager = RobloxCodeManager()
    private val validator = RobloxProjectValidator()
    private val exporter = RobloxProjectExporter(context)
    private val splitter = RobloxCodeSplitter()

    fun addGroup(name: String) {
        codeManager.addGroup(
            RobloxCodeGroup(name, emptyList())
        )
    }

    fun addFile(
        groupName: String,
        file: RobloxCodeFile
    ): Boolean {
        return codeManager.addFile(groupName, file)
    }

    fun addLongLuaCode(
        groupName: String,
        baseName: String,
        code: String
    ): Boolean {

        val files = splitter.split(code, baseName)

        if (files.isEmpty()) return false

        files.forEach { file ->
            if (!codeManager.addFile(groupName, file)) {
                return false
            }
        }

        return true
    }

    fun getGroups(): List<RobloxCodeGroup> {
        return codeManager.getGroups()
    }

    fun validate(): ProjectValidationResult {
        return validator.validate(
            codeManager.getGroups()
        )
    }

    fun export(projectName: String): File? {
        val result = validate()

        if (!result.success) return null

        return exporter.export(
            codeManager.getGroups(),
            projectName
        )
    }

    fun getFileCount(): Int {
        return codeManager.getTotalFiles()
    }

    fun getGroupCount(): Int {
        return codeManager.getTotalGroups()
    }

    fun clearProject() {
        codeManager.clear()
    }
}
