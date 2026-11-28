package com.roblox.aibuilder

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ChatTimestamp {

    fun currentTime(): String {
        return format(System.currentTimeMillis())
    }

    fun format(timestamp: Long): String {
        val formatter = SimpleDateFormat(
            "dd/MM/yyyy HH:mm:ss",
            Locale.getDefault()
        )

        return formatter.format(Date(timestamp))
    }

    fun currentTimestamp(): Long {
        return System.currentTimeMillis()
    }
}
