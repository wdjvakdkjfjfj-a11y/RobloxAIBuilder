package com.roblox.aibuilder

import android.content.Context

class ChatBackup(context: Context) {

    private val preferences = context.getSharedPreferences(
        "roblox_ai_backup",
        Context.MODE_PRIVATE
    )

    fun createBackup(data: String): Boolean {
        return preferences.edit()
            .putString("backup_data", data)
            .putLong("backup_time", System.currentTimeMillis())
            .commit()
    }

    fun restoreBackup(): String? {
        return preferences.getString("backup_data", null)
    }

    fun getBackupTime(): Long {
        return preferences.getLong("backup_time", 0L)
    }

    fun hasBackup(): Boolean {
        return preferences.contains("backup_data")
    }

    fun deleteBackup() {
        preferences.edit().clear().apply()
    }
}
