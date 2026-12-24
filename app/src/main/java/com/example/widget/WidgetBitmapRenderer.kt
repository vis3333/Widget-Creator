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
import com.example.model.WidgetAlignment
import com.example.model.WidgetFont
import com.example.model.WidgetLayout
import com.example.model.WidgetSize
import com.example.model.WidgetSpec
import com.example.model.WidgetSpecCodec
import com.example.model.WidgetSurface
import com.example.telemetry.DeviceTelemetry
import com.example.telemetry.DeviceTelemetryProvider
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

        val bgStart = applyAlpha(WidgetSpecCodec.parseColorInt(spec.bgStartHex), spec.surfaceOpacity)
        val bgEnd = applyAlpha(WidgetSpecCodec.parseColorInt(spec.bgEndHex), spec.surfaceOpacity)
        val accent = WidgetSpecCodec.parseColorInt(spec.accentHex, 0xFF22D3EE.toInt())
        val textPrimary = WidgetSpecCodec.parseColorInt(spec.textPrimaryHex, 0xFFF8FAFC.toInt())
        val textMuted = WidgetSpecCodec.parseColorInt(spec.textMutedHex, 0xFF94A3B8.toInt())
        val borderColor = applyAlpha(WidgetSpecCodec.parseColorInt(spec.borderHex, 0xFF334155.toInt()), 0.55f)

        val radius = spec.cornerRadiusDp * scale * 1.45f
        val rect = RectF(2f, 2f, w - 2f, h - 2f)
        val clipPath = Path().apply { addRoundRect(rect, radius, radius, Path.Direction.CW) }

        canvas.save()
        canvas.clipPath(clipPath)

        // Surface fill
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        when (spec.surface) {
            WidgetSurface.SOLID -> bgPaint.color = bgStart
            WidgetSurface.GRADIENT, WidgetSurface.GLASS, WidgetSurface.AURORA -> {
                bgPaint.shader = LinearGradient(0f, 0f, w.toFloat(), h.toFloat(), bgStart, bgEnd, Shader.TileMode.CLAMP)
            }
        }
        canvas.drawRect(rect, bgPaint)

        // Aurora mesh blobs or subtle glow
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
                    val tilePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = applyAlpha(textPrimary, 0.08f)
                    }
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
                canvas.drawText(primary.label, contentRect.left, contentRect.top + 112f * scale, subPaint)
                drawSparkline(
                    canvas,
                    RectF(contentRect.left, contentRect.bottom - 52f * scale, contentRect.right, contentRect.bottom - 4f * scale),
                    accent
                )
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
        }

        canvas.restore()

        // Crisp border stroke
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
        val dialPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = applyAlpha(textPrimary, 0.08f)
        }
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

    private fun drawSparkline(canvas: Canvas, rect: RectF, accent: Int) {
        val samples = listOf(0.28f, 0.42f, 0.36f, 0.61f, 0.54f, 0.78f, 0.68f, 0.86f, 0.72f, 0.92f)
        val stepX = rect.width() / (samples.size - 1)
        val path = Path()
        val fill = Path()
        samples.forEachIndexed { idx, v ->
            val x = rect.left + idx * stepX
            val y = rect.bottom - (v * rect.height())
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
                canvas.drawText(line, x, y, paint)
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
