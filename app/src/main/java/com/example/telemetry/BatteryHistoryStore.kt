package com.example.telemetry

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class BatterySample(val timestampMs: Long, val percent: Int)

object BatteryHistoryStore {
    private const val PREFS = "widgetforge_battery_history"
    private const val KEY_SAMPLES = "samples_json"
    private const val MAX_SAMPLES = 48
    private const val MIN_INTERVAL_MS = 60_000L

    fun record(context: Context, percent: Int, nowMs: Long = System.currentTimeMillis()): List<BatterySample> {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val existing = load(context).toMutableList()
        val last = existing.lastOrNull()
        val shouldAppend = last == null ||
            (nowMs - last.timestampMs >= MIN_INTERVAL_MS) ||
            (last.percent != percent)

        if (shouldAppend) {
            existing.add(BatterySample(nowMs, percent.coerceIn(0, 100)))
            while (existing.size > MAX_SAMPLES) {
                existing.removeAt(0)
            }
            val arr = JSONArray()
            existing.forEach { s ->
                arr.put(JSONObject().apply {
                    put("t", s.timestampMs)
                    put("p", s.percent)
                })
            }
            prefs.edit().putString(KEY_SAMPLES, arr.toString()).apply()
        }
        return existing
    }

    fun load(context: Context): List<BatterySample> {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_SAMPLES, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    add(BatterySample(obj.optLong("t", 0L), obj.optInt("p", 0).coerceIn(0, 100)))
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}
