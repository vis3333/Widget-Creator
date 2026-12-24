package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.configureAppCheck
import com.example.ui.EditorMode
import com.example.ui.MainViewModel
import com.example.ui.StudioTab
import com.example.ui.screens.CreateAiScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.LabSimulatorScreen
import com.example.ui.screens.StudioHomeScreen
import com.example.ui.screens.WidgetEditorScreen
import com.example.ui.theme.WidgetForgeTheme
import com.example.widget.EXTRA_OPEN_WIDGET_ID

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent before any UI or Firebase calls
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        val initialWidgetId = intent?.getLongExtra(EXTRA_OPEN_WIDGET_ID, -1L) ?: -1L

        setContent {
            val darkTheme by viewModel.darkTheme.collectAsStateWithLifecycle()

            LaunchedEffect(initialWidgetId) {
                if (initialWidgetId > 0L) {
                    viewModel.openWidgetById(initialWidgetId)
                }
            }

            WidgetForgeTheme(darkTheme = darkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    WidgetForgeApp(viewModel = viewModel)
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (!intent.getStringExtra("FIREBASE_APPCHECK_DEBUG_TOKEN").isNullOrBlank()) {
            configureAppCheck(this, intent)
        }
        val openId = intent.getLongExtra(EXTRA_OPEN_WIDGET_ID, -1L)
        if (openId > 0L) {
            viewModel.openWidgetById(openId)
        }
    }
}

@Composable
private fun WidgetForgeApp(viewModel: MainViewModel) {
    val widgets by viewModel.savedWidgets.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val darkTheme by viewModel.darkTheme.collectAsStateWithLifecycle()
    val telemetry by viewModel.telemetry.collectAsStateWithLifecycle()
    val createAiState by viewModel.createAiState.collectAsStateWithLifecycle()
    val editorState by viewModel.editor.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()
    val favoriteTemplateIds by viewModel.favoriteTemplateIds.collectAsStateWithLifecycle()
    val recentTemplateIds by viewModel.recentTemplateIds.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(toastMessage) {
        toastMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeToast()
        }
    }

    if (editorState.isOpen) {
        Box(modifier = Modifier.fillMaxSize()) {
            WidgetEditorScreen(
                state = editorState,
                telemetry = telemetry,
                onBack = viewModel::closeEditor,
                onModeChange = viewModel::setEditorMode,
                onNameChange = viewModel::updateEditorName,
                onSpecChange = viewModel::updateSpec,
                onCodeChange = viewModel::updateCodeText,
                onFormatCode = viewModel::formatCode,
                onRefine = viewModel::refineCurrentWidget,
                onSave = { viewModel.saveEditorWidget() },
                onPin = viewModel::saveAndPinCurrent,
                onExportPng = { viewModel.exportPng(editorState.spec) },
                onExportJson = { viewModel.exportJson(editorState.spec) },
                onIncrementCounter = viewModel::incrementEditorCounter,
                onPermissionGranted = viewModel::refreshTelemetryNow,
                onSelectWeatherCity = viewModel::selectWeatherCity,
                onRefreshWeather = viewModel::refreshWeatherForCurrentSpec
            )
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(bottom = 16.dp)
            )
        }
        return
    }

    val navItems = listOf(
        Triple(StudioTab.STUDIO, stringResource(R.string.nav_studio), Icons.Filled.Dashboard to Icons.Outlined.Dashboard),
        Triple(StudioTab.CREATE, stringResource(R.string.nav_create), Icons.Filled.AutoAwesome to Icons.Outlined.AutoAwesome),
        Triple(StudioTab.EXPLORE, stringResource(R.string.nav_explore), Icons.Filled.Explore to Icons.Outlined.Explore),
        Triple(StudioTab.LAB, stringResource(R.string.nav_lab), Icons.Filled.Science to Icons.Outlined.Science)
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            floatingActionButton = {
                if (selectedTab != StudioTab.CREATE) {
                    FloatingActionButton(
                        onClick = { viewModel.selectTab(StudioTab.CREATE) },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.testTag("fab_create_widget")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = stringResource(R.string.cd_create_widget)
                        )
                    }
                }
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        navItems.forEach { (tab, label, icons) ->
                            val selected = selectedTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) icons.first else icons.second,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) },
                                modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                        Spacer(Modifier.weight(1f))
                        navItems.forEach { (tab, label, icons) ->
                            val selected = selectedTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) icons.first else icons.second,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) },
                                modifier = Modifier.testTag("rail_${tab.name.lowercase()}")
                            )
                        }
                        Spacer(Modifier.weight(1f))
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Crossfade(
                        targetState = selectedTab,
                        modifier = Modifier.widthIn(max = 1040.dp),
                        label = "tabCrossfade"
                    ) { tab ->
                        when (tab) {
                            StudioTab.STUDIO -> StudioHomeScreen(
                                widgets = widgets,
                                telemetry = telemetry,
                                selectedCategory = selectedCategory,
                                darkTheme = darkTheme,
                                onToggleTheme = viewModel::toggleTheme,
                                onSelectCategory = viewModel::selectCategory,
                                onOpenCreateAi = { viewModel.selectTab(StudioTab.CREATE) },
                                onOpenWidget = { w, mode -> viewModel.openSavedWidget(w, mode) },
                                onPinWidget = viewModel::pinSavedWidget,
                                onFavoriteWidget = viewModel::toggleFavorite,
                                onDuplicateWidget = viewModel::duplicateWidget,
                                onDeleteWidget = { viewModel.deleteWidget(it.id) },
                                onExportPng = { viewModel.exportPng(it.spec) },
                                onExportJson = { viewModel.exportJson(it.spec) },
                                onImportJson = viewModel::importJsonWidget,
                                onIncrementCounter = viewModel::incrementCounter
                            )
                            StudioTab.CREATE -> CreateAiScreen(
                                aiState = createAiState,
                                onGenerate = viewModel::generateFromCreatePrompt,
                                onClearError = viewModel::clearCreateError
                            )
                            StudioTab.EXPLORE -> ExploreScreen(
                                telemetry = telemetry,
                                favoriteIds = favoriteTemplateIds,
                                recentIds = recentTemplateIds,
                                onToggleFavorite = viewModel::toggleFavoriteTemplate,
                                onUseTemplate = { tpl, mode -> viewModel.openTemplate(tpl, mode) },
                                onImportJson = viewModel::importJsonWidget,
                                onPermissionGranted = viewModel::refreshTelemetryNow
                            )
                            StudioTab.LAB -> LabSimulatorScreen(
                                widgets = widgets,
                                telemetry = telemetry,
                                onPinWidget = viewModel::pinSavedWidget
                            )
                        }
                    }
                }
            }
        }
    }
}
