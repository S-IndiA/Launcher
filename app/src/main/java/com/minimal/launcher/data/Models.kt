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
 * App theme brightness mode across Launcher screens and Settings.
 */
enum class LauncherThemeMode(
    val id: String,
    val title: String,
    val subtitle: String
) {
    SYSTEM("system", "System Default", "Follow device light or dark setting"),
    DARK("dark", "Dark", "True black OLED theme"),
    LIGHT("light", "Light", "Clean high-contrast light theme");

    companion object {
        fun fromId(id: String?): LauncherThemeMode =
            entries.firstOrNull { it.id == id } ?: DARK
    }
}

/**
 * Background color modes for the app drawer overlay (combined with 0-100% transparency).
 */
enum class DrawerBackgroundMode(
    val id: String,
    val title: String,
    val subtitle: String
) {
    DARK("dark", "Classic", "Adapts to Dark or Light theme"),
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
    MINIMAL_CUSTOM("minimal_custom", "Minimal Custom", "Customizable Material You & monochrome range");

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
    EDIT_HOME("edit_home", "Edit Home Screen"),
    NONE("none", "None");

    companion object {
        fun fromId(id: String?, default: GestureAction): GestureAction =
            entries.firstOrNull { it.id == id } ?: default
    }
}

/**
 * Layout and organization styles for the App Drawer.
 */
enum class AppDrawerStyle(
    val id: String,
    val title: String,
    val subtitle: String
) {
    HORIZONTAL_GRID("horizontal_grid", "Horizontal Grid", "Paged alphabetical app grid"),
    VERTICAL_GRID("vertical_grid", "Vertical Grid", "Continuous alphabetical app grid"),
    FOLDERS("folders", "Categories", "Category groups on top, remaining apps below"),
    TAB("tab", "Tab", "Categorized pages with an icon tab rail");

    val usesCategories: Boolean
        get() = this == FOLDERS || this == TAB

    companion object {
        fun fromId(id: String?): AppDrawerStyle =
            entries.firstOrNull { it.id == id } ?: VERTICAL_GRID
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
 * Normalized (0f..1f) free-placement coordinates for a Home screen app icon or folder.
 */
data class HomeAppPosition(
    val xFraction: Float,
    val yFraction: Float
)

/**
 * A folder placed on a specific Home screen page.
 */
data class HomeFolderItem(
    val id: String,
    val name: String,
    val pageIndex: Int,
    val packages: List<String>,
    val xFraction: Float = 0.5f,
    val yFraction: Float = 0.5f
)

/**
 * Represents an AppWidget placed on a specific Home screen page.
 */
data class HomeWidgetItem(
    val appWidgetId: Int,
    val pageIndex: Int,
    val col: Int = 0,
    val row: Int = 0,
    val colSpan: Int = 4,
    val rowSpan: Int = 2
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
    val bottomAlignedApps: Boolean = false,
    val autoCheckUpdates: Boolean = true,
    val folderMatrixSize: Int = 2,
    val drawerTransparencyPercent: Int = 20,
    val folderTransparencyPercent: Int = 22,
    val folderSortMode: FolderSortMode = FolderSortMode.ALPHABETICAL,
    val themeMode: LauncherThemeMode = LauncherThemeMode.DARK,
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
    val pinchInAction: GestureAction = GestureAction.EDIT_HOME,
    val pinchOutAction: GestureAction = GestureAction.EDIT_HOME,
    val homePageCount: Int = 1,
    val homeAppPages: Map<String, Int> = emptyMap(),
    val homeWidgets: List<HomeWidgetItem> = emptyList(),
    val showHomeApps: Boolean = true,
    val useHomeSubgrid: Boolean = false,
    val allowHomeOverlap: Boolean = false,
    val autoAddNewAppsToHome: Boolean = true,
    val homeFreeMode: Boolean = true,
    val homeAppPositions: Map<String, HomeAppPosition> = emptyMap(),
    val homeFolders: List<HomeFolderItem> = emptyList(),
    val homeGridCols: Int = 4,
    val homeGridRows: Int = 5,
    val drawerGridCols: Int = 4,
    val drawerGridRows: Int = 6,
    val dockGridCols: Int = 5,
    val dockGridRows: Int = 1,
    val drawerStyle: AppDrawerStyle = AppDrawerStyle.VERTICAL_GRID,
    val useDrawerFolders: Boolean = false
)
