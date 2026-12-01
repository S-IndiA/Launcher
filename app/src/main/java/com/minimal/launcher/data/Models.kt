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
 * Minimalist icon pack rendering styles.
 */
enum class IconPackMode(
    val id: String,
    val title: String,
    val subtitle: String
) {
    DEFAULT("default", "System Icons", "Original app icons"),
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
 * Persisted launcher configuration and user preferences.
 */
data class LauncherStateData(
    val setupCompleted: Boolean,
    val categories: List<AppCategory>,
    val assignments: Map<String, String>,
    val pinnedPackages: List<String>,
    val hiddenPackages: Set<String>,
    val showAppIcons: Boolean,
    val autoLaunchSingleResult: Boolean,
    val bottomAlignedApps: Boolean = false,
    val autoCheckUpdates: Boolean = true,
    val useGridLayout: Boolean = false,
    val iconPackMode: IconPackMode = IconPackMode.DEFAULT,
    val wallpaperId: String = "system",
    val swipeUpAction: GestureAction = GestureAction.OPEN_DRAWER,
    val swipeDownAction: GestureAction = GestureAction.OPEN_NOTIFICATIONS,
    val doubleTapAction: GestureAction = GestureAction.OPEN_SEARCH,
    val swipeLeftAction: GestureAction = GestureAction.NONE,
    val swipeRightAction: GestureAction = GestureAction.NONE
)
