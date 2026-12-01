package com.minimal.launcher.ui

import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DragIndicator
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.minimal.launcher.data.GestureAction
import com.minimal.launcher.data.HomeAppPosition
import com.minimal.launcher.data.HomeWidgetItem
import com.minimal.launcher.data.InstalledApp
import com.minimal.launcher.ui.components.AppIconImage
import com.minimal.launcher.ui.components.LauncherWallpaper
import com.minimal.launcher.ui.components.WallpaperBackground
import com.minimal.launcher.ui.theme.AccentWhite
import com.minimal.launcher.ui.theme.HairlineBorder
import com.minimal.launcher.ui.theme.SurfaceDark
import com.minimal.launcher.ui.theme.TextMuted
import com.minimal.launcher.ui.theme.TextPrimary
import com.minimal.launcher.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    uiState: LauncherUiState,
    appWidgetHost: AppWidgetHost,
    onOpenDrawer: () -> Unit,
    onOpenSettings: () -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    onUnpinApp: (String) -> Unit,
    onOpenAppInfo: (String) -> Unit,
    onMoveHomeApp: (Int, Int) -> Unit,
    onMoveHomeAppToPage: (String, Int) -> Unit,
    onSetHomeAppPosition: (String, Float, Float) -> Unit = { _, _, _ -> },
    onToggleHomeFreeMode: (Boolean) -> Unit = {},
    onMoveWidgetToPage: (Int, Int) -> Unit,
    onAutoFillDock: () -> Unit,
    onAddWidgetForPage: (Int) -> Unit,
    onRemoveWidget: (Int) -> Unit,
    onAddPage: () -> Unit,
    onRemovePage: (Int) -> Unit,
    onDownloadUpdate: () -> Unit,
    onGesture: (GestureAction) -> Unit
) {
    var currentTimeMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var showHomeMenuSheet by remember { mutableStateOf(false) }
    var selectedHomeAppForMenu by remember { mutableStateOf<InstalledApp?>(null) }
    var selectedWidgetForMenu by remember { mutableStateOf<HomeWidgetItem?>(null) }
    var editingWidgets by remember { mutableStateOf(false) }
    var arrangingApps by remember { mutableStateOf(false) }
    var isDraggingHomeItem by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (true) {
            currentTimeMillis = System.currentTimeMillis()
            delay(15_000L)
        }
    }

    val timeText = remember(currentTimeMillis) {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(currentTimeMillis))
    }
    val dateText = remember(currentTimeMillis) {
        SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(Date(currentTimeMillis))
    }

    val wallpaper = remember(uiState.wallpaperId) {
        LauncherWallpaper.fromId(uiState.wallpaperId)
    }

    val mainApps = remember(uiState.pinnedApps, arrangingApps) {
        val list = uiState.pinnedApps.take(20)
        if (arrangingApps) list else list.sortedBy { it.label.lowercase() }
    }

    val pageCount = uiState.homePageCount.coerceAtLeast(1)
    val pagerState = rememberPagerState(pageCount = { pageCount })
    val scope = rememberCoroutineScope()

    // Two-finger pinch on Initial pass + single-finger gestures on Final pass so dragging/long-pressing
    // an icon or widget never conflicts with Home swipes or the empty-space menu.
    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(
                uiState.pinchInAction,
                uiState.pinchOutAction
            ) {
                val pinchThresholdPx = 48.dp.toPx()
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    var pinchTriggered = false
                    var initialPinchDist = -1f

                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        val pressedChanges = event.changes.filter { it.pressed }
                        if (pressedChanges.isEmpty()) break

                        if (pressedChanges.size >= 2 && !pinchTriggered) {
                            val p0 = pressedChanges[0].position
                            val p1 = pressedChanges[1].position
                            val dist = (p0 - p1).getDistance()
                            if (initialPinchDist < 0f) {
                                initialPinchDist = dist
                            } else {
                                val diff = dist - initialPinchDist
                                if (diff < -pinchThresholdPx && dist < initialPinchDist * 0.78f) {
                                    pinchTriggered = true
                                    if (uiState.pinchInAction == GestureAction.EDIT_HOME) {
                                        arrangingApps = true
                                        editingWidgets = true
                                    } else {
                                        onGesture(uiState.pinchInAction)
                                    }
                                } else if (diff > pinchThresholdPx && dist > initialPinchDist * 1.25f) {
                                    pinchTriggered = true
                                    if (uiState.pinchOutAction == GestureAction.EDIT_HOME) {
                                        arrangingApps = true
                                        editingWidgets = true
                                    } else {
                                        onGesture(uiState.pinchOutAction)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            .pointerInput(
                pageCount,
                arrangingApps,
                uiState.swipeUpAction,
                uiState.swipeDownAction,
                uiState.doubleTapAction
            ) {
                val thresholdPx = 68.dp.toPx()
                val tapSlopPx = 18.dp.toPx()
                var lastTapTime = 0L

                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Final)
                    if (isDraggingHomeItem) return@awaitEachGesture
                    val downTime = System.currentTimeMillis()
                    var totalDx = 0f
                    var totalDy = 0f
                    var swipeTriggered = false
                    var movedBeyondTap = false

                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Final)
                        val pressedChanges = event.changes.filter { it.pressed }
                        if (isDraggingHomeItem || pressedChanges.size >= 2) {
                            swipeTriggered = true
                            movedBeyondTap = true
                            if (pressedChanges.isEmpty()) break
                            continue
                        }

                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (change.isConsumed) {
                            swipeTriggered = true
                            movedBeyondTap = true
                        }
                        if (!change.pressed) {
                            val elapsed = System.currentTimeMillis() - downTime
                            if (!movedBeyondTap && !swipeTriggered && !isDraggingHomeItem && !change.isConsumed) {
                                if (elapsed >= 520L && !arrangingApps) {
                                    showHomeMenuSheet = true
                                } else if (elapsed < 300L) {
                                    val now = System.currentTimeMillis()
                                    if (now - lastTapTime < 280L) {
                                        lastTapTime = 0L
                                        onGesture(uiState.doubleTapAction)
                                    } else {
                                        lastTapTime = now
                                    }
                                }
                            }
                            break
                        }

                        val delta = change.positionChange()
                        totalDx += delta.x
                        totalDy += delta.y
                        if (abs(totalDx) > tapSlopPx || abs(totalDy) > tapSlopPx) {
                            movedBeyondTap = true
                        }

                        if (!swipeTriggered && !arrangingApps && !isDraggingHomeItem && !change.isConsumed && pressedChanges.size == 1) {
                            if (abs(totalDy) > thresholdPx && abs(totalDy) > abs(totalDx) * 1.15f) {
                                swipeTriggered = true
                                if (totalDy < 0f) {
                                    onGesture(uiState.swipeUpAction)
                                } else {
                                    onGesture(uiState.swipeDownAction)
                                }
                            }
                        }
                    }
                }
            }
    ) {
        WallpaperBackground(
            wallpaper = wallpaper,
            revision = uiState.wallpaperRevision
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            // Top bar: Clock/Date + Settings
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(
                        text = timeText,
                        style = MaterialTheme.typography.displayLarge
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = dateText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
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

            // Update available banner
            val availableUpdate = uiState.updateStatus as? UpdateUiStatus.Available
            if (availableUpdate != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    onClick = onDownloadUpdate,
                    shape = RoundedCornerShape(10.dp),
                    color = SurfaceDark.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, AccentWhite.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.SystemUpdate,
                            contentDescription = null,
                            tint = AccentWhite,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Update available: ${availableUpdate.version}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "Install",
                            style = MaterialTheme.typography.labelMedium,
                            color = AccentWhite
                        )
                    }
                }
            }

            if (uiState.uncategorizedApps.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    onClick = onOpenDrawer,
                    shape = RoundedCornerShape(10.dp),
                    color = SurfaceDark.copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, HairlineBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${uiState.uncategorizedApps.size} new app${if (uiState.uncategorizedApps.size == 1) "" else "s"}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "Organize",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                    }
                }
            }

            if (editingWidgets || arrangingApps) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    onClick = {
                        editingWidgets = false
                        arrangingApps = false
                    },
                    shape = RoundedCornerShape(10.dp),
                    color = SurfaceDark.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, AccentWhite.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = if (arrangingApps) "Drag apps to reorder · Tap when done" else "Editing widgets · Tap when done",
                        style = MaterialTheme.typography.labelMedium,
                        color = AccentWhite,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            // Multi-page Home content: Widgets and Home apps align to top, and any item can be dragged across pages.
            HorizontalPager(
                state = pagerState,
                userScrollEnabled = !arrangingApps && !editingWidgets && !isDraggingHomeItem,
                modifier = Modifier.weight(1f)
            ) { pageIndex ->
                val pageWidgets = uiState.homeWidgets.filter { it.pageIndex == pageIndex }
                val pageApps = remember(uiState.pinnedApps, uiState.homeAppPages, pageIndex, arrangingApps) {
                    val list = uiState.appsForHomePage(pageIndex).take(20)
                    if (arrangingApps) list else list.sortedBy { it.label.lowercase() }
                }
                val shouldShowApps = uiState.showHomeApps && pageApps.isNotEmpty()
                val homeIconSize = uiState.homeIconSizeDp.dp

                val widgetsBlock: @Composable () -> Unit = {
                    if (uiState.useHomeSubgrid) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pageWidgets.chunked(2).forEach { rowWidgets ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    for (i in 0 until 2) {
                                        val widget = rowWidgets.getOrNull(i)
                                        if (widget != null) {
                                            Box(modifier = Modifier.weight(1f)) {
                                                HomeWidgetCard(
                                                    widget = widget,
                                                    appWidgetHost = appWidgetHost,
                                                    editing = editingWidgets,
                                                    canMovePage = pageCount > 1,
                                                    onLongClick = { selectedWidgetForMenu = widget },
                                                    onDragActiveChange = { isDraggingHomeItem = it },
                                                    onMovePage = { delta ->
                                                        val target = (pageIndex + delta).coerceIn(0, pageCount - 1)
                                                        if (target != pageIndex) {
                                                            onMoveWidgetToPage(widget.appWidgetId, target)
                                                            scope.launch { pagerState.animateScrollToPage(target) }
                                                        }
                                                    },
                                                    onRemove = { onRemoveWidget(widget.appWidgetId) }
                                                )
                                            }
                                        } else {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            pageWidgets.forEach { widget ->
                                HomeWidgetCard(
                                    widget = widget,
                                    appWidgetHost = appWidgetHost,
                                    editing = editingWidgets,
                                    canMovePage = pageCount > 1,
                                    onLongClick = { selectedWidgetForMenu = widget },
                                    onDragActiveChange = { isDraggingHomeItem = it },
                                    onMovePage = { delta ->
                                        val target = (pageIndex + delta).coerceIn(0, pageCount - 1)
                                        if (target != pageIndex) {
                                            onMoveWidgetToPage(widget.appWidgetId, target)
                                            scope.launch { pagerState.animateScrollToPage(target) }
                                        }
                                    },
                                    onRemove = { onRemoveWidget(widget.appWidgetId) }
                                )
                            }
                        }
                    }
                }

                val appsBlock: @Composable () -> Unit = {
                    if (uiState.useHomeSubgrid) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pageApps.chunked(4).forEachIndexed { rowIdx, rowApps ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    for (colIdx in 0 until 4) {
                                        val app = rowApps.getOrNull(colIdx)
                                        val flatIdx = rowIdx * 4 + colIdx
                                        if (app != null) {
                                            DraggableHomeGridItem(
                                                app = app,
                                                showIcon = uiState.showAppIcons,
                                                iconSize = homeIconSize,
                                                arranging = arrangingApps,
                                                onClick = { onLaunchApp(app) },
                                                onLongClick = { selectedHomeAppForMenu = app },
                                                onDragActiveChange = { isDraggingHomeItem = it },
                                                onMoveStep = { delta ->
                                                    val globalIdx = uiState.pinnedPackages.indexOf(app.packageName)
                                                    val target = (globalIdx + delta).coerceIn(0, uiState.pinnedPackages.lastIndex)
                                                    if (globalIdx >= 0 && target != globalIdx) {
                                                        onMoveHomeApp(globalIdx, target)
                                                    }
                                                },
                                                onMovePage = { delta ->
                                                    val target = (pageIndex + delta).coerceIn(0, pageCount - 1)
                                                    if (target != pageIndex) {
                                                        onMoveHomeAppToPage(app.packageName, target)
                                                        scope.launch { pagerState.animateScrollToPage(target) }
                                                    }
                                                },
                                                canMovePage = pageCount > 1,
                                                modifier = Modifier.weight(1f)
                                            )
                                        } else {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            pageApps.chunked(2).forEachIndexed { rowIdx, rowApps ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    for (colIdx in 0 until 2) {
                                        val app = rowApps.getOrNull(colIdx)
                                        val flatIdx = rowIdx * 2 + colIdx
                                        if (app != null) {
                                            DraggableHomeListItem(
                                                app = app,
                                                showIcon = uiState.showAppIcons,
                                                iconSize = homeIconSize,
                                                arranging = arrangingApps,
                                                onClick = { onLaunchApp(app) },
                                                onLongClick = { selectedHomeAppForMenu = app },
                                                onDragActiveChange = { isDraggingHomeItem = it },
                                                onMoveStep = { delta ->
                                                    val globalIdx = uiState.pinnedPackages.indexOf(app.packageName)
                                                    val target = (globalIdx + delta).coerceIn(0, uiState.pinnedPackages.lastIndex)
                                                    if (globalIdx >= 0 && target != globalIdx) {
                                                        onMoveHomeApp(globalIdx, target)
                                                    }
                                                },
                                                onMovePage = { delta ->
                                                    val target = (pageIndex + delta).coerceIn(0, pageCount - 1)
                                                    if (target != pageIndex) {
                                                        onMoveHomeAppToPage(app.packageName, target)
                                                        scope.launch { pagerState.animateScrollToPage(target) }
                                                    }
                                                },
                                                canMovePage = pageCount > 1,
                                                modifier = Modifier.weight(1f)
                                            )
                                        } else {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (uiState.homeFreeMode) {
                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val density = androidx.compose.ui.platform.LocalDensity.current
                        val maxWidthPx = with(density) { maxWidth.toPx() }
                        val maxHeightPx = with(density) { maxHeight.toPx() }
                        val itemWidthDp = (homeIconSize + 36.dp).coerceAtLeast(72.dp)
                        val itemHeightDp = (homeIconSize + 38.dp).coerceAtLeast(74.dp)
                        val itemWidthPx = with(density) { itemWidthDp.toPx() }
                        val itemHeightPx = with(density) { itemHeightDp.toPx() }

                        if (pageWidgets.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .align(Alignment.TopCenter)
                                    .padding(top = 8.dp)
                            ) {
                                widgetsBlock()
                            }
                        }

                        if (shouldShowApps) {
                            pageApps.forEachIndexed { idx, app ->
                                val savedPos = uiState.homeAppPositions[app.packageName]
                                    ?: HomeAppPosition(
                                        xFraction = ((idx % 4) / 3f).coerceIn(0f, 1f),
                                        yFraction = ((idx / 4) * 0.22f + 0.04f).coerceIn(0f, 1f)
                                    )
                                FreeHomeAppItem(
                                    app = app,
                                    showIcon = uiState.showAppIcons,
                                    iconSize = homeIconSize,
                                    itemWidth = itemWidthDp,
                                    xFraction = savedPos.xFraction,
                                    yFraction = savedPos.yFraction,
                                    maxWidthPx = maxWidthPx,
                                    maxHeightPx = maxHeightPx,
                                    itemWidthPx = itemWidthPx,
                                    itemHeightPx = itemHeightPx,
                                    arranging = arrangingApps,
                                    canMovePage = pageCount > 1,
                                    onClick = { onLaunchApp(app) },
                                    onLongClick = { selectedHomeAppForMenu = app },
                                    onDragActiveChange = { isDraggingHomeItem = it },
                                    onSavePosition = { xf, yf ->
                                        onSetHomeAppPosition(app.packageName, xf, yf)
                                    },
                                    onMovePage = { delta, clampedXFraction, clampedYFraction ->
                                        val target = (pageIndex + delta).coerceIn(0, pageCount - 1)
                                        if (target != pageIndex) {
                                            onSetHomeAppPosition(app.packageName, clampedXFraction, clampedYFraction)
                                            onMoveHomeAppToPage(app.packageName, target)
                                            scope.launch { pagerState.animateScrollToPage(target) }
                                        }
                                    }
                                )
                            }
                        } else if (pageIndex > 0 && pageWidgets.isEmpty()) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Long-press anywhere to add widgets",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextMuted
                                )
                            }
                        }
                    }
                } else if (uiState.allowHomeOverlap) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        if (pageWidgets.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .align(Alignment.TopCenter)
                                    .padding(top = 8.dp)
                            ) {
                                widgetsBlock()
                            }
                        }
                        if (shouldShowApps) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .align(Alignment.TopCenter)
                                    .padding(top = 8.dp)
                            ) {
                                appsBlock()
                            }
                        } else if (pageIndex > 0 && pageWidgets.isEmpty()) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Long-press anywhere to add widgets",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextMuted
                                )
                            }
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState(), enabled = !arrangingApps)
                    ) {
                        // Widgets stay top-anchored
                        if (pageWidgets.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            widgetsBlock()
                        }

                        if (shouldShowApps) {
                            Spacer(modifier = Modifier.height(14.dp))
                            appsBlock()
                        } else if (pageIndex > 0 && pageWidgets.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Long-press anywhere to add widgets",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextMuted
                                )
                            }
                        }
                    }
                }
            }

            if (pageCount > 1) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(pageCount) { idx ->
                        val active = pagerState.currentPage == idx
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .size(if (active) 7.dp else 5.dp)
                                .clip(CircleShape)
                                .background(if (active) AccentWhite else TextMuted.copy(alpha = 0.5f))
                        )
                    }
                }
            }

            // Bottom Dock (5 common apps, replaces "App Drawer" wording)
            if (uiState.showDock) {
                Spacer(modifier = Modifier.height(12.dp))
                val dockApps = uiState.dockApps
                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, HairlineBorder.copy(alpha = 0.8f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (dockApps.isEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onAutoFillDock)
                                .padding(horizontal = 20.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Add,
                                contentDescription = "Add dock apps",
                                tint = TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Add 5 common apps to Dock",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary
                            )
                        }
                    } else {
                        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                            val maxDockIconDp = ((maxWidth.value - 72f) / 5f).coerceIn(25f, 52f)
                            val clampedDockSize = uiState.dockIconSizeDp.toFloat().coerceIn(25f, maxDockIconDp).dp
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                dockApps.forEach { app ->
                                    Box(
                                        modifier = Modifier
                                            .clickable { onLaunchApp(app) }
                                            .padding(4.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        AppIconImage(
                                            drawable = app.icon,
                                            contentDescription = app.label,
                                            size = clampedDockSize,
                                            cacheKey = app.packageName
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showHomeMenuSheet) {
        ModalBottomSheet(
            onDismissRequest = { showHomeMenuSheet = false },
            containerColor = SurfaceDark
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "Home Screen",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = HairlineBorder)
                Spacer(modifier = Modifier.height(8.dp))

                HomeMenuRow(
                    icon = Icons.Outlined.Widgets,
                    label = "Add widget to this page",
                    onClick = {
                        showHomeMenuSheet = false
                        onAddWidgetForPage(pagerState.currentPage)
                    }
                )
                if (mainApps.isNotEmpty()) {
                    HomeMenuRow(
                        icon = Icons.Outlined.DragIndicator,
                        label = if (arrangingApps) "Finish arranging Home apps" else "Drag & drop Home apps",
                        onClick = {
                            arrangingApps = !arrangingApps
                            showHomeMenuSheet = false
                        }
                    )
                }
                if (uiState.homeWidgets.any { it.pageIndex == pagerState.currentPage }) {
                    HomeMenuRow(
                        icon = Icons.Outlined.DeleteOutline,
                        label = if (editingWidgets) "Finish removing widgets" else "Remove widgets on this page",
                        onClick = {
                            editingWidgets = !editingWidgets
                            showHomeMenuSheet = false
                        }
                    )
                }
                HomeMenuRow(
                    icon = Icons.Outlined.DragIndicator,
                    label = "Free placement mode: ${if (uiState.homeFreeMode) "On" else "Off"}",
                    onClick = {
                        onToggleHomeFreeMode(!uiState.homeFreeMode)
                        showHomeMenuSheet = false
                    }
                )
                HomeMenuRow(
                    icon = Icons.Outlined.Add,
                    label = "Add Home page",
                    onClick = {
                        showHomeMenuSheet = false
                        onAddPage()
                        scope.launch {
                            pagerState.animateScrollToPage(pageCount)
                        }
                    }
                )
                if (pageCount > 1 && pagerState.currentPage > 0) {
                    HomeMenuRow(
                        icon = Icons.Outlined.Close,
                        label = "Remove this page",
                        onClick = {
                            val pageToRemove = pagerState.currentPage
                            showHomeMenuSheet = false
                            onRemovePage(pageToRemove)
                        }
                    )
                }
                HomeMenuRow(
                    icon = Icons.Outlined.Wallpaper,
                    label = "Wallpaper & display settings",
                    onClick = {
                        showHomeMenuSheet = false
                        onOpenSettings()
                    }
                )
                HomeMenuRow(
                    icon = Icons.Outlined.Settings,
                    label = "Launcher Settings",
                    onClick = {
                        showHomeMenuSheet = false
                        onOpenSettings()
                    }
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    selectedHomeAppForMenu?.let { app ->
        ModalBottomSheet(
            onDismissRequest = { selectedHomeAppForMenu = null },
            containerColor = SurfaceDark
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AppIconImage(
                        drawable = app.icon,
                        contentDescription = app.label,
                        size = 34.dp,
                        cacheKey = app.packageName
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(text = app.label, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                }
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = HairlineBorder)
                Spacer(modifier = Modifier.height(8.dp))

                HomeMenuRow(
                    icon = Icons.Outlined.DragIndicator,
                    label = "Arrange Home apps (drag & drop)",
                    onClick = {
                        selectedHomeAppForMenu = null
                        arrangingApps = true
                    }
                )
                if (pageCount > 1) {
                    val currentPage = pagerState.currentPage
                    val targetPage = if (currentPage + 1 < pageCount) currentPage + 1 else currentPage - 1
                    HomeMenuRow(
                        icon = Icons.Outlined.Add,
                        label = "Move to Page ${targetPage + 1}",
                        onClick = {
                            selectedHomeAppForMenu = null
                            onMoveHomeAppToPage(app.packageName, targetPage)
                            scope.launch { pagerState.animateScrollToPage(targetPage) }
                        }
                    )
                }
                HomeMenuRow(
                    icon = Icons.Outlined.DeleteOutline,
                    label = "Remove from Home screen",
                    onClick = {
                        selectedHomeAppForMenu = null
                        onUnpinApp(app.packageName)
                    }
                )
                HomeMenuRow(
                    icon = Icons.Outlined.Widgets,
                    label = "Edit Home page (widgets & pages)",
                    onClick = {
                        selectedHomeAppForMenu = null
                        showHomeMenuSheet = true
                    }
                )
                HomeMenuRow(
                    icon = Icons.Outlined.Settings,
                    label = "App info",
                    onClick = {
                        selectedHomeAppForMenu = null
                        onOpenAppInfo(app.packageName)
                    }
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    selectedWidgetForMenu?.let { widget ->
        ModalBottomSheet(
            onDismissRequest = { selectedWidgetForMenu = null },
            containerColor = SurfaceDark
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "Widget Options",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = HairlineBorder)
                Spacer(modifier = Modifier.height(8.dp))

                if (pageCount > 1) {
                    val currentPage = pagerState.currentPage
                    val targetPage = if (currentPage + 1 < pageCount) currentPage + 1 else currentPage - 1
                    HomeMenuRow(
                        icon = Icons.Outlined.Add,
                        label = "Move widget to Page ${targetPage + 1}",
                        onClick = {
                            selectedWidgetForMenu = null
                            onMoveWidgetToPage(widget.appWidgetId, targetPage)
                            scope.launch { pagerState.animateScrollToPage(targetPage) }
                        }
                    )
                }
                HomeMenuRow(
                    icon = Icons.Outlined.DeleteOutline,
                    label = "Remove widget",
                    onClick = {
                        selectedWidgetForMenu = null
                        onRemoveWidget(widget.appWidgetId)
                    }
                )
                HomeMenuRow(
                    icon = Icons.Outlined.Widgets,
                    label = "Edit Home page (add widget / page)",
                    onClick = {
                        selectedWidgetForMenu = null
                        showHomeMenuSheet = true
                    }
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

private suspend fun PointerInputScope.detectTapLongPressOrDrag(
    pass: PointerEventPass = PointerEventPass.Main,
    onTap: (() -> Unit)? = null,
    onLongPressArmed: () -> Unit = {},
    onLongPressRelease: () -> Unit,
    onDragStart: () -> Unit = {},
    onDrag: (dx: Float, dy: Float) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit = onDragEnd
) {
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false, pass = pass)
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
                val timed = withTimeoutOrNull(remaining) { awaitPointerEvent(pass) }
                if (timed == null) {
                    longPressArmed = true
                    onLongPressArmed()
                    continue
                }
                timed
            } else {
                awaitPointerEvent(pass)
            }

            val change = event.changes.firstOrNull { it.id == down.id }
            if (change == null || !change.pressed) {
                if (dragging) {
                    onDragEnd()
                } else if (longPressArmed) {
                    onLongPressRelease()
                } else if (!movedBeforeLongPress) {
                    onTap?.invoke()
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
                    onDragStart()
                    change.consume()
                    onDrag(delta.x, delta.y)
                }
            } else {
                change.consume()
                onDrag(delta.x, delta.y)
            }
        }
    }
}

@Composable
private fun FreeHomeAppItem(
    app: InstalledApp,
    showIcon: Boolean,
    iconSize: androidx.compose.ui.unit.Dp,
    itemWidth: androidx.compose.ui.unit.Dp,
    xFraction: Float,
    yFraction: Float,
    maxWidthPx: Float,
    maxHeightPx: Float,
    itemWidthPx: Float,
    itemHeightPx: Float,
    arranging: Boolean,
    canMovePage: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onDragActiveChange: (Boolean) -> Unit,
    onSavePosition: (Float, Float) -> Unit,
    onMovePage: (Int, Float, Float) -> Unit
) {
    val availableW = (maxWidthPx - itemWidthPx).coerceAtLeast(1f)
    val availableH = (maxHeightPx - itemHeightPx).coerceAtLeast(1f)
    val baseX = (xFraction * availableW).coerceIn(0f, availableW)
    val baseY = (yFraction * availableH).coerceIn(0f, availableH)

    var dragX by remember(app.packageName, xFraction) { mutableFloatStateOf(0f) }
    var dragY by remember(app.packageName, yFraction) { mutableFloatStateOf(0f) }
    val haptic = LocalHapticFeedback.current

    val finishFreeDrag = {
        val nextX = baseX + dragX
        val nextY = baseY + dragY
        val newYf = (nextY / availableH).coerceIn(0f, 1f)
        if (canMovePage && nextX < -itemWidthPx * 0.35f) {
            onMovePage(-1, 0.9f, newYf)
        } else if (canMovePage && nextX > maxWidthPx - itemWidthPx * 0.65f) {
            onMovePage(1, 0.1f, newYf)
        } else {
            val newXf = (nextX / availableW).coerceIn(0f, 1f)
            onSavePosition(newXf, newYf)
        }
        dragX = 0f
        dragY = 0f
    }

    Column(
        modifier = Modifier
            .width(itemWidth)
            .offset {
                IntOffset(
                    (baseX + dragX).roundToInt(),
                    (baseY + dragY).roundToInt()
                )
            }
            .then(
                if (arranging) {
                    Modifier.pointerInput(app.packageName, baseX, baseY, canMovePage) {
                        detectDragGestures(
                            onDragStart = { onDragActiveChange(true) },
                            onDragEnd = {
                                onDragActiveChange(false)
                                finishFreeDrag()
                            },
                            onDragCancel = {
                                onDragActiveChange(false)
                                dragX = 0f
                                dragY = 0f
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                dragX += dragAmount.x
                                dragY += dragAmount.y
                            }
                        )
                    }
                } else {
                    Modifier.pointerInput(app.packageName, baseX, baseY, canMovePage) {
                        detectTapLongPressOrDrag(
                            onTap = onClick,
                            onLongPressArmed = {
                                onDragActiveChange(true)
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            },
                            onLongPressRelease = {
                                onDragActiveChange(false)
                                onLongClick()
                            },
                            onDrag = { dx, dy ->
                                dragX += dx
                                dragY += dy
                            },
                            onDragEnd = {
                                onDragActiveChange(false)
                                finishFreeDrag()
                            },
                            onDragCancel = {
                                onDragActiveChange(false)
                                dragX = 0f
                                dragY = 0f
                            }
                        )
                    }
                }
            )
            .padding(vertical = 6.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (showIcon) {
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
}

@Composable
private fun DraggableHomeListItem(
    app: InstalledApp,
    showIcon: Boolean,
    iconSize: androidx.compose.ui.unit.Dp,
    arranging: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onDragActiveChange: (Boolean) -> Unit = {},
    onMoveStep: (Int) -> Unit,
    onMovePage: (Int) -> Unit,
    canMovePage: Boolean,
    modifier: Modifier = Modifier
) {
    var dragX by remember { mutableFloatStateOf(0f) }
    var dragY by remember { mutableFloatStateOf(0f) }
    val haptic = LocalHapticFeedback.current

    val finishDrag = {
        if (canMovePage && abs(dragX) > 150f) {
            onMovePage(if (dragX > 0) 1 else -1)
        } else if (abs(dragY) > 48f) {
            onMoveStep(if (dragY > 0) 2 else -2)
        } else if (abs(dragX) > 48f) {
            onMoveStep(if (dragX > 0) 1 else -1)
        }
        dragX = 0f
        dragY = 0f
    }

    Row(
        modifier = modifier
            .offset { IntOffset(dragX.roundToInt(), dragY.roundToInt()) }
            .then(
                if (arranging) {
                    Modifier.pointerInput(app.packageName, canMovePage) {
                        detectDragGestures(
                            onDragEnd = finishDrag,
                            onDragCancel = {
                                dragX = 0f
                                dragY = 0f
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                dragX += dragAmount.x
                                dragY += dragAmount.y
                            }
                        )
                    }
                } else {
                    Modifier.pointerInput(app.packageName, canMovePage) {
                        detectTapLongPressOrDrag(
                            onTap = onClick,
                            onLongPressArmed = {
                                onDragActiveChange(true)
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            },
                            onLongPressRelease = {
                                onDragActiveChange(false)
                                onLongClick()
                            },
                            onDrag = { dx, dy ->
                                dragX += dx
                                dragY += dy
                            },
                            onDragEnd = {
                                onDragActiveChange(false)
                                finishDrag()
                            },
                            onDragCancel = {
                                onDragActiveChange(false)
                                dragX = 0f
                                dragY = 0f
                            }
                        )
                    }
                }
            )
            .padding(vertical = 10.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (arranging) {
            Icon(
                imageVector = Icons.Outlined.DragIndicator,
                contentDescription = "Drag",
                tint = TextSecondary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
        }
        if (showIcon) {
            AppIconImage(
                drawable = app.icon,
                contentDescription = app.label,
                size = iconSize,
                cacheKey = app.packageName
            )
            Spacer(modifier = Modifier.width(12.dp))
        }
        Text(
            text = app.label,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Normal,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun DraggableHomeGridItem(
    app: InstalledApp,
    showIcon: Boolean,
    iconSize: androidx.compose.ui.unit.Dp,
    arranging: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onDragActiveChange: (Boolean) -> Unit = {},
    onMoveStep: (Int) -> Unit,
    onMovePage: (Int) -> Unit,
    canMovePage: Boolean,
    modifier: Modifier = Modifier
) {
    var dragX by remember { mutableFloatStateOf(0f) }
    var dragY by remember { mutableFloatStateOf(0f) }
    val haptic = LocalHapticFeedback.current

    val finishDrag = {
        if (canMovePage && abs(dragX) > 150f) {
            onMovePage(if (dragX > 0) 1 else -1)
        } else if (abs(dragY) > 48f) {
            onMoveStep(if (dragY > 0) 4 else -4)
        } else if (abs(dragX) > 48f) {
            onMoveStep(if (dragX > 0) 1 else -1)
        }
        dragX = 0f
        dragY = 0f
    }

    Column(
        modifier = modifier
            .offset { IntOffset(dragX.roundToInt(), dragY.roundToInt()) }
            .then(
                if (arranging) {
                    Modifier.pointerInput(app.packageName, canMovePage) {
                        detectDragGestures(
                            onDragEnd = finishDrag,
                            onDragCancel = {
                                dragX = 0f
                                dragY = 0f
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                dragX += dragAmount.x
                                dragY += dragAmount.y
                            }
                        )
                    }
                } else {
                    Modifier.pointerInput(app.packageName, canMovePage) {
                        detectTapLongPressOrDrag(
                            onTap = onClick,
                            onLongPressArmed = {
                                onDragActiveChange(true)
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            },
                            onLongPressRelease = {
                                onDragActiveChange(false)
                                onLongClick()
                            },
                            onDrag = { dx, dy ->
                                dragX += dx
                                dragY += dy
                            },
                            onDragEnd = {
                                onDragActiveChange(false)
                                finishDrag()
                            },
                            onDragCancel = {
                                onDragActiveChange(false)
                                dragX = 0f
                                dragY = 0f
                            }
                        )
                    }
                }
            )
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (showIcon) {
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
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HomeWidgetCard(
    widget: HomeWidgetItem,
    appWidgetHost: AppWidgetHost,
    editing: Boolean,
    canMovePage: Boolean = false,
    onLongClick: () -> Unit = {},
    onDragActiveChange: (Boolean) -> Unit = {},
    onMovePage: (Int) -> Unit = {},
    onRemove: () -> Unit
) {
    val context = LocalContext.current
    val providerInfo = remember(widget.appWidgetId) {
        AppWidgetManager.getInstance(context).getAppWidgetInfo(widget.appWidgetId)
    }
    if (providerInfo == null) return

    val minHeightDp = remember(providerInfo) {
        providerInfo.minHeight.coerceIn(72, 260).dp
    }
    var dragX by remember { mutableFloatStateOf(0f) }
    val haptic = LocalHapticFeedback.current

    val finishWidgetDrag = {
        if (canMovePage && abs(dragX) > 130f) {
            onMovePage(if (dragX > 0) 1 else -1)
        }
        dragX = 0f
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .offset { IntOffset(dragX.roundToInt(), 0) }
            .pointerInput(widget.appWidgetId, canMovePage) {
                detectTapLongPressOrDrag(
                    pass = PointerEventPass.Initial,
                    onTap = null,
                    onLongPressArmed = {
                        onDragActiveChange(true)
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    },
                    onLongPressRelease = {
                        onDragActiveChange(false)
                        onLongClick()
                    },
                    onDrag = { dx, _ -> dragX += dx },
                    onDragEnd = {
                        onDragActiveChange(false)
                        finishWidgetDrag()
                    },
                    onDragCancel = {
                        onDragActiveChange(false)
                        dragX = 0f
                    }
                )
            }
            .then(
                if (editing && canMovePage) {
                    Modifier.pointerInput(widget.appWidgetId, editing) {
                        detectDragGestures(
                            onDragEnd = finishWidgetDrag,
                            onDragCancel = { dragX = 0f },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                dragX += dragAmount.x
                            }
                        )
                    }
                } else {
                    Modifier
                }
            )
    ) {
        AndroidView(
            factory = { ctx ->
                appWidgetHost.createView(ctx, widget.appWidgetId, providerInfo).apply {
                    setAppWidget(widget.appWidgetId, providerInfo)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(minHeightDp)
        )

        if (editing) {
            Surface(
                onClick = onRemove,
                shape = CircleShape,
                color = SurfaceDark,
                border = BorderStroke(1.dp, AccentWhite),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = "Remove widget",
                    tint = AccentWhite,
                    modifier = Modifier
                        .padding(6.dp)
                        .size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun HomeMenuRow(
    icon: ImageVector,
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
