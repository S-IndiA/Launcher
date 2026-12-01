package com.minimal.launcher.ui

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ViewList
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import com.minimal.launcher.data.AppCategory
import com.minimal.launcher.data.DrawerBackgroundMode
import com.minimal.launcher.data.InstalledApp
import com.minimal.launcher.ui.components.AppIconImage
import com.minimal.launcher.ui.components.CategoryIcons
import com.minimal.launcher.ui.components.LauncherWallpaper
import com.minimal.launcher.ui.components.WallpaperBackground
import com.minimal.launcher.ui.theme.AccentWhite
import com.minimal.launcher.ui.theme.HairlineBorder
import com.minimal.launcher.ui.theme.PureBlack
import com.minimal.launcher.ui.theme.SurfaceDark
import com.minimal.launcher.ui.theme.SurfaceElevated
import com.minimal.launcher.ui.theme.TextMuted
import com.minimal.launcher.ui.theme.TextPrimary
import com.minimal.launcher.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppDrawerScreen(
    uiState: LauncherUiState,
    selfPackageName: String,
    onBackHome: () -> Unit,
    onOpenSettings: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onToggleCategory: (String) -> Unit,
    onToggleGridLayout: () -> Unit,
    onAutoSortUncategorized: () -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    onAssignCategory: (String, String) -> Unit,
    onTogglePin: (String) -> Unit,
    onHideApp: (String) -> Unit,
    onOpenAppInfo: (String) -> Unit,
    onUninstallApp: (String) -> Unit
) {
    var selectedAppForMenu by remember { mutableStateOf<InstalledApp?>(null) }
    var appPendingCategoryMove by remember { mutableStateOf<InstalledApp?>(null) }
    val listState = rememberLazyListState()

    // Close drawer on downward overscroll when at the top of the list
    val drawerCloseNestedScroll = remember {
        var accumulatedDown = 0f
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                if (source == NestedScrollSource.UserInput && available.y > 0f && consumed.y == 0f) {
                    accumulatedDown += available.y
                    if (accumulatedDown > 140f) {
                        accumulatedDown = 0f
                        onBackHome()
                    }
                } else if (available.y < 0f || consumed.y != 0f) {
                    accumulatedDown = 0f
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                accumulatedDown = 0f
                return Velocity.Zero
            }
        }
    }

    val context = LocalContext.current
    val wallpaper = remember(uiState.wallpaperId) {
        LauncherWallpaper.fromId(uiState.wallpaperId)
    }
    val filterAlpha = 1f - (uiState.drawerTransparencyPercent.coerceIn(0, 100) / 100f)

    Box(modifier = Modifier.fillMaxSize()) {
        WallpaperBackground(
            wallpaper = wallpaper,
            revision = uiState.wallpaperRevision
        )
        when (uiState.drawerBackgroundMode) {
            DrawerBackgroundMode.DARK -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = filterAlpha))
                )
            }

            DrawerBackgroundMode.MATERIAL_YOU -> {
                val dynamicTint = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    dynamicDarkColorScheme(context).surfaceContainerHigh
                } else {
                    Color(0xFF1A1F2C)
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(dynamicTint.copy(alpha = filterAlpha))
                )
            }

            DrawerBackgroundMode.MULTI_COLOR -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF1E1B4B).copy(alpha = filterAlpha),
                                    Color(0xFF134E4A).copy(alpha = filterAlpha),
                                    Color(0xFF3B0764).copy(alpha = filterAlpha),
                                    Color(0xFF4C0519).copy(alpha = filterAlpha)
                                )
                            )
                        )
                )
            }
        }

        Surface(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .nestedScroll(drawerCloseNestedScroll)
                .pointerInput(Unit) {
                    val thresholdPx = 90.dp.toPx()
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false)
                        var totalDy = 0f
                        var totalDx = 0f
                        var triggered = false
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull() ?: break
                            if (!change.pressed) break
                            val delta = change.positionChange()
                            totalDx += delta.x
                            totalDy += delta.y
                            val atTop = listState.firstVisibleItemIndex == 0 &&
                                listState.firstVisibleItemScrollOffset == 0
                            if (!triggered && atTop && totalDy > thresholdPx && totalDy > kotlin.math.abs(totalDx)) {
                                triggered = true
                                onBackHome()
                            }
                        }
                    }
                },
            color = Color.Transparent
        ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            val searchBar: @Composable () -> Unit = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBackHome) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back to Home",
                            tint = TextSecondary
                        )
                    }

                    OutlinedTextField(
                        value = uiState.searchQuery,
                        onValueChange = onSearchQueryChange,
                        placeholder = { Text("Search apps...", color = TextMuted) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Search,
                                contentDescription = null,
                                tint = TextMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        trailingIcon = {
                            if (uiState.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchQueryChange("") }) {
                                    Icon(
                                        imageVector = Icons.Outlined.Close,
                                        contentDescription = "Clear search",
                                        tint = TextMuted,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = SurfaceDark,
                            unfocusedContainerColor = SurfaceDark,
                            focusedBorderColor = HairlineBorder,
                            unfocusedBorderColor = HairlineBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier.weight(1f)
                    )

                    IconButton(onClick = onToggleGridLayout) {
                        Icon(
                            imageVector = if (uiState.useGridLayout) {
                                Icons.AutoMirrored.Outlined.ViewList
                            } else {
                                Icons.Outlined.GridView
                            },
                            contentDescription = if (uiState.useGridLayout) "Switch to list" else "Switch to grid",
                            tint = TextMuted
                        )
                    }

                    IconButton(onClick = onOpenSettings) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = "Launcher Settings",
                            tint = TextMuted
                        )
                    }
                }
            }

            if (!uiState.bottomAlignedApps) {
                searchBar()
                Spacer(modifier = Modifier.height(16.dp))
            }

            val listAlignment = if (uiState.bottomAlignedApps) Alignment.Bottom else Alignment.Top
            val query = uiState.searchQuery.trim()
            if (query.isNotEmpty()) {
                val filteredApps = uiState.visibleApps.filter {
                    it.label.contains(query, ignoreCase = true)
                }
                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp, listAlignment)
                ) {
                    if (filteredApps.isEmpty()) {
                        item {
                            Text(
                                text = "No apps matching \"$query\"",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextMuted,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    } else if (uiState.useGridLayout) {
                        items(filteredApps.chunked(4)) { rowApps ->
                            AppGridRow(
                                apps = rowApps,
                                showIcons = uiState.showAppIcons,
                                iconSize = uiState.drawerIconSizeDp.dp,
                                onLaunchApp = onLaunchApp,
                                onLongClickApp = { selectedAppForMenu = it }
                            )
                        }
                    } else {
                        items(filteredApps, key = { it.packageName }) { app ->
                            val categoryName = uiState.categories
                                .firstOrNull { it.id == uiState.assignments[app.packageName] }
                                ?.name
                            AppDrawerRow(
                                app = app,
                                showIcon = uiState.showAppIcons,
                                iconSize = uiState.drawerIconSizeDp.dp,
                                subtitle = if (app.packageName == selfPackageName) {
                                    "Launcher Settings"
                                } else {
                                    categoryName
                                },
                                onClick = { onLaunchApp(app) },
                                onLongClick = { selectedAppForMenu = app }
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp, listAlignment)
                ) {
                    // Uncategorized section if any new/unassigned apps exist
                    if (uiState.uncategorizedApps.isNotEmpty()) {
                        item(key = "uncategorized_header") {
                            CategoryFolderCard(
                                title = "Uncategorized",
                                count = uiState.uncategorizedApps.size,
                                isExpanded = uiState.expandedCategoryId == UNCATEGORIZED_ID,
                                onToggle = { onToggleCategory(UNCATEGORIZED_ID) },
                                onAutoSort = onAutoSortUncategorized,
                                apps = uiState.uncategorizedApps,
                                showIcons = uiState.showAppIcons,
                                useGridLayout = uiState.useGridLayout,
                                selfPackageName = selfPackageName,
                                onLaunchApp = onLaunchApp,
                                onLongClickApp = { selectedAppForMenu = it }
                            )
                        }
                    }

                    // User's Category Folders (sorted by name, with Other at the end)
                    val sortedCategories = uiState.categories.sortedWith(
                        compareBy<AppCategory> { it.id == "other" }.thenBy { it.name.lowercase() }
                    )
                    val nonEmptyCategories = sortedCategories.filter {
                        uiState.appsForCategory(it.id).isNotEmpty()
                    }
                    val matrixSize = if (uiState.folderMatrixSize == 3) 3 else 2
                    val foldersPerRow = if (matrixSize == 2) 3 else 2
                    items(nonEmptyCategories.chunked(foldersPerRow)) { rowCategories ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(if (foldersPerRow == 3) 10.dp else 14.dp)
                        ) {
                            for (i in 0 until foldersPerRow) {
                                val category = rowCategories.getOrNull(i)
                                if (category != null) {
                                    val apps = uiState.appsForCategory(category.id)
                                    LibraryCabinetCard(
                                        title = category.name,
                                        apps = apps,
                                        matrixSize = matrixSize,
                                        drawerIconSizeDp = uiState.drawerIconSizeDp,
                                        modifier = Modifier.weight(1f),
                                        onLaunchApp = onLaunchApp,
                                        onLongClickApp = { selectedAppForMenu = it },
                                        onOpenFolder = { onToggleCategory(category.id) }
                                    )
                                } else {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            if (uiState.bottomAlignedApps) {
                Spacer(modifier = Modifier.height(16.dp))
                searchBar()
            }
        }
        }
    }

    selectedAppForMenu?.let { app ->
        val isPinned = app.packageName in uiState.pinnedPackages
        val isSelf = app.packageName == selfPackageName

        ModalBottomSheet(
            onDismissRequest = { selectedAppForMenu = null },
            containerColor = SurfaceDark
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AppIconImage(
                        drawable = app.icon,
                        contentDescription = app.label,
                        size = 36.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(text = app.label, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = if (isSelf) "Opens Launcher Settings" else app.packageName,
                            style = MaterialTheme.typography.labelMedium,
                            color = TextMuted
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = HairlineBorder)
                Spacer(modifier = Modifier.height(8.dp))

                SheetActionRow(
                    icon = Icons.Outlined.FolderOpen,
                    label = "Move to category",
                    onClick = {
                        selectedAppForMenu = null
                        appPendingCategoryMove = app
                    }
                )
                SheetActionRow(
                    icon = Icons.Outlined.PushPin,
                    label = if (isPinned) "Unpin from Home" else "Pin to Home",
                    onClick = {
                        onTogglePin(app.packageName)
                        selectedAppForMenu = null
                    }
                )
                if (!isSelf) {
                    SheetActionRow(
                        icon = Icons.Outlined.VisibilityOff,
                        label = "Hide from drawer",
                        onClick = {
                            onHideApp(app.packageName)
                            selectedAppForMenu = null
                        }
                    )
                    SheetActionRow(
                        icon = Icons.Outlined.Info,
                        label = "App info",
                        onClick = {
                            onOpenAppInfo(app.packageName)
                            selectedAppForMenu = null
                        }
                    )
                    if (!app.isSystemApp) {
                        SheetActionRow(
                            icon = Icons.Outlined.DeleteOutline,
                            label = "Uninstall",
                            onClick = {
                                onUninstallApp(app.packageName)
                                selectedAppForMenu = null
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    appPendingCategoryMove?.let { app ->
        MoveCategoryDialog(
            app = app,
            categories = uiState.categories,
            currentCategoryId = uiState.assignments[app.packageName],
            onDismiss = { appPendingCategoryMove = null },
            onSelectCategory = { categoryId ->
                onAssignCategory(app.packageName, categoryId)
                appPendingCategoryMove = null
            }
        )
    }

    val openedCategory = uiState.categories.firstOrNull { it.id == uiState.expandedCategoryId }
    if (openedCategory != null) {
        val folderApps = uiState.appsForCategory(openedCategory.id)
        OpenedFolderDialog(
            category = openedCategory,
            apps = folderApps,
            showIcons = uiState.showAppIcons,
            iconSize = uiState.drawerIconSizeDp.dp,
            useGridLayout = uiState.useGridLayout,
            selfPackageName = selfPackageName,
            onDismiss = { onToggleCategory(openedCategory.id) },
            onLaunchApp = { app ->
                onToggleCategory(openedCategory.id)
                onLaunchApp(app)
            },
            onLongClickApp = { app ->
                selectedAppForMenu = app
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LibraryCabinetCard(
    title: String,
    apps: List<InstalledApp>,
    matrixSize: Int,
    drawerIconSizeDp: Int,
    modifier: Modifier = Modifier,
    onLaunchApp: (InstalledApp) -> Unit,
    onLongClickApp: (InstalledApp) -> Unit,
    onOpenFolder: () -> Unit
) {
    val directCount = (matrixSize * matrixSize) - 1 // 3 for 2x2, 8 for 3x3
    val overflowApps = remember(apps, directCount) { apps.drop(directCount) }
    val slotSize = if (matrixSize == 2) {
        drawerIconSizeDp.coerceIn(24, 38).dp
    } else {
        drawerIconSizeDp.coerceIn(24, 34).dp
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = SurfaceDark.copy(alpha = 0.78f),
            border = BorderStroke(1.dp, HairlineBorder.copy(alpha = 0.8f)),
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(if (matrixSize == 2) 10.dp else 11.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                for (row in 0 until matrixSize) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (col in 0 until matrixSize) {
                            val index = row * matrixSize + col
                            val isLastSlot = (row == matrixSize - 1 && col == matrixSize - 1)
                            if (isLastSlot && overflowApps.isNotEmpty()) {
                                val miniSize = ((slotSize.value * 0.36f).coerceIn(10f, 15f)).dp
                                Surface(
                                    onClick = onOpenFolder,
                                    shape = RoundedCornerShape(8.dp),
                                    color = SurfaceElevated.copy(alpha = 0.7f),
                                    border = BorderStroke(0.75.dp, HairlineBorder),
                                    modifier = Modifier.size(slotSize)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(3.dp),
                                        verticalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            MiniClusterIcon(overflowApps.getOrNull(0), miniSize)
                                            MiniClusterIcon(overflowApps.getOrNull(1), miniSize)
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            MiniClusterIcon(overflowApps.getOrNull(2), miniSize)
                                            MiniClusterIcon(overflowApps.getOrNull(3), miniSize)
                                        }
                                    }
                                }
                            } else if (index < directCount) {
                                CabinetAppSlot(
                                    app = apps.getOrNull(index),
                                    slotSize = slotSize,
                                    onLaunchApp = onLaunchApp,
                                    onLongClickApp = onLongClickApp
                                )
                            } else {
                                Spacer(modifier = Modifier.size(slotSize))
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpenFolder)
                .padding(horizontal = 4.dp, vertical = 2.dp)
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CabinetAppSlot(
    app: InstalledApp?,
    slotSize: Dp,
    onLaunchApp: (InstalledApp) -> Unit,
    onLongClickApp: (InstalledApp) -> Unit
) {
    if (app != null) {
        Box(
            modifier = Modifier
                .size(slotSize)
                .combinedClickable(
                    onClick = { onLaunchApp(app) },
                    onLongClick = { onLongClickApp(app) }
                ),
            contentAlignment = Alignment.Center
        ) {
            AppIconImage(
                drawable = app.icon,
                contentDescription = app.label,
                size = slotSize,
                cacheKey = app.packageName
            )
        }
    } else {
        Spacer(modifier = Modifier.size(slotSize))
    }
}

@Composable
private fun MiniClusterIcon(app: InstalledApp?, size: Dp) {
    if (app != null) {
        AppIconImage(
            drawable = app.icon,
            contentDescription = app.label,
            size = size,
            cacheKey = app.packageName
        )
    } else {
        Spacer(modifier = Modifier.size(size))
    }
}

@Composable
private fun OpenedFolderDialog(
    category: AppCategory,
    apps: List<InstalledApp>,
    showIcons: Boolean,
    iconSize: Dp,
    useGridLayout: Boolean,
    selfPackageName: String,
    onDismiss: () -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    onLongClickApp: (InstalledApp) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDark,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = CategoryIcons.iconFor(category),
                    contentDescription = category.name,
                    tint = TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(text = category.name, modifier = Modifier.weight(1f))
            }
        },
        text = {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(if (useGridLayout) 10.dp else 4.dp)
            ) {
                if (useGridLayout) {
                    items(apps.chunked(4)) { rowApps ->
                        AppGridRow(
                            apps = rowApps,
                            showIcons = showIcons,
                            iconSize = iconSize,
                            onLaunchApp = onLaunchApp,
                            onLongClickApp = onLongClickApp
                        )
                    }
                } else {
                    items(apps, key = { it.packageName }) { app ->
                        AppDrawerRow(
                            app = app,
                            showIcon = showIcons,
                            iconSize = iconSize,
                            subtitle = if (app.packageName == selfPackageName) "Launcher Settings" else null,
                            onClick = { onLaunchApp(app) },
                            onLongClick = { onLongClickApp(app) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = AccentWhite)
            }
        }
    )
}

@Composable
private fun CategoryFolderCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    count: Int,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    onAutoSort: (() -> Unit)? = null,
    apps: List<InstalledApp>,
    showIcons: Boolean,
    useGridLayout: Boolean,
    selfPackageName: String,
    onLaunchApp: (InstalledApp) -> Unit,
    onLongClickApp: (InstalledApp) -> Unit
) {
    val primaryApps = remember(apps) { apps.take(3) }
    val overflowApps = remember(apps) { apps.drop(3) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = overflowApps.isNotEmpty(), onClick = onToggle)
                .padding(horizontal = 6.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                modifier = Modifier.weight(1f)
            )
            if (onAutoSort != null) {
                TextButton(onClick = onAutoSort) {
                    Text("Auto-sort", color = AccentWhite)
                }
            }
        }

        // First 3 apps are always visible and directly interactable (library cabinet shelf)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 6.dp, end = 6.dp, bottom = if (overflowApps.isEmpty()) 8.dp else 4.dp),
            verticalArrangement = Arrangement.spacedBy(if (useGridLayout) 10.dp else 0.dp)
        ) {
            if (useGridLayout) {
                primaryApps.chunked(4).forEach { rowApps ->
                    AppGridRow(
                        apps = rowApps,
                        showIcons = showIcons,
                        onLaunchApp = onLaunchApp,
                        onLongClickApp = onLongClickApp
                    )
                }
            } else {
                primaryApps.forEach { app ->
                    AppDrawerRow(
                        app = app,
                        showIcon = showIcons,
                        subtitle = if (app.packageName == selfPackageName) "Launcher Settings" else null,
                        onClick = { onLaunchApp(app) },
                        onLongClick = { onLongClickApp(app) }
                    )
                }
            }
        }

        // Remaining apps stay collapsed in the cabinet until expanded
        if (overflowApps.isNotEmpty()) {
            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 6.dp, end = 6.dp, bottom = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(if (useGridLayout) 10.dp else 0.dp)
                ) {
                    if (useGridLayout) {
                        overflowApps.chunked(4).forEach { rowApps ->
                            AppGridRow(
                                apps = rowApps,
                                showIcons = showIcons,
                                onLaunchApp = onLaunchApp,
                                onLongClickApp = onLongClickApp
                            )
                        }
                    } else {
                        overflowApps.forEach { app ->
                            AppDrawerRow(
                                app = app,
                                showIcon = showIcons,
                                subtitle = if (app.packageName == selfPackageName) "Launcher Settings" else null,
                                onClick = { onLaunchApp(app) },
                                onLongClick = { onLongClickApp(app) }
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggle)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = if (isExpanded) "Show less" else "Show ${overflowApps.size} more",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = if (isExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                    contentDescription = if (isExpanded) "Collapse" else "Expand",
                    tint = TextSecondary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        HorizontalDivider(color = HairlineBorder.copy(alpha = 0.6f))
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AppGridRow(
    apps: List<InstalledApp>,
    showIcons: Boolean,
    iconSize: Dp = 44.dp,
    onLaunchApp: (InstalledApp) -> Unit,
    onLongClickApp: (InstalledApp) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        for (i in 0 until 4) {
            val app = apps.getOrNull(i)
            if (app != null) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .combinedClickable(
                            onClick = { onLaunchApp(app) },
                            onLongClick = { onLongClickApp(app) }
                        )
                        .padding(vertical = 8.dp, horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (showIcons) {
                        AppIconImage(
                            drawable = app.icon,
                            contentDescription = app.label,
                            size = iconSize,
                            cacheKey = app.packageName
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                    Text(
                        text = app.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AppDrawerRow(
    app: InstalledApp,
    showIcon: Boolean,
    iconSize: Dp = 32.dp,
    subtitle: String?,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showIcon) {
            AppIconImage(
                drawable = app.icon,
                contentDescription = app.label,
                size = iconSize,
                cacheKey = app.packageName
            )
            Spacer(modifier = Modifier.width(14.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = app.label,
                style = MaterialTheme.typography.bodyLarge,
                color = TextPrimary
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = TextMuted
                )
            }
        }
    }
}

@Composable
private fun SheetActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = TextSecondary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = TextPrimary
        )
    }
}

@Composable
private fun MoveCategoryDialog(
    app: InstalledApp,
    categories: List<AppCategory>,
    currentCategoryId: String?,
    onDismiss: () -> Unit,
    onSelectCategory: (String) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDark,
        title = { Text("Categorize ${app.label}") },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(categories, key = { it.id }) { category ->
                    val isSelected = category.id == currentCategoryId
                    Surface(
                        onClick = { onSelectCategory(category.id) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) SurfaceElevated else PureBlack,
                        border = BorderStroke(1.dp, HairlineBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = category.name,
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.weight(1f)
                            )
                            if (isSelected) {
                                Text(
                                    text = "Current",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextSecondary
                                )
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

private const val UNCATEGORIZED_ID = "__uncategorized__"
