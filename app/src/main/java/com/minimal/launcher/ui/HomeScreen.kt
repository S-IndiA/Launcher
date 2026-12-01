package com.minimal.launcher.ui

import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetManager
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DragIndicator
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material.icons.outlined.Widgets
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.minimal.launcher.data.GestureAction
import com.minimal.launcher.data.HomeAppPosition
import com.minimal.launcher.data.HomeFolderItem
import com.minimal.launcher.data.HomeWidgetItem
import com.minimal.launcher.data.InstalledApp
import com.minimal.launcher.ui.components.AppIconImage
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt

private const val HOME_GRID_COLS = 4
private const val HOME_GRID_ROWS = 5

private fun gridColToFraction(col: Int): Float =
    col.coerceIn(0, HOME_GRID_COLS - 1) / (HOME_GRID_COLS - 1).toFloat()

private fun gridRowToFraction(row: Int): Float =
    row.coerceIn(0, HOME_GRID_ROWS - 1) / (HOME_GRID_ROWS - 1).toFloat()

private fun fractionToGridCol(xf: Float): Int =
    (xf.coerceIn(0f, 1f) * (HOME_GRID_COLS - 1)).roundToInt().coerceIn(0, HOME_GRID_COLS - 1)

private fun fractionToGridRow(yf: Float): Int =
    (yf.coerceIn(0f, 1f) * (HOME_GRID_ROWS - 1)).roundToInt().coerceIn(0, HOME_GRID_ROWS - 1)

private data class HomeGridDragState(
    val leadApp: InstalledApp?,
    val folderItem: HomeFolderItem? = null,
    val fromFolderId: String? = null,
    val packagesToMove: Set<String> = emptySet(),
    val sourceCol: Int,
    val sourceRow: Int,
    val sourcePage: Int,
    val startInRoot: Offset,
    val pointerInRoot: Offset
)

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    uiState: LauncherUiState,
    appWidgetHost: AppWidgetHost,
    onOpenDrawer: () -> Unit,
    onOpenSettings: () -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    onUnpinApp: (String) -> Unit,
    onUnpinApps: (Set<String>) -> Unit = {},
    onOpenAppInfo: (String) -> Unit,
    onMoveHomeApp: (Int, Int) -> Unit,
    onMoveHomeAppToPage: (String, Int) -> Unit,
    onSetHomeAppPosition: (String, Float, Float) -> Unit = { _, _, _ -> },
    onToggleHomeFreeMode: (Boolean) -> Unit = {},
    onCreateHomeFolder: (String, Int, Set<String>, Float, Float) -> Unit = { _, _, _, _, _ -> },
    onMoveAppsToHomeFolder: (Set<String>, String) -> Unit = { _, _ -> },
    onRemoveAppFromHomeFolder: (String, String, Int, Float, Float) -> Unit = { _, _, _, _, _ -> },
    onMoveHomeFolderPosition: (String, Int, Float, Float) -> Unit = { _, _, _, _ -> },
    onRenameHomeFolder: (String, String) -> Unit = { _, _ -> },
    onDeleteHomeFolder: (String) -> Unit = {},
    onToggleDockApp: (String) -> Unit = {},
    onToggleShowDock: (Boolean) -> Unit = {},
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

    var selectedHomePackages by remember { mutableStateOf<Set<String>>(emptySet()) }
    var openedHomeFolderId by remember { mutableStateOf<String?>(null) }
    var selectedHomeFolderForMenu by remember { mutableStateOf<HomeFolderItem?>(null) }
    var homeFolderToRename by remember { mutableStateOf<HomeFolderItem?>(null) }
    var packagesPendingCreateHomeFolder by remember { mutableStateOf<Set<String>?>(null) }
    var createHomeFolderTargetCell by remember { mutableStateOf<Triple<Int, Int, Int>?>(null) }
    var packagesPendingMoveHomeFolder by remember { mutableStateOf<Set<String>?>(null) }

    var activeHomeDrag by remember { mutableStateOf<HomeGridDragState?>(null) }
    var rootOriginInRoot by remember { mutableStateOf(Offset.Zero) }
    var gridBoundsInRoot by remember { mutableStateOf<Rect?>(null) }
    val homeFolderBounds = remember { mutableStateMapOf<String, Rect>() }
    var openHomeFolderCardBounds by remember { mutableStateOf<Rect?>(null) }
    var createHomeFolderDropBounds by remember { mutableStateOf<Rect?>(null) }
    var removeHomeDropBounds by remember { mutableStateOf<Rect?>(null) }
    var dockDropBounds by remember { mutableStateOf<Rect?>(null) }

    val openedHomeFolder = uiState.homeFolders.firstOrNull { it.id == openedHomeFolderId }
    val isHomeSelectionMode = selectedHomePackages.isNotEmpty()
    val isHidingOpenFolderForDrag = openedHomeFolder != null && activeHomeDrag?.let { drag ->
        val cardBounds = openHomeFolderCardBounds
        val movedOutside = cardBounds != null && !cardBounds.contains(drag.pointerInRoot)
        val movedFar = (drag.pointerInRoot - drag.startInRoot).getDistance() > 90f
        movedOutside || movedFar
    } == true

    BackHandler(enabled = openedHomeFolder != null || isHomeSelectionMode || editingWidgets || arrangingApps) {
        when {
            openedHomeFolder != null -> openedHomeFolderId = null
            isHomeSelectionMode -> selectedHomePackages = emptySet()
            else -> {
                editingWidgets = false
                arrangingApps = false
            }
        }
    }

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

    val hoveredHomeFolderId: String? = activeHomeDrag?.let { drag ->
        if (drag.folderItem != null || (openedHomeFolder != null && !isHidingOpenFolderForDrag)) {
            null
        } else {
            homeFolderBounds.entries.firstOrNull { (fid, rect) ->
                rect.contains(drag.pointerInRoot) && fid != drag.fromFolderId
            }?.key
        }
    }
    val hoveringCreateHomeFolder = activeHomeDrag?.let {
        it.folderItem == null && createHomeFolderDropBounds?.contains(it.pointerInRoot) == true
    } ?: false
    val hoveringRemoveHome = activeHomeDrag?.let {
        removeHomeDropBounds?.contains(it.pointerInRoot) == true
    } ?: false
    val hoveringDockDrop = activeHomeDrag?.let {
        it.folderItem == null && dockDropBounds?.contains(it.pointerInRoot) == true
    } ?: false

    val hoveredGridCell: Pair<Int, Int>? = activeHomeDrag?.let { drag ->
        val gBounds = gridBoundsInRoot
        if (gBounds == null || (openedHomeFolder != null && !isHidingOpenFolderForDrag)) {
            null
        } else {
            val relX = ((drag.pointerInRoot.x - gBounds.left) / gBounds.width.coerceAtLeast(1f)).coerceIn(0f, 0.999f)
            val relY = ((drag.pointerInRoot.y - gBounds.top) / gBounds.height.coerceAtLeast(1f)).coerceIn(0f, 0.999f)
            val col = (relX * HOME_GRID_COLS).toInt().coerceIn(0, HOME_GRID_COLS - 1)
            val row = (relY * HOME_GRID_ROWS).toInt().coerceIn(0, HOME_GRID_ROWS - 1)
            col to row
        }
    }

    // Two-finger pinch on Initial pass + single-finger gestures on Final pass so dragging/long-pressing
    // an icon or widget never conflicts with Home swipes, and bottom-left -> top-right adds a page.
    Box(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                rootOriginInRoot = coords.positionInRoot()
            }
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
                openedHomeFolderId,
                isHomeSelectionMode,
                uiState.swipeUpAction,
                uiState.swipeDownAction,
                uiState.doubleTapAction
            ) {
                val thresholdPx = 68.dp.toPx()
                val tapSlopPx = 18.dp.toPx()
                var lastTapTime = 0L

                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Final)
                    if (isDraggingHomeItem || activeHomeDrag != null || openedHomeFolderId != null || isHomeSelectionMode) {
                        return@awaitEachGesture
                    }
                    val downPos = down.position
                    val downTime = System.currentTimeMillis()
                    var totalDx = 0f
                    var totalDy = 0f
                    var swipeTriggered = false
                    var movedBeyondTap = false

                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Final)
                        val pressedChanges = event.changes.filter { it.pressed }
                        if (isDraggingHomeItem || activeHomeDrag != null || pressedChanges.size >= 2) {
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
                            if (!movedBeyondTap && !swipeTriggered && !isDraggingHomeItem && activeHomeDrag == null && !change.isConsumed) {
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

                        if (!swipeTriggered && !arrangingApps && !isDraggingHomeItem && activeHomeDrag == null && !change.isConsumed && pressedChanges.size == 1) {
                            // Bottom-left -> top-right diagonal swipe adds and opens a new Home page
                            val startedBottomLeft = downPos.x < size.width * 0.45f && downPos.y > size.height * 0.55f
                            if (startedBottomLeft && totalDx > thresholdPx && totalDy < -thresholdPx) {
                                swipeTriggered = true
                                val nextIndex = pageCount
                                onAddPage()
                                scope.launch {
                                    pagerState.animateScrollToPage(nextIndex)
                                }
                            } else if (abs(totalDy) > thresholdPx && abs(totalDy) > abs(totalDx) * 1.15f) {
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
            // Top bar: Clock/Date + Settings (or One UI Selection Header / Edit Header)
            if (isHomeSelectionMode) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { selectedHomePackages = emptySet() }) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Cancel selection",
                            tint = AccentWhite
                        )
                    }
                    Text(
                        text = "${selectedHomePackages.size} selected · Tap Home apps or drag",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                }
            } else {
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

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (editingWidgets || arrangingApps) {
                            Surface(
                                onClick = {
                                    val nextIdx = pageCount
                                    onAddPage()
                                    scope.launch { pagerState.animateScrollToPage(nextIdx) }
                                },
                                shape = CircleShape,
                                color = SurfaceDark.copy(alpha = 0.88f),
                                border = BorderStroke(1.dp, AccentWhite)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Add,
                                        contentDescription = "Add new page",
                                        tint = AccentWhite,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Page",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = AccentWhite
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(6.dp))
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
                    val pageFolders = remember(uiState.homeFolders, pageIndex) {
                        uiState.homeFolders.filter { it.pageIndex == pageIndex }
                    }
                    // Assign deterministic, non-overlapping 4x5 grid cells for every folder and app on this page
                    val resolvedGrid = remember(pageFolders, pageApps, uiState.homeAppPositions) {
                        val occupied = mutableSetOf<Pair<Int, Int>>()
                        val folderCells = mutableMapOf<String, Pair<Int, Int>>()
                        val appCells = mutableMapOf<String, Pair<Int, Int>>()

                        fun firstFreeCell(): Pair<Int, Int> {
                            for (r in 0 until HOME_GRID_ROWS) {
                                for (c in 0 until HOME_GRID_COLS) {
                                    if ((c to r) !in occupied) return c to r
                                }
                            }
                            return 0 to 0
                        }

                        pageFolders.forEach { folder ->
                            val c = fractionToGridCol(folder.xFraction)
                            val r = fractionToGridRow(folder.yFraction)
                            val cell = if ((c to r) !in occupied) (c to r) else firstFreeCell()
                            occupied += cell
                            folderCells[folder.id] = cell
                        }
                        pageApps.forEach { app ->
                            val saved = uiState.homeAppPositions[app.packageName]
                            val cell = if (saved != null) {
                                val c = fractionToGridCol(saved.xFraction)
                                val r = fractionToGridRow(saved.yFraction)
                                if ((c to r) !in occupied) (c to r) else firstFreeCell()
                            } else {
                                firstFreeCell()
                            }
                            occupied += cell
                            appCells[app.packageName] = cell
                        }
                        Triple(folderCells, appCells, occupied)
                    }
                    val folderCells = resolvedGrid.first
                    val appCells = resolvedGrid.second

                    val finishHomeGridDrag: () -> Unit = finishHomeGridDrag@{
                        val drag = activeHomeDrag ?: return@finishHomeGridDrag
                        val gBounds = gridBoundsInRoot
                        val cell = hoveredGridCell ?: (drag.sourceCol to drag.sourceRow)

                        when {
                            hoveringRemoveHome -> {
                                if (drag.folderItem != null) {
                                    onDeleteHomeFolder(drag.folderItem.id)
                                } else if (drag.fromFolderId != null && drag.leadApp != null) {
                                    onRemoveAppFromHomeFolder(
                                        drag.fromFolderId,
                                        drag.leadApp.packageName,
                                        pageIndex,
                                        gridColToFraction(drag.sourceCol),
                                        gridRowToFraction(drag.sourceRow)
                                    )
                                    onUnpinApps(drag.packagesToMove)
                                } else {
                                    onUnpinApps(drag.packagesToMove)
                                }
                                selectedHomePackages = emptySet()
                                if (openedHomeFolderId != null) openedHomeFolderId = null
                            }

                            hoveringCreateHomeFolder && drag.folderItem == null -> {
                                createHomeFolderTargetCell = Triple(pageIndex, cell.first, cell.second)
                                packagesPendingCreateHomeFolder = drag.packagesToMove
                                if (openedHomeFolderId != null) openedHomeFolderId = null
                            }

                            hoveringDockDrop && drag.folderItem == null -> {
                                drag.packagesToMove.take(5).forEach { pkg ->
                                    if (pkg !in uiState.dockPackages) {
                                        onToggleDockApp(pkg)
                                    }
                                }
                                selectedHomePackages = emptySet()
                            }

                            hoveredHomeFolderId != null && drag.folderItem == null -> {
                                onMoveAppsToHomeFolder(drag.packagesToMove, hoveredHomeFolderId)
                                selectedHomePackages = emptySet()
                                if (openedHomeFolderId != null && openedHomeFolderId != hoveredHomeFolderId) {
                                    openedHomeFolderId = null
                                }
                            }

                            drag.fromFolderId != null && drag.leadApp != null -> {
                                val targetCol = cell.first
                                val targetRow = cell.second
                                // If another loose item is already there, shift only when needed; viewmodel auto-places cleanly
                                onRemoveAppFromHomeFolder(
                                    drag.fromFolderId,
                                    drag.leadApp.packageName,
                                    pageIndex,
                                    gridColToFraction(targetCol),
                                    gridRowToFraction(targetRow)
                                )
                                selectedHomePackages = emptySet()
                                openedHomeFolderId = null
                            }

                            pageCount > 1 && gBounds != null &&
                                (drag.pointerInRoot.x < gBounds.left + gBounds.width * 0.08f ||
                                    drag.pointerInRoot.x > gBounds.right - gBounds.width * 0.08f) -> {
                                val delta = if (drag.pointerInRoot.x < gBounds.left + gBounds.width * 0.08f) -1 else 1
                                val targetPage = (pageIndex + delta).coerceIn(0, pageCount - 1)
                                if (targetPage != pageIndex) {
                                    if (drag.folderItem != null) {
                                        onMoveHomeFolderPosition(
                                            drag.folderItem.id,
                                            targetPage,
                                            gridColToFraction(if (delta > 0) 0 else HOME_GRID_COLS - 1),
                                            gridRowToFraction(cell.second)
                                        )
                                    } else if (drag.leadApp != null) {
                                        onSetHomeAppPosition(
                                            drag.leadApp.packageName,
                                            gridColToFraction(if (delta > 0) 0 else HOME_GRID_COLS - 1),
                                            gridRowToFraction(cell.second)
                                        )
                                        onMoveHomeAppToPage(drag.leadApp.packageName, targetPage)
                                    }
                                    scope.launch { pagerState.animateScrollToPage(targetPage) }
                                }
                            }

                            else -> {
                                val targetCol = cell.first
                                val targetRow = cell.second
                                val targetXf = gridColToFraction(targetCol)
                                val targetYf = gridRowToFraction(targetRow)
                                val srcXf = gridColToFraction(drag.sourceCol)
                                val srcYf = gridRowToFraction(drag.sourceRow)

                                // Swap if target grid cell is occupied on this page
                                val occupantFolder = folderCells.entries.firstOrNull { (fid, c) ->
                                    c == cell && fid != drag.folderItem?.id
                                }?.key
                                val occupantApp = appCells.entries.firstOrNull { (pkg, c) ->
                                    c == cell && pkg != drag.leadApp?.packageName
                                }?.key

                                if (occupantFolder != null) {
                                    onMoveHomeFolderPosition(occupantFolder, pageIndex, srcXf, srcYf)
                                } else if (occupantApp != null) {
                                    onSetHomeAppPosition(occupantApp, srcXf, srcYf)
                                }

                                if (drag.folderItem != null) {
                                    onMoveHomeFolderPosition(drag.folderItem.id, pageIndex, targetXf, targetYf)
                                } else if (drag.leadApp != null) {
                                    onSetHomeAppPosition(drag.leadApp.packageName, targetXf, targetYf)
                                }
                            }
                        }
                        isDraggingHomeItem = false
                        activeHomeDrag = null
                    }

                    Column(modifier = Modifier.fillMaxSize()) {
                        if (pageWidgets.isNotEmpty() && !uiState.allowHomeOverlap) {
                            Spacer(modifier = Modifier.height(8.dp))
                            widgetsBlock()
                        }

                        BoxWithConstraints(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .onGloballyPositioned { coords ->
                                    gridBoundsInRoot = coords.boundsInRoot()
                                }
                        ) {
                            if (pageWidgets.isNotEmpty() && uiState.allowHomeOverlap) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .align(Alignment.TopCenter)
                                        .padding(top = 8.dp)
                                ) {
                                    widgetsBlock()
                                }
                            }

                            val density = LocalDensity.current
                            val cellWidthDp = maxWidth / HOME_GRID_COLS
                            val cellHeightDp = maxHeight / HOME_GRID_ROWS
                            val cellWidthPx = with(density) { cellWidthDp.toPx() }
                            val cellHeightPx = with(density) { cellHeightDp.toPx() }

                            // Subtle One UI grid guides during drag or Edit mode
                            if (activeHomeDrag != null || arrangingApps) {
                                for (r in 0 until HOME_GRID_ROWS) {
                                    for (c in 0 until HOME_GRID_COLS) {
                                        val isHovered = hoveredGridCell == (c to r)
                                        Box(
                                            modifier = Modifier
                                                .offset {
                                                    IntOffset(
                                                        (c * cellWidthPx).roundToInt(),
                                                        (r * cellHeightPx).roundToInt()
                                                    )
                                                }
                                                .size(cellWidthDp, cellHeightDp)
                                                .padding(4.dp)
                                                .border(
                                                    width = if (isHovered) 1.5.dp else 0.75.dp,
                                                    color = if (isHovered) AccentWhite else HairlineBorder.copy(alpha = 0.28f),
                                                    shape = RoundedCornerShape(14.dp)
                                                )
                                                .background(
                                                    color = if (isHovered) AccentWhite.copy(alpha = 0.14f) else Color.Transparent,
                                                    shape = RoundedCornerShape(14.dp)
                                                )
                                        )
                                    }
                                }
                            }

                            if (shouldShowApps || pageFolders.isNotEmpty()) {
                                // Render Home folders on the 4x5 grid
                                pageFolders.forEach { folder ->
                                    val cell = folderCells[folder.id] ?: (0 to 0)
                                    val folderApps = uiState.appsInHomeFolder(folder)
                                    GridHomeFolderCell(
                                        folder = folder,
                                        apps = folderApps,
                                        cellWidth = cellWidthDp,
                                        cellHeight = cellHeightDp,
                                        col = cell.first,
                                        row = cell.second,
                                        cellWidthPx = cellWidthPx,
                                        cellHeightPx = cellHeightPx,
                                        isDropTargetHovered = hoveredHomeFolderId == folder.id,
                                        selectedPackages = selectedHomePackages,
                                        isSelectionMode = isHomeSelectionMode,
                                        arranging = arrangingApps,
                                        onBoundsChanged = { homeFolderBounds[folder.id] = it },
                                        onOpenFolder = { openedHomeFolderId = folder.id },
                                        onLongClickFolder = { selectedHomeFolderForMenu = folder },
                                        onLaunchDirectApp = { app ->
                                            if (isHomeSelectionMode) {
                                                selectedHomePackages = if (app.packageName in selectedHomePackages) {
                                                    selectedHomePackages - app.packageName
                                                } else {
                                                    selectedHomePackages + app.packageName
                                                }
                                            } else {
                                                onLaunchApp(app)
                                            }
                                        },
                                        onSelectDirectApp = { app ->
                                            selectedHomePackages = selectedHomePackages + app.packageName
                                        },
                                        onStartDragFolder = { startRoot ->
                                            isDraggingHomeItem = true
                                            activeHomeDrag = HomeGridDragState(
                                                leadApp = folderApps.firstOrNull(),
                                                folderItem = folder,
                                                sourceCol = cell.first,
                                                sourceRow = cell.second,
                                                sourcePage = pageIndex,
                                                startInRoot = startRoot,
                                                pointerInRoot = startRoot
                                            )
                                        },
                                        onDragMove = { rootPos ->
                                            activeHomeDrag = activeHomeDrag?.copy(pointerInRoot = rootPos)
                                        },
                                        onDragEnd = finishHomeGridDrag,
                                        onDragCancel = {
                                            isDraggingHomeItem = false
                                            activeHomeDrag = null
                                        }
                                    )
                                }

                                // Render Home apps on the 4x5 grid
                                if (uiState.showHomeApps) {
                                    pageApps.forEach { app ->
                                        val cell = appCells[app.packageName] ?: (0 to 0)
                                        GridHomeAppCell(
                                            app = app,
                                            showIcon = uiState.showAppIcons,
                                            iconSize = homeIconSize,
                                            cellWidth = cellWidthDp,
                                            cellHeight = cellHeightDp,
                                            col = cell.first,
                                            row = cell.second,
                                            cellWidthPx = cellWidthPx,
                                            cellHeightPx = cellHeightPx,
                                            isSelected = app.packageName in selectedHomePackages,
                                            isSelectionMode = isHomeSelectionMode,
                                            arranging = arrangingApps,
                                            onTapApp = {
                                                if (isHomeSelectionMode) {
                                                    selectedHomePackages = if (app.packageName in selectedHomePackages) {
                                                        selectedHomePackages - app.packageName
                                                    } else {
                                                        selectedHomePackages + app.packageName
                                                    }
                                                } else {
                                                    onLaunchApp(app)
                                                }
                                            },
                                            onLongPressSelect = {
                                                selectedHomePackages = selectedHomePackages + app.packageName
                                            },
                                            onStartDrag = { startRoot ->
                                                isDraggingHomeItem = true
                                                val pkgs = if (isHomeSelectionMode && app.packageName in selectedHomePackages) {
                                                    selectedHomePackages
                                                } else {
                                                    setOf(app.packageName)
                                                }
                                                activeHomeDrag = HomeGridDragState(
                                                    leadApp = app,
                                                    packagesToMove = pkgs,
                                                    sourceCol = cell.first,
                                                    sourceRow = cell.second,
                                                    sourcePage = pageIndex,
                                                    startInRoot = startRoot,
                                                    pointerInRoot = startRoot
                                                )
                                            },
                                            onDragMove = { rootPos ->
                                                activeHomeDrag = activeHomeDrag?.copy(pointerInRoot = rootPos)
                                            },
                                            onDragEnd = finishHomeGridDrag,
                                            onDragCancel = {
                                                isDraggingHomeItem = false
                                                activeHomeDrag = null
                                            }
                                        )
                                    }
                                }
                            } else if (pageIndex > 0 && pageWidgets.isEmpty()) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Drag apps here or long-press to add widgets",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextMuted
                                    )
                                }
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

            // Bottom Dock (5 common apps)
            if (uiState.showDock) {
                Spacer(modifier = Modifier.height(12.dp))
                val dockApps = uiState.dockApps
                Surface(
                    shape = CircleShape,
                    color = if (hoveringDockDrop) AccentWhite.copy(alpha = 0.25f) else Color.Black.copy(alpha = 0.45f),
                    border = BorderStroke(
                        width = if (hoveringDockDrop) 1.5.dp else 1.dp,
                        color = if (hoveringDockDrop) AccentWhite else HairlineBorder.copy(alpha = 0.8f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onGloballyPositioned { dockDropBounds = it.boundsInRoot() }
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
            } else {
                dockDropBounds = null
            }
        }

        // One UI Home Screen Multi-Select Action Bar
        if (isHomeSelectionMode && activeHomeDrag == null) {
            val singleSelectedApp = if (selectedHomePackages.size == 1) {
                uiState.visibleApps.firstOrNull { it.packageName == selectedHomePackages.first() }
            } else {
                null
            }
            val currentPageFolders = uiState.homeFolders.filter { it.pageIndex == pagerState.currentPage }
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
                        onClick = {
                            val firstCell = uiState.homeAppPositions[selectedHomePackages.first()]
                            val col = firstCell?.let { fractionToGridCol(it.xFraction) } ?: 0
                            val row = firstCell?.let { fractionToGridRow(it.yFraction) } ?: 0
                            createHomeFolderTargetCell = Triple(pagerState.currentPage, col, row)
                            packagesPendingCreateHomeFolder = selectedHomePackages
                        }
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Outlined.CreateNewFolder,
                                contentDescription = "Create folder",
                                tint = AccentWhite,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Create folder",
                                style = MaterialTheme.typography.labelMedium,
                                color = AccentWhite
                            )
                        }
                    }
                    if (currentPageFolders.isNotEmpty()) {
                        TextButton(
                            onClick = { packagesPendingMoveHomeFolder = selectedHomePackages }
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Outlined.FolderOpen,
                                    contentDescription = "Move to folder",
                                    tint = TextPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "Move",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextPrimary
                                )
                            }
                        }
                    }
                    TextButton(
                        onClick = {
                            onUnpinApps(selectedHomePackages)
                            selectedHomePackages = emptySet()
                        }
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = "Remove from Home",
                                tint = TextPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Remove",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextPrimary
                            )
                        }
                    }
                    if (singleSelectedApp != null) {
                        TextButton(
                            onClick = {
                                selectedHomeAppForMenu = singleSelectedApp
                                selectedHomePackages = emptySet()
                            }
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Outlined.Info,
                                    contentDescription = "Options",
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

        // One UI Home Edit Bottom Canvas Toolbar (when pinched / editing)
        if ((arrangingApps || editingWidgets) && !isHomeSelectionMode && activeHomeDrag == null) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = SurfaceDark.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, AccentWhite.copy(alpha = 0.4f)),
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
                    TextButton(onClick = { onAddWidgetForPage(pagerState.currentPage) }) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Outlined.Widgets, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(20.dp))
                            Text("Widgets", style = MaterialTheme.typography.labelMedium, color = TextPrimary)
                        }
                    }
                    TextButton(
                        onClick = {
                            val nextIndex = pageCount
                            onAddPage()
                            scope.launch { pagerState.animateScrollToPage(nextIndex) }
                        }
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Outlined.Add, contentDescription = null, tint = AccentWhite, modifier = Modifier.size(20.dp))
                            Text("New page", style = MaterialTheme.typography.labelMedium, color = AccentWhite)
                        }
                    }
                    TextButton(onClick = onOpenSettings) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Outlined.Wallpaper, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(20.dp))
                            Text("Settings", style = MaterialTheme.typography.labelMedium, color = TextPrimary)
                        }
                    }
                    TextButton(
                        onClick = {
                            arrangingApps = false
                            editingWidgets = false
                        }
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Outlined.Check, contentDescription = null, tint = AccentWhite, modifier = Modifier.size(20.dp))
                            Text("Done", style = MaterialTheme.typography.labelMedium, color = AccentWhite)
                        }
                    }
                }
            }
        }

        // In-screen Opened Home Folder Overlay (fades aside cleanly during drag-out!)
        if (openedHomeFolder != null) {
            val folderApps = uiState.appsInHomeFolder(openedHomeFolder)
            OpenedHomeFolderOverlay(
                folder = openedHomeFolder,
                apps = folderApps,
                showIcons = uiState.showAppIcons,
                iconSize = uiState.homeIconSizeDp.dp,
                selectedPackages = selectedHomePackages,
                isSelectionMode = isHomeSelectionMode,
                hiddenForDrag = isHidingOpenFolderForDrag,
                onCardBoundsChanged = { openHomeFolderCardBounds = it },
                onDismiss = { openedHomeFolderId = null },
                onTapApp = { app ->
                    if (isHomeSelectionMode) {
                        selectedHomePackages = if (app.packageName in selectedHomePackages) {
                            selectedHomePackages - app.packageName
                        } else {
                            selectedHomePackages + app.packageName
                        }
                    } else {
                        openedHomeFolderId = null
                        onLaunchApp(app)
                    }
                },
                onSelectApp = { app ->
                    selectedHomePackages = selectedHomePackages + app.packageName
                },
                onDragStartApp = { app, startRoot ->
                    isDraggingHomeItem = true
                    val pkgs = if (isHomeSelectionMode && app.packageName in selectedHomePackages) {
                        selectedHomePackages
                    } else {
                        setOf(app.packageName)
                    }
                    activeHomeDrag = HomeGridDragState(
                        leadApp = app,
                        fromFolderId = openedHomeFolder.id,
                        packagesToMove = pkgs,
                        sourceCol = fractionToGridCol(openedHomeFolder.xFraction),
                        sourceRow = fractionToGridRow(openedHomeFolder.yFraction),
                        sourcePage = openedHomeFolder.pageIndex,
                        startInRoot = startRoot,
                        pointerInRoot = startRoot
                    )
                },
                onDragMove = { rootPos ->
                    activeHomeDrag = activeHomeDrag?.copy(pointerInRoot = rootPos)
                },
                onDragEnd = {
                    val drag = activeHomeDrag
                    val cell = hoveredGridCell ?: (drag?.let { it.sourceCol to it.sourceRow } ?: (0 to 0))
                    val curPage = pagerState.currentPage
                    if (drag != null) {
                        when {
                            hoveringRemoveHome -> {
                                onUnpinApps(drag.packagesToMove)
                                selectedHomePackages = emptySet()
                                openedHomeFolderId = null
                            }
                            hoveringCreateHomeFolder -> {
                                createHomeFolderTargetCell = Triple(curPage, cell.first, cell.second)
                                packagesPendingCreateHomeFolder = drag.packagesToMove
                                openedHomeFolderId = null
                            }
                            hoveringDockDrop -> {
                                drag.packagesToMove.take(5).forEach { pkg ->
                                    if (pkg !in uiState.dockPackages) onToggleDockApp(pkg)
                                }
                                selectedHomePackages = emptySet()
                            }
                            hoveredHomeFolderId != null -> {
                                onMoveAppsToHomeFolder(drag.packagesToMove, hoveredHomeFolderId)
                                selectedHomePackages = emptySet()
                                openedHomeFolderId = null
                            }
                            drag.leadApp != null -> {
                                onRemoveAppFromHomeFolder(
                                    openedHomeFolder.id,
                                    drag.leadApp.packageName,
                                    curPage,
                                    gridColToFraction(cell.first),
                                    gridRowToFraction(cell.second)
                                )
                                selectedHomePackages = emptySet()
                                openedHomeFolderId = null
                            }
                        }
                    }
                    isDraggingHomeItem = false
                    activeHomeDrag = null
                },
                onDragCancel = {
                    isDraggingHomeItem = false
                    activeHomeDrag = null
                }
            )
        }

        // Top Drop Pills + Floating Drag Ghost while dragging Home items
        val drag = activeHomeDrag
        if (drag != null) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .systemBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (drag.folderItem == null) {
                    Surface(
                        shape = CircleShape,
                        color = if (hoveringCreateHomeFolder) AccentWhite else SurfaceDark.copy(alpha = 0.94f),
                        border = BorderStroke(1.dp, AccentWhite),
                        modifier = Modifier
                            .weight(1f)
                            .onGloballyPositioned { createHomeFolderDropBounds = it.boundsInRoot() }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CreateNewFolder,
                                contentDescription = null,
                                tint = if (hoveringCreateHomeFolder) PureBlack else AccentWhite,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Create folder",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (hoveringCreateHomeFolder) PureBlack else TextPrimary
                            )
                        }
                    }
                } else {
                    createHomeFolderDropBounds = null
                }

                Surface(
                    shape = CircleShape,
                    color = if (hoveringRemoveHome) AccentWhite else SurfaceDark.copy(alpha = 0.94f),
                    border = BorderStroke(1.dp, AccentWhite),
                    modifier = Modifier
                        .weight(1f)
                        .onGloballyPositioned { removeHomeDropBounds = it.boundsInRoot() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = null,
                            tint = if (hoveringRemoveHome) PureBlack else TextPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (drag.folderItem != null) "Dissolve folder" else "Remove",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (hoveringRemoveHome) PureBlack else TextPrimary
                        )
                    }
                }
            }

            val ghostOffset = drag.pointerInRoot - rootOriginInRoot
            Surface(
                shape = CircleShape,
                color = AccentWhite.copy(alpha = 0.95f),
                shadowElevation = 8.dp,
                modifier = Modifier
                    .offset {
                        IntOffset(
                            (ghostOffset.x - 42f).roundToInt(),
                            (ghostOffset.y - 42f).roundToInt()
                        )
                    }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val iconDrawable = drag.leadApp?.icon
                    if (iconDrawable != null) {
                        AppIconImage(
                            drawable = iconDrawable,
                            contentDescription = drag.leadApp.label,
                            size = 32.dp,
                            cacheKey = drag.leadApp.packageName
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.FolderOpen,
                            contentDescription = "Folder",
                            tint = PureBlack,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    if (drag.packagesToMove.size > 1) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${drag.packagesToMove.size}",
                            style = MaterialTheme.typography.titleMedium,
                            color = PureBlack
                        )
                    }
                }
            }
        } else {
            createHomeFolderDropBounds = null
            removeHomeDropBounds = null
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
                    icon = Icons.Outlined.Apps,
                    label = "Show Dock: ${if (uiState.showDock) "On" else "Off"}",
                    onClick = {
                        onToggleShowDock(!uiState.showDock)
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

    selectedHomeFolderForMenu?.let { folder ->
        ModalBottomSheet(
            onDismissRequest = { selectedHomeFolderForMenu = null },
            containerColor = SurfaceDark
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Text(text = folder.name, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = HairlineBorder)
                Spacer(modifier = Modifier.height(8.dp))

                HomeMenuRow(
                    icon = Icons.Outlined.FolderOpen,
                    label = "Open folder",
                    onClick = {
                        selectedHomeFolderForMenu = null
                        openedHomeFolderId = folder.id
                    }
                )
                HomeMenuRow(
                    icon = Icons.Outlined.Settings,
                    label = "Rename folder",
                    onClick = {
                        selectedHomeFolderForMenu = null
                        homeFolderToRename = folder
                    }
                )
                if (pageCount > 1) {
                    val currentPage = pagerState.currentPage
                    val targetPage = if (currentPage + 1 < pageCount) currentPage + 1 else currentPage - 1
                    HomeMenuRow(
                        icon = Icons.Outlined.Add,
                        label = "Move folder to Page ${targetPage + 1}",
                        onClick = {
                            selectedHomeFolderForMenu = null
                            onMoveHomeFolderPosition(folder.id, targetPage, folder.xFraction, folder.yFraction)
                            scope.launch { pagerState.animateScrollToPage(targetPage) }
                        }
                    )
                }
                HomeMenuRow(
                    icon = Icons.Outlined.DeleteOutline,
                    label = "Ungroup folder (keep apps on Home)",
                    onClick = {
                        selectedHomeFolderForMenu = null
                        onDeleteHomeFolder(folder.id)
                    }
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    homeFolderToRename?.let { folder ->
        var newName by remember(folder.id) { mutableStateOf(folder.name) }
        AlertDialog(
            onDismissRequest = { homeFolderToRename = null },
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
                            onRenameHomeFolder(folder.id, newName)
                            homeFolderToRename = null
                        }
                    }
                ) {
                    Text("Save", color = AccentWhite)
                }
            },
            dismissButton = {
                TextButton(onClick = { homeFolderToRename = null }) {
                    Text("Cancel", color = TextMuted)
                }
            }
        )
    }

    packagesPendingCreateHomeFolder?.let { pkgs ->
        var folderName by remember(pkgs) { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { packagesPendingCreateHomeFolder = null },
            containerColor = SurfaceDark,
            title = { Text("Create Home Folder (${pkgs.size} app${if (pkgs.size == 1) "" else "s"})") },
            text = {
                OutlinedTextField(
                    value = folderName,
                    onValueChange = { folderName = it },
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
                        if (folderName.isNotBlank()) {
                            val cell = createHomeFolderTargetCell ?: Triple(pagerState.currentPage, 0, 0)
                            onCreateHomeFolder(
                                folderName,
                                cell.first,
                                pkgs,
                                gridColToFraction(cell.second),
                                gridRowToFraction(cell.third)
                            )
                            packagesPendingCreateHomeFolder = null
                            createHomeFolderTargetCell = null
                            selectedHomePackages = emptySet()
                        }
                    }
                ) {
                    Text("Create", color = AccentWhite)
                }
            },
            dismissButton = {
                TextButton(onClick = { packagesPendingCreateHomeFolder = null }) {
                    Text("Cancel", color = TextMuted)
                }
            }
        )
    }

    packagesPendingMoveHomeFolder?.let { pkgs ->
        val currentPageFolders = uiState.homeFolders.filter { it.pageIndex == pagerState.currentPage }
        AlertDialog(
            onDismissRequest = { packagesPendingMoveHomeFolder = null },
            containerColor = SurfaceDark,
            title = { Text("Move ${pkgs.size} app${if (pkgs.size == 1) "" else "s"} to folder") },
            text = {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(currentPageFolders, key = { it.id }) { folder ->
                        Surface(
                            onClick = {
                                onMoveAppsToHomeFolder(pkgs, folder.id)
                                packagesPendingMoveHomeFolder = null
                                selectedHomePackages = emptySet()
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = PureBlack,
                            border = BorderStroke(1.dp, HairlineBorder)
                        ) {
                            Text(
                                text = folder.name,
                                style = MaterialTheme.typography.bodyLarge,
                                color = TextPrimary,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { packagesPendingMoveHomeFolder = null }) {
                    Text("Close", color = TextMuted)
                }
            }
        )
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
private fun GridHomeAppCell(
    app: InstalledApp,
    showIcon: Boolean,
    iconSize: Dp,
    cellWidth: Dp,
    cellHeight: Dp,
    col: Int,
    row: Int,
    cellWidthPx: Float,
    cellHeightPx: Float,
    isSelected: Boolean,
    isSelectionMode: Boolean,
    arranging: Boolean,
    onTapApp: () -> Unit,
    onLongPressSelect: () -> Unit,
    onStartDrag: (Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var originInRoot by remember { mutableStateOf(Offset.Zero) }

    Box(
        modifier = Modifier
            .offset {
                IntOffset(
                    (col * cellWidthPx).roundToInt(),
                    (row * cellHeightPx).roundToInt()
                )
            }
            .size(cellWidth, cellHeight)
            .onGloballyPositioned { originInRoot = it.positionInRoot() }
            .then(
                if (arranging) {
                    Modifier.pointerInput(app.packageName, col, row) {
                        detectDragGestures(
                            onDragStart = { startOffset ->
                                onStartDrag(originInRoot + startOffset)
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                onDragMove(originInRoot + change.position)
                            },
                            onDragEnd = onDragEnd,
                            onDragCancel = onDragCancel
                        )
                    }
                } else {
                    Modifier.pointerInput(app.packageName, col, row, isSelectionMode) {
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
                                        onDragEnd()
                                    } else if (longPressArmed) {
                                        onLongPressSelect()
                                    } else if (!movedBeforeLongPress) {
                                        onTapApp()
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
                                        onStartDrag(originInRoot + change.position)
                                    }
                                } else {
                                    change.consume()
                                    onDragMove(originInRoot + change.position)
                                }
                            }
                        }
                    }
                }
            )
            .padding(horizontal = 4.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (showIcon) {
                Box {
                    AppIconImage(
                        drawable = app.icon,
                        contentDescription = app.label,
                        size = iconSize,
                        cacheKey = app.packageName
                    )
                    if (isSelected) {
                        HomeSelectionBadge(modifier = Modifier.align(Alignment.TopEnd))
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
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
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun GridHomeFolderCell(
    folder: HomeFolderItem,
    apps: List<InstalledApp>,
    cellWidth: Dp,
    cellHeight: Dp,
    col: Int,
    row: Int,
    cellWidthPx: Float,
    cellHeightPx: Float,
    isDropTargetHovered: Boolean,
    selectedPackages: Set<String>,
    isSelectionMode: Boolean,
    arranging: Boolean,
    onBoundsChanged: (Rect) -> Unit,
    onOpenFolder: () -> Unit,
    onLongClickFolder: () -> Unit,
    onLaunchDirectApp: (InstalledApp) -> Unit,
    onSelectDirectApp: (InstalledApp) -> Unit,
    onStartDragFolder: (Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var originInRoot by remember { mutableStateOf(Offset.Zero) }
    val hasOverflow = apps.size > 4
    val directCount = if (hasOverflow) 3 else 4
    val overflowApps = if (hasOverflow) apps.drop(3) else emptyList()

    Column(
        modifier = Modifier
            .offset {
                IntOffset(
                    (col * cellWidthPx).roundToInt(),
                    (row * cellHeightPx).roundToInt()
                )
            }
            .size(cellWidth, cellHeight)
            .onGloballyPositioned { coords ->
                originInRoot = coords.positionInRoot()
                onBoundsChanged(coords.boundsInRoot())
            }
            .pointerInput(folder.id, col, row, arranging) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val startTime = System.currentTimeMillis()
                    val longPressMs = viewConfiguration.longPressTimeoutMillis
                    val touchSlop = viewConfiguration.touchSlop
                    var totalDx = 0f
                    var totalDy = 0f
                    var movedBeforeLongPress = false
                    var longPressArmed = arranging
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
                                onDragEnd()
                            } else if (longPressArmed && !arranging) {
                                onLongClickFolder()
                            } else if (!movedBeforeLongPress) {
                                onOpenFolder()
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
                                onStartDragFolder(originInRoot + change.position)
                            }
                        } else {
                            change.consume()
                            onDragMove(originInRoot + change.position)
                        }
                    }
                }
            }
            .padding(horizontal = 6.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = if (isDropTargetHovered) AccentWhite.copy(alpha = 0.25f) else SurfaceDark.copy(alpha = 0.78f),
            border = BorderStroke(
                width = if (isDropTargetHovered) 2.dp else 1.dp,
                color = if (isDropTargetHovered) AccentWhite else HairlineBorder.copy(alpha = 0.8f)
            ),
            modifier = Modifier
                .size(54.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(5.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                for (r in 0 until 2) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        for (c in 0 until 2) {
                            val idx = r * 2 + c
                            val isLast = (r == 1 && c == 1)
                            if (isLast && overflowApps.isNotEmpty()) {
                                Surface(
                                    onClick = onOpenFolder,
                                    shape = RoundedCornerShape(5.dp),
                                    color = SurfaceElevated.copy(alpha = 0.7f),
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "+${overflowApps.size}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = AccentWhite
                                        )
                                    }
                                }
                            } else if (idx < directCount) {
                                val slotApp = apps.getOrNull(idx)
                                if (slotApp != null) {
                                    BoxWithConstraints(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .combinedClickable(
                                                onClick = { onLaunchDirectApp(slotApp) },
                                                onLongClick = { onSelectDirectApp(slotApp) }
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        AppIconImage(
                                            drawable = slotApp.icon,
                                            contentDescription = slotApp.label,
                                            size = maxWidth,
                                            cacheKey = slotApp.packageName
                                        )
                                        if (isSelectionMode && slotApp.packageName in selectedPackages) {
                                            HomeSelectionBadge(modifier = Modifier.align(Alignment.TopEnd))
                                        }
                                    }
                                } else {
                                    Spacer(modifier = Modifier.weight(1f).aspectRatio(1f))
                                }
                            } else {
                                Spacer(modifier = Modifier.weight(1f).aspectRatio(1f))
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = folder.name,
            style = MaterialTheme.typography.labelMedium,
            color = if (isDropTargetHovered) AccentWhite else TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun OpenedHomeFolderOverlay(
    folder: HomeFolderItem,
    apps: List<InstalledApp>,
    showIcons: Boolean,
    iconSize: Dp,
    selectedPackages: Set<String>,
    isSelectionMode: Boolean,
    hiddenForDrag: Boolean,
    onCardBoundsChanged: (Rect) -> Unit,
    onDismiss: () -> Unit,
    onTapApp: (InstalledApp) -> Unit,
    onSelectApp: (InstalledApp) -> Unit,
    onDragStartApp: (InstalledApp, Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .alpha(if (hiddenForDrag) 0f else 1f)
            .background(if (hiddenForDrag) Color.Transparent else Color.Black.copy(alpha = 0.86f))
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
            .padding(horizontal = 24.dp, vertical = 28.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = SurfaceDark.copy(alpha = 0.72f),
            border = BorderStroke(1.dp, HairlineBorder.copy(alpha = 0.5f)),
            modifier = Modifier
                .fillMaxSize()
                .onGloballyPositioned { onCardBoundsChanged(it.boundsInRoot()) }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 18.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = folder.name,
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(16.dp))

                val columns = 4
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.Bottom)
                ) {
                    items(apps.chunked(columns)) { rowApps ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            for (i in 0 until columns) {
                                val app = rowApps.getOrNull(i)
                                if (app != null) {
                                    var originInRoot by remember { mutableStateOf(Offset.Zero) }
                                    val isSelected = app.packageName in selectedPackages
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .onGloballyPositioned { originInRoot = it.positionInRoot() }
                                            .pointerInput(app.packageName, isSelectionMode) {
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
                                                                onDragEnd()
                                                            } else if (longPressArmed) {
                                                                onSelectApp(app)
                                                            } else if (!movedBeforeLongPress) {
                                                                onTapApp(app)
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
                                                                onDragStartApp(app, originInRoot + change.position)
                                                            }
                                                        } else {
                                                            change.consume()
                                                            onDragMove(originInRoot + change.position)
                                                        }
                                                    }
                                                }
                                            }
                                            .padding(vertical = 6.dp, horizontal = 4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        if (showIcons) {
                                            Box {
                                                AppIconImage(
                                                    drawable = app.icon,
                                                    contentDescription = app.label,
                                                    size = iconSize,
                                                    cacheKey = app.packageName
                                                )
                                                if (isSelected) {
                                                    HomeSelectionBadge(modifier = Modifier.align(Alignment.TopEnd))
                                                }
                                            }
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
                }
            }
        }
    }
}

@Composable
private fun HomeSelectionBadge(modifier: Modifier = Modifier) {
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
