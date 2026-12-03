package com.minimal.launcher

import android.Manifest
import android.annotation.SuppressLint
import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import androidx.core.content.ContextCompat
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.minimal.launcher.data.AppDrawerStyle
import com.minimal.launcher.data.ChangelogCatalog
import com.minimal.launcher.data.GestureAction
import com.minimal.launcher.data.InstalledApp
import com.minimal.launcher.ui.AppDrawerScreen
import com.minimal.launcher.ui.DrawerToHomeDrag
import com.minimal.launcher.ui.HomeScreen
import com.minimal.launcher.ui.LauncherController
import com.minimal.launcher.ui.SetupScreen
import com.minimal.launcher.ui.components.IconPackStyle
import com.minimal.launcher.ui.components.LauncherWallpaper
import com.minimal.launcher.ui.components.LocalIconPackStyle
import com.minimal.launcher.ui.components.WallpaperStorage
import com.minimal.launcher.ui.components.WidgetPickerDialog
import com.minimal.launcher.ui.theme.AccentWhite
import com.minimal.launcher.ui.theme.MinimalLauncherTheme
import com.minimal.launcher.ui.theme.PureBlack
import com.minimal.launcher.ui.theme.resolveIsDarkTheme

private enum class LauncherRoute {
    HOME,
    DRAWER
}

class MainActivity : ComponentActivity() {

    private val viewModel: LauncherController by lazy {
        LauncherController.getInstance(application)
    }
    private val homePressCounter = mutableIntStateOf(0)
    private lateinit var appWidgetManager: AppWidgetManager
    private lateinit var appWidgetHost: AppWidgetHost
    private var pendingWidgetId: Int = AppWidgetManager.INVALID_APPWIDGET_ID
    private var pendingWidgetPage: Int = 0
    private var pendingWidgetInfo: AppWidgetProviderInfo? = null
    private var pendingPlaceholderWidgetId: Int? = null

    private val bindWidgetLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val id = pendingWidgetId
        val info = pendingWidgetInfo
        if (result.resultCode == RESULT_OK && id != AppWidgetManager.INVALID_APPWIDGET_ID) {
            configureOrAttachWidget(id, info, pendingWidgetPage)
        } else {
            if (id != AppWidgetManager.INVALID_APPWIDGET_ID) {
                appWidgetHost.deleteAppWidgetId(id)
            }
            pendingWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
            pendingWidgetInfo = null
        }
    }

    private val configureWidgetLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val id = pendingWidgetId
        if (result.resultCode == RESULT_OK && id != AppWidgetManager.INVALID_APPWIDGET_ID) {
            val (colSpan, rowSpan) = inferWidgetGridSpan(pendingWidgetInfo)
            viewModel.addHomeWidget(id, pendingWidgetPage, colSpan, rowSpan)
        } else if (id != AppWidgetManager.INVALID_APPWIDGET_ID) {
            appWidgetHost.deleteAppWidgetId(id)
        }
        pendingWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
        pendingWidgetInfo = null
    }

    private val defaultLauncherPicker = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        viewModel.refreshApps()
    }

    private val customWallpaperPicker = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null && WallpaperStorage.saveFromUri(this, uri)) {
            viewModel.bumpWallpaperRevision()
        }
    }

    private val packageReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            viewModel.refreshApps()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )

        appWidgetManager = AppWidgetManager.getInstance(this)
        appWidgetHost = AppWidgetHost(this, APPWIDGET_HOST_ID)

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addDataScheme("package")
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(packageReceiver, filter, RECEIVER_NOT_EXPORTED)
        } else {
            registerReceiver(packageReceiver, filter)
        }

        setContent {
            val uiState by viewModel.uiState.collectAsState()
            val pendingWidgetPicker by viewModel.pendingWidgetPickerSignal.collectAsState()
            val pendingFactoryReset by viewModel.pendingFactoryResetSignal.collectAsState()
            var currentRoute by remember { mutableStateOf(LauncherRoute.HOME) }
            var activeHomePageIndex by remember { mutableIntStateOf(0) }
            var widgetPickerTargetPage by remember { mutableStateOf<Int?>(null) }
            var handoffDrag by remember { mutableStateOf<DrawerToHomeDrag?>(null) }
            var handoffDropTrigger by remember { mutableIntStateOf(0) }
            var handoffCancelTrigger by remember { mutableIntStateOf(0) }
            var homeEditTrigger by remember { mutableIntStateOf(0) }
            val homePressCount by homePressCounter
            val isDarkTheme = resolveIsDarkTheme(uiState.themeMode)
            val usesDarkSystemBars = isDarkTheme || (uiState.setupCompleted && currentRoute == LauncherRoute.HOME)

            LaunchedEffect(usesDarkSystemBars) {
                enableEdgeToEdge(
                    statusBarStyle = if (usesDarkSystemBars) {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    },
                    navigationBarStyle = if (usesDarkSystemBars) {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    }
                )
            }

            MinimalLauncherTheme(themeMode = uiState.themeMode) {

                LaunchedEffect(pendingWidgetPicker) {
                    if (pendingWidgetPicker && viewModel.consumeAddWidgetRequest()) {
                        val page = activeHomePageIndex.coerceIn(0, (uiState.homePageCount - 1).coerceAtLeast(0))
                        currentRoute = LauncherRoute.HOME
                        widgetPickerTargetPage = page
                    }
                }

                LaunchedEffect(uiState.isLoading, uiState.setupCompleted) {
                    if (!uiState.isLoading && uiState.setupCompleted) {
                        maybeAttachDefaultClockWidget()
                    }
                }

                LaunchedEffect(pendingFactoryReset) {
                    if (pendingFactoryReset && viewModel.consumeFactoryResetRequest()) {
                        uiState.homeWidgets.forEach { appWidgetHost.deleteAppWidgetId(it.appWidgetId) }
                        viewModel.resetToFactoryDefaults()
                        currentRoute = LauncherRoute.HOME
                    }
                }

                CompositionLocalProvider(
                    LocalIconPackStyle provides IconPackStyle(
                        mode = uiState.iconPackMode,
                        tonePercent = uiState.iconPackTonePercent,
                        useMaterialYou = uiState.iconPackUseMaterialYou
                    )
                ) {

                LaunchedEffect(homePressCount) {
                    if (homePressCount > 0) {
                        viewModel.updateSearchQuery("")
                        currentRoute = LauncherRoute.HOME
                    }
                }

                val openSettings: () -> Unit = {
                    startActivity(SettingsActivity.createIntent(this))
                }

                val openHomeSettings: () -> Unit = {
                    startActivity(SettingsActivity.createHomeSettingsIntent(this))
                }

                val handleAppLaunch: (InstalledApp) -> Unit = { app ->
                    if (app.packageName == packageName) {
                        openSettings()
                    } else {
                        viewModel.launchApp(app)
                    }
                }

                when {
                    uiState.isLoading -> {
                        Surface(modifier = Modifier.fillMaxSize(), color = PureBlack) {
                            Box(contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = AccentWhite)
                            }
                        }
                    }

                    !uiState.setupCompleted -> {
                        SetupScreen(
                            uiState = uiState,
                            onSelectWallpaper = viewModel::setWallpaperId,
                            onPickCustomWallpaperImage = { customWallpaperPicker.launch("image/*") },
                            onOpenSystemWallpaperPicker = {
                                startActivity(WallpaperStorage.createSystemWallpaperPickerIntent())
                            },
                            onAddCategory = viewModel::addCategory,
                            onDeleteCategory = viewModel::deleteCategory,
                            onAutoCategorizeAll = viewModel::autoCategorizeRemaining,
                            onSetDefaultLauncher = {
                                defaultLauncherPicker.launch(viewModel.createSetDefaultLauncherIntent())
                            },
                            onFinishSetup = {
                                viewModel.completeSetup()
                                currentRoute = LauncherRoute.HOME
                            }
                        )
                    }

                    else -> {
                        BackHandler(enabled = currentRoute != LauncherRoute.HOME) {
                            currentRoute = when (currentRoute) {
                                LauncherRoute.DRAWER -> {
                                    viewModel.updateSearchQuery("")
                                    LauncherRoute.HOME
                                }
                                LauncherRoute.HOME -> LauncherRoute.HOME
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .pointerInput(Unit) {
                                    awaitEachGesture {
                                        val down = awaitFirstDown(
                                            requireUnconsumed = false,
                                            pass = PointerEventPass.Final
                                        )
                                        var dispatched = false
                                        try {
                                            while (true) {
                                                val event = awaitPointerEvent(PointerEventPass.Final)
                                                val currentHandoff = handoffDrag
                                                val lead = event.changes.firstOrNull { it.id == down.id }
                                                    ?: event.changes.firstOrNull()
                                                val anyPressed = event.changes.any { it.pressed }
                                                if (currentHandoff != null) {
                                                    if (anyPressed && lead != null && lead.pressed) {
                                                        handoffDrag = currentHandoff.copy(pointerInRoot = lead.position)
                                                    } else if (!anyPressed) {
                                                        dispatched = true
                                                        if (event.changes.any { it.previousPressed && !it.pressed }) {
                                                            handoffDropTrigger += 1
                                                        } else {
                                                            handoffCancelTrigger += 1
                                                        }
                                                        break
                                                    }
                                                } else if (!anyPressed) {
                                                    break
                                                }
                                            }
                                        } finally {
                                            if (handoffDrag != null && !dispatched) {
                                                handoffCancelTrigger += 1
                                            }
                                        }
                                    }
                                }
                        ) {
                            when (currentRoute) {
                                LauncherRoute.HOME -> HomeScreen(
                                    uiState = uiState,
                                    selfPackageName = packageName,
                                    appWidgetHost = appWidgetHost,
                                    externalDrag = handoffDrag,
                                    externalDropTrigger = handoffDropTrigger,
                                    externalCancelTrigger = handoffCancelTrigger,
                                    editHomeTrigger = homeEditTrigger,
                                    onExternalDragConsumed = { handoffDrag = null },
                                    onOpenDrawer = { currentRoute = LauncherRoute.DRAWER },
                                    onOpenSettings = openSettings,
                                    onOpenHomeSettings = openHomeSettings,
                                    onSelectWallpaper = viewModel::setWallpaperId,
                                    onPickCustomWallpaperImage = { customWallpaperPicker.launch("image/*") },
                                    onOpenSystemWallpaperPicker = {
                                        startActivity(WallpaperStorage.createSystemWallpaperPickerIntent())
                                    },
                                    onPageChanged = { activeHomePageIndex = it },
                                    onLaunchApp = handleAppLaunch,
                                    onUnpinApp = viewModel::togglePin,
                                    onUnpinApps = viewModel::unpinApps,
                                    onOpenAppInfo = viewModel::openAppInfo,
                                    onUninstallApp = viewModel::requestUninstall,
                                    onMoveHomeApp = viewModel::movePinnedApp,
                                    onMoveHomeAppToPage = viewModel::moveHomeAppToPage,
                                    onMoveHomeAppsToPage = viewModel::moveHomeAppsToPage,
                                    onMoveHomeAppsBatch = viewModel::moveHomeAppsBatch,
                                    onSetHomeAppPosition = viewModel::setHomeAppPosition,
                                    onCreateHomeFolder = viewModel::createHomeFolderWithApps,
                                    onMoveAppsToHomeFolder = viewModel::moveAppsToHomeFolder,
                                    onRemoveAppFromHomeFolder = viewModel::removeAppFromHomeFolder,
                                    onMoveHomeFolderPosition = viewModel::moveHomeFolderPosition,
                                    onRenameHomeFolder = viewModel::renameHomeFolder,
                                    onSetHomeFolderStyle = viewModel::setHomeFolderStyle,
                                    onDeleteHomeFolder = viewModel::deleteHomeFolder,
                                    onToggleDockApp = viewModel::toggleDockApp,
                                    onAddAppsToDock = viewModel::addAppsToDock,
                                    onInsertAppsToDock = viewModel::insertAppsToDock,
                                    onRemoveDockApp = viewModel::removeDockApp,
                                    onMoveDockApp = viewModel::moveDockApp,
                                    onToggleShowDock = viewModel::setShowDock,
                                    onToggleMinimalMode = viewModel::setMinimalMode,
                                    onCycleDrawerStyle = {
                                        val entries = AppDrawerStyle.entries
                                        val next = entries[(entries.indexOf(uiState.drawerStyle) + 1) % entries.size]
                                        viewModel.setDrawerStyle(next)
                                    },
                                    onMoveWidgetToPage = viewModel::moveHomeWidgetToPage,
                                    onMoveHomeWidgetGrid = viewModel::moveHomeWidgetGrid,
                                    onAddWidgetForPage = { page -> widgetPickerTargetPage = page },
                                    onBindWidgetPlaceholder = { placeholder ->
                                        pendingPlaceholderWidgetId = placeholder.appWidgetId
                                        widgetPickerTargetPage = placeholder.pageIndex
                                    },
                                    onRemoveWidget = { id ->
                                        appWidgetHost.deleteAppWidgetId(id)
                                        viewModel.removeHomeWidget(id)
                                    },
                                    onAddPage = viewModel::addHomePage,
                                    onRemovePage = { page ->
                                        val removedIds = viewModel.removeHomePage(page)
                                        removedIds.forEach { appWidgetHost.deleteAppWidgetId(it) }
                                    },
                                    onDownloadUpdate = viewModel::downloadAndInstallUpdate,
                                    onGesture = { action ->
                                        when (action) {
                                            GestureAction.OPEN_DRAWER -> currentRoute = LauncherRoute.DRAWER
                                            GestureAction.OPEN_SEARCH -> {
                                                viewModel.updateSearchQuery("")
                                                currentRoute = LauncherRoute.DRAWER
                                            }
                                            GestureAction.OPEN_NOTIFICATIONS -> expandNotificationsPanel()
                                            GestureAction.OPEN_SETTINGS -> openSettings()
                                            GestureAction.EDIT_HOME -> homeEditTrigger += 1
                                            GestureAction.TOGGLE_MINIMAL_MODE -> viewModel.setMinimalMode(!uiState.minimalMode)
                                            GestureAction.LAUNCH_APP -> {
                                                val targetPkg = uiState.gestureAppTargets.values.firstOrNull()
                                                val targetApp = uiState.visibleApps.firstOrNull { it.packageName == targetPkg }
                                                if (targetApp != null) handleAppLaunch(targetApp)
                                            }
                                            GestureAction.NONE -> Unit
                                        }
                                    }
                                )

                                LauncherRoute.DRAWER -> AppDrawerScreen(
                                    uiState = uiState,
                                    selfPackageName = packageName,
                                    onBackHome = {
                                        viewModel.updateSearchQuery("")
                                        currentRoute = LauncherRoute.HOME
                                    },
                                    onOpenSettings = openSettings,
                                    onSearchQueryChange = viewModel::updateSearchQuery,
                                    onToggleCategory = viewModel::toggleCategoryExpanded,
                                    onRenameCategory = viewModel::renameCategory,
                                    onMoveAppsToFolder = viewModel::moveAppsToFolder,
                                    onRemoveAppsFromFolder = viewModel::removeAppsFromFolder,
                                    onCreateFolderWithApps = viewModel::createFolderWithApps,
                                    onLaunchApp = handleAppLaunch,
                                    onAssignCategory = viewModel::assignAppToCategory,
                                    onTogglePin = viewModel::togglePin,
                                    onPinAppsToHome = { pkgs -> viewModel.pinAppsToHome(pkgs, activeHomePageIndex) },
                                    onAddAppsToDock = viewModel::addAppsToDock,
                                    onRemoveDockApp = viewModel::removeDockApp,
                                    onDragPinToHome = { pkg ->
                                        viewModel.pinAppsToHome(setOf(pkg), activeHomePageIndex)
                                        viewModel.updateSearchQuery("")
                                        currentRoute = LauncherRoute.HOME
                                    },
                                    onDropPinToHome = { pkgs ->
                                        viewModel.pinAppsToHome(pkgs, activeHomePageIndex)
                                        viewModel.updateSearchQuery("")
                                        currentRoute = LauncherRoute.HOME
                                    },
                                    onHandoffDragToHome = { leadApp, pkgs, ptr ->
                                        viewModel.updateSearchQuery("")
                                        handoffDrag = DrawerToHomeDrag(leadApp, pkgs, ptr)
                                        currentRoute = LauncherRoute.HOME
                                    },
                                    onHideApp = viewModel::hideApp,
                                    onOpenAppInfo = viewModel::openAppInfo,
                                    onUninstallApp = viewModel::requestUninstall,
                                    onCycleDrawerStyle = {
                                        val entries = AppDrawerStyle.entries
                                        val next = entries[(entries.indexOf(uiState.drawerStyle) + 1) % entries.size]
                                        viewModel.setDrawerStyle(next)
                                    },
                                    onToggleMinimalMode = viewModel::setMinimalMode,
                                    onCreateDrawerFolder = viewModel::createDrawerFolder,
                                    onRenameDrawerFolder = viewModel::renameDrawerFolder,
                                    onDeleteDrawerFolder = viewModel::deleteDrawerFolder,
                                    onAddAppsToDrawerFolder = viewModel::addAppsToDrawerFolder,
                                    onRemoveAppFromDrawerFolder = viewModel::removeAppFromDrawerFolder,
                                    onCloneApp = viewModel::cloneApp,
                                    onRemoveClonedApp = viewModel::removeClonedApp
                                )
                            }
                        }

                        widgetPickerTargetPage?.let { targetPage ->
                            WidgetPickerDialog(
                                onDismiss = {
                                    widgetPickerTargetPage = null
                                    pendingPlaceholderWidgetId = null
                                },
                                onSelectProvider = { info ->
                                    widgetPickerTargetPage = null
                                    startAddWidgetFlow(info, targetPage)
                                }
                            )
                        }

                        if (uiState.setupCompleted && uiState.lastSeenChangelogVersionCode < uiState.currentVersionCode) {
                            val latest = ChangelogCatalog.latest()
                            AlertDialog(
                                onDismissRequest = { viewModel.markChangelogSeen(uiState.currentVersionCode) },
                                title = { Text("What's New in v${uiState.currentVersionName}") },
                                text = {
                                    LazyColumn(
                                        modifier = Modifier.heightIn(max = 300.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        items(latest.highlights) { bullet ->
                                            Text(
                                                text = "• $bullet",
                                                style = MaterialTheme.typography.bodyMedium
                                            )
                                        }
                                    }
                                },
                                confirmButton = {
                                    TextButton(onClick = { viewModel.markChangelogSeen(uiState.currentVersionCode) }) {
                                        Text("Got it")
                                    }
                                }
                            )
                        }
                    }
                }
                }
            }
        }
    }

    private fun findDefaultClockWidgetProvider(): AppWidgetProviderInfo? {
        val providers = appWidgetManager.installedProviders
        val googleClock = providers.filter {
            it.provider.packageName == "com.google.android.deskclock"
        }
        if (googleClock.isNotEmpty()) {
            return googleClock.firstOrNull {
                it.provider.className.contains("digital", ignoreCase = true) ||
                    it.loadLabel(packageManager).toString().contains("digital", ignoreCase = true)
            } ?: googleClock.first()
        }
        return providers.firstOrNull { info ->
            val pkg = info.provider.packageName.lowercase()
            val cls = info.provider.className.lowercase()
            pkg.contains("deskclock") || cls.contains("clock")
        }
    }

    private fun maybeAttachDefaultClockWidget() {
        if (!viewModel.shouldAttemptDefaultClock()) return
        if (viewModel.uiState.value.homeWidgets.isNotEmpty()) {
            viewModel.markDefaultClockAttempted()
            return
        }
        val clockInfo = findDefaultClockWidgetProvider() ?: return
        viewModel.markDefaultClockAttempted()
        startAddWidgetFlow(clockInfo, pageIndex = 0)
    }

    private fun startAddWidgetFlow(info: AppWidgetProviderInfo, pageIndex: Int) {
        val widgetId = appWidgetHost.allocateAppWidgetId()
        pendingWidgetId = widgetId
        pendingWidgetPage = pageIndex
        pendingWidgetInfo = info

        val bound = appWidgetManager.bindAppWidgetIdIfAllowed(widgetId, info.provider)
        if (bound) {
            configureOrAttachWidget(widgetId, info, pageIndex)
        } else {
            val bindIntent = Intent(AppWidgetManager.ACTION_APPWIDGET_BIND).apply {
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, info.provider)
            }
            bindWidgetLauncher.launch(bindIntent)
        }
    }

    private fun configureOrAttachWidget(
        widgetId: Int,
        info: AppWidgetProviderInfo?,
        pageIndex: Int
    ) {
        if (info?.configure != null) {
            val configIntent = Intent(AppWidgetManager.ACTION_APPWIDGET_CONFIGURE).apply {
                component = info.configure
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
            }
            try {
                configureWidgetLauncher.launch(configIntent)
                return
            } catch (_: Exception) {
            }
        }
        val placeholderId = pendingPlaceholderWidgetId
        if (placeholderId != null) {
            viewModel.replaceWidgetPlaceholder(placeholderId, widgetId)
            pendingPlaceholderWidgetId = null
        } else {
            val (colSpan, rowSpan) = inferWidgetGridSpan(info)
            viewModel.addHomeWidget(widgetId, pageIndex, colSpan, rowSpan)
        }
        pendingWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID
        pendingWidgetInfo = null
    }

    private fun inferWidgetGridSpan(info: AppWidgetProviderInfo?): Pair<Int, Int> {
        if (info == null) return 4 to 2
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            info.targetCellWidth > 0 &&
            info.targetCellHeight > 0
        ) {
            return info.targetCellWidth.coerceIn(1, 4) to info.targetCellHeight.coerceIn(1, 5)
        }
        val density = resources.displayMetrics.density.coerceAtLeast(1f)
        val widthDp = (info.minWidth / density).toInt().coerceAtLeast(1)
        val heightDp = (info.minHeight / density).toInt().coerceAtLeast(1)
        val cols = ((widthDp + 30) / 70).coerceIn(1, 4)
        val rows = ((heightDp + 30) / 70).coerceIn(1, 5)
        return cols to rows
    }

    override fun onStart() {
        super.onStart()
        try {
            appWidgetHost.startListening()
        } catch (_: Exception) {
        }
    }

    override fun onStop() {
        super.onStop()
        try {
            appWidgetHost.stopListening()
        } catch (_: Exception) {
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.hasCategory(Intent.CATEGORY_HOME)) {
            homePressCounter.intValue += 1
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshApps()
    }

    @SuppressLint("WrongConstant", "PrivateApi")
    private fun expandNotificationsPanel() {
        try {
            val statusBarService = getSystemService("statusbar") ?: return
            val statusBarManager = Class.forName("android.app.StatusBarManager")
            val expand = statusBarManager.getMethod("expandNotificationsPanel")
            expand.invoke(statusBarService)
        } catch (_: Exception) {
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            unregisterReceiver(packageReceiver)
        } catch (_: IllegalArgumentException) {
        }
    }

    companion object {
        private const val APPWIDGET_HOST_ID = 1024
    }
}
