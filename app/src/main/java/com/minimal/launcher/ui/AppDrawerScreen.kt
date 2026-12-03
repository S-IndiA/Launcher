package com.minimal.launcher.ui

import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.minimal.launcher.data.AppCategory
import com.minimal.launcher.data.AppDrawerStyle
import com.minimal.launcher.data.DefaultCategories
import com.minimal.launcher.data.DrawerBackgroundMode
import com.minimal.launcher.data.DrawerFolderItem
import com.minimal.launcher.data.FolderSortMode
import com.minimal.launcher.data.InstalledApp
import com.minimal.launcher.data.MAX_CLONES
import com.minimal.launcher.data.WorkProfileDisplayMode
import com.minimal.launcher.ui.components.AppIconImage
import com.minimal.launcher.ui.components.CategoryIcons
import com.minimal.launcher.ui.components.DragGhostPill
import com.minimal.launcher.ui.components.FolderAddAppsButton
import com.minimal.launcher.ui.components.FolderAddAppsDialog
import com.minimal.launcher.ui.components.LauncherWallpaper
import com.minimal.launcher.ui.components.WallpaperBackground
import com.minimal.launcher.ui.theme.AccentWhite
import com.minimal.launcher.ui.theme.HairlineBorder
import com.minimal.launcher.ui.theme.LocalLauncherIsDark
import com.minimal.launcher.ui.theme.PureBlack
import com.minimal.launcher.ui.theme.SurfaceDark
import com.minimal.launcher.ui.theme.SurfaceElevated
import com.minimal.launcher.ui.theme.TextMuted
import com.minimal.launcher.ui.theme.TextPrimary
import com.minimal.launcher.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt

private class DrawerTouchTracker {
    var isChildHoldingOrDragging: Boolean = false
}

private val LocalDrawerTouchTracker = compositionLocalOf<DrawerTouchTracker?> { null }
private val LocalDrawerDraggingPackages = compositionLocalOf<Set<String>> { emptySet() }
private val LocalDrawerSelectedPackages = compositionLocalOf<Set<String>> { emptySet() }
private val LocalDrawerPopupHandler = compositionLocalOf<((InstalledApp, Rect) -> Unit)?> { null }
private val LocalDrawerPopupDismiss = compositionLocalOf<(() -> Unit)?> { null }

private data class AppPopupMenuState(
    val app: InstalledApp,
    val anchorInRoot: Rect
)

private data class DrawerDragState(
    val leadApp: InstalledApp,
    val packagesToMove: Set<String>,
    val startInRoot: Offset,
    val pointerInRoot: Offset
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun AppDrawerScreen(
    uiState: LauncherUiState,
    selfPackageName: String,
    onBackHome: () -> Unit,
    onOpenSettings: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onToggleCategory: (String) -> Unit,
    onRenameCategory: (String, String) -> Unit = { _, _ -> },
    onMoveAppsToFolder: (Set<String>, String) -> Unit = { _, _ -> },
    onRemoveAppsFromFolder: (Set<String>) -> Unit = {},
    onCreateFolderWithApps: (String, Set<String>) -> Unit = { _, _ -> },
    onLaunchApp: (InstalledApp) -> Unit,
    onAssignCategory: (String, String) -> Unit,
    onTogglePin: (String) -> Unit,
    onPinAppsToHome: (Set<String>) -> Unit = {},
    onAddAppsToDock: (Set<String>) -> Unit = {},
    onRemoveDockApp: (String) -> Unit = {},
    onDragPinToHome: (String) -> Unit,
    onDropPinToHome: (Set<String>) -> Unit = { pkgs -> pkgs.firstOrNull()?.let(onDragPinToHome) },
    onHandoffDragToHome: (InstalledApp, Set<String>, Offset) -> Unit = { _, _, _ -> },
    onHideApp: (String) -> Unit,
    onOpenAppInfo: (String) -> Unit,
    onUninstallApp: (String) -> Unit,
    onCycleDrawerStyle: () -> Unit = {},
    onToggleMinimalMode: (Boolean) -> Unit = {},
    onCreateDrawerFolder: (String, Set<String>) -> Unit = { _, _ -> },
    onRenameDrawerFolder: (String, String) -> Unit = { _, _ -> },
    onDeleteDrawerFolder: (String) -> Unit = {},
    onAddAppsToDrawerFolder: (String, Set<String>) -> Unit = { _, _ -> },
    onRemoveAppFromDrawerFolder: (String, String) -> Unit = { _, _ -> },
    onCloneApp: (InstalledApp) -> Boolean = { false },
    onRemoveClonedApp: (String) -> Unit = {}
) {
    var selectedAppForMenu by remember { mutableStateOf<InstalledApp?>(null) }
    var appPopupMenu by remember { mutableStateOf<AppPopupMenuState?>(null) }
    var selectedFolderForMenu by remember { mutableStateOf<AppCategory?>(null) }
    var folderToRename by remember { mutableStateOf<AppCategory?>(null) }
    var selectedWorkTab by remember { mutableStateOf(false) }
    var openedDrawerFolderId by remember { mutableStateOf<String?>(null) }
    var showCreateDrawerFolderDialog by remember { mutableStateOf(false) }
    var drawerFolderToRename by remember { mutableStateOf<DrawerFolderItem?>(null) }
    var appPendingCategoryMove by remember { mutableStateOf<InstalledApp?>(null) }
    var selectedPackages by remember { mutableStateOf<Set<String>>(emptySet()) }
    var packagesPendingCreateFolder by remember { mutableStateOf<Set<String>?>(null) }
    var showCreateFolderOrTabDialog by remember { mutableStateOf(false) }
    var pendingCreatedTabName by remember { mutableStateOf<String?>(null) }
    var packagesPendingMoveFolder by remember { mutableStateOf<Set<String>?>(null) }
    var categoryPendingAddApps by remember { mutableStateOf<AppCategory?>(null) }

    var activeDrag by remember { mutableStateOf<DrawerDragState?>(null) }
    var rootOriginInRoot by remember { mutableStateOf(Offset.Zero) }
    var rootSizePx by remember { mutableStateOf(Offset.Zero) }
    var drawerViewportBounds by remember { mutableStateOf(Rect.Zero) }
    var drawerInnerCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val folderBounds = remember { mutableStateMapOf<String, Rect>() }
    val tabFolderBounds = remember { mutableStateMapOf<String, Rect>() }
    var openFolderCardBounds by remember { mutableStateOf<Rect?>(null) }
    var createFolderDropBounds by remember { mutableStateOf<Rect?>(null) }
    var looseDropBounds by remember { mutableStateOf<Rect?>(null) }
    var dockDropBounds by remember { mutableStateOf<Rect?>(null) }
    var homeDropBounds by remember { mutableStateOf<Rect?>(null) }
    val touchTracker = remember { DrawerTouchTracker() }

    var activeScrubCategory by remember { mutableStateOf<AppCategory?>(null) }
    var highlightedCategoryId by remember { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()
    val drawerScope = rememberCoroutineScope()
    val drawerContext = LocalContext.current
    val density = LocalDensity.current
    val drawerHaptic = LocalHapticFeedback.current

    val zoomProgress by animateFloatAsState(
        targetValue = if (activeDrag != null) 1f else 0f,
        animationSpec = tween(durationMillis = 190),
        label = "drawer_zoom_out"
    )
    val drawerScale = 1f - 0.24f * zoomProgress
    val drawerShiftYPx = with(density) { (38.dp * zoomProgress).toPx() }

    val tabGroups = remember(
        uiState.visibleApps,
        uiState.categories,
        uiState.assignments,
        uiState.folderSortMode,
        uiState.drawerStyle
    ) {
        if (uiState.drawerStyle == AppDrawerStyle.TAB) uiState.tabCategoryGroups() else emptyList()
    }
    val tabListStates = remember { mutableMapOf<String, LazyListState>() }
    val tabPagerState = rememberPagerState(pageCount = { tabGroups.size.coerceAtLeast(1) })
    var pendingTabCategoryId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(tabGroups, pendingTabCategoryId, pendingCreatedTabName) {
        val targetName = pendingCreatedTabName
        val targetId = pendingTabCategoryId
        if (targetName != null) {
            val idxByName = tabGroups.indexOfFirst {
                it.category.name.equals(targetName, ignoreCase = true)
            }
            if (idxByName >= 0) {
                tabPagerState.animateScrollToPage(idxByName)
                pendingCreatedTabName = null
            }
        } else if (targetId != null) {
            val targetIdx = tabGroups.indexOfFirst { it.category.id == targetId }
            if (targetIdx >= 0) {
                tabPagerState.scrollToPage(targetIdx)
            }
            pendingTabCategoryId = null
        } else if (tabGroups.isNotEmpty() && tabPagerState.currentPage >= tabGroups.size) {
            tabPagerState.scrollToPage(tabGroups.lastIndex)
        }
    }

    val openedCategory = if (uiState.drawerStyle == AppDrawerStyle.FOLDERS) {
        uiState.categories.firstOrNull { it.id == uiState.expandedCategoryId && it.id != "other" }
    } else {
        null
    }
    val isSelectionMode = selectedPackages.isNotEmpty()
    val isHidingOpenFolderForDrag = openedCategory != null && activeDrag?.let { drag ->
        val cardBounds = openFolderCardBounds
        val movedOutside = cardBounds != null && !cardBounds.contains(drag.pointerInRoot)
        val movedFar = (drag.pointerInRoot - drag.startInRoot).getDistance() > 36f
        movedOutside || movedFar
    } == true

    val activeDropBounds = when (uiState.drawerStyle) {
        AppDrawerStyle.FOLDERS -> folderBounds
        AppDrawerStyle.TAB -> tabFolderBounds
        else -> emptyMap()
    }
    val hoveredFolderId: String? = activeDrag?.let { drag ->
        if (openedCategory != null && !isHidingOpenFolderForDrag) {
            null
        } else if (drawerViewportBounds != Rect.Zero) {
            val (cx, cy) = drawerViewportBounds.center
            val safeScale = drawerScale.coerceAtLeast(0.1f)
            val unscaledRoot = Offset(
                cx + (drag.pointerInRoot.x - cx) / safeScale,
                cy + ((drag.pointerInRoot.y - drawerShiftYPx) - cy) / safeScale
            )
            val localPoint = unscaledRoot - drawerViewportBounds.topLeft
            activeDropBounds.entries.firstOrNull { (_, localRect) ->
                localRect.contains(localPoint)
            }?.key
        } else {
            null
        }
    }
    val hoveringCreateFolder: Boolean = activeDrag?.let {
        createFolderDropBounds?.contains(it.pointerInRoot) == true
    } ?: false
    val hoveringLooseDrop: Boolean = activeDrag?.let {
        looseDropBounds?.contains(it.pointerInRoot) == true
    } ?: false
    val hoveringDockDrop: Boolean = activeDrag?.let {
        dockDropBounds?.contains(it.pointerInRoot) == true
    } ?: false
    val hoveringHomeDrop: Boolean = activeDrag?.let {
        homeDropBounds?.contains(it.pointerInRoot) == true
    } ?: false

    val currentOnHandoffDragToHome by rememberUpdatedState(onHandoffDragToHome)

    LaunchedEffect(activeDrag != null, hoveringHomeDrop) {
        if (activeDrag != null && hoveringHomeDrop) {
            delay(240L)
            val currentDrag = activeDrag ?: return@LaunchedEffect
            activeDrag = null
            selectedPackages = emptySet()
            appPopupMenu = null
            touchTracker.isChildHoldingOrDragging = false
            currentOnHandoffDragToHome(
                currentDrag.leadApp,
                currentDrag.packagesToMove,
                currentDrag.pointerInRoot
            )
        }
    }

    val finishDrawerDrag: () -> Unit = {
        val drag = activeDrag
        if (drag != null) {
            val targetFolder = hoveredFolderId
            when {
                hoveringHomeDrop -> {
                    onDropPinToHome(drag.packagesToMove)
                    selectedPackages = emptySet()
                    if (openedCategory != null) {
                        onToggleCategory(openedCategory.id)
                    }
                }
                hoveringDockDrop -> {
                    onAddAppsToDock(drag.packagesToMove)
                    selectedPackages = emptySet()
                    if (openedCategory != null) {
                        onToggleCategory(openedCategory.id)
                    }
                }
                targetFolder != null -> {
                    onMoveAppsToFolder(drag.packagesToMove, targetFolder)
                    selectedPackages = emptySet()
                    if (openedCategory != null && openedCategory.id != targetFolder) {
                        onToggleCategory(openedCategory.id)
                    }
                }
                hoveringCreateFolder -> {
                    packagesPendingCreateFolder = drag.packagesToMove
                    if (openedCategory != null) {
                        onToggleCategory(openedCategory.id)
                    }
                }
                hoveringLooseDrop -> {
                    onRemoveAppsFromFolder(drag.packagesToMove)
                    selectedPackages = emptySet()
                    if (openedCategory != null) {
                        onToggleCategory(openedCategory.id)
                    }
                }
            }
        }
        activeDrag = null
        touchTracker.isChildHoldingOrDragging = false
    }

    val handleAppTap: (InstalledApp) -> Unit = { app ->
        if (isSelectionMode) {
            selectedPackages = if (app.packageName in selectedPackages) {
                selectedPackages - app.packageName
            } else {
                selectedPackages + app.packageName
            }
        } else {
            onLaunchApp(app)
        }
    }

    val handleSelectApp: (InstalledApp) -> Unit = { app ->
        appPopupMenu = null
        selectedPackages = selectedPackages + app.packageName
    }

    val handleStartDrag: (InstalledApp, Offset) -> Unit = { app, startRoot ->
        appPopupMenu = null
        val pkgs = if (isSelectionMode && app.packageName in selectedPackages) {
            selectedPackages
        } else {
            setOf(app.packageName)
        }
        activeDrag = DrawerDragState(
            leadApp = app,
            packagesToMove = pkgs,
            startInRoot = startRoot,
            pointerInRoot = startRoot
        )
    }

    BackHandler(enabled = appPopupMenu != null || openedCategory != null || isSelectionMode) {
        if (appPopupMenu != null) {
            appPopupMenu = null
        } else if (openedCategory != null) {
            onToggleCategory(openedCategory.id)
        } else if (isSelectionMode) {
            selectedPackages = emptySet()
        }
    }

    val currentIsSelectionMode by rememberUpdatedState(isSelectionMode)
    val currentActiveDrag by rememberUpdatedState(activeDrag)

    val drawerCloseNestedScroll = remember {
        var accumulatedDown = 0f
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                if (!touchTracker.isChildHoldingOrDragging &&
                    currentActiveDrag == null &&
                    !currentIsSelectionMode &&
                    source == NestedScrollSource.UserInput &&
                    available.y > 0f &&
                    consumed.y == 0f
                ) {
                    accumulatedDown += available.y
                    if (accumulatedDown > 120f) {
                        accumulatedDown = 0f
                        onBackHome()
                    }
                } else if (available.y < 0f || consumed.y != 0f || touchTracker.isChildHoldingOrDragging) {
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

    CompositionLocalProvider(
        LocalDrawerTouchTracker provides touchTracker,
        LocalDrawerDraggingPackages provides activeDrag?.packagesToMove.orEmpty(),
        LocalDrawerSelectedPackages provides selectedPackages,
        LocalDrawerPopupHandler provides { app, anchorRect ->
            appPopupMenu = AppPopupMenuState(app = app, anchorInRoot = anchorRect)
        },
        LocalDrawerPopupDismiss provides {
            appPopupMenu = null
        }
    ) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                rootOriginInRoot = coords.positionInRoot()
                rootSizePx = Offset(coords.size.width.toFloat(), coords.size.height.toFloat())
            }
    ) {
        val openedDrawerFolder = uiState.drawerFolders.firstOrNull { it.id == openedDrawerFolderId }
        val overlayOpen = (openedCategory != null || openedDrawerFolder != null) && !isHidingOpenFolderForDrag
        val blurBackground = overlayOpen && uiState.enableBlurBehindOverlays && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (blurBackground) Modifier.blur(22.dp, BlurredEdgeTreatment.Rectangle)
                    else Modifier
                )
        ) {
            WallpaperBackground(
                wallpaper = wallpaper,
                revision = uiState.wallpaperRevision
            )
            if (!blurBackground) {
                val isDarkTheme = LocalLauncherIsDark.current
                when (uiState.drawerBackgroundMode) {
                    DrawerBackgroundMode.DARK -> {
                        val classicColor = if (isDarkTheme) Color.Black else Color(0xFFF5F5F7)
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(classicColor.copy(alpha = filterAlpha))
                        )
                    }

                    DrawerBackgroundMode.MATERIAL_YOU -> {
                        val dynamicTint = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            if (isDarkTheme) {
                                dynamicDarkColorScheme(context).surfaceContainerHigh
                            } else {
                                dynamicLightColorScheme(context).surfaceContainerHigh
                            }
                        } else {
                            if (isDarkTheme) Color(0xFF1A1F2C) else Color(0xFFE6ECF5)
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(dynamicTint.copy(alpha = filterAlpha))
                        )
                    }
                }
            }

            val currentDrawerStyle by rememberUpdatedState(uiState.drawerStyle)
            val currentTabGroups by rememberUpdatedState(tabGroups)
            val currentQuery by rememberUpdatedState(uiState.searchQuery.trim())

            val zoomedCorner = (24f * zoomProgress).dp
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .onGloballyPositioned { coords ->
                        drawerViewportBounds = coords.boundsInRoot()
                    }
            ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = drawerScale
                        scaleY = drawerScale
                        translationY = drawerShiftYPx
                    }
                    .clip(RoundedCornerShape(zoomedCorner))
                    .then(
                        if (zoomProgress > 0.05f) {
                            Modifier.border(
                                1.dp,
                                AccentWhite.copy(alpha = 0.35f * zoomProgress),
                                RoundedCornerShape(zoomedCorner)
                            )
                        } else {
                            Modifier
                        }
                    )
                    .onGloballyPositioned { coords ->
                        drawerInnerCoords = coords
                    }
            ) {
            // Initial-pass swipe-down detection so closing the drawer works reliably
            // without interrupting child drag-and-drop gestures.
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(if (blurBackground) 0f else 1f)
                    .systemBarsPadding()
                    .nestedScroll(drawerCloseNestedScroll)
                    .pointerInput(uiState.expandedCategoryId) {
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
                                if (touchTracker.isChildHoldingOrDragging || currentActiveDrag != null || currentIsSelectionMode) {
                                    totalDy = 0f
                                    continue
                                }
                                val delta = change.positionChange()
                                totalDx += delta.x
                                totalDy += delta.y
                                val atTop = if (currentQuery.isNotEmpty()) {
                                    listState.firstVisibleItemIndex == 0 &&
                                        listState.firstVisibleItemScrollOffset == 0
                                } else {
                                    when (currentDrawerStyle) {
                                        AppDrawerStyle.HORIZONTAL_GRID -> true
                                        AppDrawerStyle.TAB -> {
                                            val activeGroup = currentTabGroups.getOrNull(tabPagerState.currentPage)
                                            val activeState = activeGroup?.let { tabListStates[it.category.id] }
                                            activeState == null ||
                                                (activeState.firstVisibleItemIndex == 0 &&
                                                    activeState.firstVisibleItemScrollOffset == 0)
                                        }
                                        else -> listState.firstVisibleItemIndex == 0 &&
                                            listState.firstVisibleItemScrollOffset == 0
                                    }
                                }
                                if (!triggered &&
                                    atTop &&
                                    uiState.expandedCategoryId == null &&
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
                    .padding(
                        horizontal = uiState.spacingConfig.drawer.horizontalMarginDp.dp,
                        vertical = uiState.spacingConfig.drawer.verticalMarginDp.dp
                    )
            ) {
                val searchBar: @Composable () -> Unit = {
                    if (isSelectionMode) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { selectedPackages = emptySet() }) {
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = "Cancel selection",
                                    tint = AccentWhite
                                )
                            }
                            Text(
                                text = "${selectedPackages.size} selected · Tap apps to add or drag to move",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    } else {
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
                                placeholder = {
                                    Text(
                                        text = "Search apps",
                                        color = TextMuted
                                    )
                                },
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
                                shape = CircleShape,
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

                            IconButton(
                                onClick = {
                                    if (uiState.drawerStyle == AppDrawerStyle.VERTICAL_GRID ||
                                        uiState.drawerStyle == AppDrawerStyle.HORIZONTAL_GRID
                                    ) {
                                        showCreateDrawerFolderDialog = true
                                    } else {
                                        showCreateFolderOrTabDialog = true
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Add,
                                    contentDescription = when (uiState.drawerStyle) {
                                        AppDrawerStyle.TAB -> "Create new tab"
                                        AppDrawerStyle.FOLDERS -> "Create new category"
                                        else -> "Create new folder"
                                    },
                                    tint = TextPrimary
                                )
                            }

                            Surface(
                                onClick = onCycleDrawerStyle,
                                shape = CircleShape,
                                color = SurfaceDark,
                                border = BorderStroke(1.dp, HairlineBorder)
                            ) {
                                Text(
                                    text = when (uiState.drawerStyle) {
                                        AppDrawerStyle.VERTICAL_GRID -> "Vert"
                                        AppDrawerStyle.HORIZONTAL_GRID -> "Horiz"
                                        AppDrawerStyle.FOLDERS -> "Cat"
                                        AppDrawerStyle.TAB -> "Tab"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AccentWhite,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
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
                }

                if (!uiState.bottomAlignedApps) {
                    searchBar()
                    Spacer(modifier = Modifier.height((8 + uiState.spacingConfig.drawer.topBarClearanceDp).dp))
                    if (uiState.workProfileApps.isNotEmpty() && uiState.workProfileMode == WorkProfileDisplayMode.TAB) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(false to "Personal (${uiState.personalApps.size})", true to "Work (${uiState.workProfileApps.size})").forEach { (isWork, title) ->
                                val active = selectedWorkTab == isWork
                                Surface(
                                    onClick = { selectedWorkTab = isWork },
                                    shape = CircleShape,
                                    color = if (active) AccentWhite else SurfaceDark,
                                    border = BorderStroke(1.dp, if (active) AccentWhite else HairlineBorder),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = title,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (active) PureBlack else TextPrimary,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                val listAlignment = if (uiState.bottomAlignedApps) Alignment.Bottom else Alignment.Top
                val drawerCols = uiState.drawerGridCols.coerceIn(2, 8)
                val drawerRows = uiState.drawerGridRows.coerceIn(2, 12)
                val query = uiState.searchQuery.trim()
                if (query.isNotEmpty()) {
                    val filteredApps = uiState.visibleApps.filter {
                        it.label.contains(query, ignoreCase = true) ||
                            it.packageName.contains(query, ignoreCase = true)
                    }
                    val matchingCategories = when (uiState.drawerStyle) {
                        AppDrawerStyle.TAB -> tabGroups.map { it.category }.filter {
                            it.name.contains(query, ignoreCase = true)
                        }
                        AppDrawerStyle.FOLDERS -> uiState.categories.filter { cat ->
                            cat.id != "other" &&
                                cat.name.contains(query, ignoreCase = true) &&
                                uiState.appsForCategory(cat.id).isNotEmpty()
                        }
                        else -> emptyList()
                    }
                    LazyColumn(
                        state = listState,
                        userScrollEnabled = activeDrag == null,
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp, listAlignment)
                    ) {
                        if (matchingCategories.isNotEmpty()) {
                            item {
                                Text(
                                    text = "CATEGORIES",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextMuted
                                )
                            }
                            items(matchingCategories, key = { "search_cat_${it.id}" }) { cat ->
                                Surface(
                                    onClick = {
                                        onSearchQueryChange("")
                                        if (uiState.drawerStyle == AppDrawerStyle.TAB) {
                                            pendingTabCategoryId = cat.id
                                        } else {
                                            onToggleCategory(cat.id)
                                        }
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
                                        if (uiState.drawerStyle != AppDrawerStyle.FOLDERS) {
                                            Icon(
                                                imageVector = CategoryIcons.iconFor(cat),
                                                contentDescription = cat.name,
                                                tint = AccentWhite,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Spacer(modifier = Modifier.width(12.dp))
                                        }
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
                            val searchColumns = if (uiState.drawerStyle == AppDrawerStyle.FOLDERS) 4 else drawerCols
                            items(filteredApps.chunked(searchColumns)) { rowApps ->
                                AppGridRow(
                                    apps = rowApps,
                                    columns = searchColumns,
                                    iconSize = uiState.drawerIconSizeDp.dp,
                                    selectedPackages = selectedPackages,
                                    isSelectionMode = isSelectionMode,
                                    onTapApp = handleAppTap,
                                    onSelectApp = handleSelectApp,
                                    onDragStart = handleStartDrag,
                                    onDragMove = { rootPos ->
                                        activeDrag = activeDrag?.copy(pointerInRoot = rootPos)
                                    },
                                    onDragEnd = finishDrawerDrag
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
                } else {
                    LaunchedEffect(uiState.drawerStyle) {
                        folderBounds.clear()
                        tabFolderBounds.clear()
                    }
                    val baseDrawerApps = remember(
                        uiState.visibleApps,
                        uiState.workProfileMode,
                        selectedWorkTab,
                        uiState.workProfileApps
                    ) {
                        when {
                            uiState.workProfileApps.isEmpty() -> uiState.visibleApps
                            uiState.workProfileMode == WorkProfileDisplayMode.TAB ->
                                if (selectedWorkTab) uiState.workProfileApps else uiState.personalApps
                            else -> uiState.personalApps
                        }
                    }
                    val folderAssignedPackages = remember(uiState.drawerFolders) {
                        uiState.drawerFolders.flatMap { it.packages }.toSet()
                    }
                    val normalApps = remember(baseDrawerApps, folderAssignedPackages, uiState.drawerStyle) {
                        val filtered = if (uiState.drawerStyle == AppDrawerStyle.VERTICAL_GRID ||
                            uiState.drawerStyle == AppDrawerStyle.HORIZONTAL_GRID
                        ) {
                            baseDrawerApps.filter { it.packageName !in folderAssignedPackages }
                        } else {
                            baseDrawerApps
                        }
                        filtered.sortedBy { it.label.lowercase() }
                    }
                    val activeDrawerFolders = remember(uiState.drawerFolders, uiState.workProfileMode, uiState.workProfileApps) {
                        buildList {
                            addAll(uiState.drawerFolders)
                            if (uiState.workProfileApps.isNotEmpty() && uiState.workProfileMode == WorkProfileDisplayMode.FOLDER) {
                                add(
                                    DrawerFolderItem(
                                        id = "__work_profile_folder__",
                                        name = "Work",
                                        packages = uiState.workProfileApps.map { it.packageName }
                                    )
                                )
                            }
                        }
                    }
                    when (uiState.drawerStyle) {
                        AppDrawerStyle.VERTICAL_GRID -> {
                            Column(modifier = Modifier.weight(1f)) {
                                if (activeDrawerFolders.isNotEmpty() && !selectedWorkTab) {
                                    DrawerFolderStrip(
                                        folders = activeDrawerFolders,
                                        onOpenFolder = { openedDrawerFolderId = it.id },
                                        onLongPressFolder = { folder ->
                                            if (folder.id != "__work_profile_folder__") {
                                                drawerFolderToRename = folder
                                            }
                                        }
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                }
                                BoxWithConstraints(modifier = Modifier.weight(1f)) {
                                    val cellWidthDp = maxWidth / drawerCols
                                    val cellHeightDp = maxHeight / drawerRows
                                    val effectiveIconSize = minOf(
                                        uiState.drawerIconSizeDp.dp,
                                        (cellWidthDp - 8.dp).coerceAtLeast(16.dp),
                                        (cellHeightDp - 26.dp).coerceAtLeast(16.dp)
                                    )
                                    LazyColumn(
                                        state = listState,
                                        userScrollEnabled = activeDrag == null,
                                        modifier = Modifier.fillMaxSize(),
                                        verticalArrangement = Arrangement.spacedBy(
                                            uiState.spacingConfig.drawer.itemRowSpacingDp.dp,
                                            listAlignment
                                        )
                                    ) {
                                        items(normalApps.chunked(drawerCols)) { rowApps ->
                                            AppGridRow(
                                                apps = rowApps,
                                                columns = drawerCols,
                                                iconSize = effectiveIconSize,
                                                rowHeight = cellHeightDp,
                                                minimalMode = uiState.minimalMode,
                                                colSpacingDp = uiState.spacingConfig.drawer.itemColSpacingDp.dp,
                                                selectedPackages = selectedPackages,
                                                isSelectionMode = isSelectionMode,
                                                onTapApp = handleAppTap,
                                                onSelectApp = handleSelectApp,
                                                onDragStart = handleStartDrag,
                                                onDragMove = { rootPos ->
                                                    activeDrag = activeDrag?.copy(pointerInRoot = rootPos)
                                                },
                                                onDragEnd = finishDrawerDrag
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        AppDrawerStyle.HORIZONTAL_GRID -> {
                            val appsPerPage = drawerCols * drawerRows
                            val pages = remember(normalApps, appsPerPage) {
                                normalApps.chunked(appsPerPage).ifEmpty { listOf(emptyList()) }
                            }
                            val horizontalPagerState = rememberPagerState(pageCount = { pages.size })

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                            ) {
                                if (activeDrawerFolders.isNotEmpty() && !selectedWorkTab) {
                                    DrawerFolderStrip(
                                        folders = activeDrawerFolders,
                                        onOpenFolder = { openedDrawerFolderId = it.id },
                                        onLongPressFolder = { folder ->
                                            if (folder.id != "__work_profile_folder__") {
                                                drawerFolderToRename = folder
                                            }
                                        }
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                }
                                BoxWithConstraints(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                ) {
                                    val cellWidthDp = maxWidth / drawerCols
                                    val cellHeightDp = maxHeight / drawerRows
                                    val effectiveIconSize = minOf(
                                        uiState.drawerIconSizeDp.dp,
                                        (cellWidthDp - 8.dp).coerceAtLeast(16.dp),
                                        (cellHeightDp - 26.dp).coerceAtLeast(16.dp)
                                    )
                                    HorizontalPager(
                                        state = horizontalPagerState,
                                        userScrollEnabled = activeDrag == null,
                                        modifier = Modifier.fillMaxSize()
                                    ) { pageIdx ->
                                        val pageApps = pages.getOrElse(pageIdx) { emptyList() }
                                        Column(
                                            modifier = Modifier.fillMaxSize(),
                                            verticalArrangement = Arrangement.spacedBy(
                                                uiState.spacingConfig.drawer.itemRowSpacingDp.dp,
                                                listAlignment
                                            )
                                        ) {
                                            pageApps.chunked(drawerCols).forEach { rowApps ->
                                                AppGridRow(
                                                    apps = rowApps,
                                                    columns = drawerCols,
                                                    iconSize = effectiveIconSize,
                                                    rowHeight = cellHeightDp,
                                                    minimalMode = uiState.minimalMode,
                                                    colSpacingDp = uiState.spacingConfig.drawer.itemColSpacingDp.dp,
                                                    selectedPackages = selectedPackages,
                                                    isSelectionMode = isSelectionMode,
                                                    onTapApp = handleAppTap,
                                                    onSelectApp = handleSelectApp,
                                                    onDragStart = handleStartDrag,
                                                    onDragMove = { rootPos ->
                                                        activeDrag = activeDrag?.copy(pointerInRoot = rootPos)
                                                    },
                                                    onDragEnd = finishDrawerDrag
                                                )
                                            }
                                        }
                                    }
                                }

                                if (pages.size > 1) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        repeat(pages.size) { idx ->
                                            val active = horizontalPagerState.currentPage == idx
                                            Box(
                                                modifier = Modifier
                                                    .padding(horizontal = 4.dp)
                                                    .size(if (active) 7.dp else 5.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (active) AccentWhite else TextMuted.copy(alpha = 0.5f)
                                                    )
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        AppDrawerStyle.FOLDERS -> {
                            val sortedCategories = when (uiState.folderSortMode) {
                                FolderSortMode.ALPHABETICAL -> uiState.categories
                                    .filter { it.id != "other" }
                                    .sortedBy { it.name.lowercase() }
                                FolderSortMode.MOST_APPS -> uiState.categories
                                    .filter { it.id != "other" }
                                    .sortedWith(
                                        compareByDescending<AppCategory> { uiState.appsForCategory(it.id).size }
                                            .thenBy { it.name.lowercase() }
                                    )
                            }
                            val nonEmptyCategories = sortedCategories.filter {
                                uiState.appsForCategory(it.id).isNotEmpty()
                            }
                            val looseApps = uiState.looseApps
                            val folderAlpha = 1f - (uiState.folderTransparencyPercent.coerceIn(0, 100) / 100f)
                            val foldersPerRow = 3
                            val matrixSize = 2

                            Box(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    LazyColumn(
                                        state = listState,
                                        userScrollEnabled = activeDrag == null,
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight(),
                                        verticalArrangement = Arrangement.spacedBy(16.dp, listAlignment)
                                    ) {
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
                                                            iconSize = uiState.drawerIconSizeDp.dp,
                                                            folderAlpha = folderAlpha,
                                                            isHighlighted = highlightedCategoryId == category.id,
                                                            isDropTargetHovered = hoveredFolderId == category.id,
                                                            selectedPackages = selectedPackages,
                                                            isSelectionMode = isSelectionMode,
                                                            modifier = Modifier
                                                                .weight(1f)
                                                                .onGloballyPositioned { coords ->
                                                                    val inner = drawerInnerCoords
                                                                    folderBounds[category.id] = if (inner != null) {
                                                                        inner.localBoundingBoxOf(coords, clipBounds = false)
                                                                    } else {
                                                                        coords.boundsInRoot()
                                                                    }
                                                                },
                                                            onTapApp = handleAppTap,
                                                            onSelectApp = handleSelectApp,
                                                            onDragStart = handleStartDrag,
                                                            onDragMove = { rootPos ->
                                                                activeDrag = activeDrag?.copy(pointerInRoot = rootPos)
                                                            },
                                                            onDragEnd = finishDrawerDrag,
                                                            onOpenFolder = { onToggleCategory(category.id) },
                                                            onLongClickFolder = { selectedFolderForMenu = category }
                                                        )
                                                    } else {
                                                        Spacer(modifier = Modifier.weight(1f))
                                                    }
                                                }
                                            }
                                        }

                                        if (looseApps.isNotEmpty()) {
                                            if (nonEmptyCategories.isNotEmpty()) {
                                                item(key = "loose_apps_divider") {
                                                    Spacer(modifier = Modifier.height(4.dp))
                                                    HorizontalDivider(color = HairlineBorder.copy(alpha = 0.6f))
                                                }
                                            }
                                            items(looseApps.chunked(4)) { rowApps ->
                                                AppGridRow(
                                                    apps = rowApps,
                                                    columns = 4,
                                                    iconSize = uiState.drawerIconSizeDp.dp,
                                                    selectedPackages = selectedPackages,
                                                    isSelectionMode = isSelectionMode,
                                                    onTapApp = handleAppTap,
                                                    onSelectApp = handleSelectApp,
                                                    onDragStart = handleStartDrag,
                                                    onDragMove = { rootPos ->
                                                        activeDrag = activeDrag?.copy(pointerInRoot = rootPos)
                                                    },
                                                    onDragEnd = finishDrawerDrag
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        AppDrawerStyle.TAB -> {
                            val tabColumns = drawerCols
                            val railAlpha = (1f - (uiState.folderTransparencyPercent.coerceIn(0, 100) / 100f))
                                .coerceIn(0.45f, 0.92f)
                            if (tabGroups.isEmpty()) {
                                Box(
                                    modifier = Modifier.weight(1f),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "No apps to display",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextMuted
                                    )
                                }
                            } else {
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                ) {
                                    HorizontalPager(
                                        state = tabPagerState,
                                        userScrollEnabled = activeDrag == null,
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxWidth()
                                    ) { pageIdx ->
                                        val group = tabGroups.getOrNull(pageIdx)
                                        if (group != null) {
                                            val pageListState = rememberLazyListState()
                                            LaunchedEffect(group.category.id, pageListState) {
                                                tabListStates[group.category.id] = pageListState
                                            }
                                            Column(modifier = Modifier.fillMaxSize()) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(bottom = 10.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = group.category.name,
                                                        style = MaterialTheme.typography.titleMedium,
                                                        color = TextPrimary,
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .combinedClickable(
                                                                onClick = {},
                                                                onLongClick = {
                                                                    drawerHaptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                                    selectedFolderForMenu = group.category
                                                                }
                                                            )
                                                            .padding(vertical = 2.dp),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = "${group.apps.size}",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = TextMuted
                                                    )
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    FolderAddAppsButton(
                                                        onClick = { categoryPendingAddApps = group.category }
                                                    )
                                                }

                                                BoxWithConstraints(modifier = Modifier.weight(1f)) {
                                                    val cellWidthDp = maxWidth / tabColumns
                                                    val cellHeightDp = maxHeight / drawerRows
                                                    val effectiveTabIconSize = minOf(
                                                        uiState.drawerIconSizeDp.dp,
                                                        (cellWidthDp - 8.dp).coerceAtLeast(16.dp),
                                                        (cellHeightDp - 26.dp).coerceAtLeast(16.dp)
                                                    )
                                                    LazyColumn(
                                                        state = pageListState,
                                                        userScrollEnabled = activeDrag == null,
                                                        modifier = Modifier.fillMaxSize(),
                                                        verticalArrangement = Arrangement.spacedBy(0.dp, listAlignment)
                                                    ) {
                                                        items(group.apps.chunked(tabColumns)) { rowApps ->
                                                            AppGridRow(
                                                                apps = rowApps,
                                                                columns = tabColumns,
                                                                iconSize = effectiveTabIconSize,
                                                                rowHeight = cellHeightDp,
                                                                selectedPackages = selectedPackages,
                                                                isSelectionMode = isSelectionMode,
                                                                onTapApp = handleAppTap,
                                                                onSelectApp = handleSelectApp,
                                                                onDragStart = handleStartDrag,
                                                                onDragMove = { rootPos ->
                                                                    activeDrag = activeDrag?.copy(pointerInRoot = rootPos)
                                                                },
                                                                onDragEnd = finishDrawerDrag
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    CategoryBottomTabBar(
                                        groups = tabGroups,
                                        selectedIndex = tabPagerState.currentPage.coerceIn(0, tabGroups.lastIndex),
                                        railAlpha = railAlpha,
                                        hoveredCategoryId = hoveredFolderId,
                                        onTabCoordsChanged = { catId, coords ->
                                            val inner = drawerInnerCoords
                                            tabFolderBounds[catId] = if (inner != null) {
                                                inner.localBoundingBoxOf(coords, clipBounds = false)
                                            } else {
                                                coords.boundsInRoot()
                                            }
                                        },
                                        onSelectIndex = { idx ->
                                            drawerScope.launch { tabPagerState.animateScrollToPage(idx) }
                                        },
                                        onScrubIndex = { idx ->
                                            if (idx != tabPagerState.currentPage) {
                                                drawerScope.launch { tabPagerState.scrollToPage(idx) }
                                            }
                                        }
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
                if (isSelectionMode && activeDrag == null) {
                    Spacer(modifier = Modifier.height(92.dp))
                }
            }
        }
            }
            }
        }

        // Opened category overlay inside the same Box (fades aside cleanly during drag-out so cross-category drop works seamlessly)
        if (openedCategory != null) {
            val folderApps = uiState.appsForCategory(openedCategory.id)
            OpenedFolderOverlay(
                category = openedCategory,
                apps = folderApps,
                columns = if (uiState.drawerIconSizeDp >= 72) 3 else 4,
                iconSize = uiState.drawerIconSizeDp.dp,
                wallpaper = wallpaper,
                wallpaperRevision = uiState.wallpaperRevision,
                showHeaderIcon = uiState.drawerStyle != AppDrawerStyle.FOLDERS,
                minimalMode = uiState.minimalMode,
                transparencyPercent = uiState.drawerTransparencyPercent,
                containerPaddingDp = uiState.spacingConfig.folder.containerPaddingDp.dp,
                gridSpacingDp = uiState.spacingConfig.folder.internalGridSpacingDp.dp,
                iconLabelGapDp = uiState.spacingConfig.folder.iconLabelGapDp.dp,
                selectedPackages = selectedPackages,
                isSelectionMode = isSelectionMode,
                hiddenForDrag = isHidingOpenFolderForDrag,
                onCardBoundsChanged = { openFolderCardBounds = it },
                onDismiss = { onToggleCategory(openedCategory.id) },
                onAddAppsToFolder = { categoryPendingAddApps = openedCategory },
                onLongClickTitle = { selectedFolderForMenu = openedCategory },
                onTapApp = { app ->
                    if (isSelectionMode) {
                        handleAppTap(app)
                    } else {
                        onToggleCategory(openedCategory.id)
                        onLaunchApp(app)
                    }
                },
                onSelectApp = handleSelectApp,
                onDragStart = handleStartDrag,
                onDragMove = { rootPos ->
                    activeDrag = activeDrag?.copy(pointerInRoot = rootPos)
                },
                onDragEnd = finishDrawerDrag
            )
        } else if (openedDrawerFolder != null) {
            val isWorkFolder = openedDrawerFolder.id == "__work_profile_folder__"
            val folderApps = if (isWorkFolder) {
                uiState.workProfileApps
            } else {
                val byPkg = uiState.visibleApps.associateBy { it.packageName }
                openedDrawerFolder.packages.mapNotNull { byPkg[it] }
            }
            OpenedFolderOverlay(
                category = AppCategory(id = openedDrawerFolder.id, name = openedDrawerFolder.name),
                apps = folderApps,
                columns = if (uiState.drawerIconSizeDp >= 72) 3 else 4,
                iconSize = uiState.drawerIconSizeDp.dp,
                wallpaper = wallpaper,
                wallpaperRevision = uiState.wallpaperRevision,
                showHeaderIcon = true,
                minimalMode = uiState.minimalMode,
                transparencyPercent = uiState.drawerTransparencyPercent,
                containerPaddingDp = uiState.spacingConfig.folder.containerPaddingDp.dp,
                gridSpacingDp = uiState.spacingConfig.folder.internalGridSpacingDp.dp,
                iconLabelGapDp = uiState.spacingConfig.folder.iconLabelGapDp.dp,
                selectedPackages = selectedPackages,
                isSelectionMode = isSelectionMode,
                hiddenForDrag = isHidingOpenFolderForDrag,
                onCardBoundsChanged = { openFolderCardBounds = it },
                onDismiss = { openedDrawerFolderId = null },
                onAddAppsToFolder = {
                    if (!isWorkFolder) drawerFolderToRename = openedDrawerFolder
                },
                onLongClickTitle = {
                    if (!isWorkFolder) drawerFolderToRename = openedDrawerFolder
                },
                onTapApp = { app ->
                    if (isSelectionMode) {
                        handleAppTap(app)
                    } else {
                        openedDrawerFolderId = null
                        onLaunchApp(app)
                    }
                },
                onSelectApp = handleSelectApp,
                onDragStart = handleStartDrag,
                onDragMove = { rootPos ->
                    activeDrag = activeDrag?.copy(pointerInRoot = rootPos)
                },
                onDragEnd = finishDrawerDrag
            )
        }

        if (showCreateDrawerFolderDialog) {
            var newFolderName by remember { mutableStateOf("") }
            val chosen = remember { mutableStateOf(setOf<String>()) }
            AlertDialog(
                onDismissRequest = { showCreateDrawerFolderDialog = false },
                containerColor = SurfaceDark,
                title = { Text("Create Drawer Folder") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = newFolderName,
                            onValueChange = { newFolderName = it },
                            singleLine = true,
                            placeholder = { Text("Folder name") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        LazyColumn(modifier = Modifier.height(220.dp)) {
                            items(uiState.personalApps, key = { it.packageName }) { app ->
                                val checked = app.packageName in chosen.value
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            chosen.value = if (checked) chosen.value - app.packageName else chosen.value + app.packageName
                                        }
                                        .padding(vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = app.label, modifier = Modifier.weight(1f), color = TextPrimary)
                                    if (checked) {
                                        Icon(Icons.Outlined.Check, contentDescription = null, tint = AccentWhite)
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        if (newFolderName.isNotBlank()) {
                            onCreateDrawerFolder(newFolderName, chosen.value)
                            showCreateDrawerFolderDialog = false
                        }
                    }) {
                        Text("Create", color = AccentWhite)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showCreateDrawerFolderDialog = false }) {
                        Text("Cancel", color = TextMuted)
                    }
                }
            )
        }

        drawerFolderToRename?.let { folder ->
            var renamed by remember(folder.id) { mutableStateOf(folder.name) }
            AlertDialog(
                onDismissRequest = { drawerFolderToRename = null },
                containerColor = SurfaceDark,
                title = { Text("Edit Drawer Folder") },
                text = {
                    OutlinedTextField(
                        value = renamed,
                        onValueChange = { renamed = it },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        if (renamed.isNotBlank()) {
                            onRenameDrawerFolder(folder.id, renamed)
                            drawerFolderToRename = null
                        }
                    }) {
                        Text("Save", color = AccentWhite)
                    }
                },
                dismissButton = {
                    Row {
                        TextButton(onClick = {
                            onDeleteDrawerFolder(folder.id)
                            openedDrawerFolderId = null
                            drawerFolderToRename = null
                        }) {
                            Text("Delete", color = TextSecondary)
                        }
                        TextButton(onClick = { drawerFolderToRename = null }) {
                            Text("Cancel", color = TextMuted)
                        }
                    }
                }
            )
        }

        // Multi-select action bar (Create category, Move, Add to Home, Details)
        if (isSelectionMode && activeDrag == null && !isHidingOpenFolderForDrag) {
            val singleSelectedApp = if (selectedPackages.size == 1) {
                uiState.visibleApps.firstOrNull { it.packageName == selectedPackages.first() }
            } else {
                null
            }
            val anySelectedInFolder = selectedPackages.any { pkg ->
                val catId = uiState.assignments[pkg]
                catId != null && catId != "other"
            }
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = SurfaceDark.copy(alpha = 0.96f),
                border = BorderStroke(1.dp, AccentWhite.copy(alpha = 0.6f)),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .systemBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = { packagesPendingCreateFolder = selectedPackages }
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Outlined.CreateNewFolder,
                                contentDescription = "Create category",
                                tint = AccentWhite,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Create category",
                                style = MaterialTheme.typography.labelMedium,
                                color = AccentWhite
                            )
                        }
                    }
                    if (uiState.drawerStyle.usesCategories) {
                        TextButton(
                            onClick = { packagesPendingMoveFolder = selectedPackages }
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Outlined.FolderOpen,
                                    contentDescription = "Move",
                                    tint = TextPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = if (uiState.drawerStyle == AppDrawerStyle.FOLDERS && anySelectedInFolder) "Move / Free" else "Move",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextPrimary
                                )
                            }
                        }
                    }
                    TextButton(
                        onClick = {
                            onPinAppsToHome(selectedPackages)
                            selectedPackages = emptySet()
                        }
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Outlined.PushPin,
                                contentDescription = "Add to Home",
                                tint = TextPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Home",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextPrimary
                            )
                        }
                    }
                    if (singleSelectedApp != null) {
                        TextButton(
                            onClick = {
                                selectedAppForMenu = singleSelectedApp
                                selectedPackages = emptySet()
                            }
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Outlined.Info,
                                    contentDescription = "App details",
                                    tint = TextPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "Options",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextPrimary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Exposed Home Page drop area (top) + folder drop pills (bottom) + floating Ghost & App Pop-up Menu
        val drag = activeDrag
        if (drag != null) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = if (hoveringHomeDrop) AccentWhite else SurfaceDark.copy(alpha = 0.88f),
                border = BorderStroke(
                    width = if (hoveringHomeDrop) 2.dp else 1.dp,
                    color = if (hoveringHomeDrop) AccentWhite else AccentWhite.copy(alpha = 0.55f)
                ),
                shadowElevation = if (hoveringHomeDrop) 12.dp else 4.dp,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .systemBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .fillMaxWidth()
                    .height(74.dp)
                    .onGloballyPositioned { homeDropBounds = it.boundsInRoot() }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Home,
                        contentDescription = "Home page drop area",
                        tint = if (hoveringHomeDrop) PureBlack else AccentWhite,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (hoveringHomeDrop) "Release to place on Home" else "Home page",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (hoveringHomeDrop) PureBlack else TextPrimary
                        )
                        Text(
                            text = if (drag.packagesToMove.size > 1) {
                                "Drag ${drag.packagesToMove.size} apps here to take them Home"
                            } else {
                                "Drag here to move app to Home"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = if (hoveringHomeDrop) PureBlack.copy(alpha = 0.78f) else TextSecondary
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .systemBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (hoveringCreateFolder) AccentWhite else SurfaceDark.copy(alpha = 0.94f),
                    border = BorderStroke(1.dp, AccentWhite),
                    modifier = Modifier
                        .weight(1f)
                        .onGloballyPositioned { createFolderDropBounds = it.boundsInRoot() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CreateNewFolder,
                            contentDescription = null,
                            tint = if (hoveringCreateFolder) PureBlack else AccentWhite,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (drag.packagesToMove.size > 1) "Create category (${drag.packagesToMove.size})" else "Create category",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (hoveringCreateFolder) PureBlack else TextPrimary
                        )
                    }
                }

                if (uiState.showDock) {
                    Surface(
                        shape = CircleShape,
                        color = if (hoveringDockDrop) AccentWhite else SurfaceDark.copy(alpha = 0.94f),
                        border = BorderStroke(1.dp, AccentWhite),
                        modifier = Modifier
                            .weight(1f)
                            .onGloballyPositioned { dockDropBounds = it.boundsInRoot() }
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Add to Dock",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (hoveringDockDrop) PureBlack else TextPrimary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    dockDropBounds = null
                }

                if (uiState.drawerStyle == AppDrawerStyle.FOLDERS) {
                    Surface(
                        shape = CircleShape,
                        color = if (hoveringLooseDrop) AccentWhite else SurfaceDark.copy(alpha = 0.94f),
                        border = BorderStroke(1.dp, AccentWhite),
                        modifier = Modifier
                            .weight(1f)
                            .onGloballyPositioned { looseDropBounds = it.boundsInRoot() }
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Remove from category",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (hoveringLooseDrop) PureBlack else TextPrimary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    looseDropBounds = null
                }
            }

            val ghostOffset = drag.pointerInRoot - rootOriginInRoot
            val stackedApps = remember(drag.leadApp, drag.packagesToMove, uiState.visibleApps) {
                val byPkg = uiState.visibleApps.associateBy { it.packageName }
                buildList {
                    add(drag.leadApp)
                    drag.packagesToMove.forEach { pkg ->
                        val app = byPkg[pkg]
                        if (app != null && app.packageName != drag.leadApp.packageName && size < 3) {
                            add(app)
                        }
                    }
                }
            }
            DragGhostPill(
                stackedApps = stackedApps,
                totalCount = drag.packagesToMove.size,
                offsetX = ghostOffset.x,
                offsetY = ghostOffset.y
            )
        } else {
            createFolderDropBounds = null
            looseDropBounds = null
            dockDropBounds = null
            homeDropBounds = null
        }

        val popupState = appPopupMenu
        if (popupState != null && activeDrag == null) {
            AppPopupMenuOverlay(
                popupState = popupState,
                rootOriginInRoot = rootOriginInRoot,
                rootSizePx = rootSizePx,
                isPinned = popupState.app.packageName in uiState.pinnedPackages,
                isInDock = popupState.app.packageName in uiState.dockPackages,
                showDockOption = uiState.showDock,
                isSelf = popupState.app.packageName == selfPackageName,
                canMoveFolder = uiState.drawerStyle.usesCategories || uiState.categories.isNotEmpty(),
                onDismiss = { appPopupMenu = null },
                onSelectMultiple = {
                    selectedPackages = setOf(popupState.app.packageName)
                    appPopupMenu = null
                },
                onTogglePin = {
                    onTogglePin(popupState.app.packageName)
                    appPopupMenu = null
                },
                onToggleDock = {
                    if (popupState.app.packageName in uiState.dockPackages) {
                        onRemoveDockApp(popupState.app.packageName)
                    } else {
                        onAddAppsToDock(setOf(popupState.app.packageName))
                    }
                    appPopupMenu = null
                },
                onMoveFolder = {
                    appPendingCategoryMove = popupState.app
                    appPopupMenu = null
                },
                onHideApp = {
                    onHideApp(popupState.app.packageName)
                    appPopupMenu = null
                },
                onOpenAppInfo = {
                    onOpenAppInfo(popupState.app.packageName)
                    appPopupMenu = null
                },
                onUninstallApp = {
                    onUninstallApp(popupState.app.packageName)
                    appPopupMenu = null
                },
                clonedCount = uiState.clonedApps.size,
                onCloneApp = {
                    onCloneApp(popupState.app)
                    appPopupMenu = null
                },
                onRemoveClone = {
                    val cloneId = popupState.app.packageName.substringAfter("#clone_", "")
                    if (cloneId.isNotEmpty()) onRemoveClonedApp(cloneId)
                    appPopupMenu = null
                }
            )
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
                    icon = Icons.Outlined.CreateNewFolder,
                    label = "Select items / Create category",
                    onClick = {
                        selectedAppForMenu = null
                        selectedPackages = setOf(app.packageName)
                    }
                )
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

    val categoryMoveTargets = remember(uiState.drawerStyle, uiState.categories) {
        if (uiState.drawerStyle == AppDrawerStyle.TAB) {
            uiState.categories.ifEmpty { DefaultCategories.initial }
        } else {
            uiState.categories.filter { it.id != "other" }
        }
    }

    appPendingCategoryMove?.let { app ->
        MoveCategoryDialog(
            title = "Move ${app.label}",
            categories = categoryMoveTargets,
            currentCategoryId = uiState.assignments[app.packageName],
            showLooseOption = uiState.drawerStyle == AppDrawerStyle.FOLDERS &&
                (uiState.assignments[app.packageName]?.let { it != "other" } == true),
            onDismiss = { appPendingCategoryMove = null },
            onSelectCategory = { categoryId ->
                onAssignCategory(app.packageName, categoryId)
                appPendingCategoryMove = null
            },
            onMakeLoose = {
                onRemoveAppsFromFolder(setOf(app.packageName))
                appPendingCategoryMove = null
            }
        )
    }

    packagesPendingMoveFolder?.let { pkgs ->
        MoveCategoryDialog(
            title = "Move ${pkgs.size} app${if (pkgs.size == 1) "" else "s"}",
            categories = categoryMoveTargets,
            currentCategoryId = null,
            showLooseOption = uiState.drawerStyle == AppDrawerStyle.FOLDERS,
            onDismiss = { packagesPendingMoveFolder = null },
            onSelectCategory = { categoryId ->
                onMoveAppsToFolder(pkgs, categoryId)
                packagesPendingMoveFolder = null
                selectedPackages = emptySet()
            },
            onMakeLoose = {
                onRemoveAppsFromFolder(pkgs)
                packagesPendingMoveFolder = null
                selectedPackages = emptySet()
            }
        )
    }

    categoryPendingAddApps?.let { cat ->
        val currentGroupApps = if (uiState.drawerStyle == AppDrawerStyle.TAB) {
            tabGroups.firstOrNull { it.category.id == cat.id }?.apps?.mapTo(mutableSetOf()) { it.packageName }.orEmpty()
        } else {
            uiState.visibleApps.filter { uiState.assignments[it.packageName] == cat.id }.mapTo(mutableSetOf()) { it.packageName }
        }
        val availableApps = remember(uiState.visibleApps, currentGroupApps) {
            uiState.visibleApps.filter { it.packageName !in currentGroupApps }
        }
        FolderAddAppsDialog(
            folderName = cat.name,
            availableApps = availableApps,
            onDismiss = { categoryPendingAddApps = null },
            onAddSelected = { picked ->
                onMoveAppsToFolder(picked, cat.id)
                categoryPendingAddApps = null
            }
        )
    }

    if (showCreateFolderOrTabDialog) {
        CreateDrawerFolderOrTabDialog(
            isTabMode = uiState.drawerStyle == AppDrawerStyle.TAB,
            availableApps = uiState.visibleApps.sortedBy { it.label.lowercase() },
            onDismiss = { showCreateFolderOrTabDialog = false },
            onCreate = { name, selectedApps ->
                val cleanName = name.trim()
                onCreateFolderWithApps(cleanName, selectedApps)
                if (uiState.drawerStyle == AppDrawerStyle.TAB) {
                    pendingCreatedTabName = cleanName
                }
                showCreateFolderOrTabDialog = false
            }
        )
    }

    packagesPendingCreateFolder?.let { pkgs ->
        var folderName by remember(pkgs) { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { packagesPendingCreateFolder = null },
            containerColor = SurfaceDark,
            title = { Text("Create Category (${pkgs.size} app${if (pkgs.size == 1) "" else "s"})") },
            text = {
                OutlinedTextField(
                    value = folderName,
                    onValueChange = { folderName = it },
                    singleLine = true,
                    placeholder = { Text("Category name") },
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
                        if (folderName.isNotBlank()) {
                            onCreateFolderWithApps(folderName, pkgs)
                            packagesPendingCreateFolder = null
                            selectedPackages = emptySet()
                        }
                    }
                ) {
                    Text("Create", color = AccentWhite)
                }
            },
            dismissButton = {
                TextButton(onClick = { packagesPendingCreateFolder = null }) {
                    Text("Cancel", color = TextMuted)
                }
            }
        )
    }

    selectedFolderForMenu?.let { folder ->
        val folderAppsCount = if (uiState.drawerStyle == AppDrawerStyle.TAB) {
            tabGroups.firstOrNull { it.category.id == folder.id }?.apps?.size ?: uiState.appsForCategory(folder.id).size
        } else {
            uiState.appsForCategory(folder.id).size
        }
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
                    if (uiState.drawerStyle != AppDrawerStyle.FOLDERS) {
                        Icon(
                            imageVector = CategoryIcons.iconFor(folder),
                            contentDescription = folder.name,
                            tint = AccentWhite,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                    }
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
                    label = if (uiState.drawerStyle == AppDrawerStyle.TAB) "Open tab" else "Open category",
                    onClick = {
                        selectedFolderForMenu = null
                        if (uiState.drawerStyle == AppDrawerStyle.TAB) {
                            pendingTabCategoryId = folder.id
                        } else if (openedCategory?.id != folder.id) {
                            onToggleCategory(folder.id)
                        }
                    }
                )
                SheetActionRow(
                    icon = Icons.Outlined.Add,
                    label = "Add apps",
                    onClick = {
                        selectedFolderForMenu = null
                        categoryPendingAddApps = folder
                    }
                )
                SheetActionRow(
                    icon = Icons.Outlined.Settings,
                    label = "Rename category",
                    onClick = {
                        selectedFolderForMenu = null
                        folderToRename = folder
                    }
                )
                SheetActionRow(
                    icon = Icons.Outlined.Settings,
                    label = "Category & Drawer settings",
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
            title = { Text("Rename Category") },
            text = {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    singleLine = true,
                    placeholder = { Text("Category name") },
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

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LibraryCabinetCard(
    title: String,
    apps: List<InstalledApp>,
    matrixSize: Int,
    iconSize: Dp = 40.dp,
    folderAlpha: Float,
    isHighlighted: Boolean = false,
    isDropTargetHovered: Boolean = false,
    selectedPackages: Set<String> = emptySet(),
    isSelectionMode: Boolean = false,
    modifier: Modifier = Modifier,
    onTapApp: (InstalledApp) -> Unit,
    onSelectApp: (InstalledApp) -> Unit,
    onDragStart: (InstalledApp, Offset) -> Unit = { _, _ -> },
    onDragMove: (Offset) -> Unit = {},
    onDragEnd: () -> Unit = {},
    onOpenFolder: () -> Unit,
    onLongClickFolder: () -> Unit = {}
) {
    val totalSlots = matrixSize * matrixSize
    val hasOverflow = apps.size > totalSlots
    val directCount = if (hasOverflow) totalSlots - 1 else totalSlots
    val overflowApps = remember(apps, directCount, hasOverflow) {
        if (hasOverflow) apps.drop(directCount) else emptyList()
    }
    val innerPadding = 8.dp
    val cellSpacing = if (matrixSize == 2) 6.dp else 5.dp

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = if (isDropTargetHovered) AccentWhite.copy(alpha = 0.25f) else SurfaceDark.copy(alpha = folderAlpha),
            border = BorderStroke(
                width = if (isDropTargetHovered || isHighlighted) 2.dp else 1.dp,
                color = if (isDropTargetHovered || isHighlighted) AccentWhite else HairlineBorder.copy(alpha = (0.8f * folderAlpha).coerceIn(0.12f, 0.8f))
            ),
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(18.dp))
                .clickable(onClick = onOpenFolder)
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
                                    iconSize = iconSize,
                                    selectedPackages = selectedPackages,
                                    isSelectionMode = isSelectionMode,
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f),
                                    onTapApp = onTapApp,
                                    onSelectApp = onSelectApp,
                                    onDragStart = onDragStart,
                                    onDragMove = onDragMove,
                                    onDragEnd = onDragEnd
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
            color = if (isDropTargetHovered) AccentWhite else TextPrimary,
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

@Composable
private fun CabinetAppSlot(
    app: InstalledApp?,
    iconSize: Dp = 40.dp,
    selectedPackages: Set<String> = emptySet(),
    isSelectionMode: Boolean = false,
    modifier: Modifier = Modifier,
    onTapApp: (InstalledApp) -> Unit,
    onSelectApp: (InstalledApp) -> Unit,
    onDragStart: (InstalledApp, Offset) -> Unit = { _, _ -> },
    onDragMove: (Offset) -> Unit = {},
    onDragEnd: () -> Unit = {}
) {
    if (app != null) {
        val isSelected = app.packageName in selectedPackages
        AppDrawerGestureContainer(
            app = app,
            isSelectionMode = isSelectionMode,
            modifier = modifier,
            onTapApp = onTapApp,
            onSelectApp = onSelectApp,
            onDragStart = onDragStart,
            onDragMove = onDragMove,
            onDragEnd = onDragEnd
        ) {
            BoxWithConstraints(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                AppIconImage(
                    drawable = app.icon,
                    contentDescription = app.label,
                    size = minOf(iconSize, maxWidth, maxHeight),
                    cacheKey = app.packageName
                )
                if (isSelected) {
                    SelectionCheckBadge(modifier = Modifier.align(Alignment.TopEnd))
                }
            }
        }
    } else {
        Spacer(modifier = modifier)
    }
}

@Composable
private fun AppDrawerGestureContainer(
    app: InstalledApp,
    isSelectionMode: Boolean,
    modifier: Modifier = Modifier,
    onTapApp: (InstalledApp) -> Unit,
    onSelectApp: (InstalledApp) -> Unit,
    onDragStart: (InstalledApp, Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    content: @Composable () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val touchTracker = LocalDrawerTouchTracker.current
    val draggingPackages = LocalDrawerDraggingPackages.current
    val selectedPackages = LocalDrawerSelectedPackages.current
    val popupHandler = LocalDrawerPopupHandler.current
    val dismissPopup = LocalDrawerPopupDismiss.current
    val isSelected = app.packageName in selectedPackages
    val isBeingDragged = app.packageName in draggingPackages

    val currentIsSelectionMode by rememberUpdatedState(isSelectionMode)
    val currentIsSelected by rememberUpdatedState(isSelected)
    val currentOnTapApp by rememberUpdatedState(onTapApp)
    val currentOnSelectApp by rememberUpdatedState(onSelectApp)
    val currentOnDragStart by rememberUpdatedState(onDragStart)
    val currentOnDragMove by rememberUpdatedState(onDragMove)
    val currentOnDragEnd by rememberUpdatedState(onDragEnd)
    val currentPopupHandler by rememberUpdatedState(popupHandler)
    val currentDismissPopup by rememberUpdatedState(dismissPopup)

    var slotOriginInRoot by remember { mutableStateOf(Offset.Zero) }
    var slotBoundsInRoot by remember { mutableStateOf(Rect.Zero) }
    var slotCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }

    Box(
        modifier = modifier
            .alpha(if (isBeingDragged) 0f else 1f)
            .onGloballyPositioned { coords ->
                slotCoords = coords
                slotOriginInRoot = coords.positionInRoot()
                slotBoundsInRoot = coords.boundsInRoot()
            }
            .pointerInput(app.packageName) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val wasSelectedAtDown = currentIsSelected
                    val wasSelectionModeAtDown = currentIsSelectionMode
                    val immediateDragAllowed = wasSelectionModeAtDown && wasSelectedAtDown
                    if (immediateDragAllowed) {
                        down.consume()
                        touchTracker?.isChildHoldingOrDragging = true
                    }

                    val startTime = System.currentTimeMillis()
                    val longPressMs = viewConfiguration.longPressTimeoutMillis
                    val touchSlop = viewConfiguration.touchSlop
                    var totalDx = 0f
                    var totalDy = 0f
                    var movedBeforeLongPress = false
                    var longPressArmed = immediateDragAllowed
                    var dragging = false

                    try {
                        while (true) {
                            val event = if (!longPressArmed && !movedBeforeLongPress) {
                                val remaining = (longPressMs - (System.currentTimeMillis() - startTime)).coerceAtLeast(1L)
                                val timed = withTimeoutOrNull(remaining) { awaitPointerEvent() }
                                if (timed == null) {
                                    longPressArmed = true
                                    touchTracker?.isChildHoldingOrDragging = true
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    if (wasSelectionModeAtDown) {
                                        currentOnSelectApp(app)
                                    } else {
                                        currentPopupHandler?.invoke(app, slotBoundsInRoot)
                                    }
                                    continue
                                }
                                timed
                            } else {
                                awaitPointerEvent()
                            }

                            val change = event.changes.firstOrNull { it.id == down.id }
                            if (change == null || !change.pressed) {
                                if (dragging) {
                                    currentOnDragEnd()
                                } else if (longPressArmed && !immediateDragAllowed) {
                                    change?.consume()
                                } else if (!movedBeforeLongPress) {
                                    change?.consume()
                                    currentDismissPopup?.invoke()
                                    currentOnTapApp(app)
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
                                    change.consume()
                                    currentDismissPopup?.invoke()
                                    val rootPos = slotCoords?.localToRoot(change.position)
                                        ?: (slotOriginInRoot + change.position)
                                    currentOnDragStart(app, rootPos)
                                }
                            } else {
                                change.consume()
                                val rootPos = slotCoords?.localToRoot(change.position)
                                    ?: (slotOriginInRoot + change.position)
                                currentOnDragMove(rootPos)
                            }
                        }
                    } finally {
                        touchTracker?.isChildHoldingOrDragging = false
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
private fun SelectionCheckBadge(modifier: Modifier = Modifier) {
    Surface(
        shape = CircleShape,
        color = AccentWhite,
        border = BorderStroke(1.dp, PureBlack),
        modifier = modifier.size(18.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Outlined.Check,
                contentDescription = "Selected",
                tint = PureBlack,
                modifier = Modifier.size(12.dp)
            )
        }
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
private fun OpenedFolderOverlay(
    category: AppCategory,
    apps: List<InstalledApp>,
    columns: Int = 4,
    iconSize: Dp,
    wallpaper: LauncherWallpaper,
    wallpaperRevision: Int,
    showHeaderIcon: Boolean = true,
    minimalMode: Boolean = false,
    transparencyPercent: Int = 20,
    containerPaddingDp: Dp = 20.dp,
    gridSpacingDp: Dp = 8.dp,
    iconLabelGapDp: Dp = 6.dp,
    selectedPackages: Set<String>,
    isSelectionMode: Boolean,
    hiddenForDrag: Boolean,
    onCardBoundsChanged: (Rect) -> Unit,
    onDismiss: () -> Unit,
    onAddAppsToFolder: () -> Unit = {},
    onLongClickTitle: () -> Unit = {},
    onTapApp: (InstalledApp) -> Unit,
    onSelectApp: (InstalledApp) -> Unit,
    onDragStart: (InstalledApp, Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onDragEnd: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val isDarkTheme = LocalLauncherIsDark.current
    val overlayAlpha = ((100 - transparencyPercent.coerceIn(0, 100)) / 100f).coerceIn(0.18f, 0.94f)
    val backdropColor = when {
        hiddenForDrag -> Color.Transparent
        isDarkTheme -> Color.Black.copy(alpha = overlayAlpha)
        else -> Color(0xFFF5F5F7).copy(alpha = overlayAlpha)
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .alpha(if (hiddenForDrag) 0f else 1f)
            .background(backdropColor)
            .systemBarsPadding()
            .then(
                if (hiddenForDrag) {
                    Modifier
                } else {
                    Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss
                    )
                }
            )
            .padding(
                start = containerPaddingDp,
                end = containerPaddingDp,
                top = containerPaddingDp,
                bottom = if (isSelectionMode && !hiddenForDrag) 96.dp else 28.dp
            )
    ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.weight(0.55f))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    if (showHeaderIcon) {
                        Icon(
                            imageVector = CategoryIcons.iconFor(category),
                            contentDescription = category.name,
                            tint = AccentWhite,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                    }
                    Text(
                        text = category.name,
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontSize = 26.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .combinedClickable(
                                onClick = {},
                                onLongClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onLongClickTitle()
                                }
                            )
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    FolderAddAppsButton(onClick = onAddAppsToFolder)
                }

                // Immersive palm-reachable zone: apps anchor toward the bottom thumb reach area.
                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1.25f)
                        .fillMaxWidth()
                        .onGloballyPositioned { onCardBoundsChanged(it.boundsInRoot()) }
                ) {
                    val effectiveColumns = columns.coerceIn(2, 6)
                    val cellWidthDp = maxWidth / effectiveColumns
                    val overlayIconSize = minOf(
                        iconSize,
                        (cellWidthDp - 8.dp).coerceAtLeast(20.dp)
                    )
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 8.dp, bottom = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp, Alignment.Bottom)
                    ) {
                        items(apps.chunked(effectiveColumns)) { rowApps ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(gridSpacingDp)
                            ) {
                                for (i in 0 until effectiveColumns) {
                                    val app = rowApps.getOrNull(i)
                                    if (app != null) {
                                        val isSelected = app.packageName in selectedPackages
                                        AppDrawerGestureContainer(
                                            app = app,
                                            isSelectionMode = isSelectionMode,
                                            modifier = Modifier.weight(1f),
                                            onTapApp = onTapApp,
                                            onSelectApp = onSelectApp,
                                            onDragStart = onDragStart,
                                            onDragMove = onDragMove,
                                            onDragEnd = onDragEnd
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 6.dp, horizontal = 4.dp)
                                                    .semantics { contentDescription = app.label },
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                if (minimalMode) {
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .height(48.dp),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            text = app.label,
                                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                                fontSize = 14.sp,
                                                                fontWeight = FontWeight.Medium
                                                            ),
                                                            color = TextPrimary,
                                                            maxLines = 2,
                                                            overflow = TextOverflow.Ellipsis,
                                                            textAlign = TextAlign.Center
                                                        )
                                                        if (isSelected) {
                                                            SelectionCheckBadge(modifier = Modifier.align(Alignment.TopEnd))
                                                        }
                                                    }
                                                } else {
                                                    Box {
                                                        AppIconImage(
                                                            drawable = app.icon,
                                                            contentDescription = app.label,
                                                            size = overlayIconSize,
                                                            cacheKey = app.packageName
                                                        )
                                                        if (isSelected) {
                                                            SelectionCheckBadge(modifier = Modifier.align(Alignment.TopEnd))
                                                        }
                                                    }
                                                    Spacer(modifier = Modifier.height(iconLabelGapDp))
                                                    Text(
                                                        text = app.label,
                                                        style = MaterialTheme.typography.bodyMedium.copy(
                                                            fontSize = 14.sp,
                                                            fontWeight = FontWeight.Medium
                                                        ),
                                                        color = TextPrimary,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        textAlign = TextAlign.Center
                                                    )
                                                }
                                            }
                                        }
                                    } else {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

@Composable
private fun AppPopupMenuOverlay(
    popupState: AppPopupMenuState,
    rootOriginInRoot: Offset,
    rootSizePx: Offset,
    isPinned: Boolean,
    isInDock: Boolean = false,
    showDockOption: Boolean = true,
    isSelf: Boolean,
    canMoveFolder: Boolean,
    onDismiss: () -> Unit,
    onSelectMultiple: () -> Unit,
    onTogglePin: () -> Unit,
    onToggleDock: () -> Unit = {},
    onMoveFolder: () -> Unit,
    onHideApp: () -> Unit,
    onOpenAppInfo: () -> Unit,
    onUninstallApp: () -> Unit,
    clonedCount: Int = 0,
    onCloneApp: () -> Unit = {},
    onRemoveClone: () -> Unit = {}
) {
    val density = LocalDensity.current
    var measuredHeightPx by remember(popupState.app.packageName) { mutableStateOf(0f) }
    val cardWidthDp = 224.dp
    val cardWidthPx = with(density) { cardWidthDp.toPx() }
    val estHeightPx = if (measuredHeightPx > 0f) measuredHeightPx else with(density) { 256.dp.toPx() }
    val marginPx = with(density) { 14.dp.toPx() }
    val gapPx = with(density) { 10.dp.toPx() }
    val maxWidthPx = rootSizePx.x.coerceAtLeast(cardWidthPx + marginPx * 2f)
    val maxHeightPx = rootSizePx.y.coerceAtLeast(estHeightPx + marginPx * 2f)

    val relLeft = popupState.anchorInRoot.left - rootOriginInRoot.x
    val relRight = popupState.anchorInRoot.right - rootOriginInRoot.x
    val relCenterX = (relLeft + relRight) / 2f
    val relTop = popupState.anchorInRoot.top - rootOriginInRoot.y
    val relBottom = popupState.anchorInRoot.bottom - rootOriginInRoot.y

    val cardX = (relCenterX - cardWidthPx / 2f)
        .coerceIn(marginPx, (maxWidthPx - cardWidthPx - marginPx).coerceAtLeast(marginPx))
    val openAbove = relTop > estHeightPx + marginPx * 2f
    val cardY = if (openAbove) {
        (relTop - estHeightPx - gapPx).coerceAtLeast(marginPx)
    } else {
        (relBottom + gapPx).coerceAtMost((maxHeightPx - estHeightPx - marginPx).coerceAtLeast(marginPx))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = SurfaceDark.copy(alpha = 0.96f),
            border = BorderStroke(1.dp, AccentWhite.copy(alpha = 0.28f)),
            shadowElevation = 14.dp,
            modifier = Modifier
                .offset { IntOffset(cardX.roundToInt(), cardY.roundToInt()) }
                .width(cardWidthDp)
                .onGloballyPositioned { coords ->
                    val h = coords.size.height.toFloat()
                    if (h > 0f) measuredHeightPx = h
                }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        ) {
            Column(modifier = Modifier.padding(vertical = 8.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AppIconImage(
                        drawable = popupState.app.icon,
                        contentDescription = popupState.app.label,
                        size = 24.dp,
                        cacheKey = popupState.app.packageName
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = popupState.app.label,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }

                HorizontalDivider(color = HairlineBorder)
                Spacer(modifier = Modifier.height(4.dp))

                PopupMenuRow(
                    icon = Icons.Outlined.Check,
                    label = "Select",
                    onClick = onSelectMultiple
                )
                PopupMenuRow(
                    icon = Icons.Outlined.PushPin,
                    label = if (isPinned) "Remove from Home" else "Add to Home",
                    onClick = onTogglePin
                )
                if (showDockOption) {
                    PopupMenuRow(
                        icon = if (isInDock) Icons.Outlined.Close else Icons.Outlined.Add,
                        label = if (isInDock) "Remove from Dock" else "Add to Dock",
                        onClick = onToggleDock
                    )
                }
                if (canMoveFolder) {
                    PopupMenuRow(
                        icon = Icons.Outlined.FolderOpen,
                        label = "Move to category",
                        onClick = onMoveFolder
                    )
                }
                if (popupState.app.cloneIndex > 0) {
                    PopupMenuRow(
                        icon = Icons.Outlined.Close,
                        label = "Remove clone",
                        onClick = onRemoveClone
                    )
                } else if (!isSelf && !popupState.app.isWorkProfile && clonedCount < MAX_CLONES) {
                    PopupMenuRow(
                        icon = Icons.Outlined.Add,
                        label = "Clone app ($clonedCount/$MAX_CLONES)",
                        onClick = onCloneApp
                    )
                }
                if (!isSelf) {
                    PopupMenuRow(
                        icon = Icons.Outlined.VisibilityOff,
                        label = "Hide from drawer",
                        onClick = onHideApp
                    )
                    PopupMenuRow(
                        icon = Icons.Outlined.Info,
                        label = "App info",
                        onClick = onOpenAppInfo
                    )
                    if (!popupState.app.isSystemApp) {
                        PopupMenuRow(
                            icon = Icons.Outlined.DeleteOutline,
                            label = "Uninstall",
                            onClick = onUninstallApp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PopupMenuRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = TextSecondary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CreateDrawerFolderOrTabDialog(
    isTabMode: Boolean,
    availableApps: List<InstalledApp>,
    onDismiss: () -> Unit,
    onCreate: (String, Set<String>) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var folderName by remember { mutableStateOf("") }
    var searchQuery by remember { mutableStateOf("") }
    var selectedPackages by remember { mutableStateOf<Set<String>>(emptySet()) }

    val filteredApps = remember(availableApps, searchQuery) {
        val trimmed = searchQuery.trim()
        if (trimmed.isEmpty()) availableApps
        else availableApps.filter { it.label.contains(trimmed, ignoreCase = true) }
    }
    val canCreate = folderName.isNotBlank() && selectedPackages.isNotEmpty()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = PureBlack
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .systemBarsPadding()
                    .imePadding()
                    .padding(horizontal = 20.dp)
            ) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back",
                            tint = TextSecondary
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isTabMode) "Create New Tab" else "Create New Category",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isTabMode) {
                                "Name your tab and pick apps to include"
                            } else {
                                "Name your category and pick apps to include"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                    if (selectedPackages.isNotEmpty()) {
                        TextButton(onClick = { selectedPackages = emptySet() }) {
                            Text("Clear", color = TextSecondary)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceDark,
                    border = BorderStroke(1.dp, HairlineBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = folderName,
                            onValueChange = { folderName = it },
                            singleLine = true,
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.FolderOpen,
                                    contentDescription = null,
                                    tint = AccentWhite,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            placeholder = {
                                Text(
                                    text = if (isTabMode) "Tab name" else "Category name",
                                    color = TextMuted
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = PureBlack,
                                unfocusedContainerColor = PureBlack,
                                focusedBorderColor = AccentWhite,
                                unfocusedBorderColor = HairlineBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                cursorColor = AccentWhite
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            singleLine = true,
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Search,
                                    contentDescription = null,
                                    tint = TextMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(
                                            imageVector = Icons.Outlined.Close,
                                            contentDescription = "Clear search",
                                            tint = TextMuted,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            },
                            placeholder = { Text("Search apps to add...", color = TextMuted) },
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = PureBlack,
                                unfocusedContainerColor = PureBlack,
                                focusedBorderColor = AccentWhite,
                                unfocusedBorderColor = HairlineBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                cursorColor = AccentWhite
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "APPS (${filteredApps.size})",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextMuted
                    )
                    Text(
                        text = if (selectedPackages.isEmpty()) {
                            "Tap apps to select"
                        } else {
                            "${selectedPackages.size} selected"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selectedPackages.isNotEmpty()) AccentWhite else TextSecondary
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (filteredApps.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No matching apps",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(filteredApps.chunked(4)) { rowApps ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                for (i in 0 until 4) {
                                    val app = rowApps.getOrNull(i)
                                    if (app != null) {
                                        val isChecked = app.packageName in selectedPackages
                                        Surface(
                                            onClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                selectedPackages = if (isChecked) {
                                                    selectedPackages - app.packageName
                                                } else {
                                                    selectedPackages + app.packageName
                                                }
                                            },
                                            shape = RoundedCornerShape(14.dp),
                                            color = if (isChecked) SurfaceElevated else Color.Transparent,
                                            border = if (isChecked) {
                                                BorderStroke(1.5.dp, AccentWhite)
                                            } else {
                                                BorderStroke(1.dp, Color.Transparent)
                                            },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 10.dp, horizontal = 4.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Box {
                                                    AppIconImage(
                                                        drawable = app.icon,
                                                        contentDescription = app.label,
                                                        size = 44.dp,
                                                        cacheKey = app.packageName
                                                    )
                                                    if (isChecked) {
                                                        SelectionCheckBadge(
                                                            modifier = Modifier.align(Alignment.TopEnd)
                                                        )
                                                    }
                                                }
                                                Spacer(modifier = Modifier.height(6.dp))
                                                Text(
                                                    text = app.label,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = if (isChecked) TextPrimary else TextSecondary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    textAlign = TextAlign.Center
                                                )
                                            }
                                        }
                                    } else {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                        item {
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    enabled = canCreate,
                    onClick = { onCreate(folderName, selectedPackages) },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentWhite,
                        contentColor = PureBlack,
                        disabledContainerColor = SurfaceElevated,
                        disabledContentColor = TextMuted
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    val countSuffix = if (selectedPackages.isNotEmpty()) " (${selectedPackages.size})" else ""
                    Text(
                        text = if (isTabMode) "Create Tab$countSuffix" else "Create Category$countSuffix",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (canCreate) PureBlack else TextMuted
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }
}

@Composable
private fun CategoryBottomTabBar(
    groups: List<TabCategoryGroup>,
    selectedIndex: Int,
    railAlpha: Float,
    hoveredCategoryId: String?,
    onTabCoordsChanged: (String, LayoutCoordinates) -> Unit,
    onSelectIndex: (Int) -> Unit,
    onScrubIndex: (Int) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val touchTracker = LocalDrawerTouchTracker.current
    val scrollState = rememberScrollState()
    val itemBounds = remember { mutableStateMapOf<Int, Rect>() }
    var barOriginInRoot by remember { mutableStateOf(Offset.Zero) }
    val currentSelectedIndex by rememberUpdatedState(selectedIndex)
    val currentOnScrubIndex by rememberUpdatedState(onScrubIndex)

    LaunchedEffect(groups) {
        itemBounds.clear()
    }

    LaunchedEffect(selectedIndex, groups.size, scrollState.maxValue) {
        if (scrollState.maxValue > 0 && groups.size > 1) {
            val target = (scrollState.maxValue * selectedIndex.toFloat() / groups.lastIndex.toFloat())
                .roundToInt()
                .coerceIn(0, scrollState.maxValue)
            scrollState.animateScrollTo(target)
        }
    }

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = SurfaceDark.copy(alpha = railAlpha),
        border = BorderStroke(1.dp, HairlineBorder.copy(alpha = 0.65f)),
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .onGloballyPositioned { coords -> barOriginInRoot = coords.positionInRoot() }
        ) {
            val itemStepDp = 48.dp
            val minContentWidth = maxOf(maxWidth, itemStepDp * groups.size + 16.dp)
            Row(
                modifier = Modifier
                    .fillMaxHeight()
                    .horizontalScroll(scrollState)
                    .width(minContentWidth)
                    .pointerInput(groups.size) {
                        val touchSlop = viewConfiguration.touchSlop
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            var totalDx = 0f
                            var scrubbing = false
                            try {
                                while (true) {
                                    val event = awaitPointerEvent()
                                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                    if (!change.pressed) break
                                    totalDx += change.positionChange().x
                                    val barOverflowing = scrollState.maxValue > 0
                                    if (!scrubbing && !barOverflowing && abs(totalDx) > touchSlop) {
                                        scrubbing = true
                                        touchTracker?.isChildHoldingOrDragging = true
                                    }
                                    if (scrubbing) {
                                        change.consume()
                                        val pointerRootX = barOriginInRoot.x + change.position.x
                                        val targetIdx = itemBounds.entries
                                            .minByOrNull { (_, rect) ->
                                                when {
                                                    pointerRootX < rect.left -> rect.left - pointerRootX
                                                    pointerRootX > rect.right -> pointerRootX - rect.right
                                                    else -> 0f
                                                }
                                            }?.key
                                        if (targetIdx != null && targetIdx != currentSelectedIndex) {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            currentOnScrubIndex(targetIdx)
                                        }
                                    }
                                }
                            } finally {
                                touchTracker?.isChildHoldingOrDragging = false
                            }
                        }
                    }
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = if (scrollState.maxValue == 0) {
                    Arrangement.SpaceEvenly
                } else {
                    Arrangement.spacedBy(8.dp)
                }
            ) {
                groups.forEachIndexed { idx, group ->
                    val isSelected = idx == selectedIndex
                    val isHovered = hoveredCategoryId == group.category.id
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = when {
                            isHovered -> AccentWhite.copy(alpha = 0.28f)
                            isSelected -> AccentWhite
                            else -> Color.Transparent
                        },
                        border = if (isHovered && !isSelected) {
                            BorderStroke(1.5.dp, AccentWhite)
                        } else {
                            null
                        },
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .onGloballyPositioned { coords ->
                                itemBounds[idx] = coords.boundsInRoot()
                                onTabCoordsChanged(group.category.id, coords)
                            }
                            .clickable(onClick = { onSelectIndex(idx) })
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = CategoryIcons.iconFor(group.category),
                                contentDescription = group.category.name,
                                tint = when {
                                    isSelected -> PureBlack
                                    isHovered -> AccentWhite
                                    else -> TextSecondary
                                },
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppGridRow(
    apps: List<InstalledApp>,
    columns: Int = 4,
    iconSize: Dp = 44.dp,
    rowHeight: Dp? = null,
    minimalMode: Boolean = false,
    colSpacingDp: Dp = 8.dp,
    selectedPackages: Set<String> = emptySet(),
    isSelectionMode: Boolean = false,
    onTapApp: (InstalledApp) -> Unit,
    onSelectApp: (InstalledApp) -> Unit,
    onDragStart: (InstalledApp, Offset) -> Unit = { _, _ -> },
    onDragMove: (Offset) -> Unit = {},
    onDragEnd: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (rowHeight != null) Modifier.height(rowHeight) else Modifier),
        horizontalArrangement = Arrangement.spacedBy(if (rowHeight != null) 0.dp else colSpacingDp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 0 until columns) {
            val app = apps.getOrNull(i)
            if (app != null) {
                val isSelected = app.packageName in selectedPackages
                AppDrawerGestureContainer(
                    app = app,
                    isSelectionMode = isSelectionMode,
                    modifier = Modifier
                        .weight(1f)
                        .then(if (rowHeight != null) Modifier.fillMaxHeight() else Modifier)
                        .semantics { contentDescription = app.label },
                    onTapApp = onTapApp,
                    onSelectApp = onSelectApp,
                    onDragStart = onDragStart,
                    onDragMove = onDragMove,
                    onDragEnd = onDragEnd
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (rowHeight != null) {
                                    Modifier
                                        .fillMaxHeight()
                                        .padding(horizontal = 2.dp)
                                } else {
                                    Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                                }
                            ),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (minimalMode) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .padding(horizontal = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = app.label,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                    color = TextPrimary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                                if (isSelected) {
                                    SelectionCheckBadge(modifier = Modifier.align(Alignment.TopEnd))
                                }
                            }
                        } else {
                            Box {
                                AppIconImage(
                                    drawable = app.icon,
                                    contentDescription = app.label,
                                    size = iconSize,
                                    cacheKey = app.packageName
                                )
                                if (isSelected) {
                                    SelectionCheckBadge(modifier = Modifier.align(Alignment.TopEnd))
                                }
                            }
                            Spacer(modifier = Modifier.height(if (rowHeight != null && rowHeight < 64.dp) 2.dp else 6.dp))
                            Text(
                                text = app.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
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
    title: String,
    categories: List<AppCategory>,
    currentCategoryId: String?,
    showLooseOption: Boolean,
    onDismiss: () -> Unit,
    onSelectCategory: (String) -> Unit,
    onMakeLoose: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDark,
        title = { Text(title) },
        text = {
            LazyColumn(
                modifier = Modifier.height(340.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (showLooseOption) {
                    item(key = "__loose__") {
                        Surface(
                            onClick = onMakeLoose,
                            shape = RoundedCornerShape(10.dp),
                            color = PureBlack,
                            border = BorderStroke(1.dp, AccentWhite.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Remove from category (Loose)",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = AccentWhite,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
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

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DrawerFolderStrip(
    folders: List<DrawerFolderItem>,
    onOpenFolder: (DrawerFolderItem) -> Unit,
    onLongPressFolder: (DrawerFolderItem) -> Unit
) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(folders, key = { it.id }) { folder ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = SurfaceDark.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, HairlineBorder),
                modifier = Modifier.combinedClickable(
                    onClick = { onOpenFolder(folder) },
                    onLongClick = { onLongPressFolder(folder) }
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.FolderOpen,
                        contentDescription = folder.name,
                        tint = AccentWhite,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${folder.name} (${folder.packages.size})",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextPrimary
                    )
                }
            }
        }
    }
}
