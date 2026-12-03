package com.minimal.launcher.data

import android.content.Context
import android.net.Uri
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.nio.charset.StandardCharsets
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/**
 * Full local Backup & Restore (.json and .zip) with schema versioning covering
 * Home screen grid layout, Dock, folders, spacing/appearance preferences,
 * gesture mappings, clone metadata, and changelog state.
 */
object LauncherBackupManager {

    const val BACKUP_SCHEMA_VERSION = 1
    private const val ZIP_ENTRY_NAME = "launcher_backup.json"

    data class BackupImportResult(
        val stateData: LauncherStateData,
        val schemaVersion: Int,
        val exportedAtMillis: Long
    )

    fun exportToJson(state: LauncherStateData, appVersionCode: Int): String {
        val root = JSONObject().apply {
            put("schemaVersion", BACKUP_SCHEMA_VERSION)
            put("appVersionCode", appVersionCode)
            put("exportedAtMillis", System.currentTimeMillis())

            put("setupCompleted", state.setupCompleted)
            put("themeMode", state.themeMode.id)
            put("drawerBackgroundMode", state.drawerBackgroundMode.id)
            put("drawerTransparencyPercent", state.drawerTransparencyPercent)
            put("folderTransparencyPercent", state.drawerTransparencyPercent)
            put("enableBlurBehindOverlays", state.enableBlurBehindOverlays)
            put("minimalMode", state.minimalMode)
            put("iconPackMode", state.iconPackMode.id)
            put("iconPackTonePercent", state.iconPackTonePercent)
            put("iconPackUseMaterialYou", state.iconPackUseMaterialYou)
            put("thirdPartyIconPackPackage", state.thirdPartyIconPackPackage ?: "")
            put("dockIconSizeDp", state.dockIconSizeDp)
            put("homeIconSizeDp", state.homeIconSizeDp)
            put("drawerIconSizeDp", state.drawerIconSizeDp)
            put("showDock", state.showDock)
            put("wallpaperId", state.wallpaperId)

            put("drawerStyle", state.drawerStyle.id)
            put("folderSortMode", state.folderSortMode.id)
            put("workProfileMode", state.workProfileMode.id)
            put("bottomAlignedApps", state.bottomAlignedApps)

            put("homePageCount", state.homePageCount)
            put("homeGridCols", state.homeGridCols)
            put("homeGridRows", state.homeGridRows)
            put("drawerGridCols", state.drawerGridCols)
            put("drawerGridRows", state.drawerGridRows)
            put("dockGridCols", state.dockGridCols)
            put("dockGridRows", state.dockGridRows)
            put("showHomeApps", state.showHomeApps)
            put("useHomeSubgrid", state.useHomeSubgrid)
            put("allowHomeOverlap", state.allowHomeOverlap)
            put("autoAddNewAppsToHome", state.autoAddNewAppsToHome)
            put("homeFreeMode", state.homeFreeMode)
            put("lastSeenChangelogVersionCode", state.lastSeenChangelogVersionCode)

            put("gestures", JSONObject().apply {
                put("swipeUp", state.swipeUpAction.id)
                put("swipeDown", state.swipeDownAction.id)
                put("doubleTap", state.doubleTapAction.id)
                put("pinchIn", state.pinchInAction.id)
                put("pinchOut", state.pinchOutAction.id)
                put("twoFingerSwipeUp", state.twoFingerSwipeUpAction.id)
                put("twoFingerSwipeDown", state.twoFingerSwipeDownAction.id)
                put("appTargets", JSONObject().apply {
                    state.gestureAppTargets.forEach { (k, v) -> put(k, v) }
                })
            })

            put("spacing", JSONObject().apply {
                put("home", JSONObject().apply {
                    put("hMargin", state.spacingConfig.home.horizontalMarginDp)
                    put("vMargin", state.spacingConfig.home.verticalMarginDp)
                    put("cellGap", state.spacingConfig.home.cellSpacingDp)
                    put("dockTop", state.spacingConfig.home.dockTopMarginDp)
                    put("dockBottom", state.spacingConfig.home.dockBottomMarginDp)
                    put("iconLabelGap", state.spacingConfig.home.iconLabelGapDp)
                })
                put("folder", JSONObject().apply {
                    put("gridGap", state.spacingConfig.folder.internalGridSpacingDp)
                    put("padding", state.spacingConfig.folder.containerPaddingDp)
                    put("iconLabelGap", state.spacingConfig.folder.iconLabelGapDp)
                })
                put("drawer", JSONObject().apply {
                    put("hMargin", state.spacingConfig.drawer.horizontalMarginDp)
                    put("vMargin", state.spacingConfig.drawer.verticalMarginDp)
                    put("rowGap", state.spacingConfig.drawer.itemRowSpacingDp)
                    put("colGap", state.spacingConfig.drawer.itemColSpacingDp)
                    put("topClearance", state.spacingConfig.drawer.topBarClearanceDp)
                })
            })

            put("categories", JSONArray().apply {
                state.categories.forEach { cat ->
                    put(JSONObject().apply {
                        put("id", cat.id)
                        put("name", cat.name)
                        put("description", cat.description)
                    })
                }
            })
            put("assignments", JSONObject().apply {
                state.assignments.forEach { (k, v) -> put(k, v) }
            })
            put("pinnedPackages", JSONArray(state.pinnedPackages))
            put("dockPackages", JSONArray(state.dockPackages))
            put("hiddenPackages", JSONArray(state.hiddenPackages.toList()))
            put("homeAppPages", JSONObject().apply {
                state.homeAppPages.forEach { (k, v) -> put(k, v) }
            })
            put("homeAppPositions", JSONObject().apply {
                state.homeAppPositions.forEach { (pkg, pos) ->
                    put(pkg, JSONObject().apply {
                        put("x", pos.xFraction.toDouble())
                        put("y", pos.yFraction.toDouble())
                    })
                }
            })
            put("homeFolders", JSONArray().apply {
                state.homeFolders.forEach { f ->
                    put(JSONObject().apply {
                        put("id", f.id)
                        put("name", f.name)
                        put("page", f.pageIndex)
                        put("x", f.xFraction.toDouble())
                        put("y", f.yFraction.toDouble())
                        put("style", f.style.id)
                        put("pkgs", JSONArray(f.packages))
                    })
                }
            })
            put("homeWidgets", JSONArray().apply {
                state.homeWidgets.forEach { w ->
                    put(JSONObject().apply {
                        put("id", w.appWidgetId)
                        put("page", w.pageIndex)
                        put("col", w.col)
                        put("row", w.row)
                        put("colSpan", w.colSpan)
                        put("rowSpan", w.rowSpan)
                        put("placeholder", w.isPlaceholder)
                        put("label", w.placeholderLabel)
                    })
                }
            })
            put("drawerFolders", JSONArray().apply {
                state.drawerFolders.forEach { f ->
                    put(JSONObject().apply {
                        put("id", f.id)
                        put("name", f.name)
                        put("pkgs", JSONArray(f.packages))
                    })
                }
            })
            put("clonedApps", JSONArray().apply {
                state.clonedApps.take(MAX_CLONES).forEach { c ->
                    put(JSONObject().apply {
                        put("id", c.id)
                        put("pkg", c.packageName)
                        put("label", c.label)
                        put("profileIndex", c.profileIndex)
                    })
                }
            })
        }
        return root.toString(2)
    }

    fun exportToZipBytes(state: LauncherStateData, appVersionCode: Int): ByteArray {
        val json = exportToJson(state, appVersionCode)
        val out = ByteArrayOutputStream()
        ZipOutputStream(out).use { zos ->
            zos.putNextEntry(ZipEntry(ZIP_ENTRY_NAME))
            zos.write(json.toByteArray(StandardCharsets.UTF_8))
            zos.closeEntry()
        }
        return out.toByteArray()
    }

    fun writeBackupToUri(context: Context, uri: Uri, state: LauncherStateData, appVersionCode: Int, asZip: Boolean) {
        context.contentResolver.openOutputStream(uri)?.use { stream ->
            if (asZip) {
                stream.write(exportToZipBytes(state, appVersionCode))
            } else {
                stream.write(exportToJson(state, appVersionCode).toByteArray(StandardCharsets.UTF_8))
            }
        } ?: error("Unable to open backup destination")
    }

    fun readBackupFromUri(context: Context, uri: Uri): BackupImportResult {
        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: error("Unable to read backup file")
        val jsonText = if (bytes.size >= 2 && bytes[0] == 0x50.toByte() && bytes[1] == 0x4B.toByte()) {
            extractJsonFromZip(bytes) ?: error("Backup archive does not contain $ZIP_ENTRY_NAME")
        } else {
            String(bytes, StandardCharsets.UTF_8)
        }
        return importFromJson(jsonText)
    }

    private fun extractJsonFromZip(bytes: ByteArray): String? {
        ZipInputStream(bytes.inputStream()).use { zis ->
            while (true) {
                val entry = zis.nextEntry ?: break
                if (!entry.isDirectory && entry.name.endsWith(".json", ignoreCase = true)) {
                    return String(zis.readBytes(), StandardCharsets.UTF_8)
                }
            }
        }
        return null
    }

    fun importFromJson(rawJson: String): BackupImportResult {
        val root = JSONObject(rawJson)
        val schemaVersion = root.optInt("schemaVersion", 1)
        if (schemaVersion > BACKUP_SCHEMA_VERSION) {
            error("Backup schema v$schemaVersion is newer than supported v$BACKUP_SCHEMA_VERSION")
        }
        val exportedAt = root.optLong("exportedAtMillis", 0L)

        val gestures = root.optJSONObject("gestures")
        val gestureTargetsObj = gestures?.optJSONObject("appTargets")
        val gestureTargets = buildMap {
            gestureTargetsObj?.keys()?.forEach { key ->
                put(key, gestureTargetsObj.optString(key))
            }
        }

        val spacingObj = root.optJSONObject("spacing")
        val homeSpacing = spacingObj?.optJSONObject("home")
        val folderSpacing = spacingObj?.optJSONObject("folder")
        val drawerSpacing = spacingObj?.optJSONObject("drawer")
        val spacing = LauncherSpacingConfig(
            home = HomeSpacingConfig(
                horizontalMarginDp = (homeSpacing?.optInt("hMargin", 16) ?: 16).coerceIn(0, 48),
                verticalMarginDp = (homeSpacing?.optInt("vMargin", 12) ?: 12).coerceIn(0, 48),
                cellSpacingDp = (homeSpacing?.optInt("cellGap", 6) ?: 6).coerceIn(0, 24),
                dockTopMarginDp = (homeSpacing?.optInt("dockTop", 12) ?: 12).coerceIn(0, 36),
                dockBottomMarginDp = (homeSpacing?.optInt("dockBottom", 4) ?: 4).coerceIn(0, 36),
                iconLabelGapDp = (homeSpacing?.optInt("iconLabelGap", 4) ?: 4).coerceIn(0, 16)
            ),
            folder = FolderSpacingConfig(
                internalGridSpacingDp = (folderSpacing?.optInt("gridGap", 8) ?: 8).coerceIn(0, 24),
                containerPaddingDp = (folderSpacing?.optInt("padding", 16) ?: 16).coerceIn(4, 36),
                iconLabelGapDp = (folderSpacing?.optInt("iconLabelGap", 6) ?: 6).coerceIn(0, 16)
            ),
            drawer = DrawerSpacingConfig(
                horizontalMarginDp = (drawerSpacing?.optInt("hMargin", 16) ?: 16).coerceIn(0, 48),
                verticalMarginDp = (drawerSpacing?.optInt("vMargin", 12) ?: 12).coerceIn(0, 48),
                itemRowSpacingDp = (drawerSpacing?.optInt("rowGap", 10) ?: 10).coerceIn(0, 28),
                itemColSpacingDp = (drawerSpacing?.optInt("colGap", 8) ?: 8).coerceIn(0, 24),
                topBarClearanceDp = (drawerSpacing?.optInt("topClearance", 8) ?: 8).coerceIn(0, 36)
            )
        )

        val categories = mutableListOf<AppCategory>()
        val catArr = root.optJSONArray("categories") ?: JSONArray()
        for (i in 0 until catArr.length()) {
            val obj = catArr.optJSONObject(i) ?: continue
            val id = obj.optString("id").trim()
            val name = obj.optString("name").trim()
            if (id.isNotEmpty() && name.isNotEmpty()) {
                categories.add(AppCategory(id = id, name = name, description = obj.optString("description", "")))
            }
        }

        val assignments = mutableMapOf<String, String>()
        val assignObj = root.optJSONObject("assignments")
        assignObj?.keys()?.forEach { key -> assignments[key] = assignObj.optString(key) }

        val pinned = readStringList(root.optJSONArray("pinnedPackages"))
        val dock = readStringList(root.optJSONArray("dockPackages")).take(24)
        val hidden = readStringList(root.optJSONArray("hiddenPackages")).toSet()

        val homeAppPages = mutableMapOf<String, Int>()
        val pagesObj = root.optJSONObject("homeAppPages")
        pagesObj?.keys()?.forEach { k -> homeAppPages[k] = pagesObj.optInt(k, 0).coerceAtLeast(0) }

        val homeAppPositions = mutableMapOf<String, HomeAppPosition>()
        val posObj = root.optJSONObject("homeAppPositions")
        posObj?.keys()?.forEach { pkg ->
            val p = posObj.optJSONObject(pkg) ?: return@forEach
            homeAppPositions[pkg] = HomeAppPosition(
                xFraction = p.optDouble("x", 0.0).toFloat().coerceIn(0f, 1f),
                yFraction = p.optDouble("y", 0.0).toFloat().coerceIn(0f, 1f)
            )
        }

        val homeFolders = mutableListOf<HomeFolderItem>()
        val hfArr = root.optJSONArray("homeFolders") ?: JSONArray()
        for (i in 0 until hfArr.length()) {
            val obj = hfArr.optJSONObject(i) ?: continue
            val id = obj.optString("id")
            val pkgs = readStringList(obj.optJSONArray("pkgs"))
            if (id.isNotBlank() && pkgs.isNotEmpty()) {
                homeFolders.add(
                    HomeFolderItem(
                        id = id,
                        name = obj.optString("name", "Folder"),
                        pageIndex = obj.optInt("page", 0).coerceAtLeast(0),
                        packages = pkgs,
                        xFraction = obj.optDouble("x", 0.5).toFloat().coerceIn(0f, 1f),
                        yFraction = obj.optDouble("y", 0.5).toFloat().coerceIn(0f, 1f),
                        style = HomeFolderStyle.fromId(obj.optString("style", null))
                    )
                )
            }
        }

        val homeWidgets = mutableListOf<HomeWidgetItem>()
        val hwArr = root.optJSONArray("homeWidgets") ?: JSONArray()
        for (i in 0 until hwArr.length()) {
            val obj = hwArr.optJSONObject(i) ?: continue
            val id = obj.optInt("id", -1)
            if (id >= 0) {
                homeWidgets.add(
                    HomeWidgetItem(
                        appWidgetId = id,
                        pageIndex = obj.optInt("page", 0).coerceAtLeast(0),
                        col = obj.optInt("col", 0).coerceAtLeast(0),
                        row = obj.optInt("row", 0).coerceAtLeast(0),
                        colSpan = obj.optInt("colSpan", 4).coerceAtLeast(1),
                        rowSpan = obj.optInt("rowSpan", 2).coerceAtLeast(1),
                        isPlaceholder = obj.optBoolean("placeholder", false),
                        placeholderLabel = obj.optString("label", "")
                    )
                )
            }
        }

        val drawerFolders = mutableListOf<DrawerFolderItem>()
        val dfArr = root.optJSONArray("drawerFolders") ?: JSONArray()
        for (i in 0 until dfArr.length()) {
            val obj = dfArr.optJSONObject(i) ?: continue
            val id = obj.optString("id").trim()
            val name = obj.optString("name").trim()
            val pkgs = readStringList(obj.optJSONArray("pkgs"))
            if (id.isNotEmpty() && name.isNotEmpty()) {
                drawerFolders.add(DrawerFolderItem(id = id, name = name, packages = pkgs))
            }
        }

        val clonedApps = mutableListOf<ClonedAppEntry>()
        val cloneArr = root.optJSONArray("clonedApps") ?: JSONArray()
        for (i in 0 until cloneArr.length()) {
            if (clonedApps.size >= MAX_CLONES) break
            val obj = cloneArr.optJSONObject(i) ?: continue
            val id = obj.optString("id").trim()
            val pkg = obj.optString("pkg").trim()
            val label = obj.optString("label").trim()
            if (id.isNotEmpty() && pkg.isNotEmpty() && label.isNotEmpty()) {
                clonedApps.add(
                    ClonedAppEntry(
                        id = id,
                        packageName = pkg,
                        label = label,
                        profileIndex = obj.optInt("profileIndex", i + 1).coerceAtLeast(1)
                    )
                )
            }
        }

        val transparency = root.optInt("drawerTransparencyPercent", 20).coerceIn(0, 100)
        val drawerStyle = AppDrawerStyle.fromId(root.optString("drawerStyle", null))

        val stateData = LauncherStateData(
            setupCompleted = root.optBoolean("setupCompleted", true),
            categories = if (categories.isEmpty()) DefaultCategories.initial else categories,
            assignments = assignments,
            pinnedPackages = pinned,
            dockPackages = dock,
            hiddenPackages = hidden,
            bottomAlignedApps = root.optBoolean("bottomAlignedApps", false),
            drawerTransparencyPercent = transparency,
            folderTransparencyPercent = transparency,
            folderSortMode = FolderSortMode.fromId(root.optString("folderSortMode", null)),
            themeMode = LauncherThemeMode.fromId(root.optString("themeMode", null)),
            drawerBackgroundMode = DrawerBackgroundMode.fromId(root.optString("drawerBackgroundMode", null)),
            iconPackMode = IconPackMode.fromId(root.optString("iconPackMode", null)),
            iconPackTonePercent = root.optInt("iconPackTonePercent", 8).coerceIn(0, 100),
            iconPackUseMaterialYou = root.optBoolean("iconPackUseMaterialYou", false),
            thirdPartyIconPackPackage = root.optString("thirdPartyIconPackPackage", "").ifBlank { null },
            dockIconSizeDp = root.optInt("dockIconSizeDp", 40).coerceIn(20, 64),
            homeIconSizeDp = root.optInt("homeIconSizeDp", 34).coerceIn(20, 72),
            drawerIconSizeDp = root.optInt("drawerIconSizeDp", 40).coerceIn(20, 72),
            showDock = root.optBoolean("showDock", true),
            wallpaperId = root.optString("wallpaperId", "system"),
            swipeUpAction = GestureAction.fromId(gestures?.optString("swipeUp", null), GestureAction.OPEN_DRAWER),
            swipeDownAction = GestureAction.fromId(gestures?.optString("swipeDown", null), GestureAction.OPEN_NOTIFICATIONS),
            doubleTapAction = GestureAction.fromId(gestures?.optString("doubleTap", null), GestureAction.OPEN_SEARCH),
            pinchInAction = GestureAction.fromId(gestures?.optString("pinchIn", null), GestureAction.EDIT_HOME),
            pinchOutAction = GestureAction.fromId(gestures?.optString("pinchOut", null), GestureAction.EDIT_HOME),
            twoFingerSwipeUpAction = GestureAction.fromId(gestures?.optString("twoFingerSwipeUp", null), GestureAction.OPEN_SETTINGS),
            twoFingerSwipeDownAction = GestureAction.fromId(gestures?.optString("twoFingerSwipeDown", null), GestureAction.TOGGLE_MINIMAL_MODE),
            gestureAppTargets = gestureTargets,
            homePageCount = root.optInt("homePageCount", 1).coerceAtLeast(1),
            homeAppPages = homeAppPages,
            homeWidgets = homeWidgets,
            showHomeApps = root.optBoolean("showHomeApps", true),
            useHomeSubgrid = root.optBoolean("useHomeSubgrid", false),
            allowHomeOverlap = root.optBoolean("allowHomeOverlap", false),
            autoAddNewAppsToHome = root.optBoolean("autoAddNewAppsToHome", true),
            homeFreeMode = root.optBoolean("homeFreeMode", true),
            homeAppPositions = homeAppPositions,
            homeFolders = homeFolders,
            homeGridCols = root.optInt("homeGridCols", 4).coerceIn(3, 8),
            homeGridRows = root.optInt("homeGridRows", 5).coerceIn(4, 10),
            drawerGridCols = root.optInt("drawerGridCols", 4).coerceIn(2, 8),
            drawerGridRows = root.optInt("drawerGridRows", 6).coerceIn(2, 12),
            dockGridCols = root.optInt("dockGridCols", 5).coerceIn(1, 8),
            dockGridRows = root.optInt("dockGridRows", 1).coerceIn(1, 3),
            drawerStyle = drawerStyle,
            useDrawerFolders = drawerStyle == AppDrawerStyle.FOLDERS,
            minimalMode = root.optBoolean("minimalMode", false),
            enableBlurBehindOverlays = root.optBoolean("enableBlurBehindOverlays", true),
            workProfileMode = WorkProfileDisplayMode.fromId(root.optString("workProfileMode", null)),
            spacingConfig = spacing,
            drawerFolders = drawerFolders,
            clonedApps = clonedApps,
            lastSeenChangelogVersionCode = root.optInt("lastSeenChangelogVersionCode", 0)
        )

        return BackupImportResult(
            stateData = stateData,
            schemaVersion = schemaVersion,
            exportedAtMillis = exportedAt
        )
    }

    private fun readStringList(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        return buildList(arr.length()) {
            for (i in 0 until arr.length()) {
                arr.optString(i).trim().takeIf { it.isNotEmpty() }?.let { add(it) }
            }
        }
    }
}
