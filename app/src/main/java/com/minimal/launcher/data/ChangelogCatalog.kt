package com.minimal.launcher.data

/**
 * Versioned in-app release changelog shown once per version update and accessible in Settings.
 */
object ChangelogCatalog {

    data class ChangelogEntry(
        val versionCode: Int,
        val versionName: String,
        val highlights: List<String>
    )

    val entries: List<ChangelogEntry> = listOf(
        ChangelogEntry(
            versionCode = 43,
            versionName = "0.0.43-beta",
            highlights = listOf(
                "Added Minimal Mode (clean text-only labels on Home, Dock, and App Drawer).",
                "Added granular Layout Margins & Spacing controls with per-section reset.",
                "Added Traditional vs. Large Home folders, larger open-folder typography, and unified overlay blur/transparency.",
                "Added Work Profile Tab vs. Work Folder display mode and Vertical/Horizontal Drawer folders.",
                "Added App Cloning (up to 5 instances), expanded 2-finger & app-launch gestures, and Smooth Launcher Handover.",
                "Added full Backup & Restore (.json / .zip), quick layout switcher, and aligned Dock drop slot previews."
            )
        ),
        ChangelogEntry(
            versionCode = 42,
            versionName = "0.0.42-beta",
            highlights = listOf(
                "Dock long-press floating pop-up menu.",
                "Restored Home sub-grid placement and improved gesture isolation."
            )
        )
    )

    fun latest(): ChangelogEntry = entries.first()
}
