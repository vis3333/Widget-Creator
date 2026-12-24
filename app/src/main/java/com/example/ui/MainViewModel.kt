package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.WidgetAiService
import com.example.data.WidgetRepository
import com.example.data.getCurrentAppCheckMode
import com.example.model.ChatMessage
import com.example.model.SavedWidget
import com.example.model.WidgetSize
import com.example.model.WidgetSpec
import com.example.model.WidgetSpecCodec
import com.example.model.WidgetTemplate
import com.example.telemetry.DeviceTelemetry
import com.example.telemetry.DeviceTelemetryProvider
import com.example.weather.CitySearchResult
import com.example.weather.WeatherCacheStore
import com.example.weather.WeatherRefreshWorker
import com.example.widget.WidgetExportHelper
import com.example.widget.WidgetUpdater
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "MainViewModel"

enum class StudioTab { STUDIO, CREATE, EXPLORE, LAB }
enum class EditorMode { DESCRIBE, VISUAL, CODE }

sealed interface AiGenerationState {
    data object Idle : AiGenerationState
    data class Loading(val status: String) : AiGenerationState
    data class Error(val message: String) : AiGenerationState
}

data class EditorState(
    val isOpen: Boolean = false,
    val widgetId: Long = 0L,
    val name: String = "New Widget",
    val spec: WidgetSpec = WidgetSpec(),
    val codeText: String = WidgetSpecCodec.encode(WidgetSpec()),
    val codeError: String? = null,
    val chatHistory: List<ChatMessage> = emptyList(),
    val isFavorite: Boolean = false,
    val mode: EditorMode = EditorMode.DESCRIBE,
    val isDirty: Boolean = false,
    val aiState: AiGenerationState = AiGenerationState.Idle
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = WidgetRepository(application)
    private val aiService = WidgetAiService()

    val savedWidgets: StateFlow<List<SavedWidget>> = repo.allWidgets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedTab = MutableStateFlow(StudioTab.STUDIO)
    val selectedTab: StateFlow<StudioTab> = _selectedTab.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _darkTheme = MutableStateFlow(repo.getDarkThemeEnabled())
    val darkTheme: StateFlow<Boolean> = _darkTheme.asStateFlow()

    private val _telemetry = MutableStateFlow(DeviceTelemetryProvider.snapshot(application))
    val telemetry: StateFlow<DeviceTelemetry> = _telemetry.asStateFlow()

    private val _createAiState = MutableStateFlow<AiGenerationState>(AiGenerationState.Idle)
    val createAiState: StateFlow<AiGenerationState> = _createAiState.asStateFlow()

    private val _editor = MutableStateFlow(EditorState())
    val editor: StateFlow<EditorState> = _editor.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _favoriteTemplateIds = MutableStateFlow(repo.getFavoriteTemplateIds())
    val favoriteTemplateIds: StateFlow<Set<String>> = _favoriteTemplateIds.asStateFlow()

    private val _recentTemplateIds = MutableStateFlow(repo.getRecentTemplateIds())
    val recentTemplateIds: StateFlow<List<String>> = _recentTemplateIds.asStateFlow()

    init {
        WeatherRefreshWorker.schedulePeriodic(application)
        viewModelScope.launch {
            repo.ensureSeeded()
        }
        viewModelScope.launch {
            while (true) {
                _telemetry.value = DeviceTelemetryProvider.snapshot(getApplication())
                delay(2000L)
            }
        }
    }

    fun selectWeatherCity(city: CitySearchResult) {
        val current = _editor.value.spec
        val updated = current.copy(
            weatherCity = city.name,
            weatherLat = city.latitude,
            weatherLon = city.longitude,
            weatherHasCity = true
        )
        updateSpec(updated)
        WeatherRefreshWorker.schedulePeriodic(getApplication())
        viewModelScope.launch {
            val fetched = WeatherCacheStore.getOrRefresh(
                context = getApplication(),
                cityName = city.name,
                latitude = city.latitude,
                longitude = city.longitude,
                force = true
            )
            _telemetry.value = DeviceTelemetryProvider.snapshot(getApplication())
            WidgetUpdater.refreshAll(getApplication())
            _toastMessage.value = if (fetched != null) {
                "Weather updated for ${city.name}"
            } else {
                "City saved — weather unavailable right now"
            }
        }
    }

    fun refreshWeatherForCurrentSpec() {
        val spec = _editor.value.spec
        if (!spec.weatherHasCity) return
        viewModelScope.launch {
            val existing = WeatherCacheStore.get(getApplication(), spec.weatherLat, spec.weatherLon)
            val fetched = WeatherCacheStore.getOrRefresh(
                context = getApplication(),
                cityName = spec.weatherCity,
                latitude = spec.weatherLat,
                longitude = spec.weatherLon,
                force = false
            )
            _telemetry.value = DeviceTelemetryProvider.snapshot(getApplication())
            WidgetUpdater.refreshAll(getApplication())
            _toastMessage.value = when {
                fetched == null -> "No weather data — check connection"
                existing != null && !WeatherCacheStore.isStale(existing) -> "Cached (${fetched.updatedText}; refreshes max every 30 min)"
                else -> "Weather updated (${fetched.updatedText})"
            }
        }
    }

    fun selectTab(tab: StudioTab) {
        _selectedTab.value = tab
    }

    fun selectCategory(category: String) {
        _selectedCategory.value = category
    }

    fun toggleTheme() {
        val next = !_darkTheme.value
        _darkTheme.value = next
        repo.setDarkThemeEnabled(next)
    }

    fun consumeToast() {
        _toastMessage.value = null
    }

    fun clearCreateError() {
        _createAiState.value = AiGenerationState.Idle
    }

    fun openWidgetById(id: Long) {
        viewModelScope.launch {
            repo.getById(id)?.let { openSavedWidget(it) }
        }
    }

    fun openSavedWidget(widget: SavedWidget, startMode: EditorMode = EditorMode.DESCRIBE) {
        _editor.value = EditorState(
            isOpen = true,
            widgetId = widget.id,
            name = widget.name,
            spec = widget.spec,
            codeText = WidgetSpecCodec.encode(widget.spec),
            chatHistory = widget.chatHistory,
            isFavorite = widget.isFavorite,
            mode = startMode,
            isDirty = false,
            aiState = AiGenerationState.Idle
        )
    }

    fun openTemplate(template: WidgetTemplate, startMode: EditorMode = EditorMode.VISUAL) {
        _recentTemplateIds.value = repo.recordRecentTemplate(template.id)
        _editor.value = EditorState(
            isOpen = true,
            widgetId = 0L,
            name = template.name,
            spec = template.spec,
            codeText = WidgetSpecCodec.encode(template.spec),
            chatHistory = listOf(
                ChatMessage(
                    id = "tpl_${System.currentTimeMillis()}",
                    isUser = false,
                    text = "Loaded template “${template.name}”. Every styling, layout, and code tool is unlocked — customize freely!"
                )
            ),
            mode = startMode,
            isDirty = true,
            aiState = AiGenerationState.Idle
        )
    }

    fun toggleFavoriteTemplate(templateId: String) {
        _favoriteTemplateIds.value = repo.toggleFavoriteTemplate(templateId)
    }

    fun refreshTelemetryNow() {
        _telemetry.value = DeviceTelemetryProvider.snapshot(getApplication())
        WidgetUpdater.refreshAll(getApplication())
    }

    fun importJsonWidget(rawJson: String): String? {
        val decoded = WidgetSpecCodec.decode(rawJson)
        if (!decoded.isSuccess || decoded.value == null) {
            return decoded.error ?: "Invalid WidgetForge JSON."
        }
        val spec = decoded.value
        _editor.value = EditorState(
            isOpen = true,
            widgetId = 0L,
            name = spec.title,
            spec = spec,
            codeText = WidgetSpecCodec.encode(spec),
            chatHistory = listOf(
                ChatMessage(
                    id = "imp_${System.currentTimeMillis()}",
                    isUser = false,
                    text = "Imported “${spec.title}” from JSON. Save to add it to your Studio vault."
                )
            ),
            mode = EditorMode.VISUAL,
            isDirty = true
        )
        _toastMessage.value = "Widget imported!"
        return null
    }

    fun closeEditor() {
        _editor.update { it.copy(isOpen = false, aiState = AiGenerationState.Idle) }
    }

    fun setEditorMode(mode: EditorMode) {
        _editor.update { state ->
            val refreshedCode = if (mode == EditorMode.CODE && state.codeError == null) {
                WidgetSpecCodec.encode(state.spec)
            } else {
                state.codeText
            }
            state.copy(mode = mode, codeText = refreshedCode)
        }
    }

    fun updateEditorName(newName: String) {
        _editor.update { it.copy(name = newName.take(36), isDirty = true) }
    }

    fun updateSpec(newSpec: WidgetSpec) {
        _editor.update { state ->
            state.copy(
                spec = newSpec,
                codeText = WidgetSpecCodec.encode(newSpec),
                codeError = null,
                isDirty = true
            )
        }
    }

    fun updateCodeText(rawText: String) {
        val result = WidgetSpecCodec.decode(rawText, fallback = _editor.value.spec)
        _editor.update { state ->
            if (result.isSuccess && result.value != null) {
                state.copy(
                    codeText = rawText,
                    codeError = null,
                    spec = result.value,
                    isDirty = true
                )
            } else {
                state.copy(
                    codeText = rawText,
                    codeError = result.error ?: "Invalid JSON"
                )
            }
        }
    }

    fun formatCode() {
        val current = _editor.value
        val parsed = WidgetSpecCodec.decode(current.codeText, fallback = current.spec)
        if (parsed.isSuccess && parsed.value != null) {
            _editor.update {
                it.copy(
                    spec = parsed.value,
                    codeText = WidgetSpecCodec.encode(parsed.value, pretty = true),
                    codeError = null
                )
            }
            _toastMessage.value = "Code formatted"
        } else {
            _toastMessage.value = parsed.error ?: "Fix JSON errors before formatting"
        }
    }

    fun generateFromCreatePrompt(
        prompt: String,
        size: WidgetSize,
        styleHint: String?
    ) {
        val cleaned = prompt.trim()
        if (cleaned.isEmpty()) {
            _createAiState.value = AiGenerationState.Error("Describe the widget you want to create first.")
            return
        }
        viewModelScope.launch {
            _createAiState.value = AiGenerationState.Loading("Contacting Gemini AI designer…")
            try {
                val result = aiService.generateWidget(
                    userPrompt = cleaned,
                    preferredSize = size,
                    styleHint = styleHint,
                    onStatusText = { status ->
                        _createAiState.value = AiGenerationState.Loading(status)
                    }
                )
                val initialChat = listOf(
                    ChatMessage(id = "u_${System.currentTimeMillis()}", isUser = true, text = cleaned),
                    ChatMessage(id = "a_${System.currentTimeMillis() + 1}", isUser = false, text = result.summary)
                )
                val savedId = repo.save(
                    name = result.spec.title,
                    spec = result.spec,
                    chatHistory = initialChat
                )
                WidgetUpdater.refreshAll(getApplication())
                _createAiState.value = AiGenerationState.Idle
                _editor.value = EditorState(
                    isOpen = true,
                    widgetId = savedId,
                    name = result.spec.title,
                    spec = result.spec,
                    codeText = WidgetSpecCodec.encode(result.spec),
                    chatHistory = initialChat,
                    mode = EditorMode.DESCRIBE,
                    isDirty = false
                )
                _toastMessage.value = "Widget generated and saved!"
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Create generation timed out", e)
                _createAiState.value = AiGenerationState.Error("Generation timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Create generation failed", e)
                val raw = e.localizedMessage ?: "Failed to generate widget. Please check your connection."
                _createAiState.value = AiGenerationState.Error(formatAiError(raw))
            }
        }
    }

    fun refineCurrentWidget(instruction: String) {
        val cleaned = instruction.trim()
        if (cleaned.isEmpty()) return
        val current = _editor.value
        val userMsg = ChatMessage(id = "u_${System.currentTimeMillis()}", isUser = true, text = cleaned)
        _editor.update {
            it.copy(
                chatHistory = it.chatHistory + userMsg,
                aiState = AiGenerationState.Loading("Refining widget with Gemini…")
            )
        }
        viewModelScope.launch {
            try {
                val result = aiService.refineWidget(
                    currentSpec = current.spec,
                    instruction = cleaned,
                    onStatusText = { status ->
                        _editor.update { it.copy(aiState = AiGenerationState.Loading(status)) }
                    }
                )
                val aiMsg = ChatMessage(
                    id = "a_${System.currentTimeMillis()}",
                    isUser = false,
                    text = result.summary
                )
                _editor.update { state ->
                    state.copy(
                        spec = result.spec,
                        codeText = WidgetSpecCodec.encode(result.spec),
                        codeError = null,
                        chatHistory = state.chatHistory + aiMsg,
                        isDirty = true,
                        aiState = AiGenerationState.Idle
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Refine timed out", e)
                _editor.update { it.copy(aiState = AiGenerationState.Error("Refinement timed out. Please try again.")) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Refine failed", e)
                val raw = e.localizedMessage ?: "Refinement failed."
                _editor.update {
                    it.copy(aiState = AiGenerationState.Error(formatAiError(raw)))
                }
            }
        }
    }

    fun saveEditorWidget(showToast: Boolean = true) {
        val state = _editor.value
        viewModelScope.launch {
            val savedId = repo.save(
                name = state.name.ifBlank { state.spec.title },
                spec = state.spec,
                chatHistory = state.chatHistory,
                existingId = state.widgetId,
                isFavorite = state.isFavorite
            )
            WidgetUpdater.refreshAll(getApplication())
            _editor.update { it.copy(widgetId = savedId, isDirty = false) }
            if (showToast) {
                _toastMessage.value = "Saved & synced to home screen widgets"
            }
        }
    }

    fun saveAndPinCurrent() {
        val state = _editor.value
        viewModelScope.launch {
            val savedId = repo.save(
                name = state.name.ifBlank { state.spec.title },
                spec = state.spec,
                chatHistory = state.chatHistory,
                existingId = state.widgetId,
                isFavorite = state.isFavorite
            )
            _editor.update { it.copy(widgetId = savedId, isDirty = false) }
            val pinned = WidgetUpdater.requestPin(getApplication(), savedId, state.spec)
            _toastMessage.value = if (pinned) {
                "Pin prompt sent to your launcher"
            } else {
                "Saved! Long-press your home screen → Widgets → WidgetForge"
            }
        }
    }

    fun pinSavedWidget(widget: SavedWidget) {
        val pinned = WidgetUpdater.requestPin(getApplication(), widget.id, widget.spec)
        _toastMessage.value = if (pinned) {
            "Pin prompt sent for ${widget.name}"
        } else {
            "Long-press your home screen → Widgets → WidgetForge to place it"
        }
    }

    fun exportPng(spec: WidgetSpec) {
        val ok = WidgetExportHelper.sharePng(getApplication(), spec)
        if (!ok) _toastMessage.value = "Could not export PNG"
    }

    fun exportJson(spec: WidgetSpec) {
        val ok = WidgetExportHelper.shareJson(getApplication(), spec)
        if (!ok) _toastMessage.value = "Could not share JSON"
    }

    fun toggleFavorite(widget: SavedWidget) {
        viewModelScope.launch {
            repo.toggleFavorite(widget)
        }
    }

    fun duplicateWidget(widget: SavedWidget) {
        viewModelScope.launch {
            repo.duplicate(widget)
            _toastMessage.value = "Duplicated ${widget.name}"
        }
    }

    fun deleteWidget(id: Long) {
        viewModelScope.launch {
            repo.delete(id)
            WidgetUpdater.refreshAll(getApplication())
            if (_editor.value.isOpen && _editor.value.widgetId == id) {
                closeEditor()
            }
            _toastMessage.value = "Widget deleted"
        }
    }

    fun incrementCounter(widget: SavedWidget) {
        viewModelScope.launch {
            repo.incrementCounterForWidget(widget.id)
            WidgetUpdater.refreshAll(getApplication())
        }
    }

    fun incrementEditorCounter() {
        val current = _editor.value
        updateSpec(current.spec.copy(counterValue = (current.spec.counterValue + 1).coerceAtMost(99999)))
    }

    private fun formatAiError(raw: String): String {
        val lower = raw.lowercase()
        return if ("app check" in lower || "attestation" in lower || "403" in lower) {
            val modeLabel = getCurrentAppCheckMode()?.name ?: "UNINITIALIZED"
            "$raw (App Check mode: $modeLabel). Verify internet access, device date/time, and Google Play Services."
        } else {
            raw
        }
    }
}
