package com.example.imugpslogger.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object TimestampUtil {

    private val formatter = SimpleDateFormat(
        "yyyy-MM-dd HH:mm:ss.SSS",
        Locale.getDefault()
    )

    fun getCurrentTimestamp(): String {
        return formatter.format(Date())
    }
}