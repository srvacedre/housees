package com.houseradio.app

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.URL

class ScheduleRepository {

    suspend fun loadSchedule(): List<ScheduleItem> = withContext(Dispatchers.IO) {
        val csvUrl = "https://docs.google.com/spreadsheets/d/TU_ID/export?format=csv&gid=0"

        try {
            val text = URL(csvUrl).readText()
            parseCsv(text)
        } catch (_: Exception) {
            fallbackSchedule()
        }
    }

    private fun parseCsv(csv: String): List<ScheduleItem> {
        val lines = csv.lines().filter { it.isNotBlank() }
        if (lines.isEmpty()) return fallbackSchedule()

        return lines.drop(1).mapNotNull { line ->
            val parts = line.split(",")
            if (parts.size >= 5) {
                ScheduleItem(
                    day = parts[0].trim(),
                    start = parts[1].trim(),
                    end = parts[2].trim(),
                    title = parts[3].trim(),
                    host = parts[4].trim()
                )
            } else {
                null
            }
        }
    }

    private fun fallbackSchedule(): List<ScheduleItem> {
        return listOf(
            ScheduleItem("Lunes", "20:00", "22:00", "House Selection", "Resident Session"),
            ScheduleItem("Martes", "21:00", "23:00", "Night Beats", "House Radio"),
            ScheduleItem("Miércoles", "21:00", "23:00", "Club Vibes", "Guest DJ"),
            ScheduleItem("Jueves", "20:00", "22:00", "Deep House Stories", "Special Set"),
            ScheduleItem("Viernes", "22:00", "00:00", "Friday House Night", "Live Set"),
            ScheduleItem("Sábado", "18:00", "20:00", "Sunset House", "House Radio"),
            ScheduleItem("Domingo", "19:00", "21:00", "Deep & Soulful", "Weekend Groove")
        )
    }
}
