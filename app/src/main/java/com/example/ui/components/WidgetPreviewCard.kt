package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.WidgetAlignment
import com.example.model.WidgetFont
import com.example.model.WidgetLayout
import com.example.model.WidgetSize
import com.example.model.WidgetSpec
import com.example.model.WidgetSpecCodec
import com.example.model.WidgetSurface
import com.example.telemetry.DeviceTelemetry
import com.example.telemetry.DeviceTelemetryProvider
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.OutfitFamily
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.PlusJakartaSansFamily
import com.example.ui.theme.SpaceGroteskFamily
import java.util.Calendar
import kotlin.math.cos
import kotlin.math.sin

fun widgetFontFamily(font: WidgetFont): FontFamily = when (font) {
    WidgetFont.SPACE_GROTESK -> SpaceGroteskFamily
    WidgetFont.OUTFIT -> OutfitFamily
    WidgetFont.PLUS_JAKARTA -> PlusJakartaSansFamily
    WidgetFont.PLAYFAIR -> PlayfairDisplayFamily
    WidgetFont.JETBRAINS_MONO -> JetBrainsMonoFamily
}

fun hexToColor(hex: String, fallback: Color = Color(0xFF101827)): Color {
    return try {
        Color(WidgetSpecCodec.parseColorInt(hex, fallback.hashCode()))
    } catch (_: Exception) {
        fallback
    }
}

@Composable
fun WidgetPreviewCard(
    spec: WidgetSpec,
    telemetry: DeviceTelemetry,
    modifier: Modifier = Modifier,
    sizeOverride: WidgetSize = spec.size,
    tiltX: Float = 0f,
    tiltY: Float = 0f,
    enforceAspectRatio: Boolean = true,
    onCounterIncrement: (() -> Unit)? = null,
    onClick: (() -> Unit)? = null
) {
    val rotX by animateFloatAsState(
        targetValue = if (spec.enableMotionTilt) (tiltY * 7f).coerceIn(-9f, 9f) else 0f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 220f),
        label = "tiltX"
    )
    val rotY by animateFloatAsState(
        targetValue = if (spec.enableMotionTilt) (tiltX * 7f).coerceIn(-9f, 9f) else 0f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 220f),
        label = "tiltY"
    )

    val bgStart = hexToColor(spec.bgStartHex, Color(0xFF101827)).copy(alpha = spec.surfaceOpacity.coerceIn(0.25f, 1f))
    val bgEnd = hexToColor(spec.bgEndHex, Color(0xFF1D2A44)).copy(alpha = spec.surfaceOpacity.coerceIn(0.25f, 1f))
    val accent = hexToColor(spec.accentHex, Color(0xFF22D3EE))
    val textPrimary = hexToColor(spec.textPrimaryHex, Color(0xFFF8FAFC))
    val textMuted = hexToColor(spec.textMutedHex, Color(0xFF94A3B8))
    val borderCol = hexToColor(spec.borderHex, Color(0xFF334155)).copy(alpha = 0.58f)
    val shape = RoundedCornerShape(spec.cornerRadiusDp.dp)
    val fontFamily = widgetFontFamily(spec.font)

    val primary = DeviceTelemetryProvider.resolve(spec.primaryBinding, spec, telemetry)
    val secondary = DeviceTelemetryProvider.resolve(spec.secondaryBinding, spec, telemetry)
    val tertiary = DeviceTelemetryProvider.resolve(spec.tertiaryBinding, spec, telemetry)

    val hAlign = when (spec.alignment) {
        WidgetAlignment.START -> Alignment.Start
        WidgetAlignment.CENTER -> Alignment.CenterHorizontally
        WidgetAlignment.END -> Alignment.End
    }
    val txtAlign = when (spec.alignment) {
        WidgetAlignment.START -> TextAlign.Start
        WidgetAlignment.CENTER -> TextAlign.Center
        WidgetAlignment.END -> TextAlign.End
    }

    val sizedModifier = if (enforceAspectRatio) {
        modifier.aspectRatio(sizeOverride.aspectRatio.coerceIn(0.95f, 3.8f))
    } else {
        modifier
    }

    val clickableModifier = if (onClick != null) {
        Modifier.clickable(onClick = onClick)
    } else if (spec.layout == WidgetLayout.DUAL_COUNTER && onCounterIncrement != null) {
        Modifier.clickable(onClick = onCounterIncrement)
    } else {
        Modifier
    }

    Box(
        modifier = sizedModifier
            .graphicsLayer {
                rotationX = rotX
                rotationY = rotY
                cameraDistance = 12f * density
            }
            .clip(shape)
            .drawBehind {
                when (spec.surface) {
                    WidgetSurface.SOLID -> drawRect(color = bgStart)
                    WidgetSurface.GRADIENT, WidgetSurface.GLASS, WidgetSurface.AURORA -> {
                        drawRect(
                            brush = Brush.linearGradient(
                                colors = listOf(bgStart, bgEnd),
                                start = Offset.Zero,
                                end = Offset(size.width, size.height)
                            )
                        )
                    }
                }
                if (spec.surface == WidgetSurface.AURORA || spec.showGlow) {
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                accent.copy(alpha = if (spec.surface == WidgetSurface.AURORA) 0.34f else 0.19f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.85f, size.height * 0.18f),
                            radius = size.maxDimension * 0.82f
                        )
                    )
                }
                if (spec.surface == WidgetSurface.GLASS) {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.White.copy(alpha = 0.14f), Color.Transparent),
                            endY = size.height * 0.45f
                        )
                    )
                }
            }
            .then(
                if (spec.borderWidthDp > 0.1f) {
                    Modifier.border(spec.borderWidthDp.dp, borderCol, shape)
                } else Modifier
            )
            .then(clickableModifier)
            .padding(spec.paddingDp.dp)
            .semantics { contentDescription = "Widget preview: ${spec.title}" }
            .testTag("widget_preview_card")
    ) {
        when (spec.layout) {
            WidgetLayout.HERO_CLOCK -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = hAlign
                ) {
                    WidgetHeaderRow(spec, accent, textMuted)
                    Text(
                        text = primary.value,
                        color = textPrimary,
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (sizeOverride == WidgetSize.SMALL) 36.sp else 46.sp,
                        lineHeight = if (sizeOverride == WidgetSize.SMALL) 38.sp else 48.sp,
                        textAlign = txtAlign,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        horizontalAlignment = hAlign,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "${tertiary.value}  ·  ${secondary.value}",
                            color = textMuted,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (spec.showSecondaryBar) {
                            AccentBar(secondary.progress, accent, textMuted)
                        }
                    }
                }
            }

            WidgetLayout.ANALOG_DUAL -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    WidgetHeaderRow(spec, accent, textMuted)
                    Row(
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        AnalogClockDial(
                            nowMillis = telemetry.nowMillis,
                            accent = accent,
                            textPrimary = textPrimary,
                            textMuted = textMuted,
                            modifier = Modifier.size(if (sizeOverride == WidgetSize.SMALL) 64.dp else 86.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = primary.value,
                                color = textPrimary,
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = if (sizeOverride == WidgetSize.SMALL) 24.sp else 32.sp,
                                maxLines = 1
                            )
                            Text(
                                text = "${secondary.label}: ${secondary.value}",
                                color = textMuted,
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            WidgetLayout.BENTO_STATS -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    WidgetHeaderRow(spec, accent, textMuted)
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val tiles = listOf(
                            Triple(spec.primaryBinding.shortTag, primary.value, primary.progress),
                            Triple(spec.secondaryBinding.shortTag, secondary.value, secondary.progress),
                            Triple(spec.tertiaryBinding.shortTag, tertiary.value, tertiary.progress)
                        )
                        tiles.forEach { (tag, value, progress) ->
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(textPrimary.copy(alpha = 0.08f))
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = tag,
                                    color = accent,
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                )
                                Text(
                                    text = value,
                                    color = textPrimary,
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = if (sizeOverride == WidgetSize.SMALL) 16.sp else 20.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                AccentBar(progress, accent, textMuted)
                            }
                        }
                    }
                }
            }

            WidgetLayout.PROGRESS_RING -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize(0.84f)) {
                        val strokeW = 10.dp.toPx()
                        val arcSize = Size(size.minDimension - strokeW, size.minDimension - strokeW)
                        val topLeft = Offset(
                            (size.width - arcSize.width) / 2f,
                            (size.height - arcSize.height) / 2f
                        )
                        drawArc(
                            color = textMuted.copy(alpha = 0.25f),
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(strokeW, cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = accent,
                            startAngle = -90f,
                            sweepAngle = 360f * primary.progress.coerceIn(0.05f, 1f),
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(strokeW, cap = StrokeCap.Round)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = primary.value,
                            color = textPrimary,
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp,
                            maxLines = 1
                        )
                        Text(
                            text = spec.title.uppercase(),
                            color = textMuted,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 9.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            WidgetLayout.EDITORIAL_QUOTE -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    WidgetHeaderRow(spec, accent, textMuted)
                    Text(
                        text = "“${spec.noteBody}”",
                        color = textPrimary,
                        fontFamily = fontFamily,
                        fontStyle = FontStyle.Italic,
                        fontSize = if (sizeOverride == WidgetSize.SMALL) 14.sp else 17.sp,
                        lineHeight = if (sizeOverride == WidgetSize.SMALL) 19.sp else 23.sp,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(vertical = 6.dp)
                    )
                    Text(
                        text = "${primary.value}  ·  ${spec.subtitle}",
                        color = accent,
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            WidgetLayout.LIST_AGENDA -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    WidgetHeaderRow(spec, accent, textMuted)
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f).padding(top = 10.dp)
                    ) {
                        spec.listItems.take(5).forEach { line ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(accent)
                                )
                                Text(
                                    text = line,
                                    color = textPrimary,
                                    fontFamily = fontFamily,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    if (spec.showSecondaryBar) {
                        AccentBar(0.66f, accent, textMuted)
                    }
                }
            }

            WidgetLayout.COUNTDOWN_BEACON -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = hAlign
                ) {
                    WidgetHeaderRow(spec, accent, textMuted)
                    Text(
                        text = primary.value,
                        color = textPrimary,
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (sizeOverride == WidgetSize.SMALL) 38.sp else 46.sp,
                        maxLines = 1
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = primary.label,
                            color = textMuted,
                            fontFamily = fontFamily,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (spec.showSecondaryBar) {
                            AccentBar(primary.progress, accent, textMuted)
                        }
                    }
                }
            }

            WidgetLayout.DUAL_COUNTER -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = hAlign
                ) {
                    WidgetHeaderRow(spec, accent, textMuted)
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "${spec.counterValue}",
                            color = textPrimary,
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 42.sp,
                            maxLines = 1
                        )
                        Text(
                            text = "/ ${spec.counterGoal}",
                            color = textMuted,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }
                    val progress = (spec.counterValue.toFloat() / spec.counterGoal.coerceAtLeast(1)).coerceIn(0f, 1f)
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(
                            text = "Tap to count +1",
                            color = accent,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 10.sp
                        )
                        AccentBar(progress, accent, textMuted)
                    }
                }
            }

            WidgetLayout.SPARKLINE_METRIC -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    WidgetHeaderRow(spec, accent, textMuted)
                    Column {
                        Text(
                            text = primary.value,
                            color = textPrimary,
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 28.sp,
                            maxLines = 1
                        )
                        Text(
                            text = primary.label,
                            color = textMuted,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 11.sp,
                            maxLines = 1
                        )
                    }
                    SparklineGraph(
                        accent = accent,
                        modifier = Modifier.fillMaxWidth().height(38.dp)
                    )
                }
            }

            WidgetLayout.MINIMAL_PILL -> {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = primary.value,
                        color = textPrimary,
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        maxLines = 1
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier.size(7.dp).clip(CircleShape).background(accent)
                        )
                        Text(
                            text = secondary.value,
                            color = textMuted,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 13.sp,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WidgetHeaderRow(spec: WidgetSpec, accent: Color, textMuted: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = spec.title.uppercase(),
            color = textMuted,
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 10.sp,
            letterSpacing = 0.8.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (spec.showBadge && spec.badgeText.isNotBlank()) {
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(accent.copy(alpha = 0.2f))
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = spec.badgeText.uppercase(),
                    color = accent,
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.sp,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun AccentBar(progress: Float, accent: Color, muted: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(5.dp)
            .clip(RoundedCornerShape(50))
            .background(muted.copy(alpha = 0.25f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(progress.coerceIn(0.05f, 1f))
                .fillMaxHeight()
                .clip(RoundedCornerShape(50))
                .background(accent)
        )
    }
}

@Composable
private fun AnalogClockDial(
    nowMillis: Long,
    accent: Color,
    textPrimary: Color,
    textMuted: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val r = size.minDimension / 2f
        val c = Offset(size.width / 2f, size.height / 2f)
        drawCircle(color = textPrimary.copy(alpha = 0.08f), radius = r, center = c)
        drawCircle(color = textMuted.copy(alpha = 0.45f), radius = r, center = c, style = Stroke(1.5.dp.toPx()))
        for (i in 0 until 12) {
            val angle = Math.toRadians((i * 30 - 90).toDouble())
            val startR = r * 0.78f
            val endR = r * 0.9f
            drawLine(
                color = if (i % 3 == 0) accent else textMuted.copy(alpha = 0.45f),
                start = Offset(c.x + (cos(angle) * startR).toFloat(), c.y + (sin(angle) * startR).toFloat()),
                end = Offset(c.x + (cos(angle) * endR).toFloat(), c.y + (sin(angle) * endR).toFloat()),
                strokeWidth = if (i % 3 == 0) 2.dp.toPx() else 1.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val hour = cal.get(Calendar.HOUR) + cal.get(Calendar.MINUTE) / 60f
        val minute = cal.get(Calendar.MINUTE) + cal.get(Calendar.SECOND) / 60f
        val hrRad = Math.toRadians((hour * 30f - 90f).toDouble())
        val minRad = Math.toRadians((minute * 6f - 90f).toDouble())
        drawLine(
            color = textPrimary,
            start = c,
            end = Offset(c.x + (cos(hrRad) * r * 0.48f).toFloat(), c.y + (sin(hrRad) * r * 0.48f).toFloat()),
            strokeWidth = 3.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = accent,
            start = c,
            end = Offset(c.x + (cos(minRad) * r * 0.72f).toFloat(), c.y + (sin(minRad) * r * 0.72f).toFloat()),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawCircle(color = accent, radius = 3.dp.toPx(), center = c)
    }
}

@Composable
private fun SparklineGraph(accent: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val pts = listOf(0.26f, 0.44f, 0.35f, 0.62f, 0.50f, 0.78f, 0.66f, 0.88f, 0.74f, 0.94f)
        val stepX = size.width / (pts.size - 1)
        val linePath = Path()
        val fillPath = Path()
        pts.forEachIndexed { i, v ->
            val x = i * stepX
            val y = size.height - (v * size.height)
            if (i == 0) {
                linePath.moveTo(x, y)
                fillPath.moveTo(x, size.height)
                fillPath.lineTo(x, y)
            } else {
                linePath.lineTo(x, y)
                fillPath.lineTo(x, y)
            }
        }
        fillPath.lineTo(size.width, size.height)
        fillPath.close()
        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(listOf(accent.copy(alpha = 0.35f), Color.Transparent))
        )
        drawPath(
            path = linePath,
            color = accent,
            style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}
