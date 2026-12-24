package com.example.ai

import android.util.Log
import com.example.model.WidgetAlignment
import com.example.model.WidgetDataBinding
import com.example.model.WidgetFont
import com.example.model.WidgetLayout
import com.example.model.WidgetSize
import com.example.model.WidgetSpec
import com.example.model.WidgetSpecCodec
import com.example.model.WidgetSurface
import com.example.model.WidgetTapAction
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

private const val TAG = "WidgetAiService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class AiWidgetResult(
    val spec: WidgetSpec,
    val summary: String
)

class WidgetAiService {

    private val widgetSchema = Schema.obj(
        properties = mapOf(
            "summary" to Schema.string(description = "One friendly concise sentence describing what you designed or changed"),
            "title" to Schema.string(description = "Short widget title, max 24 chars"),
            "subtitle" to Schema.string(description = "Short subtitle, max 36 chars"),
            "badgeText" to Schema.string(description = "Short uppercase tag like LIVE, SYNC, GOAL, BAT, PRO, NOTE"),
            "layout" to Schema.enumeration(WidgetLayout.entries.map { it.id }, description = "Widget layout style"),
            "size" to Schema.enumeration(WidgetSize.entries.map { it.id }, description = "Target grid size"),
            "surface" to Schema.enumeration(WidgetSurface.entries.map { it.id }, description = "Surface material style"),
            "font" to Schema.enumeration(WidgetFont.entries.map { it.id }, description = "Typography family"),
            "alignment" to Schema.enumeration(WidgetAlignment.entries.map { it.id }, description = "Text alignment"),
            "primaryBinding" to Schema.enumeration(WidgetDataBinding.entries.map { it.id }, description = "Main live data source"),
            "secondaryBinding" to Schema.enumeration(WidgetDataBinding.entries.map { it.id }, description = "Secondary live data source"),
            "tertiaryBinding" to Schema.enumeration(WidgetDataBinding.entries.map { it.id }, description = "Third live data source for bento stats"),
            "customValue" to Schema.string(description = "Short custom metric string if primaryBinding is custom"),
            "noteBody" to Schema.string(description = "Short inspiring quote or note for editorial_quote layout"),
            "listItems" to Schema.array(Schema.string(), description = "Up to 4 short agenda/checklist rows for list_agenda layout"),
            "countdownTargetLabel" to Schema.string(description = "Short event name for countdown_beacon"),
            "countdownDaysOffset" to Schema.integer(description = "Days until target event"),
            "counterValue" to Schema.integer(description = "Current counter value"),
            "counterGoal" to Schema.integer(description = "Target counter goal"),
            "bgStartHex" to Schema.string(description = "6-digit hex background gradient start color like #0E1626"),
            "bgEndHex" to Schema.string(description = "6-digit hex background gradient end color like #1B2942"),
            "accentHex" to Schema.string(description = "6-digit hex accent color like #22D3EE"),
            "textPrimaryHex" to Schema.string(description = "6-digit hex high-contrast primary text color"),
            "textMutedHex" to Schema.string(description = "6-digit hex secondary muted text color"),
            "borderHex" to Schema.string(description = "6-digit hex subtle border color"),
            "cornerRadiusDp" to Schema.integer(description = "Corner radius between 8 and 36"),
            "paddingDp" to Schema.integer(description = "Inner padding between 12 and 24"),
            "borderWidthDp" to Schema.double(description = "Border stroke width between 0.0 and 2.5"),
            "surfaceOpacity" to Schema.double(description = "Opacity between 0.7 and 1.0"),
            "showBadge" to Schema.boolean(description = "Whether to display the top badge pill"),
            "showSecondaryBar" to Schema.boolean(description = "Whether to show the bottom telemetry/progress bar"),
            "showGlow" to Schema.boolean(description = "Whether to render subtle ambient accent glow"),
            "enableMotionTilt" to Schema.boolean(description = "Whether tilt parallax motion is enabled"),
            "category" to Schema.enumeration(listOf("Clocks", "Device", "Focus", "Lists", "Aesthetic", "Music", "Calendar", "Weather")),
            "use24Hour" to Schema.boolean(description = "Use 24-hour time formatting"),
            "showSeconds" to Schema.boolean(description = "Display live seconds on clocks"),
            "artColors" to Schema.boolean(description = "Derive accent and background colors from album art for now_playing layouts"),
            "tapAction" to Schema.enumeration(WidgetTapAction.entries.map { it.id }, description = "Action when widget is tapped"),
            "tapTargetPackage" to Schema.string(description = "Optional package name when tapAction is launch_app"),
            "weatherUseFahrenheit" to Schema.boolean(description = "Use Fahrenheit instead of Celsius for weather widgets")
        )
    )

    private val systemPrompt = content {
        text(
            """
            You are WidgetForge's lead Android widget designer.
            You craft stunning, balanced, high-contrast home screen widget specifications.
            Rules:
            - Ensure strong contrast between textPrimaryHex and bgStartHex/bgEndHex.
            - Use cohesive palettes (obsidian dark glass, warm paper editorial, emerald telemetry, indigo aurora, solar amber, soft pastel).
            - Pick the most fitting layout and live data bindings for the user's intent.
            - When refining an existing widget JSON, preserve fields the user did not ask to change and apply their requested tweaks precisely.
            - Never invent unsupported enum values.
            - Keep summary to one crisp, friendly sentence explaining what you built or changed.
            """.trimIndent()
        )
    }

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = widgetSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildConfig(ThinkingLevel.LOW),
            systemInstruction = systemPrompt
        )
    }

    private val fallbackModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildConfig(ThinkingLevel.MINIMAL),
            systemInstruction = systemPrompt
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun generateWidget(
        userPrompt: String,
        preferredSize: WidgetSize,
        styleHint: String? = null,
        onStatusText: ((String) -> Unit)? = null
    ): AiWidgetResult {
        val hintLine = if (!styleHint.isNullOrBlank()) "\nStyle direction: $styleHint" else ""
        val prompt = """
            Create a polished Android home screen widget matching this description:
            "$userPrompt"
            Preferred grid size: ${preferredSize.id}$hintLine
        """.trimIndent()

        return runStreamAndDecode(prompt, fallbackSpec = WidgetSpec(size = preferredSize), onStatusText = onStatusText)
    }

    suspend fun refineWidget(
        currentSpec: WidgetSpec,
        instruction: String,
        onStatusText: ((String) -> Unit)? = null
    ): AiWidgetResult {
        val currentJson = WidgetSpecCodec.encode(currentSpec, pretty = false)
        val prompt = """
            Update the existing Android widget spec below according to the user's request.
            Keep every field the user didn't mention intact.

            Current Widget JSON:
            $currentJson

            User refinement request:
            "$instruction"
        """.trimIndent()

        return runStreamAndDecode(prompt, fallbackSpec = currentSpec, onStatusText = onStatusText)
    }

    private suspend fun runStreamAndDecode(
        prompt: String,
        fallbackSpec: WidgetSpec,
        onStatusText: ((String) -> Unit)?
    ): AiWidgetResult {
        val jsonText = runWithFallback { model ->
            val buffer = StringBuilder()
            var emittedStatus = false
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    if (!emittedStatus) {
                        emittedStatus = true
                        onStatusText?.invoke("Shaping layout & palette…")
                    }
                }
            }
            buffer.toString()
        }

        if (jsonText.isBlank()) {
            throw IllegalStateException("Model returned an empty response.")
        }

        val decoded = WidgetSpecCodec.decode(jsonText, fallback = fallbackSpec)
        val spec = decoded.value
            ?: throw IllegalStateException(decoded.error ?: "Could not parse generated widget JSON.")

        val summary = try {
            org.json.JSONObject(jsonText).optString("summary", "").ifBlank {
                "Designed ${spec.title} using ${spec.layout.label} layout."
            }
        } catch (_: Exception) {
            "Designed ${spec.title} using ${spec.layout.label} layout."
        }

        return AiWidgetResult(spec = spec, summary = summary)
    }
}
