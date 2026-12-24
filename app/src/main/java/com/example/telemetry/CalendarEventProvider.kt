package com.example.telemetry

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.pm.PackageManager
import android.provider.CalendarContract
import androidx.core.content.ContextCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class CalendarAgendaSnapshot(
    val hasPermission: Boolean,
    val events: List<String> = emptyList()
)

object CalendarEventProvider {

    fun hasPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_CALENDAR
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun upcomingEvents(context: Context, maxCount: Int = 5): CalendarAgendaSnapshot {
        if (!hasPermission(context)) {
            return CalendarAgendaSnapshot(hasPermission = false, events = emptyList())
        }
        return try {
            val now = System.currentTimeMillis()
            val end = now + (7L * 24L * 60L * 60L * 1000L)
            val builder = CalendarContract.Instances.CONTENT_URI.buildUpon()
            ContentUris.appendId(builder, now)
            ContentUris.appendId(builder, end)

            val projection = arrayOf(
                CalendarContract.Instances.TITLE,
                CalendarContract.Instances.BEGIN,
                CalendarContract.Instances.ALL_DAY
            )
            val results = mutableListOf<String>()
            val timeFmt = SimpleDateFormat("EEE HH:mm", Locale.getDefault())
            val dayFmt = SimpleDateFormat("EEE · All day", Locale.getDefault())

            context.contentResolver.query(
                builder.build(),
                projection,
                null,
                null,
                "${CalendarContract.Instances.BEGIN} ASC"
            )?.use { cursor ->
                val titleIdx = cursor.getColumnIndex(CalendarContract.Instances.TITLE)
                val beginIdx = cursor.getColumnIndex(CalendarContract.Instances.BEGIN)
                val allDayIdx = cursor.getColumnIndex(CalendarContract.Instances.ALL_DAY)
                while (cursor.moveToNext() && results.size < maxCount) {
                    val title = if (titleIdx >= 0) cursor.getString(titleIdx).orEmpty().trim() else ""
                    if (title.isEmpty()) continue
                    val begin = if (beginIdx >= 0) cursor.getLong(beginIdx) else now
                    val allDay = allDayIdx >= 0 && cursor.getInt(allDayIdx) == 1
                    val whenLabel = if (allDay) dayFmt.format(Date(begin)) else timeFmt.format(Date(begin))
                    results.add("$whenLabel · $title")
                }
            }
            CalendarAgendaSnapshot(hasPermission = true, events = results)
        } catch (_: SecurityException) {
            CalendarAgendaSnapshot(hasPermission = false, events = emptyList())
        } catch (_: Exception) {
            CalendarAgendaSnapshot(hasPermission = true, events = emptyList())
        }
    }
}
