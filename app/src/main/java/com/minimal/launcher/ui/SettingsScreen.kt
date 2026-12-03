package com.minimal.launcher.ui

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Gesture
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import kotlin.math.roundToInt
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.minimal.launcher.data.AppCategory
import com.minimal.launcher.data.AppDrawerStyle
import com.minimal.launcher.data.ChangelogCatalog
import com.minimal.launcher.data.DrawerBackgroundMode
import com.minimal.launcher.data.DrawerSpacingConfig
import com.minimal.launcher.data.FolderSortMode
import com.minimal.launcher.data.FolderSpacingConfig
import com.minimal.launcher.data.GestureAction
import com.minimal.launcher.data.HomeSpacingConfig
import com.minimal.launcher.data.IconPackMode
import com.minimal.launcher.data.InstalledApp
import com.minimal.launcher.data.LauncherThemeMode
import com.minimal.launcher.data.ThirdPartyIconPack
import com.minimal.launcher.data.WorkProfileDisplayMode
import com.minimal.launcher.ui.components.AppIconImage
import com.minimal.launcher.ui.components.CategoryIcons
import com.minimal.launcher.ui.components.LauncherWallpaper
import com.minimal.launcher.ui.components.WallpaperBackground
import com.minimal.launcher.ui.theme.AccentWhite
import com.minimal.launcher.ui.theme.HairlineBorder
import com.minimal.launcher.ui.theme.LocalLauncherIsDark
import com.minimal.launcher.ui.theme.PureBlack
import com.minimal.launcher.ui.theme.SurfaceDark
import com.minimal.launcher.ui.theme.TextMuted
import com.minimal.launcher.ui.theme.TextPrimary
import com.minimal.launcher.ui.theme.TextSecondary

enum class SettingsSubMenu(val id: String, val title: String) {
    ROOT("root", "Launcher Settings"),
    HOME_SCREEN("home_screen", "Home Screen"),
    DOCK("dock", "Dock"),
    DOCK_APPS("dock_apps", "Dock Apps"),
    APP_DRAWER("app_drawer", "App Drawer"),
    PERSONALIZE("personalize", "Personalize"),
    WALLPAPER("wallpaper", "Wallpaper"),
    THEME("theme", "Theme"),
    ICON_PACK("icon_pack", "Icon Pack"),
    CATEGORIES("categories", "Category Settings"),
    CATEGORY_APPS("category_apps", "Sort Category Apps"),
    GESTURES("gestures", "Gestures"),
    GESTURE_ACTION("gesture_action", "Gesture Action"),
    HIDDEN_APPS("hidden_apps", "Hidden Apps"),
    SYSTEM_UPDATES("system_updates", "Updates & System");

    fun parentMenu(): SettingsSubMenu? = when (this) {
        ROOT -> null
        WALLPAPER, THEME, ICON_PACK -> PERSONALIZE
        DOCK_APPS -> DOCK
        CATEGORY_APPS -> CATEGORIES
        GESTURE_ACTION -> GESTURES
        else -> ROOT
    }

    companion object {
        fun fromId(id: String?): SettingsSubMenu =
            entries.firstOrNull { it.id == id } ?: ROOT
    }
}

@Composable
fun SettingsScreen(
    uiState: LauncherUiState,
    activeSubMenu: SettingsSubMenu = SettingsSubMenu.ROOT,
    editingCategoryId: String? = null,
    editingGestureSlot: Pair<String, String>? = null,
    getScrollPosition: (SettingsSubMenu) -> Pair<Int, Int> = { 0 to 0 },
    onSubMenuChange: (SettingsSubMenu) -> Unit = {},
    onOpenCategoryAppsEditor: (String) -> Unit = {},
    onOpenGestureActionEditor: (String, String) -> Unit = { _, _ -> },
    onScrollPositionChange: (SettingsSubMenu, Int, Int) -> Unit = { _, _, _ -> },
    onBack: () -> Unit,
    onAddWidgetToHome: () -> Unit = {},
    onSelectThemeMode: (LauncherThemeMode) -> Unit = {},
    onSelectDrawerStyle: (AppDrawerStyle) -> Unit,
    onToggleBottomAlignedApps: (Boolean) -> Unit,
    onDrawerTransparencyChange: (Int) -> Unit,
    onFolderTransparencyChange: (Int) -> Unit,
    onSelectFolderSortMode: (FolderSortMode) -> Unit,
    onSelectDrawerBackgroundMode: (DrawerBackgroundMode) -> Unit,
    onSelectIconPack: (IconPackMode) -> Unit,
    onIconPackToneChange: (Int) -> Unit,
    onIconPackMaterialYouChange: (Boolean) -> Unit,
    onSelectThirdPartyIconPack: (String) -> Unit,
    onDockIconSizeChange: (Int) -> Unit,
    onHomeIconSizeChange: (Int) -> Unit,
    onDrawerIconSizeChange: (Int) -> Unit,
    onToggleShowDock: (Boolean) -> Unit,
    onToggleDockApp: (String) -> Unit,
    onSelectWallpaper: (String) -> Unit,
    onPickCustomWallpaperImage: () -> Unit,
    onOpenSystemWallpaperPicker: () -> Unit,
    onToggleShowHomeApps: (Boolean) -> Unit,
    onToggleUseHomeSubgrid: (Boolean) -> Unit = {},
    onToggleAllowHomeOverlap: (Boolean) -> Unit,
    onToggleAutoAddNewApps: (Boolean) -> Unit,
    onSetHomeGridDimensions: (Int, Int) -> Unit = { _, _ -> },
    onSetDrawerGridDimensions: (Int, Int) -> Unit = { _, _ -> },
    onSetDockGridDimensions: (Int, Int) -> Unit = { _, _ -> },
    onSetGestureAction: (String, GestureAction) -> Unit,
    onSetGestureAppTarget: (String, String?) -> Unit = { _, _ -> },
    onToggleMinimalMode: (Boolean) -> Unit = {},
    onToggleBlurBehindOverlays: (Boolean) -> Unit = {},
    onSelectWorkProfileMode: (WorkProfileDisplayMode) -> Unit = {},
    onUpdateHomeSpacing: ((HomeSpacingConfig) -> HomeSpacingConfig) -> Unit = {},
    onResetHomeSpacing: () -> Unit = {},
    onUpdateFolderSpacing: ((FolderSpacingConfig) -> FolderSpacingConfig) -> Unit = {},
    onResetFolderSpacing: () -> Unit = {},
    onUpdateDrawerSpacing: ((DrawerSpacingConfig) -> DrawerSpacingConfig) -> Unit = {},
    onResetDrawerSpacing: () -> Unit = {},
    onExportBackupJson: () -> Unit = {},
    onExportBackupZip: () -> Unit = {},
    onImportBackup: () -> Unit = {},
    onImportHandoverLayout: () -> Unit = {},
    onCheckForUpdates: () -> Unit,
    onDownloadAndInstallUpdate: () -> Unit,
    onAddCategory: (String, String) -> Unit,
    onRenameCategory: (String, String) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onAssignAppsToCategory: (Set<String>, String) -> Unit,
    onUnhideApp: (String) -> Unit,
    onRerunSetup: () -> Unit,
    onFactoryReset: () -> Unit = {},
    onSetDefaultLauncher: () -> Unit
) {
    var showAddCategory by remember { mutableStateOf(false) }
    var categoryToRename by remember { mutableStateOf<AppCategory?>(null) }
    var showFactoryResetConfirm by remember { mutableStateOf(false) }
    var showChangelogDialog by remember { mutableStateOf(false) }
    var showGestureAppPickerSlot by remember { mutableStateOf<String?>(null) }

    val hiddenApps = remember(uiState.installedApps, uiState.hiddenPackages) {
        uiState.installedApps.filter { it.packageName in uiState.hiddenPackages }
    }

    val editingCategory = remember(uiState.categories, editingCategoryId) {
        editingCategoryId?.let { id -> uiState.categories.firstOrNull { it.id == id } }
    }

    LaunchedEffect(activeSubMenu, editingCategory, editingGestureSlot) {
        if (activeSubMenu == SettingsSubMenu.CATEGORY_APPS && editingCategory == null) {
            onSubMenuChange(SettingsSubMenu.CATEGORIES)
        } else if (activeSubMenu == SettingsSubMenu.GESTURE_ACTION && editingGestureSlot == null) {
            onSubMenuChange(SettingsSubMenu.GESTURES)
        }
    }

    val currentIconPackLabel = remember(uiState.iconPackMode, uiState.thirdPartyIconPackPackage, uiState.installedIconPacks) {
        val pkg = uiState.thirdPartyIconPackPackage
        if (!pkg.isNullOrBlank()) {
            uiState.installedIconPacks.firstOrNull { it.packageName == pkg }?.label ?: pkg
        } else {
            uiState.iconPackMode.title
        }
    }

    val initialScroll = remember(activeSubMenu) { getScrollPosition(activeSubMenu) }
    val listState = remember(activeSubMenu) {
        LazyListState(
            firstVisibleItemIndex = initialScroll.first,
            firstVisibleItemScrollOffset = initialScroll.second
        )
    }
    LaunchedEffect(activeSubMenu, listState) {
        snapshotFlow {
            listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset
        }.collect { (index, offset) ->
            onScrollPositionChange(activeSubMenu, index, offset)
        }
    }

    val parentMenu = activeSubMenu.parentMenu()
    BackHandler(enabled = parentMenu != null) {
        parentMenu?.let(onSubMenuChange)
    }
    BackHandler(enabled = parentMenu == null) {
        onBack()
    }

    val headerTitle = when (activeSubMenu) {
        SettingsSubMenu.CATEGORY_APPS -> editingCategory?.name ?: activeSubMenu.title
        SettingsSubMenu.GESTURE_ACTION -> editingGestureSlot?.second ?: activeSubMenu.title
        else -> activeSubMenu.title
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = PureBlack
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        if (parentMenu != null) {
                            onSubMenuChange(parentMenu)
                        } else {
                            onBack()
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Back",
                        tint = TextSecondary
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = headerTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (activeSubMenu == SettingsSubMenu.CATEGORIES) {
                    TextButton(onClick = { showAddCategory = true }) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = AccentWhite
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add", color = AccentWhite)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            when (activeSubMenu) {
                SettingsSubMenu.ROOT -> {
                    val currentWallpaper = LauncherWallpaper.fromId(uiState.wallpaperId)
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            SubMenuCard(
                                icon = Icons.Outlined.Apps,
                                title = "Home Screen",
                                subtitle = "${uiState.homeGridRows}×${uiState.homeGridCols} grid, icon size, widgets & apps",
                                onClick = { onSubMenuChange(SettingsSubMenu.HOME_SCREEN) }
                            )
                        }
                        item {
                            SubMenuCard(
                                icon = Icons.Outlined.Apps,
                                title = "Dock",
                                subtitle = "${if (uiState.showDock) "${uiState.dockApps.size} / ${uiState.maxDockApps} apps (${uiState.dockGridRows}×${uiState.dockGridCols})" else "Hidden"} · Toggle Dock, grid, icon size & apps",
                                onClick = { onSubMenuChange(SettingsSubMenu.DOCK) }
                            )
                        }
                        item {
                            SubMenuCard(
                                icon = Icons.Outlined.Widgets,
                                title = "App Drawer",
                                subtitle = if (uiState.drawerStyle == AppDrawerStyle.FOLDERS) {
                                    "${uiState.drawerStyle.title} · Icon size ${uiState.drawerIconSizeDp}dp"
                                } else {
                                    "${uiState.drawerStyle.title} · ${uiState.drawerGridRows}×${uiState.drawerGridCols} grid & icon size"
                                },
                                onClick = { onSubMenuChange(SettingsSubMenu.APP_DRAWER) }
                            )
                        }
                        item {
                            SubMenuCard(
                                icon = Icons.Outlined.Palette,
                                title = "Personalize",
                                subtitle = "${currentWallpaper.title} · ${uiState.themeMode.title} · $currentIconPackLabel",
                                onClick = { onSubMenuChange(SettingsSubMenu.PERSONALIZE) }
                            )
                        }
                        item {
                            SubMenuCard(
                                icon = Icons.Outlined.FolderOpen,
                                title = "Categories",
                                subtitle = "${uiState.categories.size} categories · Add, rename, manage apps",
                                onClick = { onSubMenuChange(SettingsSubMenu.CATEGORIES) }
                            )
                        }
                        item {
                            SubMenuCard(
                                icon = Icons.Outlined.Gesture,
                                title = "Gestures",
                                subtitle = "Swipe Up, Swipe Down, Double Tap, Pinch In/Out",
                                onClick = { onSubMenuChange(SettingsSubMenu.GESTURES) }
                            )
                        }
                        item {
                            SubMenuCard(
                                icon = Icons.Outlined.VisibilityOff,
                                title = "Hidden Apps",
                                subtitle = if (hiddenApps.isEmpty()) "None hidden" else "${hiddenApps.size} hidden app(s)",
                                onClick = { onSubMenuChange(SettingsSubMenu.HIDDEN_APPS) }
                            )
                        }
                        item {
                            SubMenuCard(
                                icon = Icons.Outlined.SystemUpdate,
                                title = "Updates & System",
                                subtitle = "v${uiState.currentVersionName} · Auto-update, Setup, Default Home",
                                onClick = { onSubMenuChange(SettingsSubMenu.SYSTEM_UPDATES) }
                            )
                        }
                    }
                }

                SettingsSubMenu.PERSONALIZE -> {
                    val currentWallpaper = LauncherWallpaper.fromId(uiState.wallpaperId)
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            SubMenuCard(
                                icon = Icons.Outlined.Wallpaper,
                                title = "Wallpaper",
                                subtitle = currentWallpaper.title,
                                onClick = { onSubMenuChange(SettingsSubMenu.WALLPAPER) }
                            )
                        }
                        item {
                            SubMenuCard(
                                icon = Icons.Outlined.Palette,
                                title = "Theme",
                                subtitle = "${uiState.themeMode.title} · ${uiState.drawerBackgroundMode.title} · Drawer ${uiState.drawerTransparencyPercent}%",
                                onClick = { onSubMenuChange(SettingsSubMenu.THEME) }
                            )
                        }
                        item {
                            SubMenuCard(
                                icon = Icons.Outlined.Apps,
                                title = "Icon Pack",
                                subtitle = currentIconPackLabel,
                                onClick = { onSubMenuChange(SettingsSubMenu.ICON_PACK) }
                            )
                        }
                    }
                }

                SettingsSubMenu.WALLPAPER -> {
                    val currentWallpaper = LauncherWallpaper.fromId(uiState.wallpaperId)
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 32.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = SurfaceDark,
                                border = BorderStroke(1.dp, AccentWhite.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp)
                            ) {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    WallpaperBackground(
                                        wallpaper = currentWallpaper,
                                        revision = uiState.wallpaperRevision
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.verticalGradient(
                                                    listOf(
                                                        Color.Black.copy(alpha = 0.12f),
                                                        Color.Black.copy(alpha = 0.58f)
                                                    )
                                                )
                                            )
                                            .padding(18.dp)
                                    ) {
                                        Column(modifier = Modifier.align(Alignment.BottomStart)) {
                                            Text(
                                                text = currentWallpaper.title,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = Color.White
                                            )
                                            Text(
                                                text = currentWallpaper.subtitle,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = Color(0xFFE4E4E7)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        item { SectionHeader("BUILT-IN & CUSTOM") }

                        items(LauncherWallpaper.entries, key = { it.id }) { wp ->
                            val isSelected = wp.id == uiState.wallpaperId
                            Surface(
                                onClick = {
                                    if (wp == LauncherWallpaper.CUSTOM_IMAGE) {
                                        onSelectWallpaper(wp.id)
                                        onPickCustomWallpaperImage()
                                    } else {
                                        onSelectWallpaper(wp.id)
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = SurfaceDark,
                                border = BorderStroke(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) AccentWhite else HairlineBorder
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(width = 44.dp, height = 60.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .border(0.75.dp, HairlineBorder, RoundedCornerShape(10.dp))
                                    ) {
                                        WallpaperBackground(
                                            wallpaper = wp,
                                            revision = uiState.wallpaperRevision
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(text = wp.title, style = MaterialTheme.typography.bodyLarge)
                                        Text(text = wp.subtitle, style = MaterialTheme.typography.bodyMedium)
                                    }
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Outlined.Check,
                                            contentDescription = "Selected",
                                            tint = AccentWhite,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }

                        item { SectionHeader("DEVICE") }

                        item {
                            SubMenuCard(
                                icon = Icons.Outlined.Wallpaper,
                                title = "Pick Custom Image",
                                subtitle = "Choose any photo from device gallery",
                                onClick = onPickCustomWallpaperImage
                            )
                        }
                        item {
                            SubMenuCard(
                                icon = Icons.Outlined.Settings,
                                title = "System Wallpaper Picker",
                                subtitle = "Open Android system wallpaper & live wallpaper chooser",
                                onClick = onOpenSystemWallpaperPicker
                            )
                        }
                    }
                }

                SettingsSubMenu.THEME -> {
                    val context = LocalContext.current
                    val isDarkTheme = LocalLauncherIsDark.current
                    val drawerOpacity = 1f - (uiState.drawerTransparencyPercent.coerceIn(0, 100) / 100f)
                    val folderOpacity = 1f - (uiState.folderTransparencyPercent.coerceIn(0, 100) / 100f)
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 32.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = SurfaceDark,
                                border = BorderStroke(1.dp, HairlineBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(126.dp)
                            ) {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    WallpaperBackground(
                                        wallpaper = LauncherWallpaper.fromId(uiState.wallpaperId),
                                        revision = uiState.wallpaperRevision
                                    )
                                    val previewOverlayModifier = when (uiState.drawerBackgroundMode) {
                                        DrawerBackgroundMode.DARK -> Modifier.background(
                                            (if (isDarkTheme) Color.Black else Color(0xFFF5F5F7)).copy(alpha = drawerOpacity)
                                        )
                                        DrawerBackgroundMode.MATERIAL_YOU -> {
                                            val tint = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                                if (isDarkTheme) {
                                                    dynamicDarkColorScheme(context).surfaceContainerHigh
                                                } else {
                                                    dynamicLightColorScheme(context).surfaceContainerHigh
                                                }
                                            } else {
                                                if (isDarkTheme) Color(0xFF1A1F2C) else Color(0xFFE6ECF5)
                                            }
                                            Modifier.background(tint.copy(alpha = drawerOpacity))
                                        }
                                    }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .then(previewOverlayModifier)
                                            .padding(14.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = SurfaceDark.copy(alpha = folderOpacity),
                                            border = BorderStroke(1.dp, HairlineBorder),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 14.dp, vertical = 14.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column {
                                                    Text(
                                                        text = "${uiState.themeMode.title} · ${uiState.drawerBackgroundMode.title}",
                                                        style = MaterialTheme.typography.titleMedium,
                                                        color = TextPrimary
                                                    )
                                                    Text(
                                                        text = "Drawer ${uiState.drawerTransparencyPercent}% · Categories ${uiState.folderTransparencyPercent}%",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = TextSecondary
                                                    )
                                                }
                                                Icon(
                                                    imageVector = Icons.Outlined.Palette,
                                                    contentDescription = null,
                                                    tint = AccentWhite
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        item { SectionHeader("APP THEME") }

                        items(LauncherThemeMode.entries, key = { "theme_${it.id}" }) { mode ->
                            val isSelected = mode == uiState.themeMode
                            Surface(
                                onClick = { onSelectThemeMode(mode) },
                                shape = RoundedCornerShape(12.dp),
                                color = SurfaceDark,
                                border = BorderStroke(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) AccentWhite else HairlineBorder
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(text = mode.title, style = MaterialTheme.typography.bodyLarge)
                                        Text(text = mode.subtitle, style = MaterialTheme.typography.bodyMedium)
                                    }
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Outlined.Check,
                                            contentDescription = "Selected",
                                            tint = AccentWhite,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }

                        item { SectionHeader("BACKGROUND STYLE") }

                        items(DrawerBackgroundMode.entries, key = { it.id }) { mode ->
                            val isSelected = mode == uiState.drawerBackgroundMode
                            Surface(
                                onClick = { onSelectDrawerBackgroundMode(mode) },
                                shape = RoundedCornerShape(12.dp),
                                color = SurfaceDark,
                                border = BorderStroke(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) AccentWhite else HairlineBorder
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(text = mode.title, style = MaterialTheme.typography.bodyLarge)
                                        Text(text = mode.subtitle, style = MaterialTheme.typography.bodyMedium)
                                    }
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Outlined.Check,
                                            contentDescription = "Selected",
                                            tint = AccentWhite,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }

                        item { SectionHeader("TRANSPARENCY") }

                        item {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SurfaceDark,
                                border = BorderStroke(1.dp, HairlineBorder)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "App drawer transparency",
                                            style = MaterialTheme.typography.bodyLarge
                                        )
                                        Text(
                                            text = "${uiState.drawerTransparencyPercent}%",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = AccentWhite
                                        )
                                    }
                                    Text(
                                        text = "0% solid background · 100% full wallpaper",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Slider(
                                        value = uiState.drawerTransparencyPercent.toFloat(),
                                        onValueChange = { onDrawerTransparencyChange(it.toInt()) },
                                        valueRange = 0f..100f,
                                        colors = SliderDefaults.colors(
                                            thumbColor = AccentWhite,
                                            activeTrackColor = AccentWhite,
                                            inactiveTrackColor = HairlineBorder
                                        )
                                    )
                                }
                            }
                        }

                        item {
                            SettingToggleCard(
                                title = "Minimal Mode (Text-Only)",
                                subtitle = "Hide app icons and render clean, accessible text labels on Home, Dock, and App Drawer",
                                checked = uiState.minimalMode,
                                onCheckedChange = onToggleMinimalMode
                            )
                        }
                        item {
                            SettingToggleCard(
                                title = "Blur behind Drawer & Folders",
                                subtitle = "Blur background behind overlays (uses translucent scrim on older Android)",
                                checked = uiState.enableBlurBehindOverlays,
                                onCheckedChange = onToggleBlurBehindOverlays
                            )
                        }
                        item {
                            SpacingSectionCard(
                                title = "FOLDER SPACING",
                                onReset = onResetFolderSpacing
                            ) {
                                SpacingSliderRow(
                                    label = "Internal grid spacing",
                                    valueDp = uiState.spacingConfig.folder.internalGridSpacingDp,
                                    range = 0..24,
                                    onChange = { v -> onUpdateFolderSpacing { it.copy(internalGridSpacingDp = v) } }
                                )
                                SpacingSliderRow(
                                    label = "Outer container padding",
                                    valueDp = uiState.spacingConfig.folder.containerPaddingDp,
                                    range = 4..36,
                                    onChange = { v -> onUpdateFolderSpacing { it.copy(containerPaddingDp = v) } }
                                )
                                SpacingSliderRow(
                                    label = "Icon-to-label gap",
                                    valueDp = uiState.spacingConfig.folder.iconLabelGapDp,
                                    range = 0..16,
                                    onChange = { v -> onUpdateFolderSpacing { it.copy(iconLabelGapDp = v) } }
                                )
                            }
                        }
                    }
                }

                SettingsSubMenu.DOCK -> {
                    val dockPreviewApps = remember(uiState.dockApps, uiState.visibleApps) {
                        (uiState.dockApps + uiState.visibleApps).distinctBy { it.packageName }.take(4)
                    }
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            SettingToggleCard(
                                title = "Show Dock on Home",
                                subtitle = "Display up to ${uiState.maxDockApps} quick apps (${uiState.dockGridRows} row × ${uiState.dockGridCols} col) at the bottom of Home",
                                checked = uiState.showDock,
                                onCheckedChange = onToggleShowDock
                            )
                        }
                        item {
                            GridDimensionInputCard(
                                title = "Dock grid dimensions",
                                subtitle = "Set Dock size as rows (1–3) × columns (1–8)",
                                rows = uiState.dockGridRows.coerceIn(1, 3),
                                cols = uiState.dockGridCols.coerceIn(1, 8),
                                rowRange = 1..3,
                                colRange = 1..8,
                                onDimensionsChange = onSetDockGridDimensions
                            )
                        }
                        item {
                            IconSizeSliderCard(
                                title = "Dock icon size",
                                subtitle = "Live Dock preview (${uiState.dockIconSizeDp.coerceIn(20, 64)}dp)",
                                previewApps = dockPreviewApps,
                                sizeDp = uiState.dockIconSizeDp,
                                minDp = 20,
                                maxDp = 64,
                                showLabels = false,
                                dockPillStyle = true,
                                onSizeChange = onDockIconSizeChange
                            )
                        }
                        item {
                            Surface(
                                onClick = { onSubMenuChange(SettingsSubMenu.DOCK_APPS) },
                                shape = RoundedCornerShape(12.dp),
                                color = SurfaceDark,
                                border = BorderStroke(1.dp, HairlineBorder)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(text = "Choose Dock apps", style = MaterialTheme.typography.bodyLarge)
                                        Text(
                                            text = "${uiState.dockApps.size} / ${uiState.maxDockApps} apps selected",
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                    Text(text = "Edit", style = MaterialTheme.typography.labelMedium, color = AccentWhite)
                                }
                            }
                        }

                    }
                }

                SettingsSubMenu.DOCK_APPS -> {
                    val maxAllowed = uiState.maxDockApps
                    val activePackages = uiState.dockPackages.take(maxAllowed)
                    val selectedCount = uiState.dockApps.size
                    var query by remember { mutableStateOf("") }
                    val filteredApps = remember(uiState.visibleApps, query) {
                        val trimmed = query.trim()
                        if (trimmed.isEmpty()) uiState.visibleApps
                        else uiState.visibleApps.filter { it.label.contains(trimmed, ignoreCase = true) }
                    }
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Select up to $maxAllowed apps (${uiState.dockGridRows}×${uiState.dockGridCols})",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                            Text(
                                text = "$selectedCount / $maxAllowed",
                                style = MaterialTheme.typography.labelMedium,
                                color = AccentWhite
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = query,
                            onValueChange = { query = it },
                            placeholder = { Text("Filter apps...", color = TextMuted) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AccentWhite,
                                unfocusedBorderColor = HairlineBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        LazyColumn(
                            state = listState,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentPadding = PaddingValues(bottom = 28.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(filteredApps, key = { it.packageName }) { app ->
                                val isSelected = app.packageName in activePackages
                                val canToggle = isSelected || activePackages.size < maxAllowed
                                Surface(
                                    onClick = { if (canToggle) onToggleDockApp(app.packageName) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = SurfaceDark,
                                    border = BorderStroke(
                                        width = if (isSelected) 1.dp else 0.75.dp,
                                        color = if (isSelected) AccentWhite else HairlineBorder
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        AppIconImage(
                                            drawable = app.icon,
                                            contentDescription = app.label,
                                            size = 30.dp,
                                            cacheKey = app.packageName
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(
                                            text = app.label,
                                            style = MaterialTheme.typography.bodyLarge,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Checkbox(
                                            checked = isSelected,
                                            onCheckedChange = { if (canToggle) onToggleDockApp(app.packageName) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                SettingsSubMenu.APP_DRAWER -> {
                    val drawerPreviewApps = remember(uiState.visibleApps) { uiState.visibleApps.take(3) }
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SurfaceDark,
                                border = BorderStroke(1.dp, HairlineBorder)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 14.dp)
                                ) {
                                    Text(text = "App drawer style", style = MaterialTheme.typography.bodyLarge)
                                    Text(
                                        text = uiState.drawerStyle.subtitle,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        AppDrawerStyle.entries.chunked(2).forEach { rowStyles ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                rowStyles.forEach { style ->
                                                    val selected = uiState.drawerStyle == style
                                                    Surface(
                                                        onClick = { onSelectDrawerStyle(style) },
                                                        shape = RoundedCornerShape(8.dp),
                                                        color = if (selected) AccentWhite else PureBlack,
                                                        border = BorderStroke(1.dp, HairlineBorder),
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        Text(
                                                            text = style.title,
                                                            style = MaterialTheme.typography.labelMedium,
                                                            color = if (selected) PureBlack else TextPrimary,
                                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        if (uiState.drawerStyle != AppDrawerStyle.FOLDERS) {
                            item {
                                GridDimensionInputCard(
                                    title = "Drawer grid",
                                    subtitle = "${uiState.drawerGridRows} row × ${uiState.drawerGridCols} col",
                                    rows = uiState.drawerGridRows.coerceIn(2, 12),
                                    cols = uiState.drawerGridCols.coerceIn(2, 8),
                                    rowRange = 2..12,
                                    colRange = 2..8,
                                    onDimensionsChange = onSetDrawerGridDimensions
                                )
                            }
                        }
                        item {
                            IconSizeSliderCard(
                                title = "App drawer icon size",
                                subtitle = "Live Drawer preview (${uiState.drawerIconSizeDp.coerceIn(20, 72)}dp)",
                                previewApps = drawerPreviewApps,
                                sizeDp = uiState.drawerIconSizeDp,
                                minDp = 20,
                                maxDp = 72,
                                showLabels = true,
                                onSizeChange = onDrawerIconSizeChange
                            )
                        }
                        item {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SurfaceDark,
                                border = BorderStroke(1.dp, HairlineBorder)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text("Work Profile Display", style = MaterialTheme.typography.bodyLarge)
                                    Text(
                                        text = "Choose how work profile apps appear in the App Drawer",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        WorkProfileDisplayMode.entries.forEach { mode ->
                                            val selected = uiState.workProfileMode == mode
                                            Surface(
                                                onClick = { onSelectWorkProfileMode(mode) },
                                                shape = RoundedCornerShape(10.dp),
                                                color = if (selected) AccentWhite else PureBlack,
                                                border = BorderStroke(1.dp, if (selected) AccentWhite else HairlineBorder),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text(
                                                    text = mode.title,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = if (selected) PureBlack else TextPrimary,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        item {
                            SpacingSectionCard(
                                title = "APP DRAWER SPACING",
                                onReset = onResetDrawerSpacing
                            ) {
                                SpacingSliderRow(
                                    label = "Horizontal edge margin",
                                    valueDp = uiState.spacingConfig.drawer.horizontalMarginDp,
                                    range = 0..48,
                                    onChange = { v -> onUpdateDrawerSpacing { it.copy(horizontalMarginDp = v) } }
                                )
                                SpacingSliderRow(
                                    label = "Vertical edge margin",
                                    valueDp = uiState.spacingConfig.drawer.verticalMarginDp,
                                    range = 0..48,
                                    onChange = { v -> onUpdateDrawerSpacing { it.copy(verticalMarginDp = v) } }
                                )
                                SpacingSliderRow(
                                    label = "Row spacing",
                                    valueDp = uiState.spacingConfig.drawer.itemRowSpacingDp,
                                    range = 0..28,
                                    onChange = { v -> onUpdateDrawerSpacing { it.copy(itemRowSpacingDp = v) } }
                                )
                                SpacingSliderRow(
                                    label = "Column spacing",
                                    valueDp = uiState.spacingConfig.drawer.itemColSpacingDp,
                                    range = 0..24,
                                    onChange = { v -> onUpdateDrawerSpacing { it.copy(itemColSpacingDp = v) } }
                                )
                                SpacingSliderRow(
                                    label = "Top bar clearance",
                                    valueDp = uiState.spacingConfig.drawer.topBarClearanceDp,
                                    range = 0..36,
                                    onChange = { v -> onUpdateDrawerSpacing { it.copy(topBarClearanceDp = v) } }
                                )
                            }
                        }
                    }
                }

                SettingsSubMenu.ICON_PACK -> {
                    val minimalPreviewApps = remember(uiState.visibleApps) {
                        uiState.visibleApps.take(4)
                    }
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item { SectionHeader("PRESETS") }
                        items(IconPackMode.entries, key = { it.id }) { mode ->
                            val isSelected = uiState.thirdPartyIconPackPackage == null && mode == uiState.iconPackMode
                            Surface(
                                onClick = { onSelectIconPack(mode) },
                                shape = RoundedCornerShape(12.dp),
                                color = SurfaceDark,
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (isSelected) AccentWhite else HairlineBorder
                                )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 12.dp)
                                ) {
                                    Text(text = mode.title, style = MaterialTheme.typography.bodyLarge)
                                    Text(text = mode.subtitle, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }

                        item { SectionHeader("CUSTOMIZE MINIMAL PACK") }
                        item {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SurfaceDark,
                                border = BorderStroke(1.dp, HairlineBorder)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 12.dp)
                                ) {
                                    if (minimalPreviewApps.isNotEmpty()) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(bottom = 10.dp),
                                            horizontalArrangement = Arrangement.SpaceEvenly
                                        ) {
                                            minimalPreviewApps.forEach { app ->
                                                AppIconImage(
                                                    drawable = app.icon,
                                                    contentDescription = app.label,
                                                    size = 40.dp,
                                                    cacheKey = "minimal_preview_${app.packageName}"
                                                )
                                            }
                                        }
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Tone (Black ↔ White)", style = MaterialTheme.typography.bodyLarge)
                                        Text("${uiState.iconPackTonePercent}%", style = MaterialTheme.typography.labelMedium, color = AccentWhite)
                                    }
                                    Slider(
                                        value = uiState.iconPackTonePercent.toFloat(),
                                        onValueChange = { onIconPackToneChange(it.toInt()) },
                                        valueRange = 0f..100f,
                                        colors = SliderDefaults.colors(
                                            thumbColor = AccentWhite,
                                            activeTrackColor = AccentWhite,
                                            inactiveTrackColor = HairlineBorder
                                        )
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("Material You color", style = MaterialTheme.typography.bodyLarge)
                                            Text("Tint icons from wallpaper", style = MaterialTheme.typography.bodyMedium)
                                        }
                                        Switch(
                                            checked = uiState.iconPackUseMaterialYou,
                                            onCheckedChange = onIconPackMaterialYouChange
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            Spacer(modifier = Modifier.height(4.dp))
                            SectionHeader("THIRD-PARTY ICON PACKS")
                        }
                        if (uiState.installedIconPacks.isEmpty()) {
                            item {
                                Text(
                                    text = "No third-party icon packs detected on this device.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextMuted,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                            }
                        } else {
                            items(uiState.installedIconPacks, key = { it.packageName }) { pack ->
                                val isSelected = uiState.thirdPartyIconPackPackage == pack.packageName
                                Surface(
                                    onClick = { onSelectThirdPartyIconPack(pack.packageName) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = SurfaceDark,
                                    border = BorderStroke(
                                        width = 1.dp,
                                        color = if (isSelected) AccentWhite else HairlineBorder
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        AppIconImage(
                                            drawable = pack.icon,
                                            contentDescription = pack.label,
                                            size = 32.dp,
                                            cacheKey = "pack_${pack.packageName}"
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(
                                            text = pack.label,
                                            style = MaterialTheme.typography.bodyLarge,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                SettingsSubMenu.HOME_SCREEN -> {
                    val homePreviewApps = remember(uiState.pinnedApps, uiState.visibleApps) {
                        (uiState.pinnedApps + uiState.visibleApps).distinctBy { it.packageName }.take(3)
                    }
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            GridDimensionInputCard(
                                title = "Home grid dimensions",
                                subtitle = "Set Home grid as rows (${MIN_HOME_GRID_ROWS}–${MAX_HOME_GRID_ROWS}) × columns (${MIN_HOME_GRID_COLS}–${MAX_HOME_GRID_COLS})",
                                rows = uiState.homeGridRows.coerceIn(MIN_HOME_GRID_ROWS, MAX_HOME_GRID_ROWS),
                                cols = uiState.homeGridCols.coerceIn(MIN_HOME_GRID_COLS, MAX_HOME_GRID_COLS),
                                rowRange = MIN_HOME_GRID_ROWS..MAX_HOME_GRID_ROWS,
                                colRange = MIN_HOME_GRID_COLS..MAX_HOME_GRID_COLS,
                                onDimensionsChange = onSetHomeGridDimensions
                            )
                        }
                        item {
                            IconSizeSliderCard(
                                title = "Home icon size",
                                subtitle = "Live Home preview (${uiState.homeIconSizeDp.coerceIn(20, 72)}dp)",
                                previewApps = homePreviewApps,
                                sizeDp = uiState.homeIconSizeDp,
                                minDp = 20,
                                maxDp = 72,
                                showLabels = true,
                                onSizeChange = onHomeIconSizeChange
                            )
                        }
                        item {
                            SubMenuCard(
                                icon = Icons.Outlined.Widgets,
                                title = "Add widget to Home",
                                subtitle = "Place & resize widgets anywhere on the Home grid",
                                onClick = onAddWidgetToHome
                            )
                        }
                        item {
                            SettingToggleCard(
                                title = "Show apps on Home page",
                                subtitle = "Turn off to hide the main apps list/grid on Home",
                                checked = uiState.showHomeApps,
                                onCheckedChange = onToggleShowHomeApps
                            )
                        }
                        item {
                            SettingToggleCard(
                                title = "Home sub-grid",
                                subtitle = "Allow half-cell positioning between grid slots",
                                checked = uiState.useHomeSubgrid,
                                onCheckedChange = onToggleUseHomeSubgrid
                            )
                        }
                        item {
                            SettingToggleCard(
                                title = "Allow overlapping apps & widgets",
                                subtitle = "Layer Home apps and widgets over each other",
                                checked = uiState.allowHomeOverlap,
                                onCheckedChange = onToggleAllowHomeOverlap
                            )
                        }
                        item {
                            SettingToggleCard(
                                title = "Auto-add new apps to Home",
                                subtitle = "Automatically place newly downloaded apps on Home",
                                checked = uiState.autoAddNewAppsToHome,
                                onCheckedChange = onToggleAutoAddNewApps
                            )
                        }
                        item {
                            SpacingSectionCard(
                                title = "HOME SCREEN SPACING",
                                onReset = onResetHomeSpacing
                            ) {
                                SpacingSliderRow(
                                    label = "Horizontal screen margin",
                                    valueDp = uiState.spacingConfig.home.horizontalMarginDp,
                                    range = 0..48,
                                    onChange = { v -> onUpdateHomeSpacing { it.copy(horizontalMarginDp = v) } }
                                )
                                SpacingSliderRow(
                                    label = "Vertical screen margin",
                                    valueDp = uiState.spacingConfig.home.verticalMarginDp,
                                    range = 0..48,
                                    onChange = { v -> onUpdateHomeSpacing { it.copy(verticalMarginDp = v) } }
                                )
                                SpacingSliderRow(
                                    label = "Grid cell padding",
                                    valueDp = uiState.spacingConfig.home.cellSpacingDp,
                                    range = 0..24,
                                    onChange = { v -> onUpdateHomeSpacing { it.copy(cellSpacingDp = v) } }
                                )
                                SpacingSliderRow(
                                    label = "Dock top margin",
                                    valueDp = uiState.spacingConfig.home.dockTopMarginDp,
                                    range = 0..36,
                                    onChange = { v -> onUpdateHomeSpacing { it.copy(dockTopMarginDp = v) } }
                                )
                                SpacingSliderRow(
                                    label = "Dock bottom margin",
                                    valueDp = uiState.spacingConfig.home.dockBottomMarginDp,
                                    range = 0..36,
                                    onChange = { v -> onUpdateHomeSpacing { it.copy(dockBottomMarginDp = v) } }
                                )
                                SpacingSliderRow(
                                    label = "Icon-to-label gap",
                                    valueDp = uiState.spacingConfig.home.iconLabelGapDp,
                                    range = 0..16,
                                    onChange = { v -> onUpdateHomeSpacing { it.copy(iconLabelGapDp = v) } }
                                )
                            }
                        }
                    }
                }

                SettingsSubMenu.CATEGORIES -> {
                    val sortedCategories = remember(uiState.categories) {
                        uiState.categories.sortedWith(
                            compareBy<AppCategory> { it.id == "other" }.thenBy { it.name.lowercase() }
                        )
                    }
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item { SectionHeader("ACTIONS") }
                        item {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SurfaceDark,
                                border = BorderStroke(1.dp, HairlineBorder)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Category sort order", style = MaterialTheme.typography.bodyLarge)
                                        Text(
                                            text = "Order categories and tabs in the App Drawer",
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        FolderSortMode.entries.forEach { mode ->
                                            val selected = uiState.folderSortMode == mode
                                            Surface(
                                                onClick = { onSelectFolderSortMode(mode) },
                                                shape = RoundedCornerShape(8.dp),
                                                color = if (selected) AccentWhite else PureBlack,
                                                border = BorderStroke(1.dp, HairlineBorder)
                                            ) {
                                                Text(
                                                    text = mode.title,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = if (selected) PureBlack else TextPrimary,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        item {
                            Spacer(modifier = Modifier.height(6.dp))
                            SectionHeader("CATEGORIES (${sortedCategories.size})")
                        }
                        items(sortedCategories, key = { it.id }) { category ->
                            Surface(
                                onClick = { onOpenCategoryAppsEditor(category.id) },
                                shape = RoundedCornerShape(12.dp),
                                color = SurfaceDark,
                                border = BorderStroke(1.dp, HairlineBorder)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = CategoryIcons.iconFor(category),
                                        contentDescription = category.name,
                                        tint = TextSecondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(text = category.name, style = MaterialTheme.typography.bodyLarge)
                                        val count = uiState.appsForCategory(category.id).size
                                        Text(
                                            text = "$count app${if (count == 1) "" else "s"} · Tap to sort apps",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = TextMuted
                                        )
                                    }
                                    IconButton(onClick = { categoryToRename = category }) {
                                        Icon(
                                            imageVector = Icons.Outlined.Edit,
                                            contentDescription = "Rename ${category.name}",
                                            tint = TextSecondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    if (uiState.categories.size > 1) {
                                        IconButton(onClick = { onDeleteCategory(category.id) }) {
                                            Icon(
                                                imageVector = Icons.Outlined.Close,
                                                contentDescription = "Delete ${category.name}",
                                                tint = TextMuted,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                SettingsSubMenu.CATEGORY_APPS -> {
                    val cat = editingCategory
                    if (cat != null) {
                        val initialSelected = remember(cat.id, uiState.assignments) {
                            uiState.appsForCategory(cat.id).map { it.packageName }.toSet()
                        }
                        var selectedPackages by remember(cat.id) { mutableStateOf(initialSelected) }
                        var search by remember { mutableStateOf("") }
                        val categoryNamesById = remember(uiState.categories) {
                            uiState.categories.associate { it.id to it.name }
                        }
                        val filteredApps = remember(uiState.visibleApps, search) {
                            val q = search.trim()
                            if (q.isEmpty()) uiState.visibleApps
                            else uiState.visibleApps.filter { it.label.contains(q, ignoreCase = true) }
                        }
                        Column(modifier = Modifier.fillMaxSize()) {
                            OutlinedTextField(
                                value = search,
                                onValueChange = { search = it },
                                placeholder = { Text("Filter apps...", color = TextMuted) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = AccentWhite,
                                    unfocusedBorderColor = HairlineBorder,
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${selectedPackages.size} selected",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextMuted
                                )
                                Row {
                                    TextButton(
                                        onClick = {
                                            selectedPackages = selectedPackages + filteredApps.map { it.packageName }
                                        }
                                    ) {
                                        Text("Select all", color = AccentWhite)
                                    }
                                    TextButton(
                                        onClick = {
                                            selectedPackages = selectedPackages - filteredApps.map { it.packageName }.toSet()
                                        }
                                    ) {
                                        Text("Clear", color = TextMuted)
                                    }
                                    TextButton(
                                        onClick = {
                                            onAssignAppsToCategory(selectedPackages, cat.id)
                                            onSubMenuChange(SettingsSubMenu.CATEGORIES)
                                        }
                                    ) {
                                        Text("Save", color = AccentWhite)
                                    }
                                }
                            }
                            LazyColumn(
                                state = listState,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                contentPadding = PaddingValues(bottom = 28.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                items(filteredApps, key = { it.packageName }) { app ->
                                    val checked = app.packageName in selectedPackages
                                    val currentFolder = categoryNamesById[uiState.assignments[app.packageName]] ?: "Uncategorized"
                                    Surface(
                                        onClick = {
                                            selectedPackages = if (checked) {
                                                selectedPackages - app.packageName
                                            } else {
                                                selectedPackages + app.packageName
                                            }
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        color = SurfaceDark,
                                        border = BorderStroke(
                                            width = if (checked) 1.dp else 0.75.dp,
                                            color = if (checked) AccentWhite else HairlineBorder
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 14.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Checkbox(
                                                checked = checked,
                                                onCheckedChange = { isChecked ->
                                                    selectedPackages = if (isChecked) {
                                                        selectedPackages + app.packageName
                                                    } else {
                                                        selectedPackages - app.packageName
                                                    }
                                                }
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            AppIconImage(
                                                drawable = app.icon,
                                                contentDescription = app.label,
                                                size = 28.dp,
                                                cacheKey = app.packageName
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(text = app.label, style = MaterialTheme.typography.bodyLarge, maxLines = 1)
                                                Text(text = currentFolder, style = MaterialTheme.typography.labelMedium, color = TextMuted, maxLines = 1)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                SettingsSubMenu.GESTURES -> {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            GestureRow("Swipe Up", uiState.swipeUpAction) {
                                onOpenGestureActionEditor("swipe_up", "Swipe Up")
                            }
                        }
                        item {
                            GestureRow("Swipe Down", uiState.swipeDownAction) {
                                onOpenGestureActionEditor("swipe_down", "Swipe Down")
                            }
                        }
                        item {
                            GestureRow("Double Tap", uiState.doubleTapAction) {
                                onOpenGestureActionEditor("double_tap", "Double Tap")
                            }
                        }
                        item {
                            GestureRow("Pinch In", uiState.pinchInAction) {
                                onOpenGestureActionEditor("pinch_in", "Pinch In")
                            }
                        }
                        item {
                            GestureRow("Pinch Out", uiState.pinchOutAction) {
                                onOpenGestureActionEditor("pinch_out", "Pinch Out")
                            }
                        }
                        item {
                            GestureRow("Two-Finger Swipe Up", uiState.twoFingerSwipeUpAction) {
                                onOpenGestureActionEditor("two_finger_swipe_up", "Two-Finger Swipe Up")
                            }
                        }
                        item {
                            GestureRow("Two-Finger Swipe Down", uiState.twoFingerSwipeDownAction) {
                                onOpenGestureActionEditor("two_finger_swipe_down", "Two-Finger Swipe Down")
                            }
                        }
                    }
                }

                SettingsSubMenu.GESTURE_ACTION -> {
                    val slot = editingGestureSlot
                    if (slot != null) {
                        val (slotKey, _) = slot
                        val currentAction = when (slotKey) {
                            "swipe_up" -> uiState.swipeUpAction
                            "swipe_down" -> uiState.swipeDownAction
                            "double_tap" -> uiState.doubleTapAction
                            "pinch_in" -> uiState.pinchInAction
                            "pinch_out" -> uiState.pinchOutAction
                            "two_finger_swipe_up" -> uiState.twoFingerSwipeUpAction
                            "two_finger_swipe_down" -> uiState.twoFingerSwipeDownAction
                            else -> GestureAction.NONE
                        }
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(bottom = 28.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(GestureAction.entries, key = { it.id }) { action ->
                                val isSelected = action == currentAction
                                Surface(
                                    onClick = {
                                        onSetGestureAction(slotKey, action)
                                        if (action == GestureAction.LAUNCH_APP) {
                                            showGestureAppPickerSlot = slotKey
                                        } else {
                                            onSubMenuChange(SettingsSubMenu.GESTURES)
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    color = SurfaceDark,
                                    border = BorderStroke(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) AccentWhite else HairlineBorder
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = action.label,
                                            style = MaterialTheme.typography.bodyLarge,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (isSelected) {
                                            Icon(
                                                imageVector = Icons.Outlined.Check,
                                                contentDescription = "Selected",
                                                tint = AccentWhite,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                SettingsSubMenu.HIDDEN_APPS -> {
                    if (hiddenApps.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No hidden apps.\nLong-press any app in the drawer to hide it.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextMuted
                            )
                        }
                    } else {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(bottom = 28.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(hiddenApps, key = { it.packageName }) { app ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = SurfaceDark,
                                    border = BorderStroke(1.dp, HairlineBorder)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = app.label,
                                            style = MaterialTheme.typography.bodyLarge,
                                            modifier = Modifier.weight(1f)
                                        )
                                        TextButton(onClick = { onUnhideApp(app.packageName) }) {
                                            Text("Unhide", color = AccentWhite)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                SettingsSubMenu.SYSTEM_UPDATES -> {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item { SectionHeader("UPDATES (GITHUB)") }
                        item {
                            val status = uiState.updateStatus
                            val (title, subtitle, onClick) = when (status) {
                                is UpdateUiStatus.Idle -> Triple(
                                    "Check for updates",
                                    "Installed: v${uiState.currentVersionName}",
                                    onCheckForUpdates
                                )
                                is UpdateUiStatus.Checking -> Triple(
                                    "Checking GitHub Releases...",
                                    "Installed: v${uiState.currentVersionName}",
                                    {}
                                )
                                is UpdateUiStatus.UpToDate -> Triple(
                                    "You're up to date",
                                    "v${uiState.currentVersionName} is the latest release",
                                    onCheckForUpdates
                                )
                                is UpdateUiStatus.Available -> Triple(
                                    "Update available: ${status.version}",
                                    "Tap to download and install from GitHub",
                                    onDownloadAndInstallUpdate
                                )
                                is UpdateUiStatus.Downloading -> Triple(
                                    "Downloading update... ${status.progressPercent}%",
                                    "Preparing mini-Launcher.apk",
                                    {}
                                )
                                is UpdateUiStatus.NeedsInstallPermission -> Triple(
                                    "Allow app installs",
                                    "Enable \"Install unknown apps\" for mini-Launcher, then tap again",
                                    onCheckForUpdates
                                )
                                is UpdateUiStatus.Error -> Triple(
                                    "Update check failed",
                                    "${status.message} · Tap to retry",
                                    onCheckForUpdates
                                )
                            }

                            Surface(
                                onClick = onClick,
                                shape = RoundedCornerShape(12.dp),
                                color = SurfaceDark,
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (status is UpdateUiStatus.Available) AccentWhite.copy(alpha = 0.6f) else HairlineBorder
                                )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp)
                                ) {
                                    Text(text = title, style = MaterialTheme.typography.bodyLarge)
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(text = subtitle, style = MaterialTheme.typography.bodyMedium)
                                    if (status is UpdateUiStatus.Downloading) {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        LinearProgressIndicator(
                                            progress = { status.progressPercent / 100f },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(3.dp),
                                            color = AccentWhite,
                                            trackColor = HairlineBorder
                                        )
                                    }
                                }
                            }
                        }
                        item {
                            Spacer(modifier = Modifier.height(6.dp))
                            SectionHeader("BACKUP & HANDOVER")
                        }
                        item {
                            SubMenuCard(
                                icon = Icons.Outlined.SystemUpdate,
                                title = "Export Backup (.json)",
                                subtitle = "Save full layout, folders, spacing, gestures, and clones",
                                onClick = onExportBackupJson
                            )
                        }
                        item {
                            SubMenuCard(
                                icon = Icons.Outlined.SystemUpdate,
                                title = "Export Backup Archive (.zip)",
                                subtitle = "Save compressed versioned launcher backup archive",
                                onClick = onExportBackupZip
                            )
                        }
                        item {
                            SubMenuCard(
                                icon = Icons.Outlined.FolderOpen,
                                title = "Restore Backup (.json / .zip)",
                                subtitle = "Restore your saved mini-Launcher configuration",
                                onClick = onImportBackup
                            )
                        }
                        item {
                            SubMenuCard(
                                icon = Icons.Outlined.Apps,
                                title = "Import External Layout (.zip / .db / .xml)",
                                subtitle = "Preview and import pages, dock, folders, and widget frames",
                                onClick = onImportHandoverLayout
                            )
                        }
                        item {
                            SubMenuCard(
                                icon = Icons.Outlined.Info,
                                title = "Update Changelog",
                                subtitle = "View what's new in v${uiState.currentVersionName}",
                                onClick = { showChangelogDialog = true }
                            )
                        }
                        item {
                            Spacer(modifier = Modifier.height(6.dp))
                            SectionHeader("SYSTEM")
                        }
                        item {
                            Surface(
                                onClick = onRerunSetup,
                                shape = RoundedCornerShape(12.dp),
                                color = SurfaceDark,
                                border = BorderStroke(1.dp, HairlineBorder)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp)
                                ) {
                                    Text(text = "Re-run setup", style = MaterialTheme.typography.bodyLarge)
                                    Text(
                                        text = "Re-pick wallpaper, categories, and main Home apps",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                        item {
                            Surface(
                                onClick = onSetDefaultLauncher,
                                shape = RoundedCornerShape(12.dp),
                                color = SurfaceDark,
                                border = BorderStroke(1.dp, HairlineBorder)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp)
                                ) {
                                    Text(
                                        text = if (uiState.isDefaultLauncher) "Default Home App (Active)" else "Set as Default Home App",
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                    Text(
                                        text = "Configure Android's default launcher setting",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                        item {
                            Surface(
                                onClick = { showFactoryResetConfirm = true },
                                shape = RoundedCornerShape(12.dp),
                                color = SurfaceDark,
                                border = BorderStroke(1.dp, HairlineBorder)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp)
                                ) {
                                    Text(
                                        text = "Reset launcher to factory settings",
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                    Text(
                                        text = "Clear all Home layouts, categories, dock, gestures, and settings",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showChangelogDialog) {
        AlertDialog(
            onDismissRequest = { showChangelogDialog = false },
            containerColor = SurfaceDark,
            title = { Text("What's New") },
            text = {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 360.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(ChangelogCatalog.entries, key = { it.versionCode }) { entry ->
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "v${entry.versionName} (Build ${entry.versionCode})",
                                style = MaterialTheme.typography.titleSmall,
                                color = AccentWhite
                            )
                            entry.highlights.forEach { bullet ->
                                Text(
                                    text = "• $bullet",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showChangelogDialog = false }) {
                    Text("Close", color = AccentWhite)
                }
            }
        )
    }

    showGestureAppPickerSlot?.let { slotKey ->
        AlertDialog(
            onDismissRequest = { showGestureAppPickerSlot = null },
            containerColor = SurfaceDark,
            title = { Text("Choose App for Gesture") },
            text = {
                LazyColumn(modifier = Modifier.heightIn(max = 340.dp)) {
                    items(uiState.visibleApps, key = { it.packageName }) { app ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSetGestureAppTarget(slotKey, app.packageName)
                                    showGestureAppPickerSlot = null
                                    onSubMenuChange(SettingsSubMenu.GESTURES)
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AppIconImage(
                                drawable = app.icon,
                                contentDescription = app.label,
                                size = 28.dp,
                                cacheKey = app.packageName
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(text = app.label, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showGestureAppPickerSlot = null }) {
                    Text("Cancel", color = TextMuted)
                }
            }
        )
    }

    if (showFactoryResetConfirm) {
        AlertDialog(
            onDismissRequest = { showFactoryResetConfirm = false },
            containerColor = SurfaceDark,
            title = { Text("Reset to factory settings?") },
            text = {
                Text(
                    text = "This will erase all Home screen apps, categories, widgets, Dock apps, App Drawer categories, gestures, and settings and restart setup.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showFactoryResetConfirm = false
                        onFactoryReset()
                    }
                ) {
                    Text("Reset", color = AccentWhite)
                }
            },
            dismissButton = {
                TextButton(onClick = { showFactoryResetConfirm = false }) {
                    Text("Cancel", color = TextMuted)
                }
            }
        )
    }

    if (showAddCategory) {
        AddCategoryDialog(
            onDismiss = { showAddCategory = false },
            onConfirm = { name, desc ->
                onAddCategory(name, desc)
                showAddCategory = false
            }
        )
    }

    categoryToRename?.let { cat ->
        RenameCategoryDialog(
            currentName = cat.name,
            onDismiss = { categoryToRename = null },
            onConfirm = { newName ->
                onRenameCategory(cat.id, newName)
                categoryToRename = null
            }
        )
    }
}

@Composable
private fun IconSizeSliderCard(
    title: String,
    subtitle: String,
    previewApps: List<InstalledApp>,
    sizeDp: Int,
    minDp: Int = 20,
    maxDp: Int = 72,
    showLabels: Boolean = true,
    dockPillStyle: Boolean = false,
    onSizeChange: (Int) -> Unit
) {
    val clamped = sizeDp.coerceIn(minDp, maxDp)
    val previewCount = if (dockPillStyle) 4 else 3
    val fallbackNames = listOf("Phone", "Messages", "Browser", "Camera")
    val resolvedItems: List<Pair<InstalledApp?, String>> = remember(previewApps, previewCount) {
        if (previewApps.isNotEmpty()) {
            previewApps.take(previewCount).map { it to it.label }
        } else {
            fallbackNames.take(previewCount).map { null to it }
        }
    }
    val previewBoxHeight = (maxDp + if (showLabels) 46 else if (dockPillStyle) 36 else 28).dp

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = SurfaceDark,
        border = BorderStroke(1.dp, HairlineBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = title, style = MaterialTheme.typography.bodyLarge)
                    Text(text = subtitle, style = MaterialTheme.typography.bodyMedium)
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = PureBlack,
                    border = BorderStroke(1.dp, AccentWhite)
                ) {
                    Text(
                        text = "${clamped}dp",
                        style = MaterialTheme.typography.labelMedium,
                        color = AccentWhite,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(previewBoxHeight)
                    .background(PureBlack.copy(alpha = 0.72f), RoundedCornerShape(12.dp))
                    .border(1.dp, HairlineBorder, RoundedCornerShape(12.dp))
                    .padding(horizontal = 6.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                val previewRow: @Composable () -> Unit = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        resolvedItems.forEach { (app, label) ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 2.dp)
                            ) {
                                AppIconImage(
                                    drawable = app?.icon,
                                    contentDescription = label,
                                    size = clamped.dp,
                                    cacheKey = "size_preview_${app?.packageName ?: label}"
                                )
                                if (showLabels) {
                                    Spacer(modifier = Modifier.height(5.dp))
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }

                if (dockPillStyle) {
                    Surface(
                        shape = CircleShape,
                        color = SurfaceDark.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, HairlineBorder.copy(alpha = 0.85f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 6.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            previewRow()
                        }
                    }
                } else {
                    previewRow()
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Slider(
                value = clamped.toFloat(),
                onValueChange = { onSizeChange(it.toInt()) },
                valueRange = minDp.toFloat()..maxDp.toFloat(),
                colors = SliderDefaults.colors(
                    thumbColor = AccentWhite,
                    activeTrackColor = AccentWhite,
                    inactiveTrackColor = HairlineBorder
                )
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "${minDp}dp", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                Text(text = "${maxDp}dp", style = MaterialTheme.typography.labelSmall, color = TextMuted)
            }
        }
    }
}

@Composable
private fun SubMenuCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = SurfaceDark,
        border = BorderStroke(1.dp, HairlineBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = TextSecondary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = null,
                tint = TextMuted,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelMedium,
        color = TextMuted
    )
}

@Composable
private fun SettingToggleCard(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = SurfaceDark,
        border = BorderStroke(1.dp, HairlineBorder),
        modifier = Modifier.clickable { onCheckedChange(!checked) }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange
            )
        }
    }
}

@Composable
private fun GestureRow(
    label: String,
    action: GestureAction,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = SurfaceDark,
        border = BorderStroke(1.dp, HairlineBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = action.label,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun RenameCategoryDialog(
    currentName: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var name by remember { mutableStateOf(currentName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDark,
        title = { Text("Rename Category") },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(name) },
                enabled = name.trim().isNotEmpty()
            ) {
                Text("Save", color = AccentWhite)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}

@Composable
private fun GridDimensionInputCard(
    title: String,
    subtitle: String,
    rows: Int,
    cols: Int,
    rowRange: IntRange,
    colRange: IntRange,
    onDimensionsChange: (Int, Int) -> Unit
) {
    val focusManager = LocalFocusManager.current
    var rowsText by remember(rows) { mutableStateOf(rows.toString()) }
    var colsText by remember(cols) { mutableStateOf(cols.toString()) }
    var latestRows by remember(rows) { mutableStateOf(rows) }
    var latestCols by remember(cols) { mutableStateOf(cols) }
    var rowsFocused by remember { mutableStateOf(false) }
    var colsFocused by remember { mutableStateOf(false) }

    fun commitRows() {
        val resolved = (rowsText.toIntOrNull() ?: rows).coerceIn(rowRange)
        rowsText = resolved.toString()
        if (resolved != latestRows) {
            latestRows = resolved
            onDimensionsChange(latestCols, resolved)
        }
    }

    fun commitCols() {
        val resolved = (colsText.toIntOrNull() ?: cols).coerceIn(colRange)
        colsText = resolved.toString()
        if (resolved != latestCols) {
            latestCols = resolved
            onDimensionsChange(resolved, latestRows)
        }
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = SurfaceDark,
        border = BorderStroke(1.dp, HairlineBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = rowsText,
                    onValueChange = { raw ->
                        val digits = raw.filter { it.isDigit() }.take(2)
                        rowsText = digits
                        val parsed = digits.toIntOrNull()
                        if (parsed != null && parsed in rowRange) {
                            latestRows = parsed
                            onDimensionsChange(latestCols, parsed)
                        }
                    },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.titleMedium.copy(
                        color = AccentWhite,
                        textAlign = TextAlign.Center
                    ),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            commitRows()
                            focusManager.clearFocus()
                        }
                    ),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = PureBlack,
                        unfocusedContainerColor = PureBlack,
                        focusedBorderColor = AccentWhite,
                        unfocusedBorderColor = HairlineBorder,
                        focusedTextColor = AccentWhite,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .onFocusChanged { state ->
                            if (rowsFocused && !state.isFocused) {
                                commitRows()
                            }
                            rowsFocused = state.isFocused
                        }
                )
                Text(
                    text = "row",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Text(
                    text = "×",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                OutlinedTextField(
                    value = colsText,
                    onValueChange = { raw ->
                        val digits = raw.filter { it.isDigit() }.take(2)
                        colsText = digits
                        val parsed = digits.toIntOrNull()
                        if (parsed != null && parsed in colRange) {
                            latestCols = parsed
                            onDimensionsChange(parsed, latestRows)
                        }
                    },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.titleMedium.copy(
                        color = AccentWhite,
                        textAlign = TextAlign.Center
                    ),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            commitCols()
                            focusManager.clearFocus()
                        }
                    ),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = PureBlack,
                        unfocusedContainerColor = PureBlack,
                        focusedBorderColor = AccentWhite,
                        unfocusedBorderColor = HairlineBorder,
                        focusedTextColor = AccentWhite,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .onFocusChanged { state ->
                            if (colsFocused && !state.isFocused) {
                                commitCols()
                            }
                            colsFocused = state.isFocused
                        }
                )
                Text(
                    text = "column",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
private fun SpacingSectionCard(
    title: String,
    onReset: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = SurfaceDark,
        border = BorderStroke(1.dp, HairlineBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = TextMuted
                )
                TextButton(onClick = onReset) {
                    Text(
                        text = "Reset Spacing to Default",
                        style = MaterialTheme.typography.labelMedium,
                        color = AccentWhite
                    )
                }
            }
            content()
        }
    }
}

@Composable
private fun SpacingSliderRow(
    label: String,
    valueDp: Int,
    range: IntRange,
    onChange: (Int) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = label, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
            Text(text = "${valueDp}dp", style = MaterialTheme.typography.labelMedium, color = AccentWhite)
        }
        Slider(
            value = valueDp.coerceIn(range.first, range.last).toFloat(),
            onValueChange = { onChange(it.roundToInt().coerceIn(range.first, range.last)) },
            valueRange = range.first.toFloat()..range.last.toFloat(),
            colors = SliderDefaults.colors(
                thumbColor = AccentWhite,
                activeTrackColor = AccentWhite,
                inactiveTrackColor = HairlineBorder
            )
        )
    }
}
