package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.FormatAlignLeft
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddToHomeScreen
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.media.NowPlayingHub
import com.example.model.WidgetAlignment
import com.example.model.WidgetDataBinding
import com.example.model.WidgetFont
import com.example.model.WidgetLayout
import com.example.model.WidgetSize
import com.example.model.WidgetSpec
import com.example.model.WidgetSurface
import com.example.model.WidgetTapAction
import com.example.telemetry.CalendarEventProvider
import com.example.telemetry.DeviceTelemetry
import com.example.telemetry.DeviceTelemetryProvider
import com.example.weather.CitySearchResult
import com.example.weather.OpenMeteoClient
import kotlinx.coroutines.launch
import com.example.ui.AiGenerationState
import com.example.ui.EditorMode
import com.example.ui.EditorState
import com.example.ui.components.CodeEditorTheme
import com.example.ui.components.JsonSyntaxHighlighter
import com.example.ui.components.WidgetPreviewCard
import com.example.ui.components.hexToColor
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.StudioEmerald

private val accentSwatches = listOf("#22D3EE", "#818CF8", "#34D399", "#F59E0B", "#FB7185", "#38BDF8", "#A78BFA", "#B45309")
private val bgSwatches = listOf(
    "#0E1626" to "#1B2942",
    "#11131A" to "#1B2230",
    "#15132B" to "#133544",
    "#0B1917" to "#142B28",
    "#1F140A" to "#38210E",
    "#171124" to "#241736",
    "#F7F3EB" to "#EDE6D9",
    "#FFFFFF" to "#E2E8F0"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WidgetEditorScreen(
    state: EditorState,
    telemetry: DeviceTelemetry,
    onBack: () -> Unit,
    onModeChange: (EditorMode) -> Unit,
    onNameChange: (String) -> Unit,
    onSpecChange: (WidgetSpec) -> Unit,
    onCodeChange: (String) -> Unit,
    onFormatCode: () -> Unit,
    onRefine: (String) -> Unit,
    onSave: () -> Unit,
    onPin: () -> Unit,
    onExportPng: () -> Unit,
    onExportJson: () -> Unit,
    onIncrementCounter: () -> Unit,
    onPermissionGranted: () -> Unit = {},
    onSelectWeatherCity: (CitySearchResult) -> Unit = {},
    onRefreshWeather: () -> Unit = {}
) {
    BackHandler(onBack = onBack)

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = state.name.ifBlank { state.spec.title },
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1
                        )
                        Text(
                            text = if (state.isDirty) "Unsaved changes" else "Synced · ${state.spec.size.label}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (state.isDirty) MaterialTheme.colorScheme.tertiary else StudioEmerald
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("editor_back_button")) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back)
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onExportPng, modifier = Modifier.testTag("editor_export_png")) {
                        Icon(Icons.Filled.Image, contentDescription = stringResource(R.string.action_export_png))
                    }
                    IconButton(onClick = onPin, modifier = Modifier.testTag("editor_pin_button")) {
                        Icon(Icons.Filled.AddToHomeScreen, contentDescription = stringResource(R.string.action_pin_home))
                    }
                    IconButton(onClick = onSave, modifier = Modifier.testTag("editor_save_button")) {
                        Icon(
                            Icons.Filled.Save,
                            contentDescription = stringResource(R.string.action_save),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Live pinned preview
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp))
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                WidgetPreviewCard(
                    spec = state.spec,
                    telemetry = telemetry,
                    modifier = Modifier
                        .fillMaxWidth(
                            when (state.spec.size) {
                                WidgetSize.SMALL -> 0.54f
                                WidgetSize.LARGE -> 0.62f
                                else -> 0.96f
                            }
                        ),
                    onCounterIncrement = onIncrementCounter
                )
            }

            // 3-mode switcher (Describe / Visual / Code)
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                val modes = listOf(
                    Triple(EditorMode.DESCRIBE, "Describe", Icons.Filled.AutoAwesome),
                    Triple(EditorMode.VISUAL, "Visual", Icons.Filled.Tune),
                    Triple(EditorMode.CODE, "Code", Icons.Filled.Code)
                )
                modes.forEachIndexed { idx, (mode, label, icon) ->
                    SegmentedButton(
                        selected = state.mode == mode,
                        onClick = { onModeChange(mode) },
                        shape = SegmentedButtonDefaults.itemShape(index = idx, count = modes.size),
                        icon = { Icon(icon, null, modifier = Modifier.size(16.dp)) },
                        modifier = Modifier.testTag("editor_mode_${mode.name.lowercase()}")
                    ) {
                        Text(label, maxLines = 1)
                    }
                }
            }

            // Active Engine Body
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (state.mode) {
                    EditorMode.DESCRIBE -> DescribeRefinePane(
                        state = state,
                        onRefine = onRefine
                    )
                    EditorMode.VISUAL -> VisualBlocksPane(
                        name = state.name,
                        spec = state.spec,
                        telemetry = telemetry,
                        onNameChange = onNameChange,
                        onSpecChange = onSpecChange,
                        onPermissionGranted = onPermissionGranted,
                        onSelectWeatherCity = onSelectWeatherCity,
                        onRefreshWeather = onRefreshWeather
                    )
                    EditorMode.CODE -> CodeIdePane(
                        codeText = state.codeText,
                        codeError = state.codeError,
                        onCodeChange = onCodeChange,
                        onFormat = onFormatCode,
                        onShareJson = onExportJson
                    )
                }
            }
        }
    }
}

@Composable
private fun DescribeRefinePane(
    state: EditorState,
    onRefine: (String) -> Unit
) {
    var input by remember { mutableStateOf("") }
    val isLoading = state.aiState is AiGenerationState.Loading
    val quickTweaks = listOf(
        "Make it warmer amber",
        "Switch to frosted glass",
        "Use Playfair editorial font",
        "Make corners sharper",
        "Show live seconds"
    )

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 4.dp)
        ) {
            items(state.chatHistory, key = { it.id }) { msg ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (msg.isUser) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                        else MaterialTheme.colorScheme.surface,
                        modifier = Modifier.border(
                            1.dp,
                            if (msg.isUser) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                            else MaterialTheme.colorScheme.outlineVariant,
                            RoundedCornerShape(16.dp)
                        )
                    ) {
                        Text(
                            text = msg.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }
            }
            if (isLoading) {
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(8.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        Text(
                            text = (state.aiState as AiGenerationState.Loading).status,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            if (state.aiState is AiGenerationState.Error) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.error.copy(alpha = 0.14f))
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.ErrorOutline, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                        Text(
                            text = (state.aiState as AiGenerationState.Error).message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 12.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                quickTweaks.forEach { tweak ->
                    FilterChip(
                        selected = false,
                        enabled = !isLoading,
                        onClick = { onRefine(tweak) },
                        label = { Text(tweak, style = MaterialTheme.typography.bodySmall) }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    enabled = !isLoading,
                    placeholder = { Text("Ask AI to refine this widget…") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("refine_prompt_input")
                )
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .size(48.dp)
                        .clickable(enabled = !isLoading && input.isNotBlank()) {
                            onRefine(input)
                            input = ""
                        }
                        .testTag("refine_send_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.AutoMirrored.Filled.Send,
                            contentDescription = stringResource(R.string.cd_send_prompt),
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VisualBlocksPane(
    name: String,
    spec: WidgetSpec,
    telemetry: DeviceTelemetry,
    onNameChange: (String) -> Unit,
    onSpecChange: (WidgetSpec) -> Unit,
    onPermissionGranted: () -> Unit,
    onSelectWeatherCity: (CitySearchResult) -> Unit,
    onRefreshWeather: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showMediaDisclosure by remember { mutableStateOf(false) }
    var showCalendarRationale by remember { mutableStateOf(false) }
    var showAppPicker by remember { mutableStateOf(false) }
    var cityQuery by remember(spec.weatherCity) { mutableStateOf(spec.weatherCity) }
    var cityResults by remember { mutableStateOf<List<CitySearchResult>>(emptyList()) }
    var citySearching by remember { mutableStateOf(false) }
    var cityError by remember { mutableStateOf<String?>(null) }

    val hasMediaAccess = remember(spec.layout, spec.primaryBinding) {
        NowPlayingHub.hasNotificationAccess(context)
    }
    var hasCalendarAccess by remember(spec.layout, spec.primaryBinding) {
        mutableStateOf(CalendarEventProvider.hasPermission(context))
    }

    val calendarLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCalendarAccess = granted
        if (granted) onPermissionGranted()
    }

    val isNowPlaying = spec.layout == WidgetLayout.NOW_PLAYING_CARD ||
        spec.layout == WidgetLayout.NOW_PLAYING_MINI ||
        spec.primaryBinding == WidgetDataBinding.MEDIA_NOW_PLAYING
    val isCalendar = spec.layout == WidgetLayout.CALENDAR_AGENDA ||
        spec.primaryBinding == WidgetDataBinding.NEXT_EVENTS
    val isWeather = spec.layout == WidgetLayout.WEATHER_CURRENT ||
        spec.layout == WidgetLayout.WEATHER_HOURLY ||
        spec.layout == WidgetLayout.WEATHER_DAILY ||
        spec.primaryBinding == WidgetDataBinding.WEATHER_CURRENT ||
        spec.primaryBinding == WidgetDataBinding.WEATHER_HOURLY ||
        spec.primaryBinding == WidgetDataBinding.WEATHER_DAILY

    val launchableApps = remember(spec.tapAction) {
        if (spec.tapAction != WidgetTapAction.LAUNCH_APP) emptyList()
        else {
            val pm = context.packageManager
            val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            pm.queryIntentActivities(intent, 0)
                .mapNotNull { info ->
                    val pkg = info.activityInfo?.packageName ?: return@mapNotNull null
                    val label = info.loadLabel(pm)?.toString().orEmpty().ifBlank { pkg }
                    pkg to label
                }
                .distinctBy { it.first }
                .sortedBy { it.second.lowercase() }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SectionBlock("Identity & Content") {
            OutlinedTextField(
                value = name,
                onValueChange = onNameChange,
                label = { Text("Saved Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = spec.title,
                onValueChange = { onSpecChange(spec.copy(title = it.take(36))) },
                label = { Text("Widget Title") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = spec.subtitle,
                    onValueChange = { onSpecChange(spec.copy(subtitle = it.take(50))) },
                    label = { Text("Subtitle") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = spec.badgeText,
                    onValueChange = { onSpecChange(spec.copy(badgeText = it.take(12))) },
                    label = { Text("Badge") },
                    singleLine = true,
                    modifier = Modifier.width(108.dp)
                )
            }
            if (spec.layout == WidgetLayout.EDITORIAL_QUOTE) {
                OutlinedTextField(
                    value = spec.noteBody,
                    onValueChange = { onSpecChange(spec.copy(noteBody = it.take(180))) },
                    label = { Text("Quote / Note") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (spec.layout == WidgetLayout.COUNTDOWN_BEACON) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = spec.countdownTargetLabel,
                        onValueChange = { onSpecChange(spec.copy(countdownTargetLabel = it.take(28))) },
                        label = { Text("Event Label") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = spec.countdownDaysOffset.toString(),
                        onValueChange = {
                            it.toIntOrNull()?.let { d -> onSpecChange(spec.copy(countdownDaysOffset = d.coerceIn(-365, 3650))) }
                        },
                        label = { Text("Days") },
                        singleLine = true,
                        modifier = Modifier.width(96.dp)
                    )
                }
            }
            if (spec.layout == WidgetLayout.DUAL_COUNTER) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = spec.counterValue.toString(),
                        onValueChange = {
                            it.toIntOrNull()?.let { v -> onSpecChange(spec.copy(counterValue = v.coerceIn(0, 99999))) }
                        },
                        label = { Text("Count") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = spec.counterGoal.toString(),
                        onValueChange = {
                            it.toIntOrNull()?.let { g -> onSpecChange(spec.copy(counterGoal = g.coerceIn(1, 99999))) }
                        },
                        label = { Text("Goal") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        SectionBlock("Layout & Size") {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                WidgetSize.entries.forEach { size ->
                    FilterChip(
                        selected = spec.size == size,
                        onClick = { onSpecChange(spec.copy(size = size)) },
                        label = { Text(size.label) }
                    )
                }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                WidgetLayout.entries.forEach { layout ->
                    FilterChip(
                        selected = spec.layout == layout,
                        onClick = { onSpecChange(spec.copy(layout = layout)) },
                        label = { Text(layout.label) }
                    )
                }
            }
        }

        SectionBlock("Live Data Source") {
            Text("Primary Data", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                WidgetDataBinding.entries.forEach { binding ->
                    FilterChip(
                        selected = spec.primaryBinding == binding,
                        onClick = { onSpecChange(spec.copy(primaryBinding = binding)) },
                        label = { Text(binding.label) }
                    )
                }
            }
            if (spec.primaryBinding == WidgetDataBinding.CUSTOM) {
                OutlinedTextField(
                    value = spec.customValue,
                    onValueChange = { onSpecChange(spec.copy(customValue = it.take(24))) },
                    label = { Text("Custom Value") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (isWeather) {
                val cached = DeviceTelemetryProvider.resolveWeather(spec, telemetry)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = cityQuery,
                        onValueChange = { cityQuery = it; cityError = null },
                        label = { Text("Search City (no GPS)") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("weather_city_input")
                    )
                    OutlinedButton(
                        enabled = !citySearching && cityQuery.trim().length >= 2,
                        onClick = {
                            citySearching = true
                            cityError = null
                            scope.launch {
                                val res = OpenMeteoClient.searchCities(cityQuery)
                                citySearching = false
                                res.onSuccess { list ->
                                    cityResults = list
                                    if (list.isEmpty()) cityError = "No matching cities found."
                                }.onFailure { err ->
                                    cityError = err.localizedMessage ?: "City search failed."
                                }
                            }
                        },
                        modifier = Modifier.testTag("weather_city_search_button")
                    ) {
                        if (citySearching) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Filled.Search, contentDescription = "Search cities", modifier = Modifier.size(18.dp))
                        }
                    }
                }
                if (cityError != null) {
                    Text(cityError.orEmpty(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
                if (cityResults.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        cityResults.forEach { result ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        cityQuery = result.name
                                        cityResults = emptyList()
                                        onSelectWeatherCity(result)
                                    }
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                Text(result.displayLabel, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            Icons.Filled.Cloud,
                            contentDescription = null,
                            tint = if (cached != null) StudioEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        val statusText = when {
                            cached != null -> "${cached.cityName} · ${cached.updatedText}"
                            spec.weatherHasCity -> "${spec.weatherCity} · No cached data yet"
                            else -> "Pick a city to enable forecast"
                        }
                        Text(statusText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (spec.weatherHasCity) {
                        OutlinedButton(onClick = onRefreshWeather) {
                            Icon(Icons.Filled.Refresh, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Sync")
                        }
                    }
                }
                ToggleRow("Use Fahrenheit (°F)", spec.weatherUseFahrenheit) {
                    onSpecChange(spec.copy(weatherUseFahrenheit = it))
                }
                Text(
                    text = OpenMeteoClient.ATTRIBUTION_TEXT,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (isNowPlaying) {
                ToggleRow("Album-Art Colors (4.5:1+ contrast)", spec.artColors) {
                    onSpecChange(spec.copy(artColors = it))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            Icons.Filled.MusicNote,
                            contentDescription = null,
                            tint = if (hasMediaAccess) StudioEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (hasMediaAccess) "Media session access enabled" else "Media session access needed for live track",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedButton(
                        onClick = { showMediaDisclosure = true },
                        modifier = Modifier.testTag("editor_media_access_button")
                    ) {
                        Text(if (hasMediaAccess) "Settings" else "Enable")
                    }
                }
            }
            if (isCalendar) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            Icons.Filled.CalendarMonth,
                            contentDescription = null,
                            tint = if (hasCalendarAccess) StudioEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (hasCalendarAccess) "Calendar access granted" else "Calendar permission needed for events",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (!hasCalendarAccess) {
                        OutlinedButton(
                            onClick = { showCalendarRationale = true },
                            modifier = Modifier.testTag("editor_calendar_access_button")
                        ) {
                            Text("Allow")
                        }
                    }
                }
            }
        }

        SectionBlock("Tap Action") {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                WidgetTapAction.entries.forEach { action ->
                    FilterChip(
                        selected = spec.tapAction == action,
                        onClick = { onSpecChange(spec.copy(tapAction = action)) },
                        label = { Text(action.label) },
                        modifier = Modifier.testTag("tap_action_${action.id}")
                    )
                }
            }
            if (spec.tapAction == WidgetTapAction.LAUNCH_APP) {
                val selectedLabel = launchableApps.firstOrNull { it.first == spec.tapTargetPackage }?.second
                    ?: spec.tapTargetPackage.ifBlank { "Choose installed app" }
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { showAppPicker = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tap_action_app_picker")
                    ) {
                        Icon(Icons.Filled.OpenInNew, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(selectedLabel)
                    }
                    DropdownMenu(
                        expanded = showAppPicker,
                        onDismissRequest = { showAppPicker = false }
                    ) {
                        if (launchableApps.isEmpty()) {
                            DropdownMenuItem(
                                text = { Text("No launcher apps found") },
                                onClick = { showAppPicker = false }
                            )
                        } else {
                            launchableApps.forEach { (pkg, label) ->
                                DropdownMenuItem(
                                    text = { Text(label) },
                                    onClick = {
                                        onSpecChange(spec.copy(tapTargetPackage = pkg))
                                        showAppPicker = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
            if (spec.layout == WidgetLayout.DUAL_COUNTER) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        Icons.Filled.TouchApp,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Tap Counter widgets always increment on tap.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        SectionBlock("Surface, Colors & Fonts") {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                WidgetSurface.entries.forEach { surface ->
                    FilterChip(
                        selected = spec.surface == surface,
                        onClick = { onSpecChange(spec.copy(surface = surface)) },
                        label = { Text(surface.label) }
                    )
                }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                WidgetFont.entries.forEach { font ->
                    FilterChip(
                        selected = spec.font == font,
                        onClick = { onSpecChange(spec.copy(font = font)) },
                        label = { Text(font.label) }
                    )
                }
            }
            Text("Backdrop Palette", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                bgSwatches.forEach { (start, end) ->
                    val isLightBg = start.startsWith("#F")
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(hexToColor(start))
                            .border(
                                width = if (spec.bgStartHex.equals(start, true)) 3.dp else 1.dp,
                                color = if (spec.bgStartHex.equals(start, true)) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.outline,
                                shape = CircleShape
                            )
                            .clickable {
                                onSpecChange(
                                    spec.copy(
                                        bgStartHex = start,
                                        bgEndHex = end,
                                        textPrimaryHex = if (isLightBg) "#1C1917" else "#F8FAFC",
                                        textMutedHex = if (isLightBg) "#57534E" else "#94A3B8"
                                    )
                                )
                            }
                    )
                }
            }
            Text("Accent Color", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                accentSwatches.forEach { hex ->
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(hexToColor(hex))
                            .border(
                                width = if (spec.accentHex.equals(hex, true)) 3.dp else 1.dp,
                                color = if (spec.accentHex.equals(hex, true)) Color.White else Color.Transparent,
                                shape = CircleShape
                            )
                            .clickable { onSpecChange(spec.copy(accentHex = hex)) }
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                WidgetAlignment.entries.forEach { align ->
                    FilterChip(
                        selected = spec.alignment == align,
                        onClick = { onSpecChange(spec.copy(alignment = align)) },
                        label = { Text(align.label) }
                    )
                }
            }
        }

        SectionBlock("Geometry & Effects") {
            SliderRow("Corner Radius", "${spec.cornerRadiusDp}dp", spec.cornerRadiusDp.toFloat(), 0f..38f) {
                onSpecChange(spec.copy(cornerRadiusDp = it.toInt()))
            }
            SliderRow("Padding", "${spec.paddingDp}dp", spec.paddingDp.toFloat(), 10f..28f) {
                onSpecChange(spec.copy(paddingDp = it.toInt()))
            }
            SliderRow("Border", String.format("%.1fdp", spec.borderWidthDp), spec.borderWidthDp, 0f..3f) {
                onSpecChange(spec.copy(borderWidthDp = it))
            }
            SliderRow("Opacity", "${(spec.surfaceOpacity * 100).toInt()}%", spec.surfaceOpacity, 0.35f..1f) {
                onSpecChange(spec.copy(surfaceOpacity = it))
            }
            ToggleRow("Top Badge Pill", spec.showBadge) { onSpecChange(spec.copy(showBadge = it)) }
            ToggleRow("Progress Bar", spec.showSecondaryBar) { onSpecChange(spec.copy(showSecondaryBar = it)) }
            ToggleRow("Ambient Accent Glow", spec.showGlow) { onSpecChange(spec.copy(showGlow = it)) }
            ToggleRow("24-Hour Clock", spec.use24Hour) { onSpecChange(spec.copy(use24Hour = it)) }
            ToggleRow("Show Live Seconds", spec.showSeconds) { onSpecChange(spec.copy(showSeconds = it)) }
            ToggleRow("Motion Tilt Parallax", spec.enableMotionTilt) { onSpecChange(spec.copy(enableMotionTilt = it)) }
        }
    }

    if (showMediaDisclosure) {
        AlertDialog(
            onDismissRequest = { showMediaDisclosure = false },
            title = { Text("Media Session Access") },
            text = {
                Text("WidgetForge uses Notification Access solely to read active media playback metadata (track title, artist, and album art) from MediaSessionManager. It never reads, stores, or uploads your notification content.")
            },
            confirmButton = {
                TextButton(onClick = {
                    showMediaDisclosure = false
                    runCatching {
                        context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                    }
                }) { Text("Open Settings") }
            },
            dismissButton = {
                TextButton(onClick = { showMediaDisclosure = false }) { Text("Cancel") }
            }
        )
    }

    if (showCalendarRationale) {
        AlertDialog(
            onDismissRequest = { showCalendarRationale = false },
            title = { Text("Calendar Access") },
            text = {
                Text("Calendar Agenda widgets display your next upcoming event titles and times directly from your device calendar. Data stays local on your device and is never uploaded.")
            },
            confirmButton = {
                TextButton(onClick = {
                    showCalendarRationale = false
                    calendarLauncher.launch(Manifest.permission.READ_CALENDAR)
                }) { Text("Allow Calendar") }
            },
            dismissButton = {
                TextButton(onClick = { showCalendarRationale = false }) { Text("Not now") }
            }
        )
    }
}

@Composable
private fun CodeIdePane(
    codeText: String,
    codeError: String?,
    onCodeChange: (String) -> Unit,
    onFormat: () -> Unit,
    onShareJson: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    var theme by remember { mutableStateOf(CodeEditorTheme.OBSIDIAN) }
    val visualTransformation = remember(theme) {
        VisualTransformation { text ->
            TransformedText(JsonSyntaxHighlighter.highlight(text.text, theme), OffsetMapping.Identity)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                CodeEditorTheme.entries.forEach { t ->
                    FilterChip(
                        selected = theme == t,
                        onClick = { theme = t },
                        label = { Text(t.label, fontSize = 11.sp) }
                    )
                }
            }
            Row {
                IconButton(onClick = onFormat, modifier = Modifier.testTag("code_format_button")) {
                    Icon(Icons.AutoMirrored.Filled.FormatAlignLeft, contentDescription = stringResource(R.string.cd_format_code))
                }
                IconButton(onClick = { clipboard.setText(AnnotatedString(codeText)) }, modifier = Modifier.testTag("code_copy_button")) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = stringResource(R.string.cd_copy_code))
                }
                IconButton(onClick = {
                    clipboard.getText()?.text?.let { onCodeChange(it) }
                }, modifier = Modifier.testTag("code_paste_button")) {
                    Icon(Icons.Filled.ContentPaste, contentDescription = stringResource(R.string.cd_import_code))
                }
                IconButton(onClick = onShareJson, modifier = Modifier.testTag("code_share_button")) {
                    Icon(Icons.Filled.Share, contentDescription = stringResource(R.string.action_export_json))
                }
            }
        }

        // Validation status strip
        AnimatedVisibility(visible = true) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (codeError == null) StudioEmerald.copy(alpha = 0.14f)
                        else MaterialTheme.colorScheme.error.copy(alpha = 0.14f)
                    )
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (codeError == null) Icons.Filled.CheckCircle else Icons.Filled.ErrorOutline,
                    contentDescription = null,
                    tint = if (codeError == null) StudioEmerald else MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = codeError ?: "Valid WidgetSpec JSON — live preview synced",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 11.sp,
                    color = if (codeError == null) StudioEmerald else MaterialTheme.colorScheme.error,
                    maxLines = 2
                )
            }
        }

        // Code Editor Canvas
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(theme.background)
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                .padding(14.dp)
                .verticalScroll(rememberScrollState())
        ) {
            BasicTextField(
                value = codeText,
                onValueChange = onCodeChange,
                textStyle = TextStyle(
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    color = theme.baseText
                ),
                cursorBrush = SolidColor(theme.keyColor),
                visualTransformation = visualTransformation,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("code_editor_input")
            )
        }
    }
}

@Composable
private fun SectionBlock(title: String, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        content()
    }
}

@Composable
private fun SliderRow(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodyMedium)
            Text(valueText, fontFamily = JetBrainsMonoFamily, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
        }
        Slider(value = value, onValueChange = onChange, valueRange = range)
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
