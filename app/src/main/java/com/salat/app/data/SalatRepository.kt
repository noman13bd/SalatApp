package com.salat.app.data

import android.content.SharedPreferences
import com.salat.app.data.model.PrayerTime
import com.salat.app.data.model.SalatData
import org.json.JSONArray
import org.json.JSONObject

class SalatRepository(
    private val prefs: SharedPreferences,
    private val scraper: SalatScraper = SalatScraper()
) {
    companion object {
        private const val KEY_SALAT_JSON = "salat_data_json"
        private const val KEY_FETCHED_AT = "salat_fetched_at"
    }

    suspend fun getSalatData(forceRefresh: Boolean = false): Result<SalatData> {
        if (!forceRefresh) {
            val cached = loadFromCache()
            if (cached != null && !cached.isExpired()) {
                return Result.success(cached)
            }
        }
        return try {
            val data = scraper.fetch()
            saveToCache(data)
            Result.success(data)
        } catch (e: Exception) {
            val cached = loadFromCache()
            if (cached != null) {
                Result.success(cached)
            } else {
                Result.failure(e)
            }
        }
    }

    private fun saveToCache(data: SalatData) {
        val prayersArray = JSONArray()
        data.prayers.forEach { prayer ->
            prayersArray.put(JSONObject().apply {
                put("name", prayer.name)
                put("rounded", prayer.rounded)
                put("calculated", prayer.calculated)
            })
        }
        val json = JSONObject().apply {
            put("location", data.location)
            put("date", data.date)
            put("prayers", prayersArray)
            put("fetchedAt", data.fetchedAt)
        }
        prefs.edit()
            .putString(KEY_SALAT_JSON, json.toString())
            .putLong(KEY_FETCHED_AT, data.fetchedAt)
            .apply()
    }

    private fun loadFromCache(): SalatData? {
        val jsonStr = prefs.getString(KEY_SALAT_JSON, null) ?: return null
        return try {
            val json = JSONObject(jsonStr)
            val prayersArray = json.getJSONArray("prayers")
            val prayers = (0 until prayersArray.length()).map { i ->
                val p = prayersArray.getJSONObject(i)
                PrayerTime(
                    name = p.getString("name"),
                    rounded = p.getString("rounded"),
                    calculated = p.getString("calculated")
                )
            }
            SalatData(
                location = json.getString("location"),
                date = json.getString("date"),
                prayers = prayers,
                fetchedAt = json.getLong("fetchedAt")
            )
        } catch (e: Exception) {
            null
        }
    }
}
