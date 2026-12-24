package com.example.weather

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Uses Open-Meteo APIs (no API key, no location permission):
 * - Non-commercial free tier: https://api.open-meteo.com/v1 (up to 10,000 calls/day).
 * - Commercial usage requires a paid plan (https://customer-api.open-meteo.com/v1) or self-hosting.
 * - Data license: CC BY 4.0 (attribution displayed in Weather editor section).
 */
object OpenMeteoClient {
    const val ATTRIBUTION_TEXT = "Weather data by Open-Meteo.com (CC BY 4.0)"

    private const val GEOCODING_BASE = "https://geocoding-api.open-meteo.com/v1/search"
    private const val FORECAST_BASE = "https://api.open-meteo.com/v1/forecast"
    private const val TIMEOUT_MS = 10_000

    suspend fun searchCities(query: String): Result<List<CitySearchResult>> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.length < 2) return@withContext Result.success(emptyList())
        runCatching {
            val encoded = URLEncoder.encode(trimmed, "UTF-8")
            val url = "$GEOCODING_BASE?name=$encoded&count=6&language=en&format=json"
            val body = httpGet(url)
            val json = JSONObject(body)
            val results = json.optJSONArray("results") ?: return@runCatching emptyList()
            buildList {
                for (i in 0 until results.length()) {
                    val item = results.optJSONObject(i) ?: continue
                    val name = item.optString("name", "").trim()
                    if (name.isEmpty()) continue
                    add(
                        CitySearchResult(
                            name = name,
                            region = item.optString("admin1", "").trim(),
                            country = item.optString("country", "").trim(),
                            latitude = item.optDouble("latitude", 0.0),
                            longitude = item.optDouble("longitude", 0.0)
                        )
                    )
                }
            }
        }
    }

    suspend fun fetchForecast(
        cityName: String,
        latitude: Double,
        longitude: Double,
        nowMs: Long = System.currentTimeMillis()
    ): Result<WeatherSnapshot> = withContext(Dispatchers.IO) {
        runCatching {
            val latStr = String.format(Locale.US, "%.4f", latitude)
            val lonStr = String.format(Locale.US, "%.4f", longitude)
            val url = "$FORECAST_BASE?latitude=$latStr&longitude=$lonStr" +
                "&current=temperature_2m,relative_humidity_2m,weather_code,wind_speed_10m,is_day" +
                "&hourly=temperature_2m,weather_code" +
                "&daily=weather_code,temperature_2m_max,temperature_2m_min" +
                "&timezone=auto&forecast_days=5"

            val body = httpGet(url)
            parseForecastJson(body, cityName, latitude, longitude, nowMs)
        }
    }

    internal fun parseForecastJson(
        body: String,
        cityName: String,
        latitude: Double,
        longitude: Double,
        nowMs: Long
    ): WeatherSnapshot {
        val root = JSONObject(body)
        val current = root.getJSONObject("current")
        val tempC = current.getDouble("temperature_2m")
        val humidity = current.optInt("relative_humidity_2m", 0).coerceIn(0, 100)
        val windKmh = current.optDouble("wind_speed_10m", 0.0).coerceAtLeast(0.0)
        val currentCode = current.optInt("weather_code", 0)
        val isDay = current.optInt("is_day", 1) == 1
        val currentIso = current.optString("time", "")
        val currentHourPrefix = currentIso.take(13) // YYYY-MM-DDTHH

        val hourlyList = mutableListOf<HourlyForecastPoint>()
        val hourlyObj = root.optJSONObject("hourly")
        if (hourlyObj != null) {
            val times = hourlyObj.optJSONArray("time")
            val temps = hourlyObj.optJSONArray("temperature_2m")
            val codes = hourlyObj.optJSONArray("weather_code")
            if (times != null && temps != null && codes != null) {
                val count = minOf(times.length(), temps.length(), codes.length())
                var startIdx = 0
                if (currentHourPrefix.length == 13) {
                    for (i in 0 until count) {
                        if (times.optString(i, "").startsWith(currentHourPrefix)) {
                            startIdx = i
                            break
                        }
                    }
                }
                for (i in startIdx until minOf(startIdx + 6, count)) {
                    val iso = times.optString(i, "")
                    val hourLabel = if (i == startIdx) "Now" else iso.substringAfter("T", "").take(5).ifBlank { "+${i - startIdx}h" }
                    hourlyList.add(
                        HourlyForecastPoint(
                            hourLabel = hourLabel,
                            tempC = temps.optDouble(i, tempC),
                            weatherCode = codes.optInt(i, currentCode)
                        )
                    )
                }
            }
        }

        val dailyList = mutableListOf<DailyForecastPoint>()
        val dailyObj = root.optJSONObject("daily")
        if (dailyObj != null) {
            val dates = dailyObj.optJSONArray("time")
            val maxArr = dailyObj.optJSONArray("temperature_2m_max")
            val minArr = dailyObj.optJSONArray("temperature_2m_min")
            val codeArr = dailyObj.optJSONArray("weather_code")
            val inFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val outFmt = SimpleDateFormat("EEE", Locale.getDefault())
            if (dates != null && maxArr != null && minArr != null && codeArr != null) {
                val count = minOf(5, dates.length(), maxArr.length(), minArr.length(), codeArr.length())
                for (i in 0 until count) {
                    val dateStr = dates.optString(i, "")
                    val label = if (i == 0) {
                        "Today"
                    } else {
                        runCatching {
                            val parsed = inFmt.parse(dateStr) ?: Date(nowMs)
                            outFmt.format(parsed)
                        }.getOrDefault(dateStr.takeLast(5))
                    }
                    dailyList.add(
                        DailyForecastPoint(
                            dayLabel = label,
                            minTempC = minArr.optDouble(i, tempC),
                            maxTempC = maxArr.optDouble(i, tempC),
                            weatherCode = codeArr.optInt(i, currentCode)
                        )
                    )
                }
            }
        }

        return WeatherSnapshot(
            cityName = cityName,
            latitude = latitude,
            longitude = longitude,
            temperatureC = tempC,
            humidityPercent = humidity,
            windKmh = windKmh,
            weatherCode = currentCode,
            isDay = isDay,
            hourly = hourlyList,
            daily = dailyList,
            updatedAtMs = nowMs
        )
    }

    private fun httpGet(urlString: String): String {
        val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = TIMEOUT_MS
            readTimeout = TIMEOUT_MS
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "WidgetForge-Android/1.1")
        }
        return try {
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.let { s ->
                BufferedReader(InputStreamReader(s)).use { it.readText() }
            }.orEmpty()
            if (code !in 200..299) {
                throw IllegalStateException("Weather HTTP $code")
            }
            text
        } finally {
            conn.disconnect()
        }
    }
}
