package com.salat.app.data

import com.salat.app.data.model.PrayerTime
import com.salat.app.data.model.SalatData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jsoup.Jsoup

class SalatScraper {

    suspend fun fetch(url: String = "https://salat.habibur.com/"): SalatData = withContext(Dispatchers.IO) {
        val doc = Jsoup.connect(url)
            .userAgent("Mozilla/5.0 (Android 14; Mobile) AppleWebKit/537.36")
            .timeout(15_000)
            .get()

        // Extract location
        val location = doc.select(".location, #location, h1, h2")
            .firstOrNull { it.text().contains("Dhaka") || it.text().contains("Bangladesh") || it.text().length in 5..80 }
            ?.text()
            ?: doc.title().takeIf { it.isNotBlank() }
            ?: "Dhaka, Bangladesh"

        // Extract date
        val date = doc.select(".date, #date, [class*=date]")
            .firstOrNull()?.text()
            ?: ""

        // Try table with class salat-time first
        val table = doc.select("table.salat-time").firstOrNull()
            ?: doc.select("table").firstOrNull()

        val prayers = mutableListOf<PrayerTime>()

        if (table != null) {
            val rows = table.select("tr")
            for (row in rows) {
                val cells = row.select("td, th")
                if (cells.size >= 2) {
                    val name = cells[0].text().trim()
                    val rounded = cells[1].text().trim()
                    val calculated = if (cells.size >= 3) cells[2].text().trim() else ""
                    if (name.isNotBlank() && !name.equals("Prayer", ignoreCase = true)
                        && !name.equals("Salat", ignoreCase = true)) {
                        prayers.add(PrayerTime(name, rounded, calculated))
                    }
                }
            }
        }

        // Fallback: parse structured divs/rows if table empty
        if (prayers.isEmpty()) {
            val prayerNames = listOf("Fajr", "Fajar", "Sunrise", "Sun Rise", "Dhuhr", "Duhr",
                "Asr", "Asar", "Maghrib", "Sunset", "Sun Set", "Isha", "Esha")

            // Try rows with prayer data
            doc.select("tr, .prayer-row, .salat-row").forEach { row ->
                val text = row.text()
                val matchedPrayer = prayerNames.firstOrNull { text.contains(it, ignoreCase = true) }
                if (matchedPrayer != null) {
                    val cells = row.select("td, .time, [class*=time]")
                    val rounded = cells.getOrNull(1)?.text()?.trim() ?: ""
                    val calculated = cells.getOrNull(2)?.text()?.trim() ?: ""
                    if (rounded.isNotBlank()) {
                        prayers.add(PrayerTime(matchedPrayer, rounded, calculated))
                    }
                }
            }
        }

        SalatData(
            location = location,
            date = date,
            prayers = prayers
        )
    }
}
