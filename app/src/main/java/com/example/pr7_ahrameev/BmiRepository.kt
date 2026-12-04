package com.example.pr7_ahrameev

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class BmiRepository(context: Context) {

    private val appContext = context.applicationContext
    private val historyFile = File(appContext.filesDir, "bmi_history.txt")

    suspend fun saveRecord(record: BmiRecord) = withContext(Dispatchers.IO) {
        val line = "${record.heightCm};${record.weightKg};${record.bmi};${record.categoryResId};${record.colorResId};${record.dateText}\n"
        historyFile.appendText(line)
    }

    suspend fun loadRecords(): List<BmiRecord> = withContext(Dispatchers.IO) {
        if (!historyFile.exists()) return@withContext emptyList()
        historyFile.readLines()
            .filter { it.isNotBlank() }
            .mapNotNull { line ->
                val parts = line.split(";")
                if (parts.size == 6) {
                    BmiRecord(
                        heightCm = parts[0].toFloatOrNull() ?: return@mapNotNull null,
                        weightKg = parts[1].toFloatOrNull() ?: return@mapNotNull null,
                        bmi = parts[2].toFloatOrNull() ?: return@mapNotNull null,
                        categoryResId = parts[3].toIntOrNull() ?: return@mapNotNull null,
                        colorResId = parts[4].toIntOrNull() ?: return@mapNotNull null,
                        dateText = parts[5]
                    )
                } else null
            }
            .reversed()
    }

    suspend fun clearHistory() = withContext(Dispatchers.IO) {
        if (historyFile.exists()) {
            historyFile.delete()
        }
    }
}
