package com.minimal.launcher.data

import android.content.Context
import android.content.SharedPreferences
import com.minimal.launcher.ui.MAX_HOME_GRID_COLS
import com.minimal.launcher.ui.MAX_HOME_GRID_ROWS
import com.minimal.launcher.ui.MIN_HOME_GRID_COLS
import com.minimal.launcher.ui.MIN_HOME_GRID_ROWS
import org.json.JSONArray
import org.json.JSONObject

/**
 * Lightweight JSON-backed persistence over SharedPreferences for launcher categories,
 * app-to-category assignments, pinned apps, hidden apps, and minimalist preferences.
 */
class LauncherStorage(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): LauncherStateData {
        val setupCompleted = prefs.getBoolean(KEY_SETUP_COMPLETED, false)
        val bottomAlignedApps = prefs.getBoolean(KEY_BOTTOM_ALIGNED_APPS, false)
        val folderMatrixSize = 2
        val drawerTransparencyPercent = prefs.getInt(KEY_DRAWER_TRANSPARENCY, 20).coerceIn(0, 100)
        val folderTransparencyPercent = prefs.getInt(KEY_FOLDER_TRANSPARENCY, 22).coerceIn(0, 100)
        val folderSortMode = FolderSortMode.fromId(prefs.getString(KEY_FOLDER_SORT_MODE, null))
        val themeMode = LauncherThemeMode.fromId(prefs.getString(KEY_THEME_MODE, null))
        val drawerBackgroundMode = DrawerBackgroundMode.fromId(prefs.getString(KEY_DRAWER_BG_MODE, null))
        val iconPackMode = IconPackMode.fromId(prefs.getString(KEY_ICON_PACK_MODE, null))
        val iconPackTonePercent = prefs.getInt(KEY_ICON_PACK_TONE, 8).coerceIn(0, 100)
        val iconPackUseMaterialYou = prefs.getBoolean(KEY_ICON_PACK_MATERIAL_YOU, false)
        val thirdPartyIconPack = prefs.getString(KEY_THIRD_PARTY_ICON_PACK, null)?.takeIf { it.isNotBlank() }
        val dockIconSizeDp = prefs.getInt(KEY_DOCK_ICON_SIZE, 40).coerceIn(20, 64)
        val homeIconSizeDp = prefs.getInt(KEY_HOME_ICON_SIZE, 34).coerceIn(20, 72)
        val drawerIconSizeDp = prefs.getInt(KEY_DRAWER_ICON_SIZE, 40).coerceIn(20, 72)
        val showDock = prefs.getBoolean(KEY_SHOW_DOCK, true)
        val wallpaperId = prefs.getString(KEY_WALLPAPER_ID, "system") ?: "system"
        val swipeUp = GestureAction.fromId(prefs.getString(KEY_SWIPE_UP, null), GestureAction.OPEN_DRAWER)
        val swipeDown = GestureAction.fromId(prefs.getString(KEY_SWIPE_DOWN, null), GestureAction.OPEN_NOTIFICATIONS)
        val doubleTap = GestureAction.fromId(prefs.getString(KEY_DOUBLE_TAP, null), GestureAction.OPEN_SEARCH)
        val pinchIn = GestureAction.fromId(prefs.getString(KEY_PINCH_IN, null), GestureAction.EDIT_HOME)
        val pinchOut = GestureAction.fromId(prefs.getString(KEY_PINCH_OUT, null), GestureAction.EDIT_HOME)
        val twoFingerSwipeUp = GestureAction.fromId(prefs.getString(KEY_TWO_FINGER_SWIPE_UP, null), GestureAction.OPEN_SETTINGS)
        val twoFingerSwipeDown = GestureAction.fromId(prefs.getString(KEY_TWO_FINGER_SWIPE_DOWN, null), GestureAction.TOGGLE_MINIMAL_MODE)
        val gestureAppTargets = parseStringMap(prefs.getString(KEY_GESTURE_APP_TARGETS, null))
        val homePageCount = prefs.getInt(KEY_HOME_PAGE_COUNT, 1).coerceAtLeast(1)
        val homeAppPages = parseStringIntMap(prefs.getString(KEY_HOME_APP_PAGES, null))
        val homeWidgets = parseHomeWidgets(prefs.getString(KEY_HOME_WIDGETS, null))
        val showHomeApps = prefs.getBoolean(KEY_SHOW_HOME_APPS, true)
        val useHomeSubgrid = prefs.getBoolean(KEY_USE_HOME_SUBGRID, false)
        val allowHomeOverlap = prefs.getBoolean(KEY_ALLOW_HOME_OVERLAP, false)
        val autoAddNewAppsToHome = prefs.getBoolean(KEY_AUTO_ADD_NEW_APPS_HOME, true)
        val homeFreeMode = prefs.getBoolean(KEY_HOME_FREE_MODE, true)
        val homeAppPositions = parseHomeAppPositions(prefs.getString(KEY_HOME_APP_POSITIONS, null))
        val homeFolders = parseHomeFolders(prefs.getString(KEY_HOME_FOLDERS, null))
        val homeGridCols = prefs.getInt(KEY_HOME_GRID_COLS, 4).coerceIn(MIN_HOME_GRID_COLS, MAX_HOME_GRID_COLS)
        val homeGridRows = prefs.getInt(KEY_HOME_GRID_ROWS, 5).coerceIn(MIN_HOME_GRID_ROWS, MAX_HOME_GRID_ROWS)
        val drawerGridCols = prefs.getInt(KEY_DRAWER_GRID_COLS, 4).coerceIn(2, 8)
        val drawerGridRows = prefs.getInt(KEY_DRAWER_GRID_ROWS, 6).coerceIn(2, 12)
        val dockGridCols = prefs.getInt(KEY_DOCK_GRID_COLS, 5).coerceIn(1, 8)
        val dockGridRows = prefs.getInt(KEY_DOCK_GRID_ROWS, 1).coerceIn(1, 3)
        val useDrawerFolders = prefs.getBoolean(KEY_USE_DRAWER_FOLDERS, false)
        val drawerStyle = prefs.getString(KEY_APP_DRAWER_STYLE, null)?.let { AppDrawerStyle.fromId(it) }
            ?: if (useDrawerFolders) AppDrawerStyle.FOLDERS else AppDrawerStyle.VERTICAL_GRID
        val minimalMode = prefs.getBoolean(KEY_MINIMAL_MODE, false)
        val enableBlurBehindOverlays = prefs.getBoolean(KEY_ENABLE_BLUR_OVERLAYS, true)
        val workProfileMode = WorkProfileDisplayMode.fromId(prefs.getString(KEY_WORK_PROFILE_MODE, null))
        val spacingConfig = parseSpacingConfig(prefs.getString(KEY_SPACING_CONFIG, null))
        val drawerFolders = parseDrawerFolders(prefs.getString(KEY_DRAWER_FOLDERS, null))
        val clonedApps = parseClonedApps(prefs.getString(KEY_CLONED_APPS, null))
        val lastSeenChangelogVersionCode = prefs.getInt(KEY_LAST_SEEN_CHANGELOG_CODE, 0)

        val categories = if (prefs.contains(KEY_CATEGORIES)) {
            parseCategories(prefs.getString(KEY_CATEGORIES, null))
        } else {
            DefaultCategories.initial
        }

        val assignments = parseStringMap(prefs.getString(KEY_ASSIGNMENTS, null))
        val pinned = parseStringList(prefs.getString(KEY_PINNED, null))
        val dock = parseStringList(prefs.getString(KEY_DOCK, null)).take(24)
        val hidden = parseStringList(prefs.getString(KEY_HIDDEN, null)).toSet()

        return LauncherStateData(
            setupCompleted = setupCompleted,
            categories = categories,
            assignments = assignments,
            pinnedPackages = pinned,
            dockPackages = dock,
            hiddenPackages = hidden,
            bottomAlignedApps = bottomAlignedApps,
            folderMatrixSize = folderMatrixSize,
            drawerTransparencyPercent = drawerTransparencyPercent,
            folderTransparencyPercent = folderTransparencyPercent,
            folderSortMode = folderSortMode,
            themeMode = themeMode,
            drawerBackgroundMode = drawerBackgroundMode,
            iconPackMode = iconPackMode,
            iconPackTonePercent = iconPackTonePercent,
            iconPackUseMaterialYou = iconPackUseMaterialYou,
            thirdPartyIconPackPackage = thirdPartyIconPack,
            dockIconSizeDp = dockIconSizeDp,
            homeIconSizeDp = homeIconSizeDp,
            drawerIconSizeDp = drawerIconSizeDp,
            showDock = showDock,
            wallpaperId = wallpaperId,
            swipeUpAction = swipeUp,
            swipeDownAction = swipeDown,
            doubleTapAction = doubleTap,
            pinchInAction = pinchIn,
            pinchOutAction = pinchOut,
            twoFingerSwipeUpAction = twoFingerSwipeUp,
            twoFingerSwipeDownAction = twoFingerSwipeDown,
            gestureAppTargets = gestureAppTargets,
            homePageCount = homePageCount,
            homeAppPages = homeAppPages,
            homeWidgets = homeWidgets,
            showHomeApps = showHomeApps,
            useHomeSubgrid = useHomeSubgrid,
            allowHomeOverlap = allowHomeOverlap,
            autoAddNewAppsToHome = autoAddNewAppsToHome,
            homeFreeMode = homeFreeMode,
            homeAppPositions = homeAppPositions,
            homeFolders = homeFolders,
            homeGridCols = homeGridCols,
            homeGridRows = homeGridRows,
            drawerGridCols = drawerGridCols,
            drawerGridRows = drawerGridRows,
            dockGridCols = dockGridCols,
            dockGridRows = dockGridRows,
            drawerStyle = drawerStyle,
            useDrawerFolders = drawerStyle == AppDrawerStyle.FOLDERS,
            minimalMode = minimalMode,
            enableBlurBehindOverlays = enableBlurBehindOverlays,
            workProfileMode = workProfileMode,
            spacingConfig = spacingConfig,
            drawerFolders = drawerFolders,
            clonedApps = clonedApps,
            lastSeenChangelogVersionCode = lastSeenChangelogVersionCode
        )
    }

    fun save(state: LauncherStateData) {
        prefs.edit()
            .putBoolean(KEY_SETUP_COMPLETED, state.setupCompleted)
            .putBoolean(KEY_BOTTOM_ALIGNED_APPS, state.bottomAlignedApps)
            .putInt(KEY_FOLDER_MATRIX_SIZE, state.folderMatrixSize)
            .putInt(KEY_DRAWER_TRANSPARENCY, state.drawerTransparencyPercent.coerceIn(0, 100))
            .putInt(KEY_FOLDER_TRANSPARENCY, state.folderTransparencyPercent.coerceIn(0, 100))
            .putString(KEY_FOLDER_SORT_MODE, state.folderSortMode.id)
            .putString(KEY_THEME_MODE, state.themeMode.id)
            .putString(KEY_DRAWER_BG_MODE, state.drawerBackgroundMode.id)
            .putString(KEY_ICON_PACK_MODE, state.iconPackMode.id)
            .putInt(KEY_ICON_PACK_TONE, state.iconPackTonePercent.coerceIn(0, 100))
            .putBoolean(KEY_ICON_PACK_MATERIAL_YOU, state.iconPackUseMaterialYou)
            .putString(KEY_THIRD_PARTY_ICON_PACK, state.thirdPartyIconPackPackage ?: "")
            .putInt(KEY_DOCK_ICON_SIZE, state.dockIconSizeDp.coerceIn(20, 64))
            .putInt(KEY_HOME_ICON_SIZE, state.homeIconSizeDp.coerceIn(20, 72))
            .putInt(KEY_DRAWER_ICON_SIZE, state.drawerIconSizeDp.coerceIn(20, 72))
            .putBoolean(KEY_SHOW_DOCK, state.showDock)
            .putString(KEY_WALLPAPER_ID, state.wallpaperId)
            .putString(KEY_SWIPE_UP, state.swipeUpAction.id)
            .putString(KEY_SWIPE_DOWN, state.swipeDownAction.id)
            .putString(KEY_DOUBLE_TAP, state.doubleTapAction.id)
            .putString(KEY_PINCH_IN, state.pinchInAction.id)
            .putString(KEY_PINCH_OUT, state.pinchOutAction.id)
            .putString(KEY_TWO_FINGER_SWIPE_UP, state.twoFingerSwipeUpAction.id)
            .putString(KEY_TWO_FINGER_SWIPE_DOWN, state.twoFingerSwipeDownAction.id)
            .putString(KEY_GESTURE_APP_TARGETS, serializeStringMap(state.gestureAppTargets))
            .putInt(KEY_HOME_PAGE_COUNT, state.homePageCount.coerceAtLeast(1))
            .putString(KEY_HOME_APP_PAGES, serializeStringIntMap(state.homeAppPages))
            .putString(KEY_HOME_WIDGETS, serializeHomeWidgets(state.homeWidgets))
            .putBoolean(KEY_SHOW_HOME_APPS, state.showHomeApps)
            .putBoolean(KEY_USE_HOME_SUBGRID, state.useHomeSubgrid)
            .putBoolean(KEY_ALLOW_HOME_OVERLAP, state.allowHomeOverlap)
            .putBoolean(KEY_AUTO_ADD_NEW_APPS_HOME, state.autoAddNewAppsToHome)
            .putBoolean(KEY_HOME_FREE_MODE, state.homeFreeMode)
            .putString(KEY_HOME_APP_POSITIONS, serializeHomeAppPositions(state.homeAppPositions))
            .putString(KEY_HOME_FOLDERS, serializeHomeFolders(state.homeFolders))
            .putInt(KEY_HOME_GRID_COLS, state.homeGridCols.coerceIn(MIN_HOME_GRID_COLS, MAX_HOME_GRID_COLS))
            .putInt(KEY_HOME_GRID_ROWS, state.homeGridRows.coerceIn(MIN_HOME_GRID_ROWS, MAX_HOME_GRID_ROWS))
            .putInt(KEY_DRAWER_GRID_COLS, state.drawerGridCols.coerceIn(2, 8))
            .putInt(KEY_DRAWER_GRID_ROWS, state.drawerGridRows.coerceIn(2, 12))
            .putInt(KEY_DOCK_GRID_COLS, state.dockGridCols.coerceIn(1, 8))
            .putInt(KEY_DOCK_GRID_ROWS, state.dockGridRows.coerceIn(1, 3))
            .putString(KEY_APP_DRAWER_STYLE, state.drawerStyle.id)
            .putBoolean(KEY_USE_DRAWER_FOLDERS, state.drawerStyle == AppDrawerStyle.FOLDERS)
            .putBoolean(KEY_MINIMAL_MODE, state.minimalMode)
            .putBoolean(KEY_ENABLE_BLUR_OVERLAYS, state.enableBlurBehindOverlays)
            .putString(KEY_WORK_PROFILE_MODE, state.workProfileMode.id)
            .putString(KEY_SPACING_CONFIG, serializeSpacingConfig(state.spacingConfig))
            .putString(KEY_DRAWER_FOLDERS, serializeDrawerFolders(state.drawerFolders))
            .putString(KEY_CLONED_APPS, serializeClonedApps(state.clonedApps.take(MAX_CLONES)))
            .putInt(KEY_LAST_SEEN_CHANGELOG_CODE, state.lastSeenChangelogVersionCode)
            .putString(KEY_CATEGORIES, serializeCategories(state.categories))
            .putString(KEY_ASSIGNMENTS, serializeStringMap(state.assignments))
            .putString(KEY_PINNED, serializeStringList(state.pinnedPackages))
            .putString(KEY_DOCK, serializeStringList(state.dockPackages.take(24)))
            .putString(KEY_HIDDEN, serializeStringList(state.hiddenPackages.toList()))
            .apply()
    }

    private fun parseCategories(raw: String?): List<AppCategory> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val array = JSONArray(raw)
            buildList(array.length()) {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val id = obj.optString("id").trim()
                    val name = obj.optString("name").trim()
                    if (id.isNotEmpty() && name.isNotEmpty()) {
                        add(
                            AppCategory(
                                id = id,
                                name = name,
                                description = obj.optString("description", "")
                            )
                        )
                    }
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun serializeCategories(categories: List<AppCategory>): String {
        val array = JSONArray()
        categories.forEach { category ->
            array.put(
                JSONObject().apply {
                    put("id", category.id)
                    put("name", category.name)
                    put("description", category.description)
                }
            )
        }
        return array.toString()
    }

    private fun parseStringMap(raw: String?): Map<String, String> {
        if (raw.isNullOrBlank()) return emptyMap()
        return try {
            val obj = JSONObject(raw)
            buildMap {
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    put(key, obj.getString(key))
                }
            }
        } catch (_: Exception) {
            emptyMap()
        }
    }

    private fun serializeStringMap(map: Map<String, String>): String {
        val obj = JSONObject()
        map.forEach { (k, v) -> obj.put(k, v) }
        return obj.toString()
    }

    private fun parseStringList(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val array = JSONArray(raw)
            buildList(array.length()) {
                for (i in 0 until array.length()) {
                    val value = array.optString(i).trim()
                    if (value.isNotEmpty()) add(value)
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun serializeStringList(items: List<String>): String {
        val array = JSONArray()
        items.forEach { array.put(it) }
        return array.toString()
    }

    private fun parseStringIntMap(raw: String?): Map<String, Int> {
        if (raw.isNullOrBlank()) return emptyMap()
        return try {
            val obj = JSONObject(raw)
            buildMap {
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    put(key, obj.optInt(key, 0).coerceAtLeast(0))
                }
            }
        } catch (_: Exception) {
            emptyMap()
        }
    }

    private fun serializeStringIntMap(map: Map<String, Int>): String {
        val obj = JSONObject()
        map.forEach { (k, v) -> obj.put(k, v) }
        return obj.toString()
    }

    private fun parseHomeWidgets(raw: String?): List<HomeWidgetItem> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val array = JSONArray(raw)
            val fallbackRowByPage = mutableMapOf<Int, Int>()
            buildList(array.length()) {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val id = obj.optInt("id", -1)
                    val page = obj.optInt("page", 0).coerceAtLeast(0)
                    if (id >= 0) {
                        val col = obj.optInt("col", 0).coerceIn(0, 3)
                        val row = if (obj.has("row")) {
                            obj.optInt("row", 0).coerceIn(0, 4)
                        } else {
                            val next = fallbackRowByPage[page] ?: 0
                            fallbackRowByPage[page] = (next + 2).coerceAtMost(4)
                            next
                        }
                        val colSpan = obj.optInt("colSpan", 4).coerceIn(1, 4 - col)
                        val rowSpan = obj.optInt("rowSpan", 2).coerceIn(1, 5 - row)
                        add(
                            HomeWidgetItem(
                                appWidgetId = id,
                                pageIndex = page,
                                col = col,
                                row = row,
                                colSpan = colSpan,
                                rowSpan = rowSpan,
                                isPlaceholder = obj.optBoolean("placeholder", false),
                                placeholderLabel = obj.optString("label", "")
                            )
                        )
                    }
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun serializeHomeWidgets(items: List<HomeWidgetItem>): String {
        val array = JSONArray()
        items.forEach { item ->
            array.put(
                JSONObject().apply {
                    put("id", item.appWidgetId)
                    put("page", item.pageIndex)
                    put("col", item.col)
                    put("row", item.row)
                    put("colSpan", item.colSpan)
                    put("rowSpan", item.rowSpan)
                    if (item.isPlaceholder) {
                        put("placeholder", true)
                        put("label", item.placeholderLabel)
                    }
                }
            )
        }
        return array.toString()
    }

    private fun parseHomeAppPositions(raw: String?): Map<String, HomeAppPosition> {
        if (raw.isNullOrBlank()) return emptyMap()
        return try {
            val obj = JSONObject(raw)
            buildMap {
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val pkg = keys.next()
                    val pos = obj.optJSONObject(pkg) ?: continue
                    val x = pos.optDouble("x", 0.0).toFloat().coerceIn(0f, 1f)
                    val y = pos.optDouble("y", 0.0).toFloat().coerceIn(0f, 1f)
                    put(pkg, HomeAppPosition(xFraction = x, yFraction = y))
                }
            }
        } catch (_: Exception) {
            emptyMap()
        }
    }

    private fun serializeHomeAppPositions(positions: Map<String, HomeAppPosition>): String {
        val obj = JSONObject()
        positions.forEach { (pkg, pos) ->
            obj.put(
                pkg,
                JSONObject().apply {
                    put("x", pos.xFraction.coerceIn(0f, 1f).toDouble())
                    put("y", pos.yFraction.coerceIn(0f, 1f).toDouble())
                }
            )
        }
        return obj.toString()
    }

    private fun parseHomeFolders(raw: String?): List<HomeFolderItem> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val id = obj.optString("id")
                    val name = obj.optString("name", "Category")
                    val page = obj.optInt("page", 0).coerceAtLeast(0)
                    val x = obj.optDouble("x", 0.5).toFloat().coerceIn(0f, 1f)
                    val y = obj.optDouble("y", 0.5).toFloat().coerceIn(0f, 1f)
                    val pkgArr = obj.optJSONArray("pkgs") ?: JSONArray()
                    val pkgs = buildList {
                        for (j in 0 until pkgArr.length()) {
                            pkgArr.optString(j).takeIf { it.isNotBlank() }?.let { add(it) }
                        }
                    }
                    val style = HomeFolderStyle.fromId(obj.optString("style", null))
                    if (id.isNotBlank() && pkgs.isNotEmpty()) {
                        add(HomeFolderItem(id = id, name = name, pageIndex = page, packages = pkgs, xFraction = x, yFraction = y, style = style))
                    }
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun serializeHomeFolders(folders: List<HomeFolderItem>): String {
        val array = JSONArray()
        folders.forEach { f ->
            array.put(
                JSONObject().apply {
                    put("id", f.id)
                    put("name", f.name)
                    put("page", f.pageIndex)
                    put("x", f.xFraction.coerceIn(0f, 1f).toDouble())
                    put("y", f.yFraction.coerceIn(0f, 1f).toDouble())
                    put("pkgs", JSONArray(f.packages))
                    put("style", f.style.id)
                }
            )
        }
        return array.toString()
    }

    private fun parseSpacingConfig(raw: String?): LauncherSpacingConfig {
        if (raw.isNullOrBlank()) return LauncherSpacingConfig()
        return try {
            val obj = JSONObject(raw)
            val homeObj = obj.optJSONObject("home")
            val folderObj = obj.optJSONObject("folder")
            val drawerObj = obj.optJSONObject("drawer")
            LauncherSpacingConfig(
                home = HomeSpacingConfig(
                    horizontalMarginDp = (homeObj?.optInt("hMargin", 16) ?: 16).coerceIn(0, 48),
                    verticalMarginDp = (homeObj?.optInt("vMargin", 12) ?: 12).coerceIn(0, 48),
                    cellSpacingDp = (homeObj?.optInt("cellGap", 6) ?: 6).coerceIn(0, 24),
                    dockTopMarginDp = (homeObj?.optInt("dockTop", 12) ?: 12).coerceIn(0, 36),
                    dockBottomMarginDp = (homeObj?.optInt("dockBottom", 4) ?: 4).coerceIn(0, 36),
                    iconLabelGapDp = (homeObj?.optInt("iconLabelGap", 4) ?: 4).coerceIn(0, 16)
                ),
                folder = FolderSpacingConfig(
                    internalGridSpacingDp = (folderObj?.optInt("gridGap", 8) ?: 8).coerceIn(0, 24),
                    containerPaddingDp = (folderObj?.optInt("padding", 16) ?: 16).coerceIn(4, 36),
                    iconLabelGapDp = (folderObj?.optInt("iconLabelGap", 6) ?: 6).coerceIn(0, 16)
                ),
                drawer = DrawerSpacingConfig(
                    horizontalMarginDp = (drawerObj?.optInt("hMargin", 16) ?: 16).coerceIn(0, 48),
                    verticalMarginDp = (drawerObj?.optInt("vMargin", 12) ?: 12).coerceIn(0, 48),
                    itemRowSpacingDp = (drawerObj?.optInt("rowGap", 10) ?: 10).coerceIn(0, 28),
                    itemColSpacingDp = (drawerObj?.optInt("colGap", 8) ?: 8).coerceIn(0, 24),
                    topBarClearanceDp = (drawerObj?.optInt("topClearance", 8) ?: 8).coerceIn(0, 36)
                )
            )
        } catch (_: Exception) {
            LauncherSpacingConfig()
        }
    }

    private fun serializeSpacingConfig(config: LauncherSpacingConfig): String {
        return JSONObject().apply {
            put("home", JSONObject().apply {
                put("hMargin", config.home.horizontalMarginDp)
                put("vMargin", config.home.verticalMarginDp)
                put("cellGap", config.home.cellSpacingDp)
                put("dockTop", config.home.dockTopMarginDp)
                put("dockBottom", config.home.dockBottomMarginDp)
                put("iconLabelGap", config.home.iconLabelGapDp)
            })
            put("folder", JSONObject().apply {
                put("gridGap", config.folder.internalGridSpacingDp)
                put("padding", config.folder.containerPaddingDp)
                put("iconLabelGap", config.folder.iconLabelGapDp)
            })
            put("drawer", JSONObject().apply {
                put("hMargin", config.drawer.horizontalMarginDp)
                put("vMargin", config.drawer.verticalMarginDp)
                put("rowGap", config.drawer.itemRowSpacingDp)
                put("colGap", config.drawer.itemColSpacingDp)
                put("topClearance", config.drawer.topBarClearanceDp)
            })
        }.toString()
    }

    private fun parseDrawerFolders(raw: String?): List<DrawerFolderItem> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val array = JSONArray(raw)
            buildList(array.length()) {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val id = obj.optString("id").trim()
                    val name = obj.optString("name").trim()
                    val pkgArr = obj.optJSONArray("pkgs") ?: JSONArray()
                    val pkgs = buildList {
                        for (j in 0 until pkgArr.length()) {
                            pkgArr.optString(j).takeIf { it.isNotBlank() }?.let { add(it) }
                        }
                    }
                    if (id.isNotEmpty() && name.isNotEmpty()) {
                        add(DrawerFolderItem(id = id, name = name, packages = pkgs))
                    }
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun serializeDrawerFolders(folders: List<DrawerFolderItem>): String {
        val array = JSONArray()
        folders.forEach { f ->
            array.put(JSONObject().apply {
                put("id", f.id)
                put("name", f.name)
                put("pkgs", JSONArray(f.packages))
            })
        }
        return array.toString()
    }

    private fun parseClonedApps(raw: String?): List<ClonedAppEntry> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val array = JSONArray(raw)
            buildList(array.length()) {
                for (i in 0 until array.length()) {
                    if (size >= MAX_CLONES) break
                    val obj = array.optJSONObject(i) ?: continue
                    val id = obj.optString("id").trim()
                    val pkg = obj.optString("pkg").trim()
                    val label = obj.optString("label").trim()
                    val profileIndex = obj.optInt("profileIndex", i + 1).coerceAtLeast(1)
                    if (id.isNotEmpty() && pkg.isNotEmpty() && label.isNotEmpty()) {
                        add(ClonedAppEntry(id = id, packageName = pkg, label = label, profileIndex = profileIndex))
                    }
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun serializeClonedApps(clones: List<ClonedAppEntry>): String {
        val array = JSONArray()
        clones.take(MAX_CLONES).forEach { c ->
            array.put(JSONObject().apply {
                put("id", c.id)
                put("pkg", c.packageName)
                put("label", c.label)
                put("profileIndex", c.profileIndex)
            })
        }
        return array.toString()
    }

    fun getLastNotifiedVersion(): String? = prefs.getString(KEY_LAST_NOTIFIED_VERSION, null)

    fun setLastNotifiedVersion(version: String) {
        prefs.edit().putString(KEY_LAST_NOTIFIED_VERSION, version).apply()
    }

    fun getKnownInstalledPackages(): Set<String> =
        parseStringList(prefs.getString(KEY_KNOWN_PACKAGES, null)).toSet()

    fun setKnownInstalledPackages(packages: Set<String>) {
        prefs.edit().putString(KEY_KNOWN_PACKAGES, serializeStringList(packages.toList())).apply()
    }

    fun getLastSettingsSubMenu(): String? = prefs.getString(KEY_LAST_SETTINGS_SUBMENU, null)

    fun setLastSettingsSubMenu(subMenuId: String) {
        prefs.edit().putString(KEY_LAST_SETTINGS_SUBMENU, subMenuId).apply()
    }

    fun isDefaultClockAttempted(): Boolean = prefs.getBoolean(KEY_DEFAULT_CLOCK_ATTEMPTED, false)

    fun setDefaultClockAttempted(attempted: Boolean = true) {
        prefs.edit().putBoolean(KEY_DEFAULT_CLOCK_ATTEMPTED, attempted).apply()
    }

    fun clearAll() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val PREFS_NAME = "minimal_category_launcher"
        private const val KEY_SETUP_COMPLETED = "setup_completed"
        private const val KEY_BOTTOM_ALIGNED_APPS = "bottom_aligned_apps"
        private const val KEY_DRAWER_TRANSPARENCY = "drawer_transparency_percent"
        private const val KEY_FOLDER_TRANSPARENCY = "folder_transparency_percent"
        private const val KEY_FOLDER_SORT_MODE = "folder_sort_mode"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_DRAWER_BG_MODE = "drawer_background_mode"
        private const val KEY_ICON_PACK_MODE = "icon_pack_mode"
        private const val KEY_ICON_PACK_TONE = "icon_pack_tone_percent"
        private const val KEY_ICON_PACK_MATERIAL_YOU = "icon_pack_material_you"
        private const val KEY_THIRD_PARTY_ICON_PACK = "third_party_icon_pack"
        private const val KEY_WALLPAPER_ID = "wallpaper_id"
        private const val KEY_SWIPE_UP = "gesture_swipe_up"
        private const val KEY_SWIPE_DOWN = "gesture_swipe_down"
        private const val KEY_DOUBLE_TAP = "gesture_double_tap"
        private const val KEY_PINCH_IN = "gesture_pinch_in"
        private const val KEY_PINCH_OUT = "gesture_pinch_out"
        private const val KEY_TWO_FINGER_SWIPE_UP = "gesture_two_finger_swipe_up"
        private const val KEY_TWO_FINGER_SWIPE_DOWN = "gesture_two_finger_swipe_down"
        private const val KEY_GESTURE_APP_TARGETS = "gesture_app_targets"
        private const val KEY_MINIMAL_MODE = "minimal_mode"
        private const val KEY_ENABLE_BLUR_OVERLAYS = "enable_blur_overlays"
        private const val KEY_WORK_PROFILE_MODE = "work_profile_mode"
        private const val KEY_SPACING_CONFIG = "spacing_config"
        private const val KEY_DRAWER_FOLDERS = "drawer_folders"
        private const val KEY_CLONED_APPS = "cloned_apps"
        private const val KEY_LAST_SEEN_CHANGELOG_CODE = "last_seen_changelog_code"
        private const val KEY_HOME_PAGE_COUNT = "home_page_count"
        private const val KEY_HOME_APP_PAGES = "home_app_pages"
        private const val KEY_HOME_WIDGETS = "home_widgets"
        private const val KEY_DOCK = "dock_packages"
        private const val KEY_FOLDER_MATRIX_SIZE = "folder_matrix_size"
        private const val KEY_DOCK_ICON_SIZE = "dock_icon_size_dp"
        private const val KEY_HOME_ICON_SIZE = "home_icon_size_dp"
        private const val KEY_DRAWER_ICON_SIZE = "drawer_icon_size_dp"
        private const val KEY_SHOW_DOCK = "show_dock"
        private const val KEY_SHOW_HOME_APPS = "show_home_apps"
        private const val KEY_USE_HOME_SUBGRID = "use_home_subgrid"
        private const val KEY_ALLOW_HOME_OVERLAP = "allow_home_overlap"
        private const val KEY_AUTO_ADD_NEW_APPS_HOME = "auto_add_new_apps_home"
        private const val KEY_HOME_FREE_MODE = "home_free_mode"
        private const val KEY_HOME_APP_POSITIONS = "home_app_positions"
        private const val KEY_HOME_FOLDERS = "home_folders"
        private const val KEY_HOME_GRID_COLS = "home_grid_cols"
        private const val KEY_HOME_GRID_ROWS = "home_grid_rows"
        private const val KEY_DRAWER_GRID_COLS = "drawer_grid_cols"
        private const val KEY_DRAWER_GRID_ROWS = "drawer_grid_rows"
        private const val KEY_DOCK_GRID_COLS = "dock_grid_cols"
        private const val KEY_DOCK_GRID_ROWS = "dock_grid_rows"
        private const val KEY_APP_DRAWER_STYLE = "app_drawer_style"
        private const val KEY_USE_DRAWER_FOLDERS = "use_drawer_folders"
        private const val KEY_LAST_NOTIFIED_VERSION = "last_notified_version"
        private const val KEY_KNOWN_PACKAGES = "known_installed_packages"
        private const val KEY_LAST_SETTINGS_SUBMENU = "last_settings_submenu"
        private const val KEY_DEFAULT_CLOCK_ATTEMPTED = "default_clock_attempted"
        private const val KEY_CATEGORIES = "categories"
        private const val KEY_ASSIGNMENTS = "assignments"
        private const val KEY_PINNED = "pinned_packages"
        private const val KEY_HIDDEN = "hidden_packages"
    }
}
