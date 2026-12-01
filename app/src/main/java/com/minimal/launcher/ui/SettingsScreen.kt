package com.minimal.launcher.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Gesture
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.minimal.launcher.data.AppCategory
import com.minimal.launcher.data.DrawerBackgroundMode
import com.minimal.launcher.data.FolderSortMode
import com.minimal.launcher.data.GestureAction
import com.minimal.launcher.data.IconPackMode
import com.minimal.launcher.data.ThirdPartyIconPack
import com.minimal.launcher.ui.components.AppIconImage
import com.minimal.launcher.ui.components.CategoryIcons
import com.minimal.launcher.ui.components.LauncherWallpaper
import com.minimal.launcher.ui.components.WallpaperBackground
import com.minimal.launcher.ui.theme.AccentWhite
import com.minimal.launcher.ui.theme.HairlineBorder
import com.minimal.launcher.ui.theme.PureBlack
import com.minimal.launcher.ui.theme.SurfaceDark
import com.minimal.launcher.ui.theme.TextMuted
import com.minimal.launcher.ui.theme.TextPrimary
import com.minimal.launcher.ui.theme.TextSecondary

enum class SettingsSection {
    ROOT,
    HOME_SCREEN
}

private enum class SettingsSubMenu(val title: String) {
    ROOT("Launcher Settings"),
    HOME_SCREEN("Home Screen"),
    DOCK("Dock"),
    APP_DRAWER("App Drawer"),
    ICON_PACK("Icon Pack"),
    CATEGORIES("Category Settings"),
    GESTURES("Gestures"),
    HIDDEN_APPS("Hidden Apps"),
    SYSTEM_UPDATES("Updates & System")
}

@Composable
fun SettingsScreen(
    uiState: LauncherUiState,
    initialSection: SettingsSection = SettingsSection.ROOT,
    onBack: () -> Unit,
    onAddWidgetToHome: () -> Unit = {},
    onToggleShowIcons: (Boolean) -> Unit,
    onToggleUseDrawerFolders: (Boolean) -> Unit,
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
    onAutoFillDock: () -> Unit,
    onSelectWallpaper: (String) -> Unit,
    onPickCustomWallpaperImage: () -> Unit,
    onOpenSystemWallpaperPicker: () -> Unit,
    onTogglePinApp: (String) -> Unit,
    onToggleShowHomeApps: (Boolean) -> Unit,
    onToggleUseHomeSubgrid: (Boolean) -> Unit,
    onToggleAllowHomeOverlap: (Boolean) -> Unit,
    onToggleHomeFreeMode: (Boolean) -> Unit,
    onToggleAutoAddNewApps: (Boolean) -> Unit,
    onSetGestureAction: (String, GestureAction) -> Unit,
    onToggleAutoCheckUpdates: (Boolean) -> Unit,
    onCheckForUpdates: () -> Unit,
    onDownloadAndInstallUpdate: () -> Unit,
    onAddCategory: (String, String) -> Unit,
    onRenameCategory: (String, String) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onAssignAppsToCategory: (Set<String>, String) -> Unit,
    onAutoSortUncategorized: () -> Unit,
    onAutoSortFolders: () -> Unit,
    onResetDefaultCategories: () -> Unit,
    onDeleteAllFolders: () -> Unit = {},
    onUnhideApp: (String) -> Unit,
    onRerunSetup: () -> Unit,
    onFactoryReset: () -> Unit = {},
    onSetDefaultLauncher: () -> Unit
) {
    var activeSubMenu by remember(initialSection) {
        mutableStateOf(
            if (initialSection == SettingsSection.HOME_SCREEN) SettingsSubMenu.HOME_SCREEN else SettingsSubMenu.ROOT
        )
    }
    var returnDirectlyFromHomeSettings by remember(initialSection) {
        mutableStateOf(initialSection == SettingsSection.HOME_SCREEN)
    }
    var showAddCategory by remember { mutableStateOf(false) }
    var categoryToRename by remember { mutableStateOf<AppCategory?>(null) }
    var categoryForManualSort by remember { mutableStateOf<AppCategory?>(null) }
    var showDeleteAllFoldersConfirm by remember { mutableStateOf(false) }
    var showFactoryResetConfirm by remember { mutableStateOf(false) }
    var showWallpaperPicker by remember { mutableStateOf(false) }
    var showDrawerBgPicker by remember { mutableStateOf(false) }
    var showHomeAppsPicker by remember { mutableStateOf(false) }
    var showDockAppsPicker by remember { mutableStateOf(false) }
    var gestureSlotToEdit by remember { mutableStateOf<Pair<String, String>?>(null) }

    val hiddenApps = remember(uiState.installedApps, uiState.hiddenPackages) {
        uiState.installedApps.filter { it.packageName in uiState.hiddenPackages }
    }

    val currentIconPackLabel = remember(uiState.iconPackMode, uiState.thirdPartyIconPackPackage, uiState.installedIconPacks) {
        val pkg = uiState.thirdPartyIconPackPackage
        if (!pkg.isNullOrBlank()) {
            uiState.installedIconPacks.firstOrNull { it.packageName == pkg }?.label ?: pkg
        } else {
            uiState.iconPackMode.title
        }
    }

    val exitToRoot = activeSubMenu != SettingsSubMenu.ROOT &&
        !(activeSubMenu == SettingsSubMenu.HOME_SCREEN && returnDirectlyFromHomeSettings)

    BackHandler(enabled = exitToRoot) {
        activeSubMenu = SettingsSubMenu.ROOT
    }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding(),
        color = PureBlack
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        if (!exitToRoot) {
                            onBack()
                        } else {
                            activeSubMenu = SettingsSubMenu.ROOT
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
                    text = activeSubMenu.title,
                    style = MaterialTheme.typography.headlineMedium,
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
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            SubMenuCard(
                                icon = Icons.Outlined.Apps,
                                title = "Home Screen",
                                subtitle = "${uiState.pinnedApps.size.coerceAtMost(20)} / 20 apps · Subgrid, overlap, Dock toggle",
                                onClick = { activeSubMenu = SettingsSubMenu.HOME_SCREEN }
                            )
                        }
                        item {
                            SubMenuCard(
                                icon = Icons.Outlined.Apps,
                                title = "Dock",
                                subtitle = "${if (uiState.showDock) "${uiState.dockApps.size} / 5 common apps" else "Hidden"} · Toggle Dock, choose apps",
                                onClick = { activeSubMenu = SettingsSubMenu.DOCK }
                            )
                        }
                        item {
                            SubMenuCard(
                                icon = Icons.Outlined.Palette,
                                title = "App Drawer",
                                subtitle = "${if (uiState.useDrawerFolders) "Dynamic Folders" else "Normal"} · Drawer ${uiState.drawerTransparencyPercent}% · Folders ${uiState.folderTransparencyPercent}%",
                                onClick = { activeSubMenu = SettingsSubMenu.APP_DRAWER }
                            )
                        }
                        item {
                            SubMenuCard(
                                icon = Icons.Outlined.Apps,
                                title = "Icon Pack",
                                subtitle = "$currentIconPackLabel · Dock, Home & Drawer icon sizes",
                                onClick = { activeSubMenu = SettingsSubMenu.ICON_PACK }
                            )
                        }
                        item {
                            SubMenuCard(
                                icon = Icons.Outlined.Wallpaper,
                                title = "Wallpaper",
                                subtitle = currentWallpaper.title,
                                onClick = { showWallpaperPicker = true }
                            )
                        }
                        item {
                            SubMenuCard(
                                icon = Icons.Outlined.FolderOpen,
                                title = "Categories",
                                subtitle = "${uiState.categories.size} folders · Add, rename, auto-sort",
                                onClick = { activeSubMenu = SettingsSubMenu.CATEGORIES }
                            )
                        }
                        item {
                            SubMenuCard(
                                icon = Icons.Outlined.Gesture,
                                title = "Gestures",
                                subtitle = "Swipe Up, Swipe Down, Double Tap, Pinch In/Out",
                                onClick = { activeSubMenu = SettingsSubMenu.GESTURES }
                            )
                        }
                        item {
                            SubMenuCard(
                                icon = Icons.Outlined.VisibilityOff,
                                title = "Hidden Apps",
                                subtitle = if (hiddenApps.isEmpty()) "None hidden" else "${hiddenApps.size} hidden app(s)",
                                onClick = { activeSubMenu = SettingsSubMenu.HIDDEN_APPS }
                            )
                        }
                        item {
                            SubMenuCard(
                                icon = Icons.Outlined.SystemUpdate,
                                title = "Updates & System",
                                subtitle = "v${uiState.currentVersionName} · Auto-update, Setup, Default Home",
                                onClick = { activeSubMenu = SettingsSubMenu.SYSTEM_UPDATES }
                            )
                        }
                    }
                }

                SettingsSubMenu.DOCK -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            SettingToggleCard(
                                title = "Show Dock on Home",
                                subtitle = "Display up to 5 quick apps at the bottom of Home",
                                checked = uiState.showDock,
                                onCheckedChange = onToggleShowDock
                            )
                        }
                        item {
                            Surface(
                                onClick = { showDockAppsPicker = true },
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
                                            text = "${uiState.dockApps.size} / 5 apps selected",
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                    Text(text = "Edit", style = MaterialTheme.typography.labelMedium, color = AccentWhite)
                                }
                            }
                        }
                        item {
                            Surface(
                                onClick = onAutoFillDock,
                                shape = RoundedCornerShape(12.dp),
                                color = SurfaceDark,
                                border = BorderStroke(1.dp, HairlineBorder)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp)
                                ) {
                                    Text(text = "Auto-fill 5 common apps", style = MaterialTheme.typography.bodyLarge)
                                    Text(
                                        text = "Populate Dock with your most common communication & browser apps",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }

                    }
                }

                SettingsSubMenu.APP_DRAWER -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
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
                                    Text(text = "App drawer mode", style = MaterialTheme.typography.bodyLarge)
                                    Text(
                                        text = if (uiState.useDrawerFolders) {
                                            "Mode 2: Dynamic folders on top, remaining apps freely below"
                                        } else {
                                            "Mode 1 (Default): Normal alphabetical grid, no folders"
                                        },
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        listOf(false to "Normal", true to "Dynamic Folders").forEach { (isFolders, label) ->
                                            val selected = uiState.useDrawerFolders == isFolders
                                            Surface(
                                                onClick = { onToggleUseDrawerFolders(isFolders) },
                                                shape = RoundedCornerShape(8.dp),
                                                color = if (selected) AccentWhite else PureBlack,
                                                border = BorderStroke(1.dp, HairlineBorder),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text(
                                                    text = label,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = if (selected) PureBlack else TextPrimary,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        if (uiState.categories.isNotEmpty() || uiState.useDrawerFolders) {
                            item {
                                Surface(
                                    onClick = { showDeleteAllFoldersConfirm = true },
                                    shape = RoundedCornerShape(12.dp),
                                    color = SurfaceDark,
                                    border = BorderStroke(1.dp, HairlineBorder)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 14.dp)
                                    ) {
                                        Text(text = "Delete all folders", style = MaterialTheme.typography.bodyLarge)
                                        Text(
                                            text = "Remove all App Drawer folders and switch to All Apps mode",
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                }
                            }
                        }
                        item {
                            SettingToggleCard(
                                title = "Show app icons",
                                subtitle = "Turn off for a pure text-only drawer",
                                checked = uiState.showAppIcons,
                                onCheckedChange = onToggleShowIcons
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
                                            text = "Folder background transparency",
                                            style = MaterialTheme.typography.bodyLarge
                                        )
                                        Text(
                                            text = "${uiState.folderTransparencyPercent}%",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = AccentWhite
                                        )
                                    }
                                    Text(
                                        text = "0% solid background · 100% transparent",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Slider(
                                        value = uiState.folderTransparencyPercent.toFloat(),
                                        onValueChange = { onFolderTransparencyChange(it.toInt()) },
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
                            Surface(
                                onClick = { showDrawerBgPicker = true },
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
                                        Text(text = "Drawer background style", style = MaterialTheme.typography.bodyLarge)
                                        Text(text = uiState.drawerBackgroundMode.title, style = MaterialTheme.typography.bodyMedium)
                                    }
                                    Text(text = "Change", style = MaterialTheme.typography.labelMedium, color = AccentWhite)
                                }
                            }
                        }
                    }
                }

                SettingsSubMenu.ICON_PACK -> {
                    val previewApps = remember(uiState.visibleApps) { uiState.visibleApps.take(4) }
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (previewApps.isNotEmpty()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = SurfaceDark,
                                    border = BorderStroke(1.dp, HairlineBorder)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 14.dp, horizontal = 12.dp),
                                        horizontalArrangement = Arrangement.SpaceEvenly
                                    ) {
                                        previewApps.forEach { app ->
                                            AppIconImage(
                                                drawable = app.icon,
                                                contentDescription = app.label,
                                                size = 42.dp,
                                                cacheKey = "preview_${app.packageName}"
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        item { SectionHeader("ICON SIZES") }
                        item {
                            IconSizeSliderCard(
                                title = "Dock icon size",
                                sizeDp = uiState.dockIconSizeDp,
                                minDp = 25,
                                maxDp = 52,
                                onSizeChange = onDockIconSizeChange
                            )
                        }
                        item {
                            IconSizeSliderCard(
                                title = "Home icon size",
                                sizeDp = uiState.homeIconSizeDp,
                                minDp = 25,
                                maxDp = 56,
                                onSizeChange = onHomeIconSizeChange
                            )
                        }
                        item {
                            IconSizeSliderCard(
                                title = "App drawer icon size",
                                sizeDp = uiState.drawerIconSizeDp,
                                minDp = 25,
                                maxDp = 64,
                                onSizeChange = onDrawerIconSizeChange
                            )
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
                            SectionHeader("PRESETS")
                        }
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
                    val currentWallpaper = LauncherWallpaper.fromId(uiState.wallpaperId)
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            SubMenuCard(
                                icon = Icons.Outlined.Wallpaper,
                                title = "Wallpaper",
                                subtitle = currentWallpaper.title,
                                onClick = { showWallpaperPicker = true }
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
                            Surface(
                                onClick = { showHomeAppsPicker = true },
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
                                        Text(text = "Choose main Home apps", style = MaterialTheme.typography.bodyLarge)
                                        Text(
                                            text = "${uiState.pinnedApps.size.coerceAtMost(20)} / 20 apps selected",
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                    Text(text = "Edit", style = MaterialTheme.typography.labelMedium, color = AccentWhite)
                                }
                            }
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
                                title = "Grid-wise free placement mode",
                                subtitle = "Place & arrange Home apps, folders & widgets in any grid slot",
                                checked = uiState.homeFreeMode,
                                onCheckedChange = onToggleHomeFreeMode
                            )
                        }
                        item {
                            SettingToggleCard(
                                title = "Subgrid layout (icons & widgets)",
                                subtitle = "Display Home apps & widgets in a compact icon subgrid",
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
                            SettingToggleCard(
                                title = "Show Dock on Home",
                                subtitle = "Display up to 5 quick apps at the bottom of Home",
                                checked = uiState.showDock,
                                onCheckedChange = onToggleShowDock
                            )
                        }
                        item {
                            SubMenuCard(
                                icon = Icons.Outlined.Settings,
                                title = "All Launcher Settings",
                                subtitle = "Dock, App Drawer, Icon Pack, Gestures & System",
                                onClick = {
                                    returnDirectlyFromHomeSettings = false
                                    activeSubMenu = SettingsSubMenu.ROOT
                                }
                            )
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
                        modifier = Modifier.fillMaxSize(),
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
                                        Text("Folder sort order", style = MaterialTheme.typography.bodyLarge)
                                        Text(
                                            text = "Order folders in the App Drawer",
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
                            Surface(
                                onClick = onAutoSortFolders,
                                shape = RoundedCornerShape(12.dp),
                                color = SurfaceDark,
                                border = BorderStroke(1.dp, HairlineBorder)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp)
                                ) {
                                    Text("Auto-sort all folders", style = MaterialTheme.typography.bodyLarge)
                                    Text(
                                        text = "Re-categorize all apps into their best matching folders",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                        item {
                            Surface(
                                onClick = onAutoSortUncategorized,
                                shape = RoundedCornerShape(12.dp),
                                color = SurfaceDark,
                                border = BorderStroke(1.dp, HairlineBorder)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp)
                                ) {
                                    Text("Auto-sort uncategorized apps", style = MaterialTheme.typography.bodyLarge)
                                    Text(
                                        text = if (uiState.uncategorizedApps.isEmpty()) {
                                            "All apps are organized"
                                        } else {
                                            "${uiState.uncategorizedApps.size} uncategorized app(s) ready to sort"
                                        },
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                        item {
                            Surface(
                                onClick = onResetDefaultCategories,
                                shape = RoundedCornerShape(12.dp),
                                color = SurfaceDark,
                                border = BorderStroke(1.dp, HairlineBorder)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp)
                                ) {
                                    Text("Reset to default categories", style = MaterialTheme.typography.bodyLarge)
                                    Text(
                                        text = "Restore the default categories",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                        item {
                            Surface(
                                onClick = { showDeleteAllFoldersConfirm = true },
                                shape = RoundedCornerShape(12.dp),
                                color = SurfaceDark,
                                border = BorderStroke(1.dp, HairlineBorder)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp)
                                ) {
                                    Text("Delete all folders", style = MaterialTheme.typography.bodyLarge)
                                    Text(
                                        text = "Delete all folders and switch to All Apps drawer mode",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                        item {
                            Spacer(modifier = Modifier.height(6.dp))
                            SectionHeader("FOLDERS (${sortedCategories.size})")
                        }
                        items(sortedCategories, key = { it.id }) { category ->
                            Surface(
                                onClick = { categoryForManualSort = category },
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

                SettingsSubMenu.GESTURES -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            GestureRow("Swipe Up", uiState.swipeUpAction) {
                                gestureSlotToEdit = "swipe_up" to "Swipe Up"
                            }
                        }
                        item {
                            GestureRow("Swipe Down", uiState.swipeDownAction) {
                                gestureSlotToEdit = "swipe_down" to "Swipe Down"
                            }
                        }
                        item {
                            GestureRow("Double Tap", uiState.doubleTapAction) {
                                gestureSlotToEdit = "double_tap" to "Double Tap"
                            }
                        }
                        item {
                            GestureRow("Pinch In", uiState.pinchInAction) {
                                gestureSlotToEdit = "pinch_in" to "Pinch In"
                            }
                        }
                        item {
                            GestureRow("Pinch Out", uiState.pinchOutAction) {
                                gestureSlotToEdit = "pinch_out" to "Pinch Out"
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
                            modifier = Modifier.fillMaxSize(),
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
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item { SectionHeader("UPDATES (GITHUB)") }
                        item {
                            SettingToggleCard(
                                title = "Auto-check for updates",
                                subtitle = "Check GitHub Releases on launch",
                                checked = uiState.autoCheckUpdates,
                                onCheckedChange = onToggleAutoCheckUpdates
                            )
                        }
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
                                        text = "Clear all Home layouts, folders, dock, gestures, and settings",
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

    if (showDeleteAllFoldersConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteAllFoldersConfirm = false },
            containerColor = SurfaceDark,
            title = { Text("Delete all folders?") },
            text = {
                Text(
                    text = "This will delete all App Drawer folders and switch to All Apps drawer mode. You can restore default folders later in Category Settings.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteAllFoldersConfirm = false
                        onDeleteAllFolders()
                    }
                ) {
                    Text("Delete all", color = AccentWhite)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAllFoldersConfirm = false }) {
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
                    text = "This will erase all Home screen apps, folders, widgets, Dock apps, App Drawer folders, gestures, and settings and restart setup.",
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

    if (showWallpaperPicker) {
        WallpaperPickerDialog(
            selectedId = uiState.wallpaperId,
            wallpaperRevision = uiState.wallpaperRevision,
            onDismiss = { showWallpaperPicker = false },
            onSelect = { id ->
                if (id == LauncherWallpaper.CUSTOM_IMAGE.id) {
                    showWallpaperPicker = false
                    onPickCustomWallpaperImage()
                } else {
                    onSelectWallpaper(id)
                    showWallpaperPicker = false
                }
            },
            onOpenSystemWallpaperPicker = {
                showWallpaperPicker = false
                onOpenSystemWallpaperPicker()
            }
        )
    }

    if (showDrawerBgPicker) {
        DrawerBackgroundPickerDialog(
            selected = uiState.drawerBackgroundMode,
            onDismiss = { showDrawerBgPicker = false },
            onSelect = { mode ->
                onSelectDrawerBackgroundMode(mode)
                showDrawerBgPicker = false
            }
        )
    }

    if (showHomeAppsPicker) {
        HomeAppsPickerDialog(
            uiState = uiState,
            onTogglePin = onTogglePinApp,
            onDismiss = { showHomeAppsPicker = false }
        )
    }

    categoryForManualSort?.let { category ->
        ManualCategoryAppsDialog(
            category = category,
            uiState = uiState,
            onDismiss = { categoryForManualSort = null },
            onSave = { selectedPackages ->
                onAssignAppsToCategory(selectedPackages, category.id)
                categoryForManualSort = null
            }
        )
    }

    if (showDockAppsPicker) {
        DockAppsPickerDialog(
            uiState = uiState,
            onToggleDockApp = onToggleDockApp,
            onDismiss = { showDockAppsPicker = false }
        )
    }

    gestureSlotToEdit?.let { (slotKey, slotLabel) ->
        val currentAction = when (slotKey) {
            "swipe_up" -> uiState.swipeUpAction
            "swipe_down" -> uiState.swipeDownAction
            "double_tap" -> uiState.doubleTapAction
            "pinch_in" -> uiState.pinchInAction
            "pinch_out" -> uiState.pinchOutAction
            else -> GestureAction.NONE
        }
        GesturePickerDialog(
            title = slotLabel,
            selected = currentAction,
            onDismiss = { gestureSlotToEdit = null },
            onSelect = { action ->
                onSetGestureAction(slotKey, action)
                gestureSlotToEdit = null
            }
        )
    }
}

@Composable
private fun IconSizeSliderCard(
    title: String,
    sizeDp: Int,
    minDp: Int = 25,
    maxDp: Int = 64,
    onSizeChange: (Int) -> Unit
) {
    val clamped = sizeDp.coerceIn(minDp, maxDp)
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
                Text(text = title, style = MaterialTheme.typography.bodyLarge)
                Text(text = "${clamped}dp", style = MaterialTheme.typography.labelMedium, color = AccentWhite)
            }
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
        }
    }
}

@Composable
private fun DockAppsPickerDialog(
    uiState: LauncherUiState,
    onToggleDockApp: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val selectedCount = uiState.dockPackages.size
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDark,
        title = { Text("Dock Apps ($selectedCount / 5)") },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                items(uiState.visibleApps, key = { it.packageName }) { app ->
                    val isSelected = app.packageName in uiState.dockPackages
                    val canToggle = isSelected || selectedCount < 5
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = canToggle) { onToggleDockApp(app.packageName) }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AppIconImage(
                            drawable = app.icon,
                            contentDescription = app.label,
                            size = 28.dp,
                            cacheKey = app.packageName
                        )
                        Spacer(modifier = Modifier.width(10.dp))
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
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done", color = AccentWhite)
            }
        }
    )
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
private fun WallpaperPickerDialog(
    selectedId: String,
    wallpaperRevision: Int,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit,
    onOpenSystemWallpaperPicker: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDark,
        title = { Text("Choose Wallpaper") },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(LauncherWallpaper.entries, key = { it.id }) { wp ->
                    val isSelected = wp.id == selectedId
                    Surface(
                        onClick = { onSelect(wp.id) },
                        shape = RoundedCornerShape(10.dp),
                        color = PureBlack,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isSelected) AccentWhite else HairlineBorder
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(width = 34.dp, height = 46.dp)
                                    .clip(RoundedCornerShape(6.dp))
                            ) {
                                WallpaperBackground(
                                    wallpaper = wp,
                                    revision = wallpaperRevision
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = wp.title, style = MaterialTheme.typography.bodyLarge)
                                Text(text = wp.subtitle, style = MaterialTheme.typography.labelMedium, color = TextMuted)
                            }
                        }
                    }
                }
                item {
                    OutlinedButton(
                        onClick = onOpenSystemWallpaperPicker,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, HairlineBorder)
                    ) {
                        Text("Change Device Wallpaper")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = TextSecondary)
            }
        }
    )
}

@Composable
private fun DrawerBackgroundPickerDialog(
    selected: DrawerBackgroundMode,
    onDismiss: () -> Unit,
    onSelect: (DrawerBackgroundMode) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDark,
        title = { Text("Drawer Background") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                DrawerBackgroundMode.entries.forEach { mode ->
                    val isSelected = mode == selected
                    Surface(
                        onClick = { onSelect(mode) },
                        shape = RoundedCornerShape(10.dp),
                        color = PureBlack,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isSelected) AccentWhite else HairlineBorder
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                        ) {
                            Text(text = mode.title, style = MaterialTheme.typography.bodyLarge)
                            Text(text = mode.subtitle, style = MaterialTheme.typography.labelMedium, color = TextMuted)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = TextSecondary)
            }
        }
    )
}

@Composable
private fun ManualCategoryAppsDialog(
    category: AppCategory,
    uiState: LauncherUiState,
    onDismiss: () -> Unit,
    onSave: (Set<String>) -> Unit
) {
    val initialSelected = remember(category.id, uiState.assignments) {
        uiState.appsForCategory(category.id).map { it.packageName }.toSet()
    }
    var selectedPackages by remember(category.id) { mutableStateOf(initialSelected) }
    var search by remember { mutableStateOf("") }

    val categoryNamesById = remember(uiState.categories) {
        uiState.categories.associate { it.id to it.name }
    }
    val filteredApps = remember(uiState.visibleApps, search) {
        val q = search.trim()
        if (q.isEmpty()) uiState.visibleApps
        else uiState.visibleApps.filter { it.label.contains(q, ignoreCase = true) }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDark,
        title = { Text("Sort Apps · ${category.name}") },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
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
                    }
                }
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(filteredApps, key = { it.packageName }) { app ->
                        val checked = app.packageName in selectedPackages
                        val currentFolder = categoryNamesById[uiState.assignments[app.packageName]] ?: "Uncategorized"
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedPackages = if (checked) {
                                        selectedPackages - app.packageName
                                    } else {
                                        selectedPackages + app.packageName
                                    }
                                }
                                .padding(vertical = 6.dp, horizontal = 4.dp),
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
        },
        confirmButton = {
            TextButton(onClick = { onSave(selectedPackages) }) {
                Text("Save (${selectedPackages.size})", color = AccentWhite)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextMuted)
            }
        }
    )
}

@Composable
private fun HomeAppsPickerDialog(
    uiState: LauncherUiState,
    onTogglePin: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val selectedCount = uiState.pinnedPackages.size
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDark,
        title = { Text("Main Home Apps ($selectedCount / 20)") },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                items(uiState.visibleApps, key = { it.packageName }) { app ->
                    val isSelected = app.packageName in uiState.pinnedPackages
                    val canToggle = isSelected || selectedCount < 20
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = canToggle) { onTogglePin(app.packageName) }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AppIconImage(
                            drawable = app.icon,
                            contentDescription = app.label,
                            size = 28.dp,
                            cacheKey = app.packageName
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = app.label,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f)
                        )
                        Checkbox(
                            checked = isSelected,
                            onCheckedChange = { if (canToggle) onTogglePin(app.packageName) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done", color = AccentWhite)
            }
        }
    )
}

@Composable
private fun GesturePickerDialog(
    title: String,
    selected: GestureAction,
    onDismiss: () -> Unit,
    onSelect: (GestureAction) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDark,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                GestureAction.entries.forEach { action ->
                    val isSelected = action == selected
                    Surface(
                        onClick = { onSelect(action) },
                        shape = RoundedCornerShape(10.dp),
                        color = PureBlack,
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
                            Text(
                                text = action.label,
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.weight(1f)
                            )
                            if (isSelected) {
                                Text("Active", style = MaterialTheme.typography.labelMedium, color = AccentWhite)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = TextSecondary)
            }
        }
    )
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
