package com.salat.app.data.model

data class PrayerTime(
    val name: String,
    val rounded: String,
    val calculated: String
)

data class SalatData(
    val location: String,
    val date: String,
    val prayers: List<PrayerTime>,
    val fetchedAt: Long = System.currentTimeMillis()
) {
    fun isExpired(): Boolean {
        val sixHoursMs = 6 * 60 * 60 * 1000L
        return System.currentTimeMillis() - fetchedAt > sixHoursMs
    }
}
