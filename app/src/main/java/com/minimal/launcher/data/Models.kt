package com.minimal.launcher.data

import android.graphics.drawable.Drawable

/**
 * Represents a user-defined or default use-case category (folder) in the app drawer.
 */
data class AppCategory(
    val id: String,
    val name: String,
    val description: String = ""
)

/**
 * Represents an installed launchable application on the device.
 */
data class InstalledApp(
    val packageName: String,
    val activityName: String,
    val label: String,
    val androidCategory: Int,
    val isSystemApp: Boolean,
    val icon: Drawable? = null
)

/**
 * Background color modes for the app drawer overlay (combined with 0-100% transparency).
 */
enum class DrawerBackgroundMode(
    val id: String,
    val title: String,
    val subtitle: String
) {
    DARK("dark", "Classic Dark", "True black background filter"),
    MATERIAL_YOU("material_you", "Material You", "Wallpaper-based dynamic color tint"),
    MULTI_COLOR("multi_color", "Multi-Color", "Subtle multi-tone gradient tint");

    companion object {
        fun fromId(id: String?): DrawerBackgroundMode =
            entries.firstOrNull { it.id == id } ?: DARK
    }
}

/**
 * Minimalist icon pack rendering styles.
 */
enum class IconPackMode(
    val id: String,
    val title: String,
    val subtitle: String
) {
    DEFAULT("default", "System Icons", "Original app icons"),
    MINIMAL_CUSTOM("minimal_custom", "Minimal Custom", "Customizable Material You & monochrome range"),
    WHITE_ON_BLACK("white_on_black", "Noir (White on Black)", "Clean white glyphs on matte black"),
    BLACK_ON_WHITE("black_on_white", "Ivory (Black on White)", "Crisp black glyphs on pure white");

    companion object {
        fun fromId(id: String?): IconPackMode =
            entries.firstOrNull { it.id == id } ?: DEFAULT
    }
}

/**
 * Available home-screen gesture actions.
 */
enum class GestureAction(val id: String, val label: String) {
    OPEN_DRAWER("open_drawer", "Open App Drawer"),
    OPEN_SEARCH("open_search", "Open Search"),
    OPEN_NOTIFICATIONS("open_notifications", "Expand Notifications"),
    OPEN_SETTINGS("open_settings", "Open Settings"),
    NONE("none", "None");

    companion object {
        fun fromId(id: String?, default: GestureAction): GestureAction =
            entries.firstOrNull { it.id == id } ?: default
    }
}

/**
 * Folder ordering options in the App Drawer.
 */
enum class FolderSortMode(val id: String, val title: String) {
    ALPHABETICAL("alphabetical", "A–Z"),
    MOST_APPS("most_apps", "Most apps");

    companion object {
        fun fromId(id: String?): FolderSortMode =
            entries.firstOrNull { it.id == id } ?: ALPHABETICAL
    }
}

/**
 * Represents an AppWidget placed on a specific Home screen page.
 */
data class HomeWidgetItem(
    val appWidgetId: Int,
    val pageIndex: Int
)

/**
 * Persisted launcher configuration and user preferences.
 */
data class LauncherStateData(
    val setupCompleted: Boolean,
    val categories: List<AppCategory>,
    val assignments: Map<String, String>,
    val pinnedPackages: List<String>,
    val dockPackages: List<String> = emptyList(),
    val hiddenPackages: Set<String>,
    val showAppIcons: Boolean,
    val bottomAlignedApps: Boolean = false,
    val autoCheckUpdates: Boolean = true,
    val folderMatrixSize: Int = 2,
    val drawerTransparencyPercent: Int = 20,
    val folderTransparencyPercent: Int = 22,
    val folderSortMode: FolderSortMode = FolderSortMode.ALPHABETICAL,
    val drawerBackgroundMode: DrawerBackgroundMode = DrawerBackgroundMode.DARK,
    val iconPackMode: IconPackMode = IconPackMode.DEFAULT,
    val iconPackTonePercent: Int = 8,
    val iconPackUseMaterialYou: Boolean = false,
    val thirdPartyIconPackPackage: String? = null,
    val dockIconSizeDp: Int = 40,
    val homeIconSizeDp: Int = 34,
    val drawerIconSizeDp: Int = 40,
    val showDock: Boolean = true,
    val wallpaperId: String = "system",
    val swipeUpAction: GestureAction = GestureAction.OPEN_DRAWER,
    val swipeDownAction: GestureAction = GestureAction.OPEN_NOTIFICATIONS,
    val doubleTapAction: GestureAction = GestureAction.OPEN_SEARCH,
    val pinchInAction: GestureAction = GestureAction.NONE,
    val pinchOutAction: GestureAction = GestureAction.NONE,
    val homePageCount: Int = 1,
    val homeAppPages: Map<String, Int> = emptyMap(),
    val homeWidgets: List<HomeWidgetItem> = emptyList(),
    val showHomeApps: Boolean = true,
    val useHomeSubgrid: Boolean = false,
    val allowHomeOverlap: Boolean = false,
    val autoAddNewAppsToHome: Boolean = true
)
