package com.example.weather

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.data.WidgetRepository
import com.example.widget.WidgetUpdater
import kotlinx.coroutines.flow.firstOrNull
import java.util.concurrent.TimeUnit

class WeatherRefreshWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val repo = WidgetRepository(applicationContext)
        val widgets = repo.allWidgets.firstOrNull().orEmpty()

        val citiesToCheck = mutableMapOf<String, Triple<String, Double, Double>>()
        widgets.forEach { saved ->
            val spec = saved.spec
            if (spec.weatherHasCity && spec.weatherCity.isNotBlank()) {
                val key = WeatherCacheStore.coordKey(spec.weatherLat, spec.weatherLon)
                citiesToCheck[key] = Triple(spec.weatherCity, spec.weatherLat, spec.weatherLon)
            }
        }
        // Also keep any previously cached city fresh if no widget matched (e.g., draft preview)
        WeatherCacheStore.loadAll(applicationContext).forEach { cached ->
            val key = WeatherCacheStore.coordKey(cached.latitude, cached.longitude)
            if (key !in citiesToCheck && cached.cityName.isNotBlank()) {
                citiesToCheck[key] = Triple(cached.cityName, cached.latitude, cached.longitude)
            }
        }

        if (citiesToCheck.isEmpty()) return Result.success()

        var anyUpdated = false
        for ((_, city) in citiesToCheck) {
            val (name, lat, lon) = city
            val existing = WeatherCacheStore.get(applicationContext, lat, lon)
            if (!WeatherCacheStore.isStale(existing)) continue
            val refreshed = OpenMeteoClient.fetchForecast(name, lat, lon).getOrNull()
            if (refreshed != null) {
                WeatherCacheStore.save(applicationContext, refreshed)
                anyUpdated = true
            }
        }

        if (anyUpdated) {
            WidgetUpdater.refreshAll(applicationContext)
        }
        return Result.success()
    }

    companion object {
        private const val WORK_NAME = "widgetforge_weather_periodic_refresh"

        fun schedulePeriodic(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val request = PeriodicWorkRequestBuilder<WeatherRefreshWorker>(
                30, TimeUnit.MINUTES
            )
                .setConstraints(constraints)
                .build()

            WorkManager.getInstance(context.applicationContext).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }
}
