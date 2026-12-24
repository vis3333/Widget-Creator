package com.example.weather

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

object WeatherCacheStore {
    private const val PREFS = "widgetforge_weather_cache"
    private const val KEY_CITY_PREFIX = "city_"
    private const val KEY_LAST_CITY_KEY = "last_city_key"
    const val MIN_REFRESH_INTERVAL_MS = 30L * 60L * 1000L // 30 minutes

    fun coordKey(latitude: Double, longitude: Double): String =
        String.format(Locale.US, "%.3f,%.3f", latitude, longitude)

    fun save(context: Context, snapshot: WeatherSnapshot) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val key = coordKey(snapshot.latitude, snapshot.longitude)
        val encoded = encodeSnapshot(snapshot)
        prefs.edit()
            .putString(KEY_CITY_PREFIX + key, encoded)
            .putString(KEY_LAST_CITY_KEY, key)
            .apply()
    }

    fun get(context: Context, latitude: Double, longitude: Double): WeatherSnapshot? {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_CITY_PREFIX + coordKey(latitude, longitude), null) ?: return null
        return decodeSnapshot(raw)
    }

    fun getLatest(context: Context): WeatherSnapshot? {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val key = prefs.getString(KEY_LAST_CITY_KEY, null) ?: return null
        val raw = prefs.getString(KEY_CITY_PREFIX + key, null) ?: return null
        return decodeSnapshot(raw)
    }

    fun loadAll(context: Context): List<WeatherSnapshot> {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return prefs.all.entries
            .filter { it.key.startsWith(KEY_CITY_PREFIX) }
            .mapNotNull { (_, value) -> (value as? String)?.let(::decodeSnapshot) }
    }

    fun isStale(snapshot: WeatherSnapshot?, nowMs: Long = System.currentTimeMillis()): Boolean {
        if (snapshot == null) return true
        return (nowMs - snapshot.updatedAtMs) >= MIN_REFRESH_INTERVAL_MS
    }

    suspend fun getOrRefresh(
        context: Context,
        cityName: String,
        latitude: Double,
        longitude: Double,
        force: Boolean = false
    ): WeatherSnapshot? {
        val cached = get(context, latitude, longitude)
        if (!force && cached != null && !isStale(cached)) {
            return cached
        }
        val fetched = OpenMeteoClient.fetchForecast(cityName, latitude, longitude).getOrNull()
        if (fetched != null) {
            save(context, fetched)
            return fetched
        }
        return cached
    }

    internal fun encodeSnapshot(snapshot: WeatherSnapshot): String {
        val hourlyArr = JSONArray().apply {
            snapshot.hourly.forEach { pt ->
                put(JSONObject().apply {
                    put("h", pt.hourLabel)
                    put("t", pt.tempC)
                    put("c", pt.weatherCode)
                })
            }
        }
        val dailyArr = JSONArray().apply {
            snapshot.daily.forEach { pt ->
                put(JSONObject().apply {
                    put("d", pt.dayLabel)
                    put("min", pt.minTempC)
                    put("max", pt.maxTempC)
                    put("c", pt.weatherCode)
                })
            }
        }
        return JSONObject().apply {
            put("city", snapshot.cityName)
            put("lat", snapshot.latitude)
            put("lon", snapshot.longitude)
            put("tempC", snapshot.temperatureC)
            put("humidity", snapshot.humidityPercent)
            put("windKmh", snapshot.windKmh)
            put("code", snapshot.weatherCode)
            put("isDay", snapshot.isDay)
            put("hourly", hourlyArr)
            put("daily", dailyArr)
            put("updatedAtMs", snapshot.updatedAtMs)
        }.toString()
    }

    internal fun decodeSnapshot(raw: String): WeatherSnapshot? = try {
        val obj = JSONObject(raw)
        val hourly = buildList {
            val arr = obj.optJSONArray("hourly") ?: JSONArray()
            for (i in 0 until arr.length()) {
                val p = arr.optJSONObject(i) ?: continue
                add(HourlyForecastPoint(p.optString("h"), p.optDouble("t"), p.optInt("c")))
            }
        }
        val daily = buildList {
            val arr = obj.optJSONArray("daily") ?: JSONArray()
            for (i in 0 until arr.length()) {
                val p = arr.optJSONObject(i) ?: continue
                add(DailyForecastPoint(p.optString("d"), p.optDouble("min"), p.optDouble("max"), p.optInt("c")))
            }
        }
        WeatherSnapshot(
            cityName = obj.optString("city", ""),
            latitude = obj.optDouble("lat", 0.0),
            longitude = obj.optDouble("lon", 0.0),
            temperatureC = obj.optDouble("tempC", 0.0),
            humidityPercent = obj.optInt("humidity", 0),
            windKmh = obj.optDouble("windKmh", 0.0),
            weatherCode = obj.optInt("code", 0),
            isDay = obj.optBoolean("isDay", true),
            hourly = hourly,
            daily = daily,
            updatedAtMs = obj.optLong("updatedAtMs", 0L)
        )
    } catch (_: Exception) {
        null
    }
}
