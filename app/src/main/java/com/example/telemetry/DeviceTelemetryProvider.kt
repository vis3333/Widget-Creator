package com.example.telemetry

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import com.example.model.WidgetDataBinding
import com.example.model.WidgetSpec
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs

data class DeviceTelemetry(
    val batteryPercent: Int,
    val isCharging: Boolean,
    val batteryTempC: Float,
    val storageUsedPercent: Int,
    val storageFreeGb: Double,
    val storageTotalGb: Double,
    val ramUsedPercent: Int,
    val ramAvailableGb: Double,
    val ramTotalGb: Double,
    val networkLabel: String,
    val networkSpeedMbps: Int,
    val isOnline: Boolean,
    val deviceModel: String,
    val androidVersion: String,
    val nowMillis: Long = System.currentTimeMillis()
)

data class ResolvedBinding(
    val value: String,
    val label: String,
    val progress: Float
)

object DeviceTelemetryProvider {

    fun snapshot(context: Context): DeviceTelemetry {
        val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val batteryPercent = if (level >= 0 && scale > 0) (level * 100 / scale).coerceIn(0, 100) else 82
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
        val tempTenths = batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 280) ?: 280

        val statFs = try {
            StatFs(Environment.getDataDirectory().path)
        } catch (_: Exception) {
            null
        }
        val totalStorage = statFs?.totalBytes?.toDouble() ?: (128.0 * 1_073_741_824.0)
        val freeStorage = statFs?.availableBytes?.toDouble() ?: (64.0 * 1_073_741_824.0)
        val storageUsedPct = (((totalStorage - freeStorage) / totalStorage) * 100.0).toInt().coerceIn(0, 100)

        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am?.getMemoryInfo(memInfo)
        val totalRam = if (memInfo.totalMem > 0) memInfo.totalMem.toDouble() else 8.0 * 1_073_741_824.0
        val availRam = memInfo.availMem.toDouble()
        val ramUsedPct = (((totalRam - availRam) / totalRam) * 100.0).toInt().coerceIn(0, 100)

        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val activeNetwork = cm?.activeNetwork
        val caps = if (activeNetwork != null) cm.getNetworkCapabilities(activeNetwork) else null
        val isOnline = caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
        val networkLabel = when {
            caps == null -> "Offline"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Cellular"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
            else -> "Connected"
        }
        val downMbps = ((caps?.linkDownstreamBandwidthKbps ?: 0) / 1000).coerceAtLeast(0)

        return DeviceTelemetry(
            batteryPercent = batteryPercent,
            isCharging = isCharging,
            batteryTempC = tempTenths / 10f,
            storageUsedPercent = storageUsedPct,
            storageFreeGb = freeStorage / 1_073_741_824.0,
            storageTotalGb = totalStorage / 1_073_741_824.0,
            ramUsedPercent = ramUsedPct,
            ramAvailableGb = availRam / 1_073_741_824.0,
            ramTotalGb = totalRam / 1_073_741_824.0,
            networkLabel = networkLabel,
            networkSpeedMbps = downMbps,
            isOnline = isOnline,
            deviceModel = "${Build.MANUFACTURER.replaceFirstChar { it.uppercase() }} ${Build.MODEL}",
            androidVersion = "Android ${Build.VERSION.RELEASE}"
        )
    }

    fun resolve(binding: WidgetDataBinding, spec: WidgetSpec, telemetry: DeviceTelemetry): ResolvedBinding {
        val now = Date(telemetry.nowMillis)
        return when (binding) {
            WidgetDataBinding.LIVE_CLOCK -> {
                val pattern = when {
                    spec.use24Hour && spec.showSeconds -> "HH:mm:ss"
                    spec.use24Hour -> "HH:mm"
                    spec.showSeconds -> "h:mm:ss"
                    else -> "h:mm"
                }
                val formatted = SimpleDateFormat(pattern, Locale.getDefault()).format(now)
                val amPm = if (spec.use24Hour) "24H" else SimpleDateFormat("a", Locale.getDefault()).format(now)
                val secProgress = SimpleDateFormat("s", Locale.getDefault()).format(now).toFloat() / 60f
                ResolvedBinding(formatted, amPm, secProgress)
            }
            WidgetDataBinding.WORLD_CLOCK_TOKYO -> {
                val fmt = SimpleDateFormat(if (spec.use24Hour) "HH:mm" else "h:mm a", Locale.getDefault())
                fmt.timeZone = TimeZone.getTimeZone("Asia/Tokyo")
                ResolvedBinding(fmt.format(now), "Tokyo · JST", 0.72f)
            }
            WidgetDataBinding.WORLD_CLOCK_LONDON -> {
                val fmt = SimpleDateFormat(if (spec.use24Hour) "HH:mm" else "h:mm a", Locale.getDefault())
                fmt.timeZone = TimeZone.getTimeZone("Europe/London")
                ResolvedBinding(fmt.format(now), "London · GMT", 0.45f)
            }
            WidgetDataBinding.WORLD_CLOCK_NYC -> {
                val fmt = SimpleDateFormat(if (spec.use24Hour) "HH:mm" else "h:mm a", Locale.getDefault())
                fmt.timeZone = TimeZone.getTimeZone("America/New_York")
                ResolvedBinding(fmt.format(now), "New York · EST", 0.30f)
            }
            WidgetDataBinding.DATE_FULL -> {
                val day = SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(now)
                val year = SimpleDateFormat("yyyy", Locale.getDefault()).format(now)
                ResolvedBinding(day, year, 0.62f)
            }
            WidgetDataBinding.BATTERY -> {
                val label = if (telemetry.isCharging) "Charging · ${telemetry.batteryTempC}°C" else "Battery · ${telemetry.batteryTempC}°C"
                ResolvedBinding("${telemetry.batteryPercent}%", label, telemetry.batteryPercent / 100f)
            }
            WidgetDataBinding.STORAGE -> {
                val free = String.format(Locale.US, "%.0f GB free", telemetry.storageFreeGb)
                ResolvedBinding("${telemetry.storageUsedPercent}%", free, telemetry.storageUsedPercent / 100f)
            }
            WidgetDataBinding.RAM -> {
                val avail = String.format(Locale.US, "%.1f GB free", telemetry.ramAvailableGb)
                ResolvedBinding("${telemetry.ramUsedPercent}%", avail, telemetry.ramUsedPercent / 100f)
            }
            WidgetDataBinding.NETWORK -> {
                val sub = if (telemetry.networkSpeedMbps > 0) "${telemetry.networkSpeedMbps} Mbps link" else if (telemetry.isOnline) "Active link" else "No signal"
                ResolvedBinding(telemetry.networkLabel, sub, if (telemetry.isOnline) 0.9f else 0.12f)
            }
            WidgetDataBinding.COUNTDOWN -> {
                val days = spec.countdownDaysOffset
                val valStr = if (days >= 0) "${days}d" else "+${abs(days)}d"
                val sub = if (days >= 0) "until ${spec.countdownTargetLabel}" else "since ${spec.countdownTargetLabel}"
                val progress = (1f - (abs(days).coerceAtMost(30) / 30f)).coerceIn(0.15f, 1f)
                ResolvedBinding(valStr, sub, progress)
            }
            WidgetDataBinding.COUNTER -> {
                val pct = (spec.counterValue.toFloat() / spec.counterGoal.coerceAtLeast(1)).coerceIn(0f, 1f)
                ResolvedBinding("${spec.counterValue}", "of ${spec.counterGoal} goal", pct)
            }
            WidgetDataBinding.CUSTOM -> {
                ResolvedBinding(spec.customValue.ifBlank { "100%" }, spec.subtitle.ifBlank { "Custom" }, 0.78f)
            }
        }
    }
}
