package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.AlarmClock
import android.provider.CalendarContract
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.WidgetRepository
import com.example.model.WidgetLayout
import com.example.model.WidgetSize
import com.example.model.WidgetSpec
import com.example.model.WidgetTapAction
import com.example.model.WidgetTemplates
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

const val ACTION_REFRESH_WIDGETS = "com.aistudio.widgetforge.action.REFRESH_WIDGETS"
const val ACTION_INCREMENT_COUNTER = "com.aistudio.widgetforge.action.INCREMENT_COUNTER"
const val EXTRA_OPEN_WIDGET_ID = "extra_open_widget_id"
const val EXTRA_TARGET_WIDGET_ID = "extra_target_widget_id"

abstract class BaseWidgetForgeProvider(private val targetSize: WidgetSize) : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        appWidgetIds.forEach { appWidgetId ->
            WidgetUpdater.updateSingle(context, appWidgetManager, appWidgetId, targetSize)
        }
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        val repo = WidgetRepository(context)
        appWidgetIds.forEach { repo.unbindAppWidget(it) }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            ACTION_REFRESH_WIDGETS -> WidgetUpdater.refreshAll(context)
            ACTION_INCREMENT_COUNTER -> {
                val widgetId = intent.getLongExtra(EXTRA_TARGET_WIDGET_ID, -1L)
                if (widgetId > 0L) {
                    val pending = goAsync()
                    CoroutineScope(Dispatchers.IO).launch {
                        try {
                            WidgetRepository(context).incrementCounterForWidget(widgetId)
                            WidgetUpdater.refreshAll(context)
                        } finally {
                            pending.finish()
                        }
                    }
                }
            }
        }
    }
}

class WidgetForgeSmallProvider : BaseWidgetForgeProvider(WidgetSize.SMALL)
class WidgetForgeMediumProvider : BaseWidgetForgeProvider(WidgetSize.WIDE)
class WidgetForgeLargeProvider : BaseWidgetForgeProvider(WidgetSize.LARGE)

object WidgetUpdater {

    fun updateSingle(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        fallbackSize: WidgetSize
    ) {
        val repo = WidgetRepository(context)
        val savedId = repo.getBoundWidgetId(appWidgetId)
        val spec = (if (savedId > 0L) repo.getCachedSpec(savedId) else null)
            ?: WidgetTemplates.starterVault.first().spec.copy(size = fallbackSize)

        val bitmap = WidgetBitmapRenderer.render(
            context = context,
            spec = spec,
            sizeOverride = fallbackSize
        )

        val views = RemoteViews(context.packageName, R.layout.widget_forge_host).apply {
            setImageViewBitmap(R.id.widget_canvas_image, bitmap)

            val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            val pendingIntent = if (spec.layout == WidgetLayout.DUAL_COUNTER && savedId > 0L) {
                val incIntent = Intent(context, providerClassFor(fallbackSize)).apply {
                    action = ACTION_INCREMENT_COUNTER
                    putExtra(EXTRA_TARGET_WIDGET_ID, savedId)
                }
                PendingIntent.getBroadcast(context, appWidgetId, incIntent, flags)
            } else {
                val tapIntent = resolveTapIntent(context, savedId, spec)
                PendingIntent.getActivity(context, appWidgetId, tapIntent, flags)
            }
            setOnClickPendingIntent(R.id.widget_root, pendingIntent)
        }
        appWidgetManager.updateAppWidget(appWidgetId, views)
    }

    private fun resolveTapIntent(context: Context, savedId: Long, spec: WidgetSpec): Intent {
        val fallbackEditor = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            if (savedId > 0L) putExtra(EXTRA_OPEN_WIDGET_ID, savedId)
        }
        return when (spec.tapAction) {
            WidgetTapAction.OPEN_EDITOR -> fallbackEditor
            WidgetTapAction.LAUNCH_APP -> {
                val pkg = spec.tapTargetPackage.trim()
                if (pkg.isNotEmpty()) {
                    context.packageManager.getLaunchIntentForPackage(pkg)?.apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    } ?: fallbackEditor
                } else {
                    fallbackEditor
                }
            }
            WidgetTapAction.OPEN_ALARM -> {
                val alarm = Intent(AlarmClock.ACTION_SHOW_ALARMS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                if (alarm.resolveActivity(context.packageManager) != null) alarm else fallbackEditor
            }
            WidgetTapAction.OPEN_CALENDAR -> {
                val cal = Intent(Intent.ACTION_VIEW).apply {
                    data = CalendarContract.CONTENT_URI.buildUpon().appendPath("time").build()
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                if (cal.resolveActivity(context.packageManager) != null) cal else fallbackEditor
            }
        }
    }

    fun refreshAll(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        val pairs = listOf(
            WidgetForgeSmallProvider::class.java to WidgetSize.SMALL,
            WidgetForgeMediumProvider::class.java to WidgetSize.WIDE,
            WidgetForgeLargeProvider::class.java to WidgetSize.LARGE
        )
        pairs.forEach { (clazz, size) ->
            val ids = manager.getAppWidgetIds(ComponentName(context, clazz))
            ids.forEach { id -> updateSingle(context, manager, id, size) }
        }
    }

    fun requestPin(context: Context, savedWidgetId: Long, spec: WidgetSpec): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
        val manager = AppWidgetManager.getInstance(context)
        if (!manager.isRequestPinAppWidgetSupported) return false

        val repo = WidgetRepository(context)
        repo.cacheSpecForWidget(savedWidgetId, spec)

        val provider = ComponentName(context, providerClassFor(spec.size))
        val preview = WidgetBitmapRenderer.render(context, spec, sizeOverride = spec.size)
        val previewViews = RemoteViews(context.packageName, R.layout.widget_forge_host).apply {
            setImageViewBitmap(R.id.widget_canvas_image, preview)
        }
        val extras = android.os.Bundle().apply {
            putParcelable(AppWidgetManager.EXTRA_APPWIDGET_PREVIEW, previewViews)
        }
        return manager.requestPinAppWidget(provider, extras, null)
    }

    private fun providerClassFor(size: WidgetSize): Class<out BaseWidgetForgeProvider> = when (size) {
        WidgetSize.SMALL -> WidgetForgeSmallProvider::class.java
        WidgetSize.LARGE -> WidgetForgeLargeProvider::class.java
        WidgetSize.WIDE, WidgetSize.PILL -> WidgetForgeMediumProvider::class.java
    }
}
