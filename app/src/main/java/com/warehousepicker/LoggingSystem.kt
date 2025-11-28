package com.warehousepicker

import android.content.Context
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import java.io.File

object LoggingSystem {
    private val gson: Gson = GsonBuilder().setPrettyPrinting().create()
    private val logEventsList = mutableListOf<LogEvent>()

    fun logEvent(event: LogEvent) {
        logEventsList.add(event)
    }

    fun saveLogToFile(context: Context): String {
        return try {
            val fileName = "experiment_log_${System.currentTimeMillis()}.json"
            val file = File(context.filesDir, fileName)

            val jsonContent = gson.toJson(logEventsList)
            file.writeText(jsonContent)

            "Logs saved: ${file.absolutePath}"
        } catch (e: Exception) {
            "Error saving logs: ${e.message}"
        }
    }

    fun clearLogs() {
        logEventsList.clear()
    }

    fun getLogs(): List<LogEvent> {
        return logEventsList.toList()
    }
}