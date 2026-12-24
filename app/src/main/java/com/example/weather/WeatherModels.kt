package com.example.weather

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

data class CitySearchResult(
    val name: String,
    val region: String,
    val country: String,
    val latitude: Double,
    val longitude: Double
) {
    val displayLabel: String
        get() = listOf(name, region, country)
            .filter { it.isNotBlank() }
            .distinct()
            .joinToString(", ")
}

data class HourlyForecastPoint(
    val hourLabel: String,
    val tempC: Double,
    val weatherCode: Int
)

data class DailyForecastPoint(
    val dayLabel: String,
    val minTempC: Double,
    val maxTempC: Double,
    val weatherCode: Int
)

data class WeatherSnapshot(
    val cityName: String,
    val latitude: Double,
    val longitude: Double,
    val temperatureC: Double,
    val humidityPercent: Int,
    val windKmh: Double,
    val weatherCode: Int,
    val isDay: Boolean,
    val hourly: List<HourlyForecastPoint>,
    val daily: List<DailyForecastPoint>,
    val updatedAtMs: Long
) {
    val conditionLabel: String get() = WeatherCodeMapper.label(weatherCode)
    val updatedText: String
        get() = "Updated ${SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(updatedAtMs))}"
}

enum class WeatherGlyph { SUN, MOON, PARTLY_CLOUDY, CLOUD, FOG, RAIN, SNOW, STORM }

object WeatherCodeMapper {
    fun label(code: Int): String = when (code) {
        0 -> "Clear"
        1 -> "Mostly clear"
        2 -> "Partly cloudy"
        3 -> "Overcast"
        45, 48 -> "Foggy"
        51, 53, 55 -> "Drizzle"
        56, 57 -> "Freezing drizzle"
        61 -> "Light rain"
        63 -> "Rain"
        65 -> "Heavy rain"
        66, 67 -> "Freezing rain"
        71 -> "Light snow"
        73 -> "Snow"
        75, 77 -> "Heavy snow"
        80, 81, 82 -> "Showers"
        85, 86 -> "Snow showers"
        95 -> "Thunderstorm"
        96, 99 -> "Severe storm"
        else -> "Mixed"
    }

    fun glyph(code: Int, isDay: Boolean = true): WeatherGlyph = when (code) {
        0, 1 -> if (isDay) WeatherGlyph.SUN else WeatherGlyph.MOON
        2 -> WeatherGlyph.PARTLY_CLOUDY
        3 -> WeatherGlyph.CLOUD
        45, 48 -> WeatherGlyph.FOG
        in 51..67, in 80..82 -> WeatherGlyph.RAIN
        in 71..77, 85, 86 -> WeatherGlyph.SNOW
        in 95..99 -> WeatherGlyph.STORM
        else -> WeatherGlyph.CLOUD
    }

    fun shortSymbol(code: Int, isDay: Boolean = true): String = when (glyph(code, isDay)) {
        WeatherGlyph.SUN -> "☀"
        WeatherGlyph.MOON -> "☾"
        WeatherGlyph.PARTLY_CLOUDY -> "⛅"
        WeatherGlyph.CLOUD -> "☁"
        WeatherGlyph.FOG -> "≋"
        WeatherGlyph.RAIN -> "☂"
        WeatherGlyph.SNOW -> "❄"
        WeatherGlyph.STORM -> "⚡"
    }

    fun formatTemp(tempC: Double, useFahrenheit: Boolean): String {
        val value = if (useFahrenheit) (tempC * 9.0 / 5.0) + 32.0 else tempC
        val unit = if (useFahrenheit) "°F" else "°C"
        return "${value.roundToInt()}$unit"
    }

    fun formatTempShort(tempC: Double, useFahrenheit: Boolean): String {
        val value = if (useFahrenheit) (tempC * 9.0 / 5.0) + 32.0 else tempC
        return "${value.roundToInt()}°"
    }

    fun formatWind(windKmh: Double, useFahrenheit: Boolean): String {
        return if (useFahrenheit) {
            "${(windKmh * 0.621371).roundToInt()} mph"
        } else {
            "${windKmh.roundToInt()} km/h"
        }
    }
}
