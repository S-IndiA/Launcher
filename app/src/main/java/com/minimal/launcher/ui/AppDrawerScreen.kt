package com.minimal.launcher.ui

import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.FolderOpen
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.minimal.launcher.data.AppCategory
import com.minimal.launcher.data.DrawerBackgroundMode
import com.minimal.launcher.data.FolderSortMode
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
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.abs
import kotlin.math.hypot

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppDrawerScreen(
    uiState: LauncherUiState,
    selfPackageName: String,
    onBackHome: () -> Unit,
    onOpenSettings: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onToggleCategory: (String) -> Unit,
    onAutoSortUncategorized: () -> Unit,
    onAutoSortFolders: () -> Unit = {},
    onRenameCategory: (String, String) -> Unit = { _, _ -> },
    onLaunchApp: (InstalledApp) -> Unit,
    onAssignCategory: (String, String) -> Unit,
    onTogglePin: (String) -> Unit,
    onDragPinToHome: (String) -> Unit,
    onHideApp: (String) -> Unit,
    onOpenAppInfo: (String) -> Unit,
    onUninstallApp: (String) -> Unit
) {
    var selectedAppForMenu by remember { mutableStateOf<InstalledApp?>(null) }
    var selectedFolderForMenu by remember { mutableStateOf<AppCategory?>(null) }
    var folderToRename by remember { mutableStateOf<AppCategory?>(null) }
    var appPendingCategoryMove by remember { mutableStateOf<InstalledApp?>(null) }
    var draggingAppForHome by remember { mutableStateOf<InstalledApp?>(null) }
    var dragOverHomeDropZone by remember { mutableStateOf(false) }
    var activeScrubCategory by remember { mutableStateOf<AppCategory?>(null) }
    var highlightedCategoryId by remember { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()
    val drawerScope = rememberCoroutineScope()
    val drawerContext = LocalContext.current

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
                    if (accumulatedDown > 120f) {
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

        // Initial-pass swipe-down detection so closing the drawer works reliably
        // even over scrollable LazyColumn / folder cards.
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .nestedScroll(drawerCloseNestedScroll)
                .pointerInput(uiState.expandedCategoryId, draggingAppForHome) {
                    val thresholdPx = 68.dp.toPx()
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                        var totalDy = 0f
                        var totalDx = 0f
                        var triggered = false
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (!change.pressed) break
                            val delta = change.positionChange()
                            totalDx += delta.x
                            totalDy += delta.y
                            val atTop = listState.firstVisibleItemIndex == 0 &&
                                listState.firstVisibleItemScrollOffset == 0
                            if (!triggered &&
                                atTop &&
                                uiState.expandedCategoryId == null &&
                                draggingAppForHome == null &&
                                totalDy > thresholdPx &&
                                totalDy > abs(totalDx) * 1.15f
                            ) {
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
                            placeholder = { Text("Search apps, folders, or web...", color = TextMuted) },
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
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(
                                onSearch = {
                                    val q = uiState.searchQuery.trim()
                                    if (q.isNotEmpty()) {
                                        val topApp = uiState.visibleApps.firstOrNull {
                                            it.label.contains(q, ignoreCase = true)
                                        }
                                        if (topApp != null) {
                                            onLaunchApp(topApp)
                                        } else {
                                            runCatching {
                                                val intent = Intent(
                                                    Intent.ACTION_VIEW,
                                                    Uri.parse("https://www.google.com/search?q=${Uri.encode(q)}")
                                                )
                                                drawerContext.startActivity(intent)
                                            }
                                        }
                                    }
                                }
                            ),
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
                        it.label.contains(query, ignoreCase = true) ||
                            it.packageName.contains(query, ignoreCase = true)
                    }
                    val matchingCategories = uiState.categories.filter { cat ->
                        cat.name.contains(query, ignoreCase = true) &&
                            uiState.appsForCategory(cat.id).isNotEmpty()
                    }
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp, listAlignment)
                    ) {
                        if (matchingCategories.isNotEmpty()) {
                            item {
                                Text(
                                    text = "FOLDERS",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextMuted
                                )
                            }
                            items(matchingCategories, key = { "search_cat_${it.id}" }) { cat ->
                                Surface(
                                    onClick = {
                                        onSearchQueryChange("")
                                        onToggleCategory(cat.id)
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    color = SurfaceDark.copy(alpha = 0.85f),
                                    border = BorderStroke(1.dp, HairlineBorder)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = CategoryIcons.iconFor(cat),
                                            contentDescription = cat.name,
                                            tint = AccentWhite,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(
                                            text = cat.name,
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = TextPrimary,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = "Open",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = TextMuted
                                        )
                                    }
                                }
                            }
                        }

                        if (filteredApps.isNotEmpty()) {
                            items(filteredApps.chunked(4)) { rowApps ->
                                AppGridRow(
                                    apps = rowApps,
                                    showIcons = uiState.showAppIcons,
                                    iconSize = uiState.drawerIconSizeDp.dp,
                                    onLaunchApp = onLaunchApp,
                                    onLongClickApp = { selectedAppForMenu = it }
                                )
                            }
                        } else if (matchingCategories.isEmpty()) {
                            item {
                                Text(
                                    text = "No apps matching \"$query\"",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextMuted,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
                                )
                            }
                        }

                        item {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "WEB & STORE",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextMuted
                            )
                        }
                        item {
                            Surface(
                                onClick = {
                                    runCatching {
                                        drawerContext.startActivity(
                                            Intent(
                                                Intent.ACTION_VIEW,
                                                Uri.parse("https://www.google.com/search?q=${Uri.encode(query)}")
                                            )
                                        )
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = SurfaceDark.copy(alpha = 0.85f),
                                border = BorderStroke(1.dp, HairlineBorder)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Search,
                                        contentDescription = null,
                                        tint = AccentWhite,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = "Search Google for \"$query\"",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = TextPrimary
                                    )
                                }
                            }
                        }
                        item {
                            Surface(
                                onClick = {
                                    runCatching {
                                        drawerContext.startActivity(
                                            Intent(
                                                Intent.ACTION_VIEW,
                                                Uri.parse("market://search?q=${Uri.encode(query)}")
                                            )
                                        )
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = SurfaceDark.copy(alpha = 0.85f),
                                border = BorderStroke(1.dp, HairlineBorder)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.FolderOpen,
                                        contentDescription = null,
                                        tint = TextSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = "Search Play Store for \"$query\"",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = TextPrimary
                                    )
                                }
                            }
                        }
                    }
                } else if (!uiState.useDrawerFolders) {
                    val normalApps = remember(uiState.visibleApps) {
                        uiState.visibleApps.sortedBy { it.label.lowercase() }
                    }
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp, listAlignment)
                    ) {
                        items(normalApps.chunked(4)) { rowApps ->
                            AppGridRow(
                                apps = rowApps,
                                showIcons = uiState.showAppIcons,
                                iconSize = uiState.drawerIconSizeDp.dp,
                                onLaunchApp = onLaunchApp,
                                onLongClickApp = { selectedAppForMenu = it }
                            )
                        }
                    }
                } else {
                    val sortedCategories = when (uiState.folderSortMode) {
                        FolderSortMode.ALPHABETICAL -> uiState.categories.sortedWith(
                            compareBy<AppCategory> { it.id == "other" }.thenBy { it.name.lowercase() }
                        )
                        FolderSortMode.MOST_APPS -> uiState.categories.sortedWith(
                            compareBy<AppCategory> { it.id == "other" }
                                .thenByDescending { uiState.appsForCategory(it.id).size }
                                .thenBy { it.name.lowercase() }
                        )
                    }
                    val nonEmptyCategories = sortedCategories.filter {
                        uiState.appsForCategory(it.id).isNotEmpty()
                    }
                    val folderAlpha = 1f - (uiState.folderTransparencyPercent.coerceIn(0, 100) / 100f)
                    val foldersPerRow = 3
                    val matrixSize = 2
                    val hasUncategorized = uiState.uncategorizedApps.isNotEmpty()

                    Box(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LazyColumn(
                                state = listState,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                verticalArrangement = Arrangement.spacedBy(16.dp, listAlignment)
                            ) {
                                if (hasUncategorized) {
                                    item(key = "uncategorized_header") {
                                        CategoryFolderCard(
                                            title = "Uncategorized",
                                            isExpanded = uiState.expandedCategoryId == UNCATEGORIZED_ID,
                                            onToggle = { onToggleCategory(UNCATEGORIZED_ID) },
                                            onAutoSort = onAutoSortUncategorized,
                                            apps = uiState.uncategorizedApps,
                                            showIcons = uiState.showAppIcons,
                                            onLaunchApp = onLaunchApp,
                                            onLongClickApp = { selectedAppForMenu = it }
                                        )
                                    }
                                }

                                items(nonEmptyCategories.chunked(foldersPerRow)) { rowCategories ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        for (i in 0 until foldersPerRow) {
                                            val category = rowCategories.getOrNull(i)
                                            if (category != null) {
                                                val apps = uiState.appsForCategory(category.id)
                                                LibraryCabinetCard(
                                                    title = category.name,
                                                    apps = apps,
                                                    matrixSize = matrixSize,
                                                    folderAlpha = folderAlpha,
                                                    isHighlighted = highlightedCategoryId == category.id,
                                                    modifier = Modifier.weight(1f),
                                                    onLaunchApp = onLaunchApp,
                                                    onLongClickApp = { selectedAppForMenu = it },
                                                    onDragToHomeStart = { app -> draggingAppForHome = app },
                                                    onDragToHomeMove = { totalDy -> dragOverHomeDropZone = totalDy > 140f },
                                                    onDragToHomeEnd = { app, dropped ->
                                                        draggingAppForHome = null
                                                        dragOverHomeDropZone = false
                                                        if (dropped) {
                                                            onDragPinToHome(app.packageName)
                                                        }
                                                    },
                                                    onOpenFolder = { onToggleCategory(category.id) },
                                                    onLongClickFolder = { selectedFolderForMenu = category }
                                                )
                                            } else {
                                                Spacer(modifier = Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }
                            }

                            if (nonEmptyCategories.size > 1) {
                                CategoryFastSwitchRail(
                                    categories = nonEmptyCategories,
                                    activeCategoryId = activeScrubCategory?.id ?: highlightedCategoryId,
                                    onJumpToCategory = { idx, category ->
                                        activeScrubCategory = category
                                        highlightedCategoryId = category.id
                                        val rowItemIndex = (if (hasUncategorized) 1 else 0) + (idx / foldersPerRow)
                                        drawerScope.launch {
                                            listState.scrollToItem(rowItemIndex)
                                        }
                                    },
                                    onScrubEnd = {
                                        activeScrubCategory = null
                                    }
                                )
                            }
                        }

                        activeScrubCategory?.let { scrubCat ->
                            Surface(
                                shape = CircleShape,
                                color = AccentWhite,
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .padding(end = 48.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = CategoryIcons.iconFor(scrubCat),
                                        contentDescription = scrubCat.name,
                                        tint = PureBlack,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = scrubCat.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = PureBlack
                                    )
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

        val draggedApp = draggingAppForHome
        if (draggedApp != null) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (dragOverHomeDropZone) AccentWhite else SurfaceDark.copy(alpha = 0.92f),
                border = BorderStroke(1.dp, AccentWhite),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .systemBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 20.dp)
                    .fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = if (dragOverHomeDropZone) {
                            "Release to place ${draggedApp.label} on Home"
                        } else {
                            "Drag down here to add ${draggedApp.label} to Home"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (dragOverHomeDropZone) PureBlack else TextPrimary
                    )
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
                        size = 36.dp,
                        cacheKey = app.packageName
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

    selectedFolderForMenu?.let { folder ->
        val folderAppsCount = uiState.appsForCategory(folder.id).size
        ModalBottomSheet(
            onDismissRequest = { selectedFolderForMenu = null },
            containerColor = SurfaceDark
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = CategoryIcons.iconFor(folder),
                        contentDescription = folder.name,
                        tint = AccentWhite,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(text = folder.name, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "$folderAppsCount app${if (folderAppsCount == 1) "" else "s"}",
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
                    label = "Open folder",
                    onClick = {
                        selectedFolderForMenu = null
                        onToggleCategory(folder.id)
                    }
                )
                SheetActionRow(
                    icon = Icons.Outlined.Settings,
                    label = "Rename folder",
                    onClick = {
                        selectedFolderForMenu = null
                        folderToRename = folder
                    }
                )
                SheetActionRow(
                    icon = Icons.Outlined.Settings,
                    label = "Auto-sort all folders",
                    onClick = {
                        selectedFolderForMenu = null
                        onAutoSortFolders()
                    }
                )
                SheetActionRow(
                    icon = Icons.Outlined.Settings,
                    label = "Folder & Drawer settings",
                    onClick = {
                        selectedFolderForMenu = null
                        onOpenSettings()
                    }
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    folderToRename?.let { folder ->
        var newName by remember(folder.id) { mutableStateOf(folder.name) }
        AlertDialog(
            onDismissRequest = { folderToRename = null },
            containerColor = SurfaceDark,
            title = { Text("Rename Folder") },
            text = {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    singleLine = true,
                    placeholder = { Text("Folder name") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentWhite,
                        unfocusedBorderColor = HairlineBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (newName.isNotBlank()) {
                            onRenameCategory(folder.id, newName)
                            folderToRename = null
                        }
                    }
                ) {
                    Text("Save", color = AccentWhite)
                }
            },
            dismissButton = {
                TextButton(onClick = { folderToRename = null }) {
                    Text("Cancel", color = TextMuted)
                }
            }
        )
    }
}

@Composable
private fun CategoryFastSwitchRail(
    categories: List<AppCategory>,
    activeCategoryId: String?,
    onJumpToCategory: (Int, AppCategory) -> Unit,
    onScrubEnd: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    Surface(
        shape = CircleShape,
        color = SurfaceDark.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, HairlineBorder.copy(alpha = 0.6f)),
        modifier = Modifier
            .fillMaxHeight()
            .padding(vertical = 4.dp)
            .width(34.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(categories) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        var lastIndex = -1

                        fun updateAt(y: Float) {
                            if (categories.isEmpty() || size.height <= 0) return
                            val idx = ((y / size.height.toFloat()) * categories.size)
                                .toInt()
                                .coerceIn(0, categories.lastIndex)
                            if (idx != lastIndex) {
                                lastIndex = idx
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onJumpToCategory(idx, categories[idx])
                            }
                        }

                        updateAt(down.position.y)
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id }
                            if (change == null || !change.pressed) {
                                onScrubEnd()
                                break
                            }
                            change.consume()
                            updateAt(change.position.y)
                        }
                    }
                }
                .padding(vertical = 6.dp),
            verticalArrangement = Arrangement.SpaceEvenly,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            categories.forEach { category ->
                val active = category.id == activeCategoryId
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(if (active) AccentWhite else Color.Transparent),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = CategoryIcons.iconFor(category),
                        contentDescription = category.name,
                        tint = if (active) PureBlack else TextSecondary,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LibraryCabinetCard(
    title: String,
    apps: List<InstalledApp>,
    matrixSize: Int,
    folderAlpha: Float,
    isHighlighted: Boolean = false,
    modifier: Modifier = Modifier,
    onLaunchApp: (InstalledApp) -> Unit,
    onLongClickApp: (InstalledApp) -> Unit,
    onDragToHomeStart: (InstalledApp) -> Unit = {},
    onDragToHomeMove: (Float) -> Unit = {},
    onDragToHomeEnd: (InstalledApp, Boolean) -> Unit = { _, _ -> },
    onOpenFolder: () -> Unit,
    onLongClickFolder: () -> Unit = {}
) {
    val directCount = (matrixSize * matrixSize) - 1
    val overflowApps = remember(apps, directCount) { apps.drop(directCount) }
    val innerPadding = 8.dp
    val cellSpacing = if (matrixSize == 2) 6.dp else 5.dp

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = SurfaceDark.copy(alpha = folderAlpha),
            border = BorderStroke(
                width = if (isHighlighted) 1.5.dp else 1.dp,
                color = if (isHighlighted) AccentWhite else HairlineBorder.copy(alpha = (0.8f * folderAlpha).coerceIn(0.12f, 0.8f))
            ),
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(18.dp))
                .combinedClickable(
                    onClick = onOpenFolder,
                    onLongClick = onLongClickFolder
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                verticalArrangement = Arrangement.spacedBy(cellSpacing)
            ) {
                for (row in 0 until matrixSize) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(cellSpacing),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (col in 0 until matrixSize) {
                            val index = row * matrixSize + col
                            val isLastSlot = (row == matrixSize - 1 && col == matrixSize - 1)
                            if (isLastSlot && overflowApps.isNotEmpty()) {
                                Surface(
                                    onClick = onOpenFolder,
                                    shape = RoundedCornerShape(10.dp),
                                    color = SurfaceElevated.copy(alpha = (0.7f * folderAlpha).coerceIn(0.15f, 0.7f)),
                                    border = BorderStroke(0.75.dp, HairlineBorder.copy(alpha = (0.8f * folderAlpha).coerceIn(0.15f, 0.8f))),
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(3.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .weight(1f),
                                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            MiniClusterIcon(overflowApps.getOrNull(0), Modifier.weight(1f).aspectRatio(1f))
                                            MiniClusterIcon(overflowApps.getOrNull(1), Modifier.weight(1f).aspectRatio(1f))
                                        }
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .weight(1f),
                                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            MiniClusterIcon(overflowApps.getOrNull(2), Modifier.weight(1f).aspectRatio(1f))
                                            MiniClusterIcon(overflowApps.getOrNull(3), Modifier.weight(1f).aspectRatio(1f))
                                        }
                                    }
                                }
                            } else if (index < directCount) {
                                CabinetAppSlot(
                                    app = apps.getOrNull(index),
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f),
                                    onLaunchApp = onLaunchApp,
                                    onLongClickApp = onLongClickApp,
                                    onDragToHomeStart = onDragToHomeStart,
                                    onDragToHomeMove = onDragToHomeMove,
                                    onDragToHomeEnd = onDragToHomeEnd
                                )
                            } else {
                                Spacer(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                )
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
                .combinedClickable(
                    onClick = onOpenFolder,
                    onLongClick = onLongClickFolder
                )
                .padding(horizontal = 4.dp, vertical = 2.dp)
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CabinetAppSlot(
    app: InstalledApp?,
    modifier: Modifier = Modifier,
    onLaunchApp: (InstalledApp) -> Unit,
    onLongClickApp: (InstalledApp) -> Unit,
    onDragToHomeStart: (InstalledApp) -> Unit = {},
    onDragToHomeMove: (Float) -> Unit = {},
    onDragToHomeEnd: (InstalledApp, Boolean) -> Unit = { _, _ -> }
) {
    if (app != null) {
        val haptic = LocalHapticFeedback.current
        BoxWithConstraints(
            modifier = modifier
                .pointerInput(app.packageName) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val startTime = System.currentTimeMillis()
                        val longPressMs = viewConfiguration.longPressTimeoutMillis
                        val touchSlop = viewConfiguration.touchSlop
                        var totalDx = 0f
                        var totalDy = 0f
                        var movedBeforeLongPress = false
                        var longPressArmed = false
                        var dragging = false

                        while (true) {
                            val event = if (!longPressArmed && !movedBeforeLongPress) {
                                val remaining = (longPressMs - (System.currentTimeMillis() - startTime)).coerceAtLeast(1L)
                                val timed = withTimeoutOrNull(remaining) { awaitPointerEvent() }
                                if (timed == null) {
                                    longPressArmed = true
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    continue
                                }
                                timed
                            } else {
                                awaitPointerEvent()
                            }

                            val change = event.changes.firstOrNull { it.id == down.id }
                            if (change == null || !change.pressed) {
                                if (dragging) {
                                    onDragToHomeEnd(app, totalDy > 140f)
                                } else if (longPressArmed) {
                                    onLongClickApp(app)
                                } else if (!movedBeforeLongPress) {
                                    onLaunchApp(app)
                                }
                                break
                            }

                            val delta = change.positionChange()
                            totalDx += delta.x
                            totalDy += delta.y

                            if (!longPressArmed) {
                                if (hypot(totalDx, totalDy) > touchSlop) {
                                    movedBeforeLongPress = true
                                    break
                                }
                            } else if (!dragging) {
                                if (hypot(totalDx, totalDy) > touchSlop) {
                                    dragging = true
                                    onDragToHomeStart(app)
                                    change.consume()
                                    onDragToHomeMove(totalDy)
                                }
                            } else {
                                change.consume()
                                onDragToHomeMove(totalDy)
                            }
                        }
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            AppIconImage(
                drawable = app.icon,
                contentDescription = app.label,
                size = maxWidth,
                cacheKey = app.packageName
            )
        }
    } else {
        Spacer(modifier = modifier)
    }
}

@Composable
private fun MiniClusterIcon(app: InstalledApp?, modifier: Modifier = Modifier) {
    if (app != null) {
        BoxWithConstraints(
            modifier = modifier,
            contentAlignment = Alignment.Center
        ) {
            AppIconImage(
                drawable = app.icon,
                contentDescription = app.label,
                size = maxWidth,
                cacheKey = app.packageName
            )
        }
    } else {
        Spacer(modifier = modifier)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun OpenedFolderDialog(
    category: AppCategory,
    apps: List<InstalledApp>,
    showIcons: Boolean,
    iconSize: Dp,
    onDismiss: () -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    onLongClickApp: (InstalledApp) -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.88f))
                .systemBarsPadding()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(horizontal = 24.dp, vertical = 28.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = CategoryIcons.iconFor(category),
                        contentDescription = category.name,
                        tint = AccentWhite,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = category.name,
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))

                val columns = if (iconSize.value >= 72f) 3 else 4
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        ),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    items(apps.chunked(columns)) { rowApps ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            for (i in 0 until columns) {
                                val app = rowApps.getOrNull(i)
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
                                            Spacer(modifier = Modifier.height(8.dp))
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
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Tap outside to close",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextMuted
                )
            }
        }
    }
}

@Composable
private fun CategoryFolderCard(
    title: String,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    onAutoSort: (() -> Unit)? = null,
    apps: List<InstalledApp>,
    showIcons: Boolean,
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

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 6.dp, end = 6.dp, bottom = if (overflowApps.isEmpty()) 8.dp else 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            primaryApps.chunked(4).forEach { rowApps ->
                AppGridRow(
                    apps = rowApps,
                    showIcons = showIcons,
                    onLaunchApp = onLaunchApp,
                    onLongClickApp = onLongClickApp
                )
            }
        }

        if (overflowApps.isNotEmpty()) {
            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 6.dp, end = 6.dp, bottom = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    overflowApps.chunked(4).forEach { rowApps ->
                        AppGridRow(
                            apps = rowApps,
                            showIcons = showIcons,
                            onLaunchApp = onLaunchApp,
                            onLongClickApp = onLongClickApp
                        )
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
