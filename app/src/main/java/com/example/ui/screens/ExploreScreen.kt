package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.WidgetDataBinding
import com.example.model.WidgetLayout
import com.example.model.WidgetTemplate
import com.example.model.WidgetTemplates
import com.example.telemetry.CalendarEventProvider
import com.example.telemetry.DeviceTelemetry
import com.example.ui.EditorMode
import com.example.ui.components.WidgetPreviewCard
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.SpaceGroteskFamily
import com.example.ui.theme.StudioEmerald

@Composable
fun ExploreScreen(
    telemetry: DeviceTelemetry,
    favoriteIds: Set<String>,
    recentIds: List<String>,
    onToggleFavorite: (String) -> Unit,
    onUseTemplate: (WidgetTemplate, EditorMode) -> Unit,
    onImportJson: (String) -> String?,
    onPermissionGranted: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var category by remember { mutableStateOf("All") }
    var showImportDialog by remember { mutableStateOf(false) }
    var importText by remember { mutableStateOf("") }
    var importError by remember { mutableStateOf<String?>(null) }

    var pendingCalendarPick by remember { mutableStateOf<Pair<WidgetTemplate, EditorMode>?>(null) }
    var showCalendarRationale by remember { mutableStateOf(false) }

    val calendarLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onPermissionGranted()
        pendingCalendarPick?.let { (tpl, mode) -> onUseTemplate(tpl, mode) }
        pendingCalendarPick = null
    }

    fun selectTemplate(tpl: WidgetTemplate, mode: EditorMode) {
        val needsCalendar = tpl.spec.layout == WidgetLayout.CALENDAR_AGENDA ||
            tpl.spec.primaryBinding == WidgetDataBinding.NEXT_EVENTS
        if (needsCalendar && !CalendarEventProvider.hasPermission(context)) {
            pendingCalendarPick = tpl to mode
            showCalendarRationale = true
        } else {
            onUseTemplate(tpl, mode)
        }
    }

    val allCategories = remember { listOf("All", "Favorites") + WidgetTemplates.allCategories.drop(1) }
    val filtered = remember(category, favoriteIds) {
        when (category) {
            "All" -> WidgetTemplates.templates
            "Favorites" -> WidgetTemplates.templates.filter { it.id in favoriteIds }
            else -> WidgetTemplates.templates.filter { it.category.equals(category, ignoreCase = true) }
        }
    }
    val recentTemplates = remember(recentIds) {
        recentIds.mapNotNull { id -> WidgetTemplates.templates.firstOrNull { it.id == id } }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val twoColumn = maxWidth >= 600.dp

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Explore Templates",
                            fontFamily = SpaceGroteskFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 28.sp,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "All ${WidgetTemplates.templates.size} studio templates unlocked free.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedButton(
                        onClick = { showImportDialog = true; importError = null },
                        modifier = Modifier.testTag("explore_import_json_button")
                    ) {
                        Icon(Icons.Filled.FileOpen, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Import")
                    }
                }
            }

            if (recentTemplates.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Recently Used", style = MaterialTheme.typography.titleMedium)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(recentTemplates, key = { "recent_${it.id}" }) { tpl ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    modifier = Modifier
                                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
                                        .clickable { selectTemplate(tpl, EditorMode.VISUAL) }
                                        .padding(horizontal = 14.dp, vertical = 10.dp)
                                ) {
                                    Text(tpl.name, style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(allCategories) { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat) }
                        )
                    }
                }
            }

            if (twoColumn) {
                val rows = filtered.chunked(2)
                items(rows.size) { rowIdx ->
                    val pair = rows[rowIdx]
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        pair.forEach { template ->
                            TemplateCardItem(
                                template = template,
                                telemetry = telemetry,
                                isFavorite = template.id in favoriteIds,
                                onToggleFavorite = { onToggleFavorite(template.id) },
                                onSelect = { mode -> selectTemplate(template, mode) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            } else {
                items(filtered, key = { it.id }) { template ->
                    TemplateCardItem(
                        template = template,
                        telemetry = telemetry,
                        isFavorite = template.id in favoriteIds,
                        onToggleFavorite = { onToggleFavorite(template.id) },
                        onSelect = { mode -> selectTemplate(template, mode) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }

    if (showCalendarRationale) {
        AlertDialog(
            onDismissRequest = {
                showCalendarRationale = false
                pendingCalendarPick?.let { (tpl, mode) -> onUseTemplate(tpl, mode) }
                pendingCalendarPick = null
            },
            title = { Text("Calendar Access") },
            text = {
                Text("This agenda widget shows your next upcoming events directly from your device calendar. We only read event titles and start times locally — nothing is uploaded.")
            },
            confirmButton = {
                TextButton(onClick = {
                    showCalendarRationale = false
                    calendarLauncher.launch(Manifest.permission.READ_CALENDAR)
                }) { Text("Allow Calendar") }
            },
            dismissButton = {
                TextButton(onClick = {
                    showCalendarRationale = false
                    pendingCalendarPick?.let { (tpl, mode) -> onUseTemplate(tpl, mode) }
                    pendingCalendarPick = null
                }) { Text("Not now") }
            }
        )
    }

    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = { Text("Import Widget JSON") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = importText,
                        onValueChange = { importText = it; importError = null },
                        label = { Text("Paste WidgetForge JSON") },
                        minLines = 5,
                        maxLines = 9,
                        modifier = Modifier.fillMaxWidth().testTag("import_json_input")
                    )
                    if (importError != null) {
                        Text(importError.orEmpty(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val err = onImportJson(importText)
                    if (err == null) {
                        showImportDialog = false
                        importText = ""
                    } else {
                        importError = err
                    }
                }) { Text("Load Widget") }
            },
            dismissButton = {
                TextButton(onClick = { showImportDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun TemplateCardItem(
    template: WidgetTemplate,
    telemetry: DeviceTelemetry,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onSelect: (EditorMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(24.dp))
            .testTag("template_card_${template.id}"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            WidgetPreviewCard(
                spec = template.spec,
                telemetry = telemetry,
                modifier = Modifier.fillMaxWidth(),
                onClick = { onSelect(EditorMode.VISUAL) }
            )
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(template.name, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    Text(template.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = "Favorite template",
                        tint = if (isFavorite) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clickable { onSelect(EditorMode.VISUAL) }
                        .testTag("use_template_${template.id}")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                        Icon(Icons.Filled.Tune, null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(6.dp))
                        Text("Customize", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = StudioEmerald.copy(alpha = 0.12f),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clickable { onSelect(EditorMode.CODE) }
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                        Icon(Icons.Filled.Code, null, modifier = Modifier.size(16.dp), tint = StudioEmerald)
                        Spacer(Modifier.width(6.dp))
                        Text("Code", style = MaterialTheme.typography.labelLarge, color = StudioEmerald)
                    }
                }
            }
        }
    }
}
