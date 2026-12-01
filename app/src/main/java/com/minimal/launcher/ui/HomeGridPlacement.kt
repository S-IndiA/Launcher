package com.minimal.launcher.ui

import com.minimal.launcher.data.HomeAppPosition
import com.minimal.launcher.data.HomeFolderItem
import com.minimal.launcher.data.HomeWidgetItem
import kotlin.math.abs
import kotlin.math.roundToInt

const val HOME_GRID_COLS = 4
const val HOME_GRID_ROWS = 5

fun gridColToFraction(col: Int): Float =
    col.coerceIn(0, HOME_GRID_COLS - 1) / (HOME_GRID_COLS - 1).toFloat()

fun gridRowToFraction(row: Int): Float =
    row.coerceIn(0, HOME_GRID_ROWS - 1) / (HOME_GRID_ROWS - 1).toFloat()

fun fractionToGridCol(xf: Float): Int =
    (xf.coerceIn(0f, 1f) * (HOME_GRID_COLS - 1)).roundToInt().coerceIn(0, HOME_GRID_COLS - 1)

fun fractionToGridRow(yf: Float): Int =
    (yf.coerceIn(0f, 1f) * (HOME_GRID_ROWS - 1)).roundToInt().coerceIn(0, HOME_GRID_ROWS - 1)

data class ResolvedHomePageGrid(
    val folderCells: Map<String, Pair<Int, Int>>,
    val appCells: Map<String, Pair<Int, Int>>,
    val occupiedCells: Set<Pair<Int, Int>>
)

fun HomeWidgetItem.clampedForGrid(): HomeWidgetItem {
    val safeCol = col.coerceIn(0, HOME_GRID_COLS - 1)
    val safeRow = row.coerceIn(0, HOME_GRID_ROWS - 1)
    val safeColSpan = colSpan.coerceIn(1, HOME_GRID_COLS - safeCol)
    val safeRowSpan = rowSpan.coerceIn(1, HOME_GRID_ROWS - safeRow)
    return copy(
        pageIndex = pageIndex.coerceAtLeast(0),
        col = safeCol,
        row = safeRow,
        colSpan = safeColSpan,
        rowSpan = safeRowSpan
    )
}

fun widgetCellsFor(widget: HomeWidgetItem): Set<Pair<Int, Int>> {
    val clamped = widget.clampedForGrid()
    return buildSet {
        for (r in clamped.row until (clamped.row + clamped.rowSpan)) {
            for (c in clamped.col until (clamped.col + clamped.colSpan)) {
                add(c to r)
            }
        }
    }
}

fun resolveHomePageGrid(
    pageFolders: List<HomeFolderItem>,
    pageAppPackages: List<String>,
    homeAppPositions: Map<String, HomeAppPosition>,
    pageWidgets: List<HomeWidgetItem> = emptyList(),
    allowOverlap: Boolean = false
): ResolvedHomePageGrid {
    val occupied = mutableSetOf<Pair<Int, Int>>()
    if (!allowOverlap) {
        pageWidgets.forEach { widget ->
            occupied.addAll(widgetCellsFor(widget))
        }
    }

    val folderCells = mutableMapOf<String, Pair<Int, Int>>()
    val appCells = mutableMapOf<String, Pair<Int, Int>>()

    fun firstFreeCell(): Pair<Int, Int> =
        findBottomRightFirstFreeCell(occupied) ?: (0 to 0)

    pageFolders.forEach { folder ->
        val c = fractionToGridCol(folder.xFraction)
        val r = fractionToGridRow(folder.yFraction)
        val cell = if (allowOverlap || (c to r) !in occupied) (c to r) else firstFreeCell()
        occupied += cell
        folderCells[folder.id] = cell
    }

    pageAppPackages.forEach { pkg ->
        val saved = homeAppPositions[pkg]
        val cell = if (saved != null) {
            val c = fractionToGridCol(saved.xFraction)
            val r = fractionToGridRow(saved.yFraction)
            if (allowOverlap || (c to r) !in occupied) (c to r) else firstFreeCell()
        } else {
            firstFreeCell()
        }
        occupied += cell
        appCells[pkg] = cell
    }

    return ResolvedHomePageGrid(
        folderCells = folderCells,
        appCells = appCells,
        occupiedCells = occupied
    )
}

fun findFirstOpenWidgetRect(
    occupiedCells: Set<Pair<Int, Int>>,
    colSpan: Int,
    rowSpan: Int
): Pair<Int, Int>? {
    val w = colSpan.coerceIn(1, HOME_GRID_COLS)
    val h = rowSpan.coerceIn(1, HOME_GRID_ROWS)
    for (r in 0..(HOME_GRID_ROWS - h)) {
        for (c in 0..(HOME_GRID_COLS - w)) {
            var fits = true
            for (dr in 0 until h) {
                for (dc in 0 until w) {
                    if (((c + dc) to (r + dr)) in occupiedCells) {
                        fits = false
                        break
                    }
                }
                if (!fits) break
            }
            if (fits) return c to r
        }
    }
    return null
}

fun moveHomeAppsOnGridState(
    state: LauncherUiState,
    orderedPackages: List<String>,
    targetPage: Int,
    targetCol: Int,
    targetRow: Int,
    sourcePage: Int,
    sourceCol: Int,
    sourceRow: Int
): LauncherUiState {
    val distinctMoving = orderedPackages.distinct().filter { it.isNotBlank() }
    if (distinctMoving.isEmpty()) return state

    val safeTargetPage = targetPage.coerceAtLeast(0)
    val safeTargetCol = targetCol.coerceIn(0, HOME_GRID_COLS - 1)
    val safeTargetRow = targetRow.coerceIn(0, HOME_GRID_ROWS - 1)
    val safeSourceCol = sourceCol.coerceIn(0, HOME_GRID_COLS - 1)
    val safeSourceRow = sourceRow.coerceIn(0, HOME_GRID_ROWS - 1)
    val movingSet = distinctMoving.toSet()

    // Detach any moved apps from folders (and prune folders left empty).
    val updatedFolders = state.homeFolders.mapNotNull { folder ->
        val remaining = folder.packages.filterNot { it in movingSet }
        if (remaining.isEmpty()) null else folder.copy(packages = remaining)
    }.toMutableList()

    val updatedPinned = state.pinnedPackages.toMutableList()
    distinctMoving.forEach { pkg ->
        if (pkg !in updatedPinned) updatedPinned.add(pkg)
    }

    val updatedPages = state.homeAppPages.toMutableMap()
    val updatedPositions = state.homeAppPositions.toMutableMap()
    var nextPageCount = maxOf(state.homePageCount.coerceAtLeast(1), safeTargetPage + 1)

    fun pageGridExcludingMoving(page: Int): ResolvedHomePageGrid {
        val packagesInFolders = updatedFolders.flatMap { it.packages }.toSet()
        val pageFolders = updatedFolders.filter { it.pageIndex == page }
        val pageWidgets = state.homeWidgets.filter { it.pageIndex == page }
        val pageApps = updatedPinned.filter { pkg ->
            pkg !in movingSet &&
                pkg !in packagesInFolders &&
                (updatedPages[pkg] ?: 0) == page
        }
        return resolveHomePageGrid(
            pageFolders = pageFolders,
            pageAppPackages = pageApps,
            homeAppPositions = updatedPositions,
            pageWidgets = pageWidgets,
            allowOverlap = state.allowHomeOverlap
        )
    }

    fun nearestFreeCell(
        occupied: Set<Pair<Int, Int>>,
        preferredCol: Int,
        preferredRow: Int
    ): Pair<Int, Int>? {
        return (0 until HOME_GRID_ROWS).flatMap { r ->
            (0 until HOME_GRID_COLS).map { c -> c to r }
        }.filter { it !in occupied }
            .minByOrNull { (c, r) ->
                abs(c - preferredCol) + abs(r - preferredRow)
            }
    }

    if (distinctMoving.size == 1) {
        val pkg = distinctMoving.first()
        val targetGrid = pageGridExcludingMoving(safeTargetPage)
        val dropCell = safeTargetCol to safeTargetRow
        val occupantFolder = targetGrid.folderCells.entries.firstOrNull { it.value == dropCell }?.key
        val occupantApp = targetGrid.appCells.entries.firstOrNull { it.value == dropCell }?.key
        val blockedByWidget = !state.allowHomeOverlap &&
            dropCell in targetGrid.occupiedCells &&
            occupantFolder == null &&
            occupantApp == null

        val resolvedDropCell = if (blockedByWidget) {
            nearestFreeCell(targetGrid.occupiedCells, safeTargetCol, safeTargetRow)
        } else {
            dropCell
        } ?: return state

        if (!state.allowHomeOverlap && (occupantFolder != null || occupantApp != null)) {
            val swapCell = if (safeTargetPage == sourcePage && (safeSourceCol to safeSourceRow) !in targetGrid.occupiedCells) {
                safeSourceCol to safeSourceRow
            } else {
                nearestFreeCell(targetGrid.occupiedCells + resolvedDropCell, resolvedDropCell.first, resolvedDropCell.second)
            }
            if (swapCell != null) {
                if (occupantFolder != null) {
                    val idx = updatedFolders.indexOfFirst { it.id == occupantFolder }
                    if (idx >= 0) {
                        updatedFolders[idx] = updatedFolders[idx].copy(
                            xFraction = gridColToFraction(swapCell.first),
                            yFraction = gridRowToFraction(swapCell.second)
                        )
                    }
                } else if (occupantApp != null) {
                    updatedPositions[occupantApp] = HomeAppPosition(
                        xFraction = gridColToFraction(swapCell.first),
                        yFraction = gridRowToFraction(swapCell.second)
                    )
                }
            }
        }

        updatedPages[pkg] = safeTargetPage
        updatedPositions[pkg] = HomeAppPosition(
            xFraction = gridColToFraction(resolvedDropCell.first),
            yFraction = gridRowToFraction(resolvedDropCell.second)
        )
    } else {
        var remainingToPlace = distinctMoving
        var currentPage = safeTargetPage
        var anchorCol = safeTargetCol
        var anchorRow = safeTargetRow

        while (remainingToPlace.isNotEmpty()) {
            nextPageCount = maxOf(nextPageCount, currentPage + 1)
            val pageGrid = pageGridExcludingMoving(currentPage)
            val occupied = pageGrid.occupiedCells.toMutableSet()

            // If anchor cell is blocked by a single non-widget item and there is room, nudge it away
            // so the lead dragged icon lands directly where the user released.
            val anchorCell = anchorCol to anchorRow
            if (!state.allowHomeOverlap && anchorCell in occupied) {
                val occupantFolder = pageGrid.folderCells.entries.firstOrNull { it.value == anchorCell }?.key
                val occupantApp = pageGrid.appCells.entries.firstOrNull { it.value == anchorCell }?.key
                val openForOccupant = if (occupantFolder != null || occupantApp != null) {
                    nearestFreeCell(occupied, anchorCol, anchorRow)
                } else {
                    null
                }
                if (openForOccupant != null) {
                    occupied.remove(anchorCell)
                    occupied.add(openForOccupant)
                    if (occupantFolder != null) {
                        val idx = updatedFolders.indexOfFirst { it.id == occupantFolder }
                        if (idx >= 0) {
                            updatedFolders[idx] = updatedFolders[idx].copy(
                                xFraction = gridColToFraction(openForOccupant.first),
                                yFraction = gridRowToFraction(openForOccupant.second)
                            )
                        }
                    } else if (occupantApp != null) {
                        updatedPositions[occupantApp] = HomeAppPosition(
                            xFraction = gridColToFraction(openForOccupant.first),
                            yFraction = gridRowToFraction(openForOccupant.second)
                        )
                    }
                }
            }

            val orderedCells = buildList {
                val startIndex = anchorRow * HOME_GRID_COLS + anchorCol
                val totalCells = HOME_GRID_COLS * HOME_GRID_ROWS
                for (offset in 0 until totalCells) {
                    val idx = (startIndex + offset) % totalCells
                    val cell = (idx % HOME_GRID_COLS) to (idx / HOME_GRID_COLS)
                    if (state.allowHomeOverlap || cell !in occupied) {
                        add(cell)
                    }
                }
            }

            val placeCount = minOf(remainingToPlace.size, orderedCells.size)
            for (i in 0 until placeCount) {
                val pkg = remainingToPlace[i]
                val cell = orderedCells[i]
                updatedPages[pkg] = currentPage
                updatedPositions[pkg] = HomeAppPosition(
                    xFraction = gridColToFraction(cell.first),
                    yFraction = gridRowToFraction(cell.second)
                )
            }
            remainingToPlace = remainingToPlace.drop(placeCount)
            currentPage += 1
            anchorCol = 0
            anchorRow = 0
        }
    }

    return state.copy(
        pinnedPackages = updatedPinned,
        homeFolders = updatedFolders,
        homeAppPages = updatedPages,
        homeAppPositions = updatedPositions,
        homePageCount = nextPageCount
    )
}

private fun relocateItemsUnderWidget(
    state: LauncherUiState,
    widget: HomeWidgetItem
): LauncherUiState {
    val widgetCells = widgetCellsFor(widget)
    val page = widget.pageIndex
    val packagesInFolders = state.homeFolders.flatMap { it.packages }.toSet()
    val pageFolders = state.homeFolders.filter { it.pageIndex == page }
    val pageWidgets = state.homeWidgets.filter { it.pageIndex == page }
    val pageApps = state.pinnedPackages.filter { pkg ->
        pkg !in packagesInFolders && (state.homeAppPages[pkg] ?: 0) == page
    }
    // Check current positions before forcing relocation so we know which items overlap this widget.
    val preResolved = resolveHomePageGrid(
        pageFolders = pageFolders,
        pageAppPackages = pageApps,
        homeAppPositions = state.homeAppPositions,
        pageWidgets = emptyList(),
        allowOverlap = true
    )
    val occupied = pageWidgets.flatMap { widgetCellsFor(it) }.toMutableSet()
    val overlappingFolders = pageFolders.filter { preResolved.folderCells[it.id] in widgetCells }
    val overlappingApps = pageApps.filter { preResolved.appCells[it] in widgetCells }
    if (overlappingFolders.isEmpty() && overlappingApps.isEmpty()) return state

    preResolved.folderCells.forEach { (id, cell) ->
        if (cell !in widgetCells) occupied += cell
    }
    preResolved.appCells.forEach { (pkg, cell) ->
        if (cell !in widgetCells) occupied += cell
    }

    fun firstOpenNear(c0: Int, r0: Int): Pair<Int, Int>? =
        (0 until HOME_GRID_ROWS).flatMap { r ->
            (0 until HOME_GRID_COLS).map { c -> c to r }
        }.filter { it !in occupied }
            .minByOrNull { (c, r) -> abs(c - c0) + abs(r - r0) }

    val updatedFolders = state.homeFolders.toMutableList()
    overlappingFolders.forEach { folder ->
        val oldCell = preResolved.folderCells[folder.id] ?: (0 to 0)
        val open = firstOpenNear(oldCell.first, oldCell.second) ?: return@forEach
        occupied += open
        val idx = updatedFolders.indexOfFirst { it.id == folder.id }
        if (idx >= 0) {
            updatedFolders[idx] = updatedFolders[idx].copy(
                xFraction = gridColToFraction(open.first),
                yFraction = gridRowToFraction(open.second)
            )
        }
    }

    val updatedPositions = state.homeAppPositions.toMutableMap()
    overlappingApps.forEach { pkg ->
        val oldCell = preResolved.appCells[pkg] ?: (0 to 0)
        val open = firstOpenNear(oldCell.first, oldCell.second) ?: return@forEach
        occupied += open
        updatedPositions[pkg] = HomeAppPosition(
            xFraction = gridColToFraction(open.first),
            yFraction = gridRowToFraction(open.second)
        )
    }

    return state.copy(
        homeFolders = updatedFolders,
        homeAppPositions = updatedPositions
    )
}

fun addHomeWidgetToGridState(
    state: LauncherUiState,
    appWidgetId: Int,
    pageIndex: Int,
    colSpan: Int = 4,
    rowSpan: Int = 2
): LauncherUiState {
    val safePage = pageIndex.coerceIn(0, (state.homePageCount - 1).coerceAtLeast(0))
    val w = colSpan.coerceIn(1, HOME_GRID_COLS)
    val h = rowSpan.coerceIn(1, HOME_GRID_ROWS)

    val packagesInFolders = state.homeFolders.flatMap { it.packages }.toSet()
    val pageFolders = state.homeFolders.filter { it.pageIndex == safePage }
    val pageWidgets = state.homeWidgets.filter { it.pageIndex == safePage }
    val pageApps = state.pinnedPackages.filter { pkg ->
        pkg !in packagesInFolders && (state.homeAppPages[pkg] ?: 0) == safePage
    }
    val resolved = resolveHomePageGrid(
        pageFolders = pageFolders,
        pageAppPackages = pageApps,
        homeAppPositions = state.homeAppPositions,
        pageWidgets = pageWidgets,
        allowOverlap = state.allowHomeOverlap
    )
    val widgetOnlyOccupied = pageWidgets.flatMap { widgetCellsFor(it) }.toSet()
    val openPos = findFirstOpenWidgetRect(resolved.occupiedCells, w, h)
        ?: findFirstOpenWidgetRect(widgetOnlyOccupied, w, h)
        ?: (0 to 0)

    val newWidget = HomeWidgetItem(
        appWidgetId = appWidgetId,
        pageIndex = safePage,
        col = openPos.first.coerceIn(0, HOME_GRID_COLS - w),
        row = openPos.second.coerceIn(0, HOME_GRID_ROWS - h),
        colSpan = w,
        rowSpan = h
    )
    val addedState = state.copy(homeWidgets = state.homeWidgets + newWidget)
    return if (state.allowHomeOverlap) addedState else relocateItemsUnderWidget(addedState, newWidget)
}

fun moveHomeWidgetOnGridState(
    state: LauncherUiState,
    appWidgetId: Int,
    targetPage: Int,
    targetCol: Int,
    targetRow: Int,
    targetColSpan: Int? = null,
    targetRowSpan: Int? = null
): LauncherUiState {
    val current = state.homeWidgets.firstOrNull { it.appWidgetId == appWidgetId } ?: return state
    val safePage = targetPage.coerceAtLeast(0)
    val nextPageCount = maxOf(state.homePageCount.coerceAtLeast(1), safePage + 1)
    val desiredW = (targetColSpan ?: current.colSpan).coerceIn(1, HOME_GRID_COLS)
    val desiredH = (targetRowSpan ?: current.rowSpan).coerceIn(1, HOME_GRID_ROWS)
    val clampedCol = targetCol.coerceIn(0, HOME_GRID_COLS - desiredW)
    val clampedRow = targetRow.coerceIn(0, HOME_GRID_ROWS - desiredH)
    val updatedWidget = current.copy(
        pageIndex = safePage,
        col = clampedCol,
        row = clampedRow,
        colSpan = desiredW,
        rowSpan = desiredH
    )
    val updatedState = state.copy(
        homeWidgets = state.homeWidgets.map { if (it.appWidgetId == appWidgetId) updatedWidget else it },
        homePageCount = nextPageCount
    )
    return if (state.allowHomeOverlap) updatedState else relocateItemsUnderWidget(updatedState, updatedWidget)
}

fun findBottomRightFirstFreeCell(occupied: Set<Pair<Int, Int>>): Pair<Int, Int>? {
    for (r in (HOME_GRID_ROWS - 1) downTo 0) {
        for (c in (HOME_GRID_COLS - 1) downTo 0) {
            if ((c to r) !in occupied) return c to r
        }
    }
    return null
}

fun addAppsBottomRightToTopLeftState(
    state: LauncherUiState,
    packageNames: Collection<String>,
    preferredStartPage: Int = 0
): LauncherUiState {
    val packagesInFolders = state.homeFolders.flatMap { it.packages }.toSet()
    val toAdd = packageNames.distinct().filter {
        it.isNotBlank() && it !in state.pinnedPackages && it !in packagesInFolders
    }
    if (toAdd.isEmpty()) return state

    val updatedPinned = state.pinnedPackages.toMutableList()
    val updatedPages = state.homeAppPages.toMutableMap()
    val updatedPositions = state.homeAppPositions.toMutableMap()
    var nextPageCount = maxOf(state.homePageCount.coerceAtLeast(1), preferredStartPage + 1)

    // Ensure existing loose Home apps preserve their current resolved cells so newly added apps never shift them.
    for (p in 0 until nextPageCount) {
        val pageFolders = state.homeFolders.filter { it.pageIndex == p }
        val pageWidgets = state.homeWidgets.filter { it.pageIndex == p }
        val pageApps = updatedPinned.filter { pkg ->
            pkg !in packagesInFolders && (updatedPages[pkg] ?: 0) == p
        }
        val resolved = resolveHomePageGrid(
            pageFolders = pageFolders,
            pageAppPackages = pageApps,
            homeAppPositions = updatedPositions,
            pageWidgets = pageWidgets,
            allowOverlap = state.allowHomeOverlap
        )
        resolved.appCells.forEach { (pkg, cell) ->
            if (pkg !in updatedPositions) {
                updatedPositions[pkg] = HomeAppPosition(
                    xFraction = gridColToFraction(cell.first),
                    yFraction = gridRowToFraction(cell.second)
                )
            }
        }
    }

    toAdd.forEach { pkg ->
        var targetPage = preferredStartPage.coerceAtLeast(0)
        while (true) {
            nextPageCount = maxOf(nextPageCount, targetPage + 1)
            val pageFolders = state.homeFolders.filter { it.pageIndex == targetPage }
            val pageWidgets = state.homeWidgets.filter { it.pageIndex == targetPage }
            val pageApps = updatedPinned.filter { p ->
                p !in packagesInFolders && (updatedPages[p] ?: 0) == targetPage
            }
            val resolved = resolveHomePageGrid(
                pageFolders = pageFolders,
                pageAppPackages = pageApps,
                homeAppPositions = updatedPositions,
                pageWidgets = pageWidgets,
                allowOverlap = false
            )
            val freeCell = findBottomRightFirstFreeCell(resolved.occupiedCells)
            if (freeCell != null) {
                updatedPinned.add(pkg)
                updatedPages[pkg] = targetPage
                updatedPositions[pkg] = HomeAppPosition(
                    xFraction = gridColToFraction(freeCell.first),
                    yFraction = gridRowToFraction(freeCell.second)
                )
                break
            }
            targetPage += 1
        }
    }

    return state.copy(
        pinnedPackages = updatedPinned,
        homeAppPages = updatedPages,
        homeAppPositions = updatedPositions,
        homePageCount = nextPageCount
    )
}
