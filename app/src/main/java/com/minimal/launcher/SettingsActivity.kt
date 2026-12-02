package com.minimal.launcher

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.minimal.launcher.ui.LauncherController
import com.minimal.launcher.ui.SettingsScreen
import com.minimal.launcher.ui.SettingsSubMenu
import com.minimal.launcher.ui.components.IconPackStyle
import com.minimal.launcher.ui.components.LauncherWallpaper
import com.minimal.launcher.ui.components.LocalIconPackStyle
import com.minimal.launcher.ui.components.WallpaperStorage
import com.minimal.launcher.ui.theme.MinimalLauncherTheme
import com.minimal.launcher.ui.theme.resolveIsDarkTheme

/**
 * Separate Recents task for Launcher Settings so it stays alive in RAM and Recent Apps,
 * letting users rapidly switch between Home/Drawer and the exact Settings screen they were on.
 */
class SettingsActivity : ComponentActivity() {

    private val controller: LauncherController by lazy {
        LauncherController.getInstance(application)
    }

    private val defaultLauncherPicker = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        controller.refreshApps()
    }

    private val customWallpaperPicker = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null && WallpaperStorage.saveFromUri(this, uri)) {
            controller.bumpWallpaperRevision()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.BLACK),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.BLACK)
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
        window.setBackgroundDrawable(ColorDrawable(AndroidColor.BLACK))

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            setTaskDescription(
                ActivityManager.TaskDescription.Builder()
                    .setLabel("Launcher Settings")
                    .build()
            )
        } else {
            @Suppress("DEPRECATION")
            setTaskDescription(ActivityManager.TaskDescription("Launcher Settings"))
        }

        handleIncomingIntent(intent)

        setContent {
            val uiState by controller.uiState.collectAsState()
            val activeSubMenu by controller.activeSettingsSubMenu.collectAsState()
            val editingCategoryId by controller.editingCategoryId.collectAsState()
            val editingGestureSlot by controller.editingGestureSlot.collectAsState()
            val isDarkTheme = resolveIsDarkTheme(uiState.themeMode)

            LaunchedEffect(isDarkTheme) {
                if (isDarkTheme) {
                    enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.dark(AndroidColor.BLACK),
                        navigationBarStyle = SystemBarStyle.dark(AndroidColor.BLACK)
                    )
                    window.setBackgroundDrawable(ColorDrawable(AndroidColor.BLACK))
                } else {
                    val lightBg = AndroidColor.parseColor("#F5F5F7")
                    enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.light(lightBg, lightBg),
                        navigationBarStyle = SystemBarStyle.light(lightBg, lightBg)
                    )
                    window.setBackgroundDrawable(ColorDrawable(lightBg))
                }
            }

            MinimalLauncherTheme(themeMode = uiState.themeMode) {
                CompositionLocalProvider(
                    LocalIconPackStyle provides IconPackStyle(
                        mode = uiState.iconPackMode,
                        tonePercent = uiState.iconPackTonePercent,
                        useMaterialYou = uiState.iconPackUseMaterialYou
                    )
                ) {
                    SettingsScreen(
                        uiState = uiState,
                        activeSubMenu = activeSubMenu,
                        editingCategoryId = editingCategoryId,
                        editingGestureSlot = editingGestureSlot,
                        getScrollPosition = controller::getSettingsScrollPosition,
                        onSubMenuChange = controller::setActiveSettingsSubMenu,
                        onOpenCategoryAppsEditor = controller::openCategoryAppsEditor,
                        onOpenGestureActionEditor = controller::openGestureActionEditor,
                        onScrollPositionChange = controller::updateSettingsScrollPosition,
                        onBack = { returnToLauncher() },
                        onAddWidgetToHome = {
                            controller.requestAddWidgetFromSettings()
                            returnToLauncher()
                        },
                        onSelectThemeMode = controller::setThemeMode,
                        onSelectDrawerStyle = controller::setDrawerStyle,
                        onToggleBottomAlignedApps = controller::setBottomAlignedApps,
                        onDrawerTransparencyChange = controller::setDrawerTransparencyPercent,
                        onFolderTransparencyChange = controller::setFolderTransparencyPercent,
                        onSelectFolderSortMode = controller::setFolderSortMode,
                        onSelectDrawerBackgroundMode = controller::setDrawerBackgroundMode,
                        onSelectIconPack = controller::setIconPackMode,
                        onIconPackToneChange = controller::setIconPackTonePercent,
                        onIconPackMaterialYouChange = controller::setIconPackUseMaterialYou,
                        onSelectThirdPartyIconPack = controller::setThirdPartyIconPack,
                        onDockIconSizeChange = controller::setDockIconSizeDp,
                        onHomeIconSizeChange = controller::setHomeIconSizeDp,
                        onDrawerIconSizeChange = controller::setDrawerIconSizeDp,
                        onToggleShowDock = controller::setShowDock,
                        onToggleDockApp = controller::toggleDockApp,
                        onAutoFillDock = controller::autoFillCommonDockApps,
                        onSelectWallpaper = controller::setWallpaperId,
                        onPickCustomWallpaperImage = { customWallpaperPicker.launch("image/*") },
                        onCustomWallpaperGenerated = {
                            controller.setWallpaperId(LauncherWallpaper.CUSTOM_IMAGE.id)
                            controller.bumpWallpaperRevision()
                        },
                        onOpenSystemWallpaperPicker = {
                            startActivity(WallpaperStorage.createSystemWallpaperPickerIntent())
                        },
                        onToggleShowHomeApps = controller::setShowHomeApps,
                        onToggleAllowHomeOverlap = controller::setAllowHomeOverlap,
                        onToggleAutoAddNewApps = controller::setAutoAddNewAppsToHome,
                        onSetHomeGridDimensions = controller::setHomeGridDimensions,
                        onSetDrawerGridDimensions = controller::setDrawerGridDimensions,
                        onSetDockGridDimensions = controller::setDockGridDimensions,
                        onSetGestureAction = controller::setGestureAction,
                        onToggleAutoCheckUpdates = controller::setAutoCheckUpdates,
                        onCheckForUpdates = { controller.checkForUpdates(manual = true) },
                        onDownloadAndInstallUpdate = controller::downloadAndInstallUpdate,
                        onAddCategory = controller::addCategory,
                        onRenameCategory = controller::renameCategory,
                        onDeleteCategory = controller::deleteCategory,
                        onAssignAppsToCategory = controller::assignAppsToCategory,
                        onUnhideApp = controller::unhideApp,
                        onRerunSetup = {
                            controller.resetSetup()
                            returnToLauncher()
                        },
                        onFactoryReset = {
                            controller.requestFactoryResetFromSettings()
                            returnToLauncher()
                        },
                        onSetDefaultLauncher = {
                            defaultLauncherPicker.launch(controller.createSetDefaultLauncherIntent())
                        }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        controller.refreshApps()
    }

    private fun handleIncomingIntent(intent: Intent?) {
        val requestedSection = intent?.getStringExtra(EXTRA_SETTINGS_SECTION)
        if (requestedSection == SECTION_HOME_SCREEN) {
            controller.setActiveSettingsSubMenu(SettingsSubMenu.HOME_SCREEN)
            intent.removeExtra(EXTRA_SETTINGS_SECTION)
        }
    }

    private fun returnToLauncher() {
        startActivity(
            Intent(this, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        )
    }

    companion object {
        private const val EXTRA_SETTINGS_SECTION = "extra_settings_section"
        private const val SECTION_HOME_SCREEN = "home_screen"

        fun createIntent(context: Context): Intent =
            Intent(context, SettingsActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

        fun createHomeSettingsIntent(context: Context): Intent =
            Intent(context, SettingsActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                putExtra(EXTRA_SETTINGS_SECTION, SECTION_HOME_SCREEN)
            }
    }
}
