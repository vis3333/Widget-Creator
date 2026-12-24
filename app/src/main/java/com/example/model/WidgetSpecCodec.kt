package com.example.model

import org.json.JSONArray
import org.json.JSONObject

data class CodecResult<T>(
    val value: T? = null,
    val error: String? = null
) {
    val isSuccess: Boolean get() = value != null && error == null
}

object WidgetSpecCodec {

    fun encode(spec: WidgetSpec, pretty: Boolean = true): String {
        val obj = JSONObject().apply {
            put("title", spec.title)
            put("subtitle", spec.subtitle)
            put("badgeText", spec.badgeText)
            put("layout", spec.layout.id)
            put("size", spec.size.id)
            put("surface", spec.surface.id)
            put("font", spec.font.id)
            put("alignment", spec.alignment.id)
            put("primaryBinding", spec.primaryBinding.id)
            put("secondaryBinding", spec.secondaryBinding.id)
            put("tertiaryBinding", spec.tertiaryBinding.id)
            put("customValue", spec.customValue)
            put("noteBody", spec.noteBody)
            put("listItems", JSONArray(spec.listItems))
            put("countdownTargetLabel", spec.countdownTargetLabel)
            put("countdownDaysOffset", spec.countdownDaysOffset)
            put("counterValue", spec.counterValue)
            put("counterGoal", spec.counterGoal)
            put("bgStartHex", normalizeHex(spec.bgStartHex, "#101827"))
            put("bgEndHex", normalizeHex(spec.bgEndHex, "#1D2A44"))
            put("accentHex", normalizeHex(spec.accentHex, "#22D3EE"))
            put("textPrimaryHex", normalizeHex(spec.textPrimaryHex, "#F8FAFC"))
            put("textMutedHex", normalizeHex(spec.textMutedHex, "#94A3B8"))
            put("borderHex", normalizeHex(spec.borderHex, "#334155"))
            put("cornerRadiusDp", spec.cornerRadiusDp.coerceIn(0, 40))
            put("paddingDp", spec.paddingDp.coerceIn(8, 32))
            put("borderWidthDp", spec.borderWidthDp.coerceIn(0f, 4f).toDouble())
            put("surfaceOpacity", spec.surfaceOpacity.coerceIn(0.25f, 1f).toDouble())
            put("showBadge", spec.showBadge)
            put("showSecondaryBar", spec.showSecondaryBar)
            put("showGlow", spec.showGlow)
            put("enableMotionTilt", spec.enableMotionTilt)
            put("category", spec.category)
            put("use24Hour", spec.use24Hour)
            put("showSeconds", spec.showSeconds)
            put("artColors", spec.artColors)
            put("tapAction", spec.tapAction.id)
            put("tapTargetPackage", spec.tapTargetPackage)
            put("weatherCity", spec.weatherCity)
            put("weatherLat", spec.weatherLat)
            put("weatherLon", spec.weatherLon)
            put("weatherHasCity", spec.weatherHasCity)
            put("weatherUseFahrenheit", spec.weatherUseFahrenheit)
        }
        return if (pretty) obj.toString(2) else obj.toString()
    }

    fun decode(rawJson: String, fallback: WidgetSpec = WidgetSpec()): CodecResult<WidgetSpec> {
        val trimmed = rawJson.trim()
        if (trimmed.isEmpty()) {
            return CodecResult(error = "JSON source is empty.")
        }
        return try {
            val obj = JSONObject(trimmed)
            val items = mutableListOf<String>()
            val arr = obj.optJSONArray("listItems")
            if (arr != null) {
                for (i in 0 until arr.length()) {
                    val line = arr.optString(i).trim()
                    if (line.isNotEmpty()) items.add(line)
                }
            }
            val parsed = WidgetSpec(
                title = obj.optString("title", fallback.title).ifBlank { fallback.title }.take(40),
                subtitle = obj.optString("subtitle", fallback.subtitle).take(60),
                badgeText = obj.optString("badgeText", fallback.badgeText).take(14),
                layout = WidgetLayout.fromId(obj.optString("layout", fallback.layout.id)),
                size = WidgetSize.fromId(obj.optString("size", fallback.size.id)),
                surface = WidgetSurface.fromId(obj.optString("surface", fallback.surface.id)),
                font = WidgetFont.fromId(obj.optString("font", fallback.font.id)),
                alignment = WidgetAlignment.fromId(obj.optString("alignment", fallback.alignment.id)),
                primaryBinding = WidgetDataBinding.fromId(obj.optString("primaryBinding", fallback.primaryBinding.id)),
                secondaryBinding = WidgetDataBinding.fromId(obj.optString("secondaryBinding", fallback.secondaryBinding.id)),
                tertiaryBinding = WidgetDataBinding.fromId(obj.optString("tertiaryBinding", fallback.tertiaryBinding.id)),
                customValue = obj.optString("customValue", fallback.customValue).take(24),
                noteBody = obj.optString("noteBody", fallback.noteBody).take(180),
                listItems = if (items.isNotEmpty()) items.take(6) else fallback.listItems,
                countdownTargetLabel = obj.optString("countdownTargetLabel", fallback.countdownTargetLabel).take(32),
                countdownDaysOffset = obj.optInt("countdownDaysOffset", fallback.countdownDaysOffset).coerceIn(-365, 3650),
                counterValue = obj.optInt("counterValue", fallback.counterValue).coerceIn(0, 99999),
                counterGoal = obj.optInt("counterGoal", fallback.counterGoal).coerceIn(1, 99999),
                bgStartHex = normalizeHex(obj.optString("bgStartHex", fallback.bgStartHex), fallback.bgStartHex),
                bgEndHex = normalizeHex(obj.optString("bgEndHex", fallback.bgEndHex), fallback.bgEndHex),
                accentHex = normalizeHex(obj.optString("accentHex", fallback.accentHex), fallback.accentHex),
                textPrimaryHex = normalizeHex(obj.optString("textPrimaryHex", fallback.textPrimaryHex), fallback.textPrimaryHex),
                textMutedHex = normalizeHex(obj.optString("textMutedHex", fallback.textMutedHex), fallback.textMutedHex),
                borderHex = normalizeHex(obj.optString("borderHex", fallback.borderHex), fallback.borderHex),
                cornerRadiusDp = obj.optInt("cornerRadiusDp", fallback.cornerRadiusDp).coerceIn(0, 40),
                paddingDp = obj.optInt("paddingDp", fallback.paddingDp).coerceIn(8, 32),
                borderWidthDp = obj.optDouble("borderWidthDp", fallback.borderWidthDp.toDouble()).toFloat().coerceIn(0f, 4f),
                surfaceOpacity = obj.optDouble("surfaceOpacity", fallback.surfaceOpacity.toDouble()).toFloat().coerceIn(0.25f, 1f),
                showBadge = obj.optBoolean("showBadge", fallback.showBadge),
                showSecondaryBar = obj.optBoolean("showSecondaryBar", fallback.showSecondaryBar),
                showGlow = obj.optBoolean("showGlow", fallback.showGlow),
                enableMotionTilt = obj.optBoolean("enableMotionTilt", fallback.enableMotionTilt),
                category = obj.optString("category", fallback.category).ifBlank { "Custom" }.take(20),
                use24Hour = obj.optBoolean("use24Hour", fallback.use24Hour),
                showSeconds = obj.optBoolean("showSeconds", fallback.showSeconds),
                artColors = obj.optBoolean("artColors", fallback.artColors),
                tapAction = WidgetTapAction.fromId(obj.optString("tapAction", fallback.tapAction.id)),
                tapTargetPackage = obj.optString("tapTargetPackage", fallback.tapTargetPackage).take(120),
                weatherCity = obj.optString("weatherCity", fallback.weatherCity).take(60),
                weatherLat = obj.optDouble("weatherLat", fallback.weatherLat).coerceIn(-90.0, 90.0),
                weatherLon = obj.optDouble("weatherLon", fallback.weatherLon).coerceIn(-180.0, 180.0),
                weatherHasCity = obj.optBoolean("weatherHasCity", fallback.weatherHasCity),
                weatherUseFahrenheit = obj.optBoolean("weatherUseFahrenheit", fallback.weatherUseFahrenheit)
            )
            CodecResult(value = parsed)
        } catch (e: Exception) {
            CodecResult(error = e.localizedMessage ?: "Invalid JSON syntax.")
        }
    }

    fun encodeChat(messages: List<ChatMessage>): String {
        val arr = JSONArray()
        messages.forEach { msg ->
            arr.put(
                JSONObject().apply {
                    put("id", msg.id)
                    put("isUser", msg.isUser)
                    put("text", msg.text)
                    put("timestamp", msg.timestamp)
                }
            )
        }
        return arr.toString()
    }

    fun decodeChat(rawJson: String): List<ChatMessage> {
        if (rawJson.isBlank()) return emptyList()
        return try {
            val arr = JSONArray(rawJson)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    add(
                        ChatMessage(
                            id = obj.optString("id", "m_$i"),
                            isUser = obj.optBoolean("isUser", false),
                            text = obj.optString("text", ""),
                            timestamp = obj.optLong("timestamp", System.currentTimeMillis())
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun normalizeHex(input: String?, fallback: String): String {
        val cleaned = input.orEmpty().trim().removePrefix("#").uppercase()
        return when {
            cleaned.length == 6 && cleaned.all { it in '0'..'9' || it in 'A'..'F' } -> "#$cleaned"
            cleaned.length == 8 && cleaned.all { it in '0'..'9' || it in 'A'..'F' } -> "#${cleaned.takeLast(6)}"
            else -> fallback
        }
    }

    fun parseColorInt(hex: String, fallback: Int = 0xFF101827.toInt()): Int {
        return try {
            android.graphics.Color.parseColor(normalizeHex(hex, "#101827"))
        } catch (_: Exception) {
            fallback
        }
    }
}
