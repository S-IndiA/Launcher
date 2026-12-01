package com.minimal.launcher.ui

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
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.unit.dp
import com.minimal.launcher.data.AppCategory
import com.minimal.launcher.data.GestureAction
import com.minimal.launcher.data.IconPackMode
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

@Composable
fun SettingsScreen(
    uiState: LauncherUiState,
    onBack: () -> Unit,
    onToggleShowIcons: (Boolean) -> Unit,
    onToggleAutoLaunchSingle: (Boolean) -> Unit,
    onToggleBottomAlignedApps: (Boolean) -> Unit,
    onToggleGridLayout: (Boolean) -> Unit,
    onSelectIconPack: (IconPackMode) -> Unit,
    onSelectWallpaper: (String) -> Unit,
    onPickCustomWallpaperImage: () -> Unit,
    onOpenSystemWallpaperPicker: () -> Unit,
    onTogglePinApp: (String) -> Unit,
    onSetGestureAction: (String, GestureAction) -> Unit,
    onToggleAutoCheckUpdates: (Boolean) -> Unit,
    onCheckForUpdates: () -> Unit,
    onDownloadAndInstallUpdate: () -> Unit,
    onAddCategory: (String, String) -> Unit,
    onRenameCategory: (String, String) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onAutoSortUncategorized: () -> Unit,
    onResetDefaultCategories: () -> Unit,
    onUnhideApp: (String) -> Unit,
    onRerunSetup: () -> Unit,
    onSetDefaultLauncher: () -> Unit
) {
    var showAddCategory by remember { mutableStateOf(false) }
    var categoryToRename by remember { mutableStateOf<AppCategory?>(null) }
    var showWallpaperPicker by remember { mutableStateOf(false) }
    var showIconPackPicker by remember { mutableStateOf(false) }
    var showHomeAppsPicker by remember { mutableStateOf(false) }
    var showCategorySubSettings by remember { mutableStateOf(false) }
    var gestureSlotToEdit by remember { mutableStateOf<Pair<String, String>?>(null) }

    if (showCategorySubSettings) {
        CategorySubSettingsScreen(
            uiState = uiState,
            onBack = { showCategorySubSettings = false },
            onAddCategory = { showAddCategory = true },
            onRenameCategory = { categoryToRename = it },
            onDeleteCategory = onDeleteCategory,
            onAutoSortUncategorized = onAutoSortUncategorized,
            onResetDefaultCategories = onResetDefaultCategories
        )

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
        return
    }

    val hiddenApps = remember(uiState.installedApps, uiState.hiddenPackages) {
        uiState.installedApps.filter { it.packageName in uiState.hiddenPackages }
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
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Back",
                        tint = TextSecondary
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Launcher Settings",
                    style = MaterialTheme.typography.headlineMedium
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    SectionHeader("MINIMALIST DISPLAY")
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
                    SettingToggleCard(
                        title = "Auto-launch single search match",
                        subtitle = "Opens app immediately when search narrows to 1 result",
                        checked = uiState.autoLaunchSingleResult,
                        onCheckedChange = onToggleAutoLaunchSingle
                    )
                }

                item {
                    SettingToggleCard(
                        title = "Align apps closer to bottom",
                        subtitle = "Places apps, folders, and search within easy thumb reach",
                        checked = uiState.bottomAlignedApps,
                        onCheckedChange = onToggleBottomAlignedApps
                    )
                }

                item {
                    SettingToggleCard(
                        title = "Grid layout in app drawer",
                        subtitle = "Switch between compact 4-column grid and clean list",
                        checked = uiState.useGridLayout,
                        onCheckedChange = onToggleGridLayout
                    )
                }

                item {
                    Surface(
                        onClick = { showIconPackPicker = true },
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
                                Text(text = "Icon pack", style = MaterialTheme.typography.bodyLarge)
                                Text(text = uiState.iconPackMode.title, style = MaterialTheme.typography.bodyMedium)
                            }
                            Text(text = "Change", style = MaterialTheme.typography.labelMedium, color = AccentWhite)
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    SectionHeader("WALLPAPER")
                }

                item {
                    val currentWallpaper = LauncherWallpaper.fromId(uiState.wallpaperId)
                    Surface(
                        onClick = { showWallpaperPicker = true },
                        shape = RoundedCornerShape(12.dp),
                        color = SurfaceDark,
                        border = BorderStroke(1.dp, HairlineBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(width = 38.dp, height = 50.dp)
                                    .clip(RoundedCornerShape(6.dp))
                            ) {
                                WallpaperBackground(
                                    wallpaper = currentWallpaper,
                                    revision = uiState.wallpaperRevision
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = currentWallpaper.title, style = MaterialTheme.typography.bodyLarge)
                                Text(text = currentWallpaper.subtitle, style = MaterialTheme.typography.bodyMedium)
                            }
                            Text(text = "Change", style = MaterialTheme.typography.labelMedium, color = AccentWhite)
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    SectionHeader("HOME APPS (${uiState.pinnedApps.size.coerceAtMost(20)} / 20)")
                }

                item {
                    Surface(
                        onClick = { showHomeAppsPicker = true },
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
                                text = "Choose main Home apps",
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Text(
                                text = "Select up to 20 everyday apps for your Home screen",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    SectionHeader("GESTURES")
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        GestureRow("Swipe Up", uiState.swipeUpAction) {
                            gestureSlotToEdit = "swipe_up" to "Swipe Up"
                        }
                        GestureRow("Swipe Down", uiState.swipeDownAction) {
                            gestureSlotToEdit = "swipe_down" to "Swipe Down"
                        }
                        GestureRow("Double Tap", uiState.doubleTapAction) {
                            gestureSlotToEdit = "double_tap" to "Double Tap"
                        }
                        GestureRow("Swipe Left", uiState.swipeLeftAction) {
                            gestureSlotToEdit = "swipe_left" to "Swipe Left"
                        }
                        GestureRow("Swipe Right", uiState.swipeRightAction) {
                            gestureSlotToEdit = "swipe_right" to "Swipe Right"
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    SectionHeader("CATEGORIES (${uiState.categories.size})")
                }

                item {
                    Surface(
                        onClick = { showCategorySubSettings = true },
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
                                Text(text = "Category settings", style = MaterialTheme.typography.bodyLarge)
                                Text(
                                    text = "${uiState.categories.size} folders · Add, rename, auto-sort, or reset",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                            Text(text = "Open", style = MaterialTheme.typography.labelMedium, color = AccentWhite)
                        }
                    }
                }

                if (hiddenApps.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        SectionHeader("HIDDEN APPS (${hiddenApps.size})")
                    }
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

                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    SectionHeader("UPDATES (GITHUB)")
                }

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
                    Spacer(modifier = Modifier.height(8.dp))
                    SectionHeader("SETUP & SYSTEM")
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
                            Text(
                                text = "Re-run categorization setup",
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Text(
                                text = "Walk through your apps and organize them by core nature",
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

                item { Spacer(modifier = Modifier.height(24.dp)) }
            }
        }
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

    if (showIconPackPicker) {
        IconPackPickerDialog(
            selected = uiState.iconPackMode,
            onDismiss = { showIconPackPicker = false },
            onSelect = { mode ->
                onSelectIconPack(mode)
                showIconPackPicker = false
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

    gestureSlotToEdit?.let { (slotKey, slotLabel) ->
        val currentAction = when (slotKey) {
            "swipe_up" -> uiState.swipeUpAction
            "swipe_down" -> uiState.swipeDownAction
            "double_tap" -> uiState.doubleTapAction
            "swipe_left" -> uiState.swipeLeftAction
            "swipe_right" -> uiState.swipeRightAction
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
private fun IconPackPickerDialog(
    selected: IconPackMode,
    onDismiss: () -> Unit,
    onSelect: (IconPackMode) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDark,
        title = { Text("Icon Pack") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                IconPackMode.entries.forEach { mode ->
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
private fun CategorySubSettingsScreen(
    uiState: LauncherUiState,
    onBack: () -> Unit,
    onAddCategory: () -> Unit,
    onRenameCategory: (AppCategory) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onAutoSortUncategorized: () -> Unit,
    onResetDefaultCategories: () -> Unit
) {
    val sortedCategories = remember(uiState.categories) {
        uiState.categories.sortedWith(
            compareBy<AppCategory> { it.id == "other" }.thenBy { it.name.lowercase() }
        )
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
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Back",
                        tint = TextSecondary
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Category Settings",
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = onAddCategory) {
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

            Spacer(modifier = Modifier.height(14.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    SectionHeader("ACTIONS")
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
                                text = "Restore the 16 Google-aligned folders + Other",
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
                                    text = "$count app${if (count == 1) "" else "s"}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextMuted
                                )
                            }
                            IconButton(onClick = { onRenameCategory(category) }) {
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

                item { Spacer(modifier = Modifier.height(20.dp)) }
            }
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
