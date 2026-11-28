package com.roblox.aibuilder

class RobloxCodeManager {

    private val groups = mutableListOf<RobloxCodeGroup>()

    fun addGroup(group: RobloxCodeGroup) {
        groups.add(group)
    }

    fun getGroups(): List<RobloxCodeGroup> {
        return groups.toList()
    }

    fun addFile(
        groupName: String,
        file: RobloxCodeFile
    ): Boolean {

        if (!RobloxBuildRules.isLuaFileValid(file)) {
            return false
        }

        val index = groups.indexOfFirst {
            it.groupName == groupName
        }

        if (index == -1) {
            groups.add(
                RobloxCodeGroup(
                    groupName,
                    listOf(file)
                )
            )
        } else {
            val old = groups[index]

            groups[index] = old.copy(
                files = old.files + file
            )
        }

        return true
    }

    fun removeGroup(groupName: String) {
        groups.removeAll {
            it.groupName == groupName
        }
    }

    fun removeFile(path: String) {
        groups.replaceAll { group ->
            group.copy(
                files = group.files.filter {
                    it.path != path
                }
            )
        }
    }

    fun validateProject(): RobloxBuildReport {
        return RobloxBuildRules.validate(groups)
    }

    fun getTotalFiles(): Int {
        return groups.sumOf {
            it.files.size
        }
    }

    fun getTotalGroups(): Int {
        return groups.size
    }

    fun clear() {
        groups.clear()
    }
}
