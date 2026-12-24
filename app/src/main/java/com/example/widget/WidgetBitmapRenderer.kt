package com.example.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.media.ArtColorExtractor
import com.example.model.WidgetAlignment
import com.example.model.WidgetFont
import com.example.model.WidgetLayout
import com.example.model.WidgetSize
import com.example.model.WidgetSpec
import com.example.model.WidgetSpecCodec
import com.example.model.WidgetSurface
import com.example.telemetry.DeviceTelemetry
import com.example.telemetry.DeviceTelemetryProvider
import com.example.weather.WeatherCodeMapper
import java.util.Calendar
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

object WidgetBitmapRenderer {

    fun render(
        context: Context,
        spec: WidgetSpec,
        telemetry: DeviceTelemetry = DeviceTelemetryProvider.snapshot(context),
        sizeOverride: WidgetSize = spec.size,
        widthPx: Int = defaultWidthPx(sizeOverride),
        heightPx: Int = defaultHeightPx(sizeOverride)
    ): Bitmap {
        val w = widthPx.coerceIn(280, 1440)
        val h = heightPx.coerceIn(140, 1440)
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val scale = min(w / 420f, h / 220f).coerceIn(0.65f, 2.2f)

        val artPalette = if (spec.artColors && telemetry.media.albumArt != null) {
            ArtColorExtractor.derive(telemetry.media.albumArt)
        } else null

        val bgStart = applyAlpha(artPalette?.bgStart ?: WidgetSpecCodec.parseColorInt(spec.bgStartHex), spec.surfaceOpacity)
        val bgEnd = applyAlpha(artPalette?.bgEnd ?: WidgetSpecCodec.parseColorInt(spec.bgEndHex), spec.surfaceOpacity)
        val accent = artPalette?.accent ?: WidgetSpecCodec.parseColorInt(spec.accentHex, 0xFF22D3EE.toInt())
        val textPrimary = artPalette?.textPrimary ?: WidgetSpecCodec.parseColorInt(spec.textPrimaryHex, 0xFFF8FAFC.toInt())
        val textMuted = artPalette?.textMuted ?: WidgetSpecCodec.parseColorInt(spec.textMutedHex, 0xFF94A3B8.toInt())
        val borderColor = applyAlpha(artPalette?.border ?: WidgetSpecCodec.parseColorInt(spec.borderHex, 0xFF334155.toInt()), 0.55f)

        val radius = spec.cornerRadiusDp * scale * 1.45f
        val rect = RectF(2f, 2f, w - 2f, h - 2f)
        val clipPath = Path().apply { addRoundRect(rect, radius, radius, Path.Direction.CW) }

        canvas.save()
        canvas.clipPath(clipPath)

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        when (spec.surface) {
            WidgetSurface.SOLID -> bgPaint.color = bgStart
            WidgetSurface.GRADIENT, WidgetSurface.GLASS, WidgetSurface.AURORA -> {
                bgPaint.shader = LinearGradient(0f, 0f, w.toFloat(), h.toFloat(), bgStart, bgEnd, Shader.TileMode.CLAMP)
            }
        }
        canvas.drawRect(rect, bgPaint)

        if (spec.surface == WidgetSurface.AURORA || spec.showGlow) {
            val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    w * 0.85f, h * 0.18f, min(w, h) * 0.9f,
                    applyAlpha(accent, if (spec.surface == WidgetSurface.AURORA) 0.34f else 0.18f),
                    Color.TRANSPARENT,
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(rect, glowPaint)
        }
        if (spec.surface == WidgetSurface.GLASS) {
            val sheen = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    0f, 0f, 0f, h * 0.45f,
                    Color.argb(34, 255, 255, 255),
                    Color.TRANSPARENT,
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(rect, sheen)
        }

        val pad = spec.paddingDp * scale * 1.35f
        val contentRect = RectF(pad, pad, w - pad, h - pad)
        val typeface = resolveTypeface(context, spec.font)
        val monoTypeface = ResourcesCompat.getFont(context, R.font.jetbrains_mono) ?: Typeface.MONOSPACE

        val primary = DeviceTelemetryProvider.resolve(spec.primaryBinding, spec, telemetry)
        val secondary = DeviceTelemetryProvider.resolve(spec.secondaryBinding, spec, telemetry)
        val tertiary = DeviceTelemetryProvider.resolve(spec.tertiaryBinding, spec, telemetry)

        val textAlign = when (spec.alignment) {
            WidgetAlignment.START -> Paint.Align.LEFT
            WidgetAlignment.CENTER -> Paint.Align.CENTER
            WidgetAlignment.END -> Paint.Align.RIGHT
        }

        when (spec.layout) {
            WidgetLayout.HERO_CLOCK -> {
                drawTopHeader(canvas, contentRect, spec, accent, textMuted, monoTypeface, scale)
                val heroPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = textPrimary
                    this.typeface = Typeface.create(typeface, Typeface.BOLD)
                    textSize = (if (sizeOverride == WidgetSize.SMALL) 54f else 72f) * scale
                    this.textAlign = textAlign
                }
                val x = alignX(contentRect, spec.alignment)
                canvas.drawText(primary.value, x, contentRect.centerY() + (heroPaint.textSize * 0.30f), heroPaint)

                val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = textMuted
                    this.typeface = typeface
                    textSize = 18f * scale
                    this.textAlign = textAlign
                }
                canvas.drawText("${tertiary.value} · ${secondary.value}", x, contentRect.bottom - 22f * scale, subPaint)
                if (spec.showSecondaryBar) {
                    drawProgressBar(canvas, contentRect.left, contentRect.bottom - 10f * scale, contentRect.width(), 6f * scale, secondary.progress, accent, textMuted)
                }
            }

            WidgetLayout.ANALOG_DUAL -> {
                drawTopHeader(canvas, contentRect, spec, accent, textMuted, monoTypeface, scale)
                val dialR = min(contentRect.height() * 0.36f, contentRect.width() * 0.22f)
                val cx = contentRect.left + dialR + 4f * scale
                val cy = contentRect.centerY() + 10f * scale
                drawAnalogClock(canvas, cx, cy, dialR, telemetry.nowMillis, accent, textPrimary, textMuted, scale)

                val rightLeft = cx + dialR + 22f * scale
                val timePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = textPrimary
                    this.typeface = Typeface.create(typeface, Typeface.BOLD)
                    textSize = 46f * scale
                }
                canvas.drawText(primary.value, rightLeft, cy + 4f * scale, timePaint)
                val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = textMuted
                    this.typeface = monoTypeface
                    textSize = 15f * scale
                }
                canvas.drawText("${secondary.label}: ${secondary.value}", rightLeft, cy + 32f * scale, subPaint)
            }

            WidgetLayout.BENTO_STATS -> {
                drawTopHeader(canvas, contentRect, spec, accent, textMuted, monoTypeface, scale)
                val topY = contentRect.top + 38f * scale
                val gap = 12f * scale
                val tileW = (contentRect.width() - gap * 2f) / 3f
                val stats = listOf(primary, secondary, tertiary)
                val tags = listOf(spec.primaryBinding.shortTag, spec.secondaryBinding.shortTag, spec.tertiaryBinding.shortTag)
                stats.forEachIndexed { idx, stat ->
                    val left = contentRect.left + idx * (tileW + gap)
                    val tileRect = RectF(left, topY, left + tileW, contentRect.bottom)
                    val tilePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = applyAlpha(textPrimary, 0.08f) }
                    canvas.drawRoundRect(tileRect, 16f * scale, 16f * scale, tilePaint)
                    val tagPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = accent
                        this.typeface = monoTypeface
                        textSize = 13f * scale
                    }
                    canvas.drawText(tags[idx], left + 12f * scale, topY + 24f * scale, tagPaint)
                    val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = textPrimary
                        this.typeface = Typeface.create(typeface, Typeface.BOLD)
                        textSize = 28f * scale
                    }
                    canvas.drawText(stat.value, left + 12f * scale, tileRect.centerY() + 14f * scale, valPaint)
                    drawProgressBar(canvas, left + 12f * scale, tileRect.bottom - 18f * scale, tileW - 24f * scale, 6f * scale, stat.progress, accent, textMuted)
                }
            }

            WidgetLayout.PROGRESS_RING -> {
                val r = min(contentRect.width(), contentRect.height()) * 0.37f
                val cx = contentRect.centerX()
                val cy = contentRect.centerY() + 4f * scale
                val stroke = 12f * scale
                val ringRect = RectF(cx - r, cy - r, cx + r, cy + r)
                val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = applyAlpha(textMuted, 0.25f)
                    style = Paint.Style.STROKE
                    strokeWidth = stroke
                    strokeCap = Paint.Cap.ROUND
                }
                canvas.drawArc(ringRect, 0f, 360f, false, trackPaint)
                val arcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = accent
                    style = Paint.Style.STROKE
                    strokeWidth = stroke
                    strokeCap = Paint.Cap.ROUND
                }
                canvas.drawArc(ringRect, -90f, 360f * primary.progress, false, arcPaint)
                val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = textPrimary
                    this.typeface = Typeface.create(typeface, Typeface.BOLD)
                    textSize = 36f * scale
                    this.textAlign = Paint.Align.CENTER
                }
                canvas.drawText(primary.value, cx, cy + 10f * scale, valPaint)
                val lblPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = textMuted
                    this.typeface = monoTypeface
                    textSize = 13f * scale
                    this.textAlign = Paint.Align.CENTER
                }
                canvas.drawText(spec.title.uppercase(), cx, cy + 32f * scale, lblPaint)
            }

            WidgetLayout.EDITORIAL_QUOTE -> {
                drawTopHeader(canvas, contentRect, spec, accent, textMuted, monoTypeface, scale)
                val quotePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = textPrimary
                    this.typeface = Typeface.create(typeface, Typeface.ITALIC)
                    textSize = 23f * scale
                }
                drawWrappedText(canvas, "“${spec.noteBody}”", contentRect.left, contentRect.top + 62f * scale, contentRect.width(), 30f * scale, 4, quotePaint)
                val footPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = accent
                    this.typeface = monoTypeface
                    textSize = 13f * scale
                }
                canvas.drawText("${primary.value}  ·  ${spec.subtitle}", contentRect.left, contentRect.bottom - 4f * scale, footPaint)
            }

            WidgetLayout.LIST_AGENDA -> {
                drawTopHeader(canvas, contentRect, spec, accent, textMuted, monoTypeface, scale)
                var y = contentRect.top + 56f * scale
                val itemPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = textPrimary
                    this.typeface = typeface
                    textSize = 19f * scale
                }
                val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent }
                val step = ((contentRect.bottom - y) / spec.listItems.size.coerceAtLeast(1)).coerceAtLeast(28f * scale)
                spec.listItems.take(5).forEach { line ->
                    canvas.drawCircle(contentRect.left + 6f * scale, y - 6f * scale, 4.5f * scale, dotPaint)
                    canvas.drawText(line, contentRect.left + 20f * scale, y, itemPaint)
                    y += step
                }
            }

            WidgetLayout.COUNTDOWN_BEACON -> {
                drawTopHeader(canvas, contentRect, spec, accent, textMuted, monoTypeface, scale)
                val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = textPrimary
                    this.typeface = Typeface.create(typeface, Typeface.BOLD)
                    textSize = 62f * scale
                }
                canvas.drawText(primary.value, contentRect.left, contentRect.centerY() + 20f * scale, valPaint)
                val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = textMuted
                    this.typeface = typeface
                    textSize = 17f * scale
                }
                canvas.drawText(primary.label, contentRect.left, contentRect.bottom - 24f * scale, subPaint)
                if (spec.showSecondaryBar) {
                    drawProgressBar(canvas, contentRect.left, contentRect.bottom - 8f * scale, contentRect.width(), 6f * scale, primary.progress, accent, textMuted)
                }
            }

            WidgetLayout.DUAL_COUNTER -> {
                drawTopHeader(canvas, contentRect, spec, accent, textMuted, monoTypeface, scale)
                val numPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = textPrimary
                    this.typeface = Typeface.create(typeface, Typeface.BOLD)
                    textSize = 64f * scale
                }
                canvas.drawText("${spec.counterValue}", contentRect.left, contentRect.centerY() + 22f * scale, numPaint)
                val goalPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = textMuted
                    this.typeface = monoTypeface
                    textSize = 15f * scale
                }
                canvas.drawText("GOAL ${spec.counterGoal} · TAP +1", contentRect.left, contentRect.bottom - 22f * scale, goalPaint)
                drawProgressBar(
                    canvas,
                    contentRect.left,
                    contentRect.bottom - 8f * scale,
                    contentRect.width(),
                    6f * scale,
                    (spec.counterValue.toFloat() / spec.counterGoal.coerceAtLeast(1)).coerceIn(0f, 1f),
                    accent,
                    textMuted
                )
            }

            WidgetLayout.SPARKLINE_METRIC -> {
                drawTopHeader(canvas, contentRect, spec, accent, textMuted, monoTypeface, scale)
                val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = textPrimary
                    this.typeface = Typeface.create(typeface, Typeface.BOLD)
                    textSize = 42f * scale
                }
                canvas.drawText(primary.value, contentRect.left, contentRect.top + 86f * scale, valPaint)
                val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = textMuted
                    this.typeface = monoTypeface
                    textSize = 15f * scale
                }
                val history = telemetry.batteryHistory
                val caption = if (history.size >= 2) "Battery history · ${history.size} pts" else "Collecting battery history…"
                canvas.drawText(caption, contentRect.left, contentRect.top + 112f * scale, subPaint)
                if (history.size >= 2) {
                    drawRealSparkline(
                        canvas,
                        RectF(contentRect.left, contentRect.bottom - 52f * scale, contentRect.right, contentRect.bottom - 4f * scale),
                        history,
                        accent
                    )
                } else {
                    drawProgressBar(canvas, contentRect.left, contentRect.bottom - 14f * scale, contentRect.width(), 6f * scale, telemetry.batteryPercent / 100f, accent, textMuted)
                }
            }

            WidgetLayout.MINIMAL_PILL -> {
                val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = textPrimary
                    this.typeface = Typeface.create(typeface, Typeface.BOLD)
                    textSize = 36f * scale
                }
                canvas.drawText(primary.value, contentRect.left, contentRect.centerY() + 12f * scale, valPaint)
                val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent }
                val rightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = textMuted
                    this.typeface = monoTypeface
                    textSize = 20f * scale
                    this.textAlign = Paint.Align.RIGHT
                }
                canvas.drawCircle(contentRect.right - 96f * scale, contentRect.centerY(), 5f * scale, dotPaint)
                canvas.drawText(secondary.value, contentRect.right, contentRect.centerY() + 8f * scale, rightPaint)
            }

            WidgetLayout.NOW_PLAYING_CARD, WidgetLayout.NOW_PLAYING_MINI -> {
                drawTopHeader(canvas, contentRect, spec, accent, textMuted, monoTypeface, scale)
                val media = telemetry.media
                val titleText = when {
                    !media.hasAccess -> "Media access off"
                    !media.isActive -> "No media playing"
                    else -> media.title
                }
                val artistText = when {
                    !media.hasAccess -> "Grant access in Visual editor"
                    !media.isActive -> "Start music to show track & art"
                    else -> media.artist.ifBlank { if (media.isPlaying) "Playing" else "Paused" }
                }
                val isMini = spec.layout == WidgetLayout.NOW_PLAYING_MINI
                val artSide = if (isMini) min(contentRect.height() * 0.56f, 72f * scale) else min(contentRect.height() * 0.52f, 112f * scale)
                val artRect = RectF(contentRect.left, contentRect.centerY() - artSide / 2f + 10f * scale, contentRect.left + artSide, contentRect.centerY() + artSide / 2f + 10f * scale)

                val artBitmap = media.albumArt
                if (artBitmap != null) {
                    val artClip = Path().apply { addRoundRect(artRect, 14f * scale, 14f * scale, Path.Direction.CW) }
                    canvas.save()
                    canvas.clipPath(artClip)
                    canvas.drawBitmap(artBitmap, null, artRect, Paint(Paint.ANTI_ALIAS_FLAG))
                    canvas.restore()
                } else {
                    val phPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = applyAlpha(accent, 0.22f) }
                    canvas.drawRoundRect(artRect, 14f * scale, 14f * scale, phPaint)
                }

                val textLeft = artRect.right + 16f * scale
                val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = textPrimary
                    this.typeface = Typeface.create(typeface, Typeface.BOLD)
                    textSize = (if (isMini) 24f else 28f) * scale
                }
                val artistPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = textMuted
                    this.typeface = typeface
                    textSize = 16f * scale
                }
                drawWrappedText(canvas, titleText, textLeft, artRect.centerY() - 2f * scale, (contentRect.right - textLeft).coerceAtLeast(40f), 28f * scale, 1, titlePaint)
                drawWrappedText(canvas, artistText, textLeft, artRect.centerY() + 26f * scale, (contentRect.right - textLeft).coerceAtLeast(40f), 22f * scale, 1, artistPaint)
            }

            WidgetLayout.CALENDAR_AGENDA -> {
                drawTopHeader(canvas, contentRect, spec, accent, textMuted, monoTypeface, scale)
                val cal = telemetry.calendar
                var y = contentRect.top + 56f * scale
                val lines = when {
                    !cal.hasPermission -> listOf("Calendar permission needed", "Open widget in app to grant READ_CALENDAR")
                    cal.events.isEmpty() -> listOf("No upcoming events", "Next 7 days are clear")
                    else -> cal.events.take(5)
                }
                val itemPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = textPrimary
                    this.typeface = typeface
                    textSize = 18f * scale
                }
                val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent }
                val step = ((contentRect.bottom - y) / lines.size.coerceAtLeast(1)).coerceAtLeast(28f * scale)
                lines.forEach { line ->
                    canvas.drawCircle(contentRect.left + 6f * scale, y - 6f * scale, 4.5f * scale, dotPaint)
                    drawWrappedText(canvas, line, contentRect.left + 20f * scale, y, (contentRect.right - contentRect.left - 24f * scale).coerceAtLeast(40f), 22f * scale, 1, itemPaint)
                    y += step
                }
            }

            WidgetLayout.WEATHER_CURRENT -> {
                drawTopHeader(canvas, contentRect, spec, accent, textMuted, monoTypeface, scale)
                val weather = DeviceTelemetryProvider.resolveWeather(spec, telemetry)
                if (weather == null) {
                    val emptyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = textPrimary
                        this.typeface = Typeface.create(typeface, Typeface.BOLD)
                        textSize = 40f * scale
                        this.textAlign = textAlign
                    }
                    val x = alignX(contentRect, spec.alignment)
                    canvas.drawText("No data", x, contentRect.centerY() + 10f * scale, emptyPaint)
                    val hintPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = textMuted
                        this.typeface = monoTypeface
                        textSize = 14f * scale
                        this.textAlign = textAlign
                    }
                    val hint = if (spec.weatherHasCity) "Waiting for ${spec.weatherCity}" else "Pick a city in Visual editor"
                    canvas.drawText(hint, x, contentRect.bottom - 14f * scale, hintPaint)
                } else {
                    val tempStr = WeatherCodeMapper.formatTemp(weather.temperatureC, spec.weatherUseFahrenheit)
                    val symbol = WeatherCodeMapper.shortSymbol(weather.weatherCode, weather.isDay)
                    val tempPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = textPrimary
                        this.typeface = Typeface.create(typeface, Typeface.BOLD)
                        textSize = (if (sizeOverride == WidgetSize.SMALL) 50f else if (sizeOverride == WidgetSize.PILL) 34f else 62f) * scale
                    }
                    val heroY = if (sizeOverride == WidgetSize.PILL) contentRect.centerY() + 18f * scale else contentRect.centerY() + 14f * scale
                    canvas.drawText("$symbol $tempStr", contentRect.left, heroY, tempPaint)

                    val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = textMuted
                        this.typeface = typeface
                        textSize = 17f * scale
                    }
                    val cityLabel = weather.cityName.ifBlank { spec.weatherCity }
                    if (sizeOverride == WidgetSize.PILL) {
                        metaPaint.textAlign = Paint.Align.RIGHT
                        canvas.drawText("$cityLabel · ${weather.updatedText}", contentRect.right, contentRect.centerY() + 12f * scale, metaPaint)
                    } else {
                        canvas.drawText("${weather.conditionLabel} · $cityLabel", contentRect.left, contentRect.bottom - 34f * scale, metaPaint)
                        val footPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = accent
                            this.typeface = monoTypeface
                            textSize = 13f * scale
                        }
                        val windStr = WeatherCodeMapper.formatWind(weather.windKmh, spec.weatherUseFahrenheit)
                        canvas.drawText("${weather.humidityPercent}% HUM · $windStr · ${weather.updatedText}", contentRect.left, contentRect.bottom - 10f * scale, footPaint)
                    }
                }
            }

            WidgetLayout.WEATHER_HOURLY -> {
                drawTopHeader(canvas, contentRect, spec, accent, textMuted, monoTypeface, scale)
                val weather = DeviceTelemetryProvider.resolveWeather(spec, telemetry)
                if (weather == null || weather.hourly.isEmpty()) {
                    val emptyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = textPrimary
                        this.typeface = Typeface.create(typeface, Typeface.BOLD)
                        textSize = 36f * scale
                        this.textAlign = Paint.Align.CENTER
                    }
                    canvas.drawText("No data", contentRect.centerX(), contentRect.centerY() + 8f * scale, emptyPaint)
                    val hintPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = textMuted
                        this.typeface = monoTypeface
                        textSize = 13f * scale
                        this.textAlign = Paint.Align.CENTER
                    }
                    canvas.drawText(if (spec.weatherHasCity) "Waiting for ${spec.weatherCity}" else "Pick a city in Visual editor", contentRect.centerX(), contentRect.bottom - 12f * scale, hintPaint)
                } else {
                    val cols = weather.hourly.take(6)
                    val colW = contentRect.width() / cols.size.coerceAtLeast(1)
                    val topY = contentRect.top + 48f * scale
                    val footY = contentRect.bottom - 8f * scale
                    cols.forEachIndexed { idx, pt ->
                        val cx = contentRect.left + idx * colW + colW / 2f
                        val hrPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = if (idx == 0) accent else textMuted
                            this.typeface = monoTypeface
                            textSize = 14f * scale
                            this.textAlign = Paint.Align.CENTER
                        }
                        canvas.drawText(pt.hourLabel, cx, topY + 12f * scale, hrPaint)
                        val iconPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = accent
                            textSize = 24f * scale
                            this.textAlign = Paint.Align.CENTER
                        }
                        canvas.drawText(WeatherCodeMapper.shortSymbol(pt.weatherCode), cx, contentRect.centerY() + 14f * scale, iconPaint)
                        val tPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = textPrimary
                            this.typeface = Typeface.create(typeface, Typeface.BOLD)
                            textSize = 22f * scale
                            this.textAlign = Paint.Align.CENTER
                        }
                        canvas.drawText(WeatherCodeMapper.formatTempShort(pt.tempC, spec.weatherUseFahrenheit), cx, footY - 26f * scale, tPaint)
                    }
                    val footPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = textMuted
                        this.typeface = monoTypeface
                        textSize = 12f * scale
                    }
                    canvas.drawText("${weather.cityName} · ${weather.updatedText}", contentRect.left, footY, footPaint)
                }
            }

            WidgetLayout.WEATHER_DAILY -> {
                drawTopHeader(canvas, contentRect, spec, accent, textMuted, monoTypeface, scale)
                val weather = DeviceTelemetryProvider.resolveWeather(spec, telemetry)
                if (weather == null || weather.daily.isEmpty()) {
                    val emptyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = textPrimary
                        this.typeface = Typeface.create(typeface, Typeface.BOLD)
                        textSize = 36f * scale
                        this.textAlign = Paint.Align.CENTER
                    }
                    canvas.drawText("No data", contentRect.centerX(), contentRect.centerY() + 8f * scale, emptyPaint)
                    val hintPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = textMuted
                        this.typeface = monoTypeface
                        textSize = 13f * scale
                        this.textAlign = Paint.Align.CENTER
                    }
                    canvas.drawText(if (spec.weatherHasCity) "Waiting for ${spec.weatherCity}" else "Pick a city in Visual editor", contentRect.centerX(), contentRect.bottom - 12f * scale, hintPaint)
                } else {
                    val rows = weather.daily.take(5)
                    val startY = contentRect.top + 48f * scale
                    val footY = contentRect.bottom - 6f * scale
                    val step = ((footY - 22f * scale - startY) / rows.size.coerceAtLeast(1)).coerceAtLeast(24f * scale)
                    val globalMin = rows.minOf { it.minTempC }
                    val globalMax = rows.maxOf { it.maxTempC }
                    val span = (globalMax - globalMin).coerceAtLeast(1.0)
                    rows.forEachIndexed { idx, day ->
                        val y = startY + idx * step + 14f * scale
                        val dayPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = if (idx == 0) accent else textPrimary
                            this.typeface = typeface
                            textSize = 17f * scale
                        }
                        canvas.drawText("${day.dayLabel}  ${WeatherCodeMapper.shortSymbol(day.weatherCode)}", contentRect.left, y, dayPaint)

                        val loStr = WeatherCodeMapper.formatTempShort(day.minTempC, spec.weatherUseFahrenheit)
                        val hiStr = WeatherCodeMapper.formatTempShort(day.maxTempC, spec.weatherUseFahrenheit)
                        val hiPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = textPrimary
                            this.typeface = monoTypeface
                            textSize = 15f * scale
                            this.textAlign = Paint.Align.RIGHT
                        }
                        canvas.drawText(hiStr, contentRect.right, y, hiPaint)

                        val barRight = contentRect.right - 46f * scale
                        val barLeft = contentRect.left + contentRect.width() * 0.44f
                        val barW = (barRight - barLeft).coerceAtLeast(36f * scale)
                        val loPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = textMuted
                            this.typeface = monoTypeface
                            textSize = 14f * scale
                            this.textAlign = Paint.Align.RIGHT
                        }
                        canvas.drawText(loStr, barLeft - 8f * scale, y, loPaint)
                        val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = applyAlpha(textMuted, 0.25f) }
                        val barTop = y - 8f * scale
                        val barH = 6f * scale
                        canvas.drawRoundRect(RectF(barLeft, barTop, barRight, barTop + barH), barH / 2f, barH / 2f, trackPaint)
                        val startFrac = ((day.minTempC - globalMin) / span).toFloat().coerceIn(0f, 0.9f)
                        val endFrac = ((day.maxTempC - globalMin) / span).toFloat().coerceIn(startFrac + 0.1f, 1f)
                        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent }
                        canvas.drawRoundRect(RectF(barLeft + barW * startFrac, barTop, barLeft + barW * endFrac, barTop + barH), barH / 2f, barH / 2f, fillPaint)
                    }
                    val footPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = textMuted
                        this.typeface = monoTypeface
                        textSize = 12f * scale
                    }
                    canvas.drawText("${weather.cityName} · ${weather.updatedText}", contentRect.left, footY, footPaint)
                }
            }
        }

        canvas.restore()

        if (spec.borderWidthDp > 0.1f) {
            val strokePx = spec.borderWidthDp * scale * 1.4f
            val borderRect = RectF(strokePx / 2f + 2f, strokePx / 2f + 2f, w - strokePx / 2f - 2f, h - strokePx / 2f - 2f)
            val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = borderColor
                style = Paint.Style.STROKE
                strokeWidth = strokePx
            }
            canvas.drawRoundRect(borderRect, radius, radius, borderPaint)
        }

        return bmp
    }

    private fun drawTopHeader(
        canvas: Canvas,
        bounds: RectF,
        spec: WidgetSpec,
        accent: Int,
        textMuted: Int,
        mono: Typeface,
        scale: Float
    ) {
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textMuted
            typeface = mono
            textSize = 15f * scale
        }
        canvas.drawText(spec.title.uppercase(), bounds.left, bounds.top + 16f * scale, titlePaint)

        if (spec.showBadge && spec.badgeText.isNotBlank()) {
            val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accent
                typeface = Typeface.create(mono, Typeface.BOLD)
                textSize = 12f * scale
                textAlign = Paint.Align.CENTER
            }
            val bw = badgePaint.measureText(spec.badgeText) + 18f * scale
            val bh = 22f * scale
            val badgeRect = RectF(bounds.right - bw, bounds.top, bounds.right, bounds.top + bh)
            val pillBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = applyAlpha(accent, 0.20f) }
            canvas.drawRoundRect(badgeRect, bh / 2f, bh / 2f, pillBg)
            canvas.drawText(spec.badgeText.uppercase(), badgeRect.centerX(), badgeRect.centerY() + 4.5f * scale, badgePaint)
        }
    }

    private fun drawProgressBar(
        canvas: Canvas,
        left: Float,
        top: Float,
        width: Float,
        height: Float,
        progress: Float,
        accent: Int,
        muted: Int
    ) {
        val r = height / 2f
        val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = applyAlpha(muted, 0.28f) }
        canvas.drawRoundRect(RectF(left, top, left + width, top + height), r, r, trackPaint)
        val fillW = (width * progress.coerceIn(0.04f, 1f))
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent }
        canvas.drawRoundRect(RectF(left, top, left + fillW, top + height), r, r, fillPaint)
    }

    private fun drawAnalogClock(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        radius: Float,
        nowMillis: Long,
        accent: Int,
        textPrimary: Int,
        textMuted: Int,
        scale: Float
    ) {
        val dialPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = applyAlpha(textPrimary, 0.08f) }
        canvas.drawCircle(cx, cy, radius, dialPaint)
        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = applyAlpha(textMuted, 0.45f)
            style = Paint.Style.STROKE
            strokeWidth = 2.5f * scale
        }
        canvas.drawCircle(cx, cy, radius, ringPaint)

        for (i in 0 until 12) {
            val angle = Math.toRadians((i * 30 - 90).toDouble())
            val startR = radius * 0.78f
            val endR = radius * 0.90f
            val tickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (i % 3 == 0) accent else applyAlpha(textMuted, 0.5f)
                strokeWidth = if (i % 3 == 0) 2.5f * scale else 1.5f * scale
                strokeCap = Paint.Cap.ROUND
            }
            canvas.drawLine(
                cx + (cos(angle) * startR).toFloat(),
                cy + (sin(angle) * startR).toFloat(),
                cx + (cos(angle) * endR).toFloat(),
                cy + (sin(angle) * endR).toFloat(),
                tickPaint
            )
        }

        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val hour = cal.get(Calendar.HOUR) + cal.get(Calendar.MINUTE) / 60f
        val minute = cal.get(Calendar.MINUTE) + cal.get(Calendar.SECOND) / 60f
        drawHand(canvas, cx, cy, hour * 30f - 90f, radius * 0.50f, 4.5f * scale, textPrimary)
        drawHand(canvas, cx, cy, minute * 6f - 90f, radius * 0.72f, 3.0f * scale, accent)
        val centerDot = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent }
        canvas.drawCircle(cx, cy, 4f * scale, centerDot)
    }

    private fun drawHand(canvas: Canvas, cx: Float, cy: Float, degrees: Float, len: Float, stroke: Float, color: Int) {
        val rad = Math.toRadians(degrees.toDouble())
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            strokeWidth = stroke
            strokeCap = Paint.Cap.ROUND
        }
        canvas.drawLine(cx, cy, cx + (cos(rad) * len).toFloat(), cy + (sin(rad) * len).toFloat(), p)
    }

    private fun drawRealSparkline(canvas: Canvas, rect: RectF, samples: List<Int>, accent: Int) {
        val minVal = (samples.minOrNull() ?: 0).toFloat()
        val maxVal = (samples.maxOrNull() ?: 100).toFloat()
        val span = (maxVal - minVal).coerceAtLeast(10f)
        val stepX = rect.width() / (samples.size - 1).coerceAtLeast(1)
        val path = Path()
        val fill = Path()
        samples.forEachIndexed { idx, pct ->
            val x = rect.left + idx * stepX
            val norm = ((pct - minVal) / span).coerceIn(0f, 1f)
            val y = rect.bottom - (norm * rect.height())
            if (idx == 0) {
                path.moveTo(x, y)
                fill.moveTo(x, rect.bottom)
                fill.lineTo(x, y)
            } else {
                path.lineTo(x, y)
                fill.lineTo(x, y)
            }
        }
        fill.lineTo(rect.right, rect.bottom)
        fill.close()
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, rect.top, 0f, rect.bottom, applyAlpha(accent, 0.36f), Color.TRANSPARENT, Shader.TileMode.CLAMP)
        }
        canvas.drawPath(fill, fillPaint)
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            style = Paint.Style.STROKE
            strokeWidth = 3.5f
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        canvas.drawPath(path, linePaint)
    }

    private fun drawWrappedText(
        canvas: Canvas,
        text: String,
        x: Float,
        startY: Float,
        maxWidth: Float,
        lineHeight: Float,
        maxLines: Int,
        paint: Paint
    ) {
        val words = text.split(" ")
        var line = ""
        var y = startY
        var linesDrawn = 0
        for (word in words) {
            val test = if (line.isEmpty()) word else "$line $word"
            if (paint.measureText(test) <= maxWidth) {
                line = test
            } else {
                canvas.drawText(line.ifEmpty { word.take(24) }, x, y, paint)
                linesDrawn++
                if (linesDrawn >= maxLines) return
                y += lineHeight
                line = word
            }
        }
        if (line.isNotEmpty() && linesDrawn < maxLines) {
            canvas.drawText(line, x, y, paint)
        }
    }

    private fun resolveTypeface(context: Context, font: WidgetFont): Typeface {
        val resId = when (font) {
            WidgetFont.SPACE_GROTESK -> R.font.space_grotesk
            WidgetFont.OUTFIT -> R.font.outfit
            WidgetFont.PLUS_JAKARTA -> R.font.plus_jakarta_sans
            WidgetFont.PLAYFAIR -> R.font.playfair_display
            WidgetFont.JETBRAINS_MONO -> R.font.jetbrains_mono
        }
        return ResourcesCompat.getFont(context, resId) ?: Typeface.SANS_SERIF
    }

    private fun alignX(rect: RectF, alignment: WidgetAlignment): Float = when (alignment) {
        WidgetAlignment.START -> rect.left
        WidgetAlignment.CENTER -> rect.centerX()
        WidgetAlignment.END -> rect.right
    }

    private fun applyAlpha(color: Int, alpha: Float): Int {
        val a = (alpha.coerceIn(0f, 1f) * 255).toInt()
        return Color.argb(a, Color.red(color), Color.green(color), Color.blue(color))
    }

    fun defaultWidthPx(size: WidgetSize): Int = when (size) {
        WidgetSize.SMALL -> 520
        WidgetSize.WIDE -> 860
        WidgetSize.LARGE -> 860
        WidgetSize.PILL -> 860
    }

    fun defaultHeightPx(size: WidgetSize): Int = when (size) {
        WidgetSize.SMALL -> 520
        WidgetSize.WIDE -> 420
        WidgetSize.LARGE -> 820
        WidgetSize.PILL -> 240
    }
}
