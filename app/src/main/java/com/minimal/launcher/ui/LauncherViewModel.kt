package com.minimal.launcher.ui

import android.app.Application
import android.content.Intent
import android.net.Uri
import com.minimal.launcher.data.AppCategorizer
import com.minimal.launcher.data.AppCategory
import com.minimal.launcher.data.AppDrawerStyle
import com.minimal.launcher.data.AppRepository
import com.minimal.launcher.data.AppUpdater
import com.minimal.launcher.data.ClonedAppEntry
import com.minimal.launcher.data.DefaultCategories
import com.minimal.launcher.data.DrawerBackgroundMode
import com.minimal.launcher.data.DrawerFolderItem
import com.minimal.launcher.data.DrawerSpacingConfig
import com.minimal.launcher.data.FolderSortMode
import com.minimal.launcher.data.FolderSpacingConfig
import com.minimal.launcher.data.GestureAction
import com.minimal.launcher.data.HomeAppPosition
import com.minimal.launcher.data.HomeFolderItem
import com.minimal.launcher.data.HomeFolderStyle
import com.minimal.launcher.data.HomeSpacingConfig
import com.minimal.launcher.data.HomeWidgetItem
import com.minimal.launcher.data.IconPackManager
import com.minimal.launcher.data.IconPackMode
import com.minimal.launcher.data.InstalledApp
import com.minimal.launcher.data.LauncherBackupManager
import com.minimal.launcher.data.LauncherHandoverImporter
import com.minimal.launcher.data.LauncherSpacingConfig
import com.minimal.launcher.data.LauncherStateData
import com.minimal.launcher.data.LauncherStorage
import com.minimal.launcher.data.LauncherThemeMode
import com.minimal.launcher.data.MAX_CLONES
import com.minimal.launcher.data.ThirdPartyIconPack
import com.minimal.launcher.data.UpdateCheckResult
import com.minimal.launcher.data.WorkProfileDisplayMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

sealed interface UpdateUiStatus {
    data object Idle : UpdateUiStatus
    data object Checking : UpdateUiStatus
    data object UpToDate : UpdateUiStatus
    data class Available(
        val version: String,
        val downloadUrl: String,
        val releaseNotes: String
    ) : UpdateUiStatus
    data class Downloading(val progressPercent: Int) : UpdateUiStatus
    data object NeedsInstallPermission : UpdateUiStatus
    data class Error(val message: String) : UpdateUiStatus
}

data class TabCategoryGroup(
    val category: AppCategory,
    val apps: List<InstalledApp>
)

data class LauncherUiState(
    val isLoading: Boolean = true,
    val setupCompleted: Boolean = false,
    val categories: List<AppCategory> = emptyList(),
    val installedApps: List<InstalledApp> = emptyList(),
    val assignments: Map<String, String> = emptyMap(),
    val pinnedPackages: List<String> = emptyList(),
    val dockPackages: List<String> = emptyList(),
    val hiddenPackages: Set<String> = emptySet(),
    val bottomAlignedApps: Boolean = false,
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
    val installedIconPacks: List<ThirdPartyIconPack> = emptyList(),
    val dockIconSizeDp: Int = 40,
    val homeIconSizeDp: Int = 34,
    val drawerIconSizeDp: Int = 40,
    val showDock: Boolean = true,
    val wallpaperId: String = "system",
    val wallpaperRevision: Int = 0,
    val swipeUpAction: GestureAction = GestureAction.OPEN_DRAWER,
    val swipeDownAction: GestureAction = GestureAction.OPEN_NOTIFICATIONS,
    val doubleTapAction: GestureAction = GestureAction.OPEN_SEARCH,
    val pinchInAction: GestureAction = GestureAction.EDIT_HOME,
    val pinchOutAction: GestureAction = GestureAction.EDIT_HOME,
    val twoFingerSwipeUpAction: GestureAction = GestureAction.OPEN_SETTINGS,
    val twoFingerSwipeDownAction: GestureAction = GestureAction.TOGGLE_MINIMAL_MODE,
    val gestureAppTargets: Map<String, String> = emptyMap(),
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
    val homeGridCols: Int = HOME_GRID_COLS,
    val homeGridRows: Int = HOME_GRID_ROWS,
    val drawerGridCols: Int = 4,
    val drawerGridRows: Int = 6,
    val dockGridCols: Int = 5,
    val dockGridRows: Int = 1,
    val drawerStyle: AppDrawerStyle = AppDrawerStyle.VERTICAL_GRID,
    val useDrawerFolders: Boolean = false,
    val minimalMode: Boolean = false,
    val enableBlurBehindOverlays: Boolean = true,
    val workProfileMode: WorkProfileDisplayMode = WorkProfileDisplayMode.TAB,
    val spacingConfig: LauncherSpacingConfig = LauncherSpacingConfig(),
    val drawerFolders: List<DrawerFolderItem> = emptyList(),
    val clonedApps: List<ClonedAppEntry> = emptyList(),
    val lastSeenChangelogVersionCode: Int = 0,
    val currentVersionCode: Int = 43,
    val currentVersionName: String = "0.0.43-beta",
    val updateStatus: UpdateUiStatus = UpdateUiStatus.Idle,
    val isDefaultLauncher: Boolean = false,
    val searchQuery: String = "",
    val expandedCategoryId: String? = null
) {
    val visibleApps: List<InstalledApp>
        get() {
            val baseVisible = installedApps.filter { it.packageName !in hiddenPackages }
            if (clonedApps.isEmpty()) return baseVisible
            val byPkg = baseVisible.associateBy { it.packageName }
            val cloneInstances = clonedApps.take(MAX_CLONES).mapNotNull { clone ->
                val source = byPkg[clone.packageName] ?: return@mapNotNull null
                source.copy(
                    packageName = "${clone.packageName}#clone_${clone.id}",
                    label = clone.label,
                    cloneIndex = clone.profileIndex
                )
            }
            return (baseVisible + cloneInstances).sortedBy { it.label.lowercase() }
        }

    val personalApps: List<InstalledApp>
        get() = visibleApps.filter { !it.isWorkProfile }

    val workProfileApps: List<InstalledApp>
        get() = visibleApps.filter { it.isWorkProfile }

    val uncategorizedApps: List<InstalledApp>
        get() {
            val validCategoryIds = categories.map { it.id }.toSet()
            return visibleApps.filter { app ->
                val assigned = assignments[app.packageName]
                assigned == null || assigned !in validCategoryIds
            }
        }

    val looseApps: List<InstalledApp>
        get() {
            val folderIds = categories.filter { it.id != "other" }.map { it.id }.toSet()
            return visibleApps.filter { app ->
                val assigned = assignments[app.packageName]
                assigned == null || assigned !in folderIds
            }.sortedBy { it.label.lowercase() }
        }

    val pinnedApps: List<InstalledApp>
        get() {
            val byPkg = visibleApps.associateBy { it.packageName }
            return pinnedPackages.mapNotNull { byPkg[it] }
        }

    val maxDockApps: Int
        get() = dockGridCols.coerceIn(1, 8) * dockGridRows.coerceIn(1, 3)

    val dockApps: List<InstalledApp>
        get() {
            val byPkg = visibleApps.associateBy { it.packageName }
            return dockPackages.mapNotNull { byPkg[it] }.take(maxDockApps)
        }

    fun appsForCategory(categoryId: String): List<InstalledApp> =
        visibleApps.filter { assignments[it.packageName] == categoryId }

    fun tabCategoryGroups(): List<TabCategoryGroup> {
        val apps = visibleApps.sortedBy { it.label.lowercase() }
        if (apps.isEmpty()) return emptyList()

        val baseCategories = categories.ifEmpty { DefaultCategories.initial }
        val byId = baseCategories.associateBy { it.id }
        val otherCategory = byId["other"] ?: AppCategory(
            id = "other",
            name = "Other",
            description = "Apps that don't fit another category"
        )
        val effectiveCategories = if ("other" in byId) baseCategories else baseCategories + otherCategory
        val validCategoryIds = effectiveCategories.map { it.id }.toSet()
        val nonOtherIds = validCategoryIds - "other"

        val grouped = LinkedHashMap<String, MutableList<InstalledApp>>()
        effectiveCategories.forEach { cat -> grouped[cat.id] = mutableListOf() }

        for (app in apps) {
            val explicitId = assignments[app.packageName]?.takeIf { it in validCategoryIds }
            val targetId = explicitId ?: AppCategorizer.suggestCategoryId(
                packageName = app.packageName,
                label = app.label,
                androidCategory = app.androidCategory,
                availableCategoryIds = nonOtherIds
            ) ?: "other"
            grouped.getOrPut(targetId) { mutableListOf() }.add(app)
        }

        val nonEmpty = effectiveCategories.mapNotNull { category ->
            val list = grouped[category.id].orEmpty()
            if (list.isEmpty()) null else TabCategoryGroup(category = category, apps = list)
        }

        return when (folderSortMode) {
            FolderSortMode.ALPHABETICAL -> nonEmpty.sortedWith(
                compareBy<TabCategoryGroup> { it.category.id == "other" }
                    .thenBy { it.category.name.lowercase() }
            )
            FolderSortMode.MOST_APPS -> nonEmpty.sortedWith(
                compareBy<TabCategoryGroup> { it.category.id == "other" }
                    .thenByDescending { it.apps.size }
                    .thenBy { it.category.name.lowercase() }
            )
        }
    }

    fun appsForHomePage(pageIndex: Int): List<InstalledApp> {
        val packagesInFolders = homeFolders.flatMap { it.packages }.toSet()
        return pinnedApps.filter {
            (homeAppPages[it.packageName] ?: 0) == pageIndex && it.packageName !in packagesInFolders
        }
    }

    fun appsInHomeFolder(folder: HomeFolderItem): List<InstalledApp> {
        val byPkg = visibleApps.associateBy { it.packageName }
        return folder.packages.mapNotNull { byPkg[it] }
    }

    fun suggestCategoryFor(app: InstalledApp): AppCategory? {
        val ids = categories.map { it.id }.toSet()
        val suggestedId = AppCategorizer.suggestCategoryId(
            packageName = app.packageName,
            label = app.label,
            androidCategory = app.androidCategory,
            availableCategoryIds = ids
        ) ?: return null
        return categories.firstOrNull { it.id == suggestedId }
    }
}

/**
 * Process-wide singleton controller shared between MainActivity and SettingsActivity
 * so settings edits reflect live in RAM without reopening or reloading.
 */
class LauncherController private constructor(private val appContext: Application) {

    private val storage = LauncherStorage(appContext)
    private val repository = AppRepository(appContext)
    private val iconPackManager = IconPackManager(appContext)
    private val updater = AppUpdater(appContext)
    private val controllerScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _uiState = MutableStateFlow(LauncherUiState())
    val uiState: StateFlow<LauncherUiState> = _uiState.asStateFlow()

    private val _activeSettingsSubMenu = MutableStateFlow(
        SettingsSubMenu.fromId(storage.getLastSettingsSubMenu())
    )
    val activeSettingsSubMenu: StateFlow<SettingsSubMenu> = _activeSettingsSubMenu.asStateFlow()

    private val _editingCategoryId = MutableStateFlow<String?>(null)
    val editingCategoryId: StateFlow<String?> = _editingCategoryId.asStateFlow()

    private val _editingGestureSlot = MutableStateFlow<Pair<String, String>?>(null)
    val editingGestureSlot: StateFlow<Pair<String, String>?> = _editingGestureSlot.asStateFlow()

    private val settingsScrollPositions = mutableMapOf<String, Pair<Int, Int>>()

    private val _pendingWidgetPickerSignal = MutableStateFlow(false)
    val pendingWidgetPickerSignal: StateFlow<Boolean> = _pendingWidgetPickerSignal.asStateFlow()

    private val _pendingFactoryResetSignal = MutableStateFlow(false)
    val pendingFactoryResetSignal: StateFlow<Boolean> = _pendingFactoryResetSignal.asStateFlow()

    init {
        loadAll()
    }

    fun setActiveSettingsSubMenu(subMenu: SettingsSubMenu) {
        _activeSettingsSubMenu.value = subMenu
        storage.setLastSettingsSubMenu(subMenu.id)
    }

    fun openCategoryAppsEditor(categoryId: String) {
        _editingCategoryId.value = categoryId
        setActiveSettingsSubMenu(SettingsSubMenu.CATEGORY_APPS)
    }

    fun openGestureActionEditor(slotKey: String, slotLabel: String) {
        _editingGestureSlot.value = slotKey to slotLabel
        setActiveSettingsSubMenu(SettingsSubMenu.GESTURE_ACTION)
    }

    fun getSettingsScrollPosition(subMenu: SettingsSubMenu): Pair<Int, Int> =
        settingsScrollPositions[subMenu.id] ?: (0 to 0)

    fun updateSettingsScrollPosition(subMenu: SettingsSubMenu, index: Int, offset: Int) {
        settingsScrollPositions[subMenu.id] = index to offset
    }

    fun requestAddWidgetFromSettings() {
        _pendingWidgetPickerSignal.value = true
    }

    fun consumeAddWidgetRequest(): Boolean {
        if (!_pendingWidgetPickerSignal.value) return false
        _pendingWidgetPickerSignal.value = false
        return true
    }

    fun requestFactoryResetFromSettings() {
        _pendingFactoryResetSignal.value = true
    }

    fun consumeFactoryResetRequest(): Boolean {
        if (!_pendingFactoryResetSignal.value) return false
        _pendingFactoryResetSignal.value = false
        return true
    }

    fun loadAll() {
        controllerScope.launch {
            val saved = withContext(Dispatchers.IO) { storage.load() }
            val packs = withContext(Dispatchers.IO) { iconPackManager.getInstalledIconPacks() }
            val rawApps = withContext(Dispatchers.IO) { repository.loadInstalledApps() }
            val apps = withContext(Dispatchers.IO) {
                applyThirdPartyIcons(rawApps, saved.thirdPartyIconPackPackage)
            }
            val known = withContext(Dispatchers.IO) { storage.getKnownInstalledPackages() }
            if (known.isEmpty() && rawApps.isNotEmpty()) {
                withContext(Dispatchers.IO) {
                    storage.setKnownInstalledPackages(rawApps.map { it.packageName }.toSet())
                }
            }
            val isDefault = repository.isDefaultLauncher()

            _uiState.update {
                it.copy(
                    isLoading = false,
                    setupCompleted = saved.setupCompleted,
                    categories = saved.categories,
                    installedApps = apps,
                    assignments = saved.assignments,
                    pinnedPackages = saved.pinnedPackages,
                    dockPackages = saved.dockPackages,
                    hiddenPackages = saved.hiddenPackages,
                    bottomAlignedApps = saved.bottomAlignedApps,
                    folderMatrixSize = saved.folderMatrixSize,
                    drawerTransparencyPercent = saved.drawerTransparencyPercent,
                    folderTransparencyPercent = saved.folderTransparencyPercent,
                    folderSortMode = saved.folderSortMode,
                    themeMode = saved.themeMode,
                    drawerBackgroundMode = saved.drawerBackgroundMode,
                    iconPackMode = saved.iconPackMode,
                    iconPackTonePercent = saved.iconPackTonePercent,
                    iconPackUseMaterialYou = saved.iconPackUseMaterialYou,
                    thirdPartyIconPackPackage = saved.thirdPartyIconPackPackage,
                    installedIconPacks = packs,
                    dockIconSizeDp = saved.dockIconSizeDp,
                    homeIconSizeDp = saved.homeIconSizeDp,
                    drawerIconSizeDp = saved.drawerIconSizeDp,
                    showDock = saved.showDock,
                    wallpaperId = saved.wallpaperId,
                    swipeUpAction = saved.swipeUpAction,
                    swipeDownAction = saved.swipeDownAction,
                    doubleTapAction = saved.doubleTapAction,
                    pinchInAction = saved.pinchInAction,
                    pinchOutAction = saved.pinchOutAction,
                    twoFingerSwipeUpAction = saved.twoFingerSwipeUpAction,
                    twoFingerSwipeDownAction = saved.twoFingerSwipeDownAction,
                    gestureAppTargets = saved.gestureAppTargets,
                    homePageCount = saved.homePageCount,
                    homeAppPages = saved.homeAppPages,
                    homeWidgets = saved.homeWidgets,
                    showHomeApps = saved.showHomeApps,
                    useHomeSubgrid = saved.useHomeSubgrid,
                    allowHomeOverlap = saved.allowHomeOverlap,
                    autoAddNewAppsToHome = saved.autoAddNewAppsToHome,
                    homeFreeMode = saved.homeFreeMode,
                    homeAppPositions = saved.homeAppPositions,
                    homeFolders = saved.homeFolders,
                    homeGridCols = saved.homeGridCols,
                    homeGridRows = saved.homeGridRows,
                    drawerGridCols = saved.drawerGridCols,
                    drawerGridRows = saved.drawerGridRows,
                    dockGridCols = saved.dockGridCols,
                    dockGridRows = saved.dockGridRows,
                    drawerStyle = saved.drawerStyle,
                    useDrawerFolders = saved.useDrawerFolders,
                    minimalMode = saved.minimalMode,
                    enableBlurBehindOverlays = saved.enableBlurBehindOverlays,
                    workProfileMode = saved.workProfileMode,
                    spacingConfig = saved.spacingConfig,
                    drawerFolders = saved.drawerFolders,
                    clonedApps = saved.clonedApps,
                    lastSeenChangelogVersionCode = saved.lastSeenChangelogVersionCode,
                    currentVersionName = updater.currentVersionName(),
                    isDefaultLauncher = isDefault
                )
            }
        }
    }

    fun refreshApps() {
        controllerScope.launch {
            val packs = withContext(Dispatchers.IO) { iconPackManager.getInstalledIconPacks() }
            val rawApps = withContext(Dispatchers.IO) { repository.loadInstalledApps() }
            val packPkg = _uiState.value.thirdPartyIconPackPackage
            val apps = withContext(Dispatchers.IO) {
                applyThirdPartyIcons(rawApps, packPkg)
            }
            val known = withContext(Dispatchers.IO) { storage.getKnownInstalledPackages() }
            val currentPackages = rawApps.map { it.packageName }.toSet()
            val newlyInstalled = if (known.isNotEmpty()) {
                currentPackages - known
            } else {
                emptySet()
            }
            if (newlyInstalled.isNotEmpty() || known.isEmpty()) {
                withContext(Dispatchers.IO) {
                    storage.setKnownInstalledPackages(currentPackages)
                }
            }

            val isDefault = repository.isDefaultLauncher()
            var shouldPersist = false
            _uiState.update { state ->
                val updatedState = state.copy(
                    installedApps = apps,
                    installedIconPacks = packs,
                    isDefaultLauncher = isDefault
                )
                if (state.autoAddNewAppsToHome && newlyInstalled.isNotEmpty()) {
                    shouldPersist = true
                    addAppsBottomRightToTopLeftState(
                        state = updatedState,
                        packageNames = newlyInstalled,
                        preferredStartPage = 0
                    )
                } else {
                    updatedState
                }
            }
            if (shouldPersist) {
                persistCurrentState()
            }
        }
    }

    private fun applyThirdPartyIcons(
        apps: List<InstalledApp>,
        packPackage: String?
    ): List<InstalledApp> {
        if (packPackage.isNullOrBlank()) return apps
        return apps.map { app ->
            val customIcon = iconPackManager.loadIconForApp(
                iconPackPackage = packPackage,
                appPackage = app.packageName,
                appActivity = app.activityName
            )
            if (customIcon != null) app.copy(icon = customIcon) else app
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun toggleCategoryExpanded(categoryId: String) {
        _uiState.update { state ->
            val next = if (state.expandedCategoryId == categoryId) null else categoryId
            state.copy(expandedCategoryId = next)
        }
    }

    fun assignAppToCategory(packageName: String, categoryId: String) {
        _uiState.update { state ->
            val updated = state.assignments.toMutableMap().apply {
                put(packageName, categoryId)
            }
            state.copy(
                assignments = updated,
                hiddenPackages = state.hiddenPackages - packageName
            )
        }
        persistCurrentState()
    }

    /**
     * Batch-assigns the checked [selectedPackages] to [categoryId], and removes any apps
     * that were previously in [categoryId] but unchecked so they remain free/loose.
     */
    fun assignAppsToCategory(selectedPackages: Set<String>, categoryId: String) {
        _uiState.update { state ->
            val updated = state.assignments.toMutableMap()
            for ((pkg, assigned) in state.assignments) {
                if (assigned == categoryId && pkg !in selectedPackages) {
                    updated.remove(pkg)
                }
            }
            for (pkg in selectedPackages) {
                updated[pkg] = categoryId
            }
            state.copy(
                assignments = updated,
                hiddenPackages = state.hiddenPackages - selectedPackages
            )
        }
        persistCurrentState()
    }

    /**
     * Moves one or more apps into [categoryId].
     */
    fun moveAppsToFolder(packageNames: Set<String>, categoryId: String) {
        if (packageNames.isEmpty()) return
        _uiState.update { state ->
            val updated = state.assignments.toMutableMap()
            for (pkg in packageNames) {
                updated[pkg] = categoryId
            }
            state.copy(
                assignments = updated,
                hiddenPackages = state.hiddenPackages - packageNames
            )
        }
        persistCurrentState()
    }

    /**
     * Removes one or more apps from any folder so they stay freely below folders in Dynamic Folders mode.
     */
    fun removeAppsFromFolder(packageNames: Set<String>) {
        if (packageNames.isEmpty()) return
        _uiState.update { state ->
            val updated = state.assignments.toMutableMap()
            for (pkg in packageNames) {
                updated.remove(pkg)
            }
            state.copy(assignments = updated)
        }
        persistCurrentState()
    }

    /**
     * Creates a new folder named [name], moves [packageNames] into it, and enables Dynamic Folders mode.
     */
    fun createFolderWithApps(name: String, packageNames: Set<String>) {
        val cleanName = name.trim()
        if (cleanName.isEmpty() || packageNames.isEmpty()) return
        val newCategory = AppCategory(
            id = "custom_${UUID.randomUUID().toString().take(8)}",
            name = cleanName,
            description = "Custom category"
        )
        _uiState.update { state ->
            val sortedCategories = (state.categories + newCategory).sortedWith(
                compareBy<AppCategory> { it.id == "other" }.thenBy { it.name.lowercase() }
            )
            val updatedAssignments = state.assignments.toMutableMap()
            for (pkg in packageNames) {
                updatedAssignments[pkg] = newCategory.id
            }
            val nextStyle = if (state.drawerStyle == AppDrawerStyle.TAB) {
                AppDrawerStyle.TAB
            } else {
                AppDrawerStyle.FOLDERS
            }
            state.copy(
                categories = sortedCategories,
                assignments = updatedAssignments,
                drawerStyle = nextStyle,
                useDrawerFolders = nextStyle == AppDrawerStyle.FOLDERS,
                hiddenPackages = state.hiddenPackages - packageNames
            )
        }
        persistCurrentState()
    }

    fun pinAppsToHome(packageNames: Set<String>, targetPage: Int = 0) {
        if (packageNames.isEmpty()) return
        _uiState.update { state ->
            addAppsBottomRightToTopLeftState(
                state = state,
                packageNames = packageNames,
                preferredStartPage = targetPage
            )
        }
        persistCurrentState()
    }

    fun autoCategorizeRemaining() {
        _uiState.update { state ->
            val availableIds = state.categories.filter { it.id != "other" }.map { it.id }.toSet()
            val updated = state.assignments.toMutableMap()
            for (app in state.uncategorizedApps) {
                val suggested = AppCategorizer.suggestCategoryId(
                    packageName = app.packageName,
                    label = app.label,
                    androidCategory = app.androidCategory,
                    availableCategoryIds = availableIds
                )
                if (suggested != null) {
                    updated[app.packageName] = suggested
                }
            }
            state.copy(assignments = updated)
        }
        persistCurrentState()
    }

    /**
     * Auto-sorts visible apps into matching folders; unmatched apps remain unassigned (loose)
     * below all folders rather than inside an "Other" folder.
     */
    private fun autoSortFolders() {
        _uiState.update { state ->
            val availableIds = state.categories.filter { it.id != "other" }.map { it.id }.toSet()
            val updated = state.assignments.toMutableMap()
            for (app in state.visibleApps) {
                val suggested = AppCategorizer.suggestCategoryId(
                    packageName = app.packageName,
                    label = app.label,
                    androidCategory = app.androidCategory,
                    availableCategoryIds = availableIds
                )
                if (suggested != null) {
                    updated[app.packageName] = suggested
                } else if (updated[app.packageName] == "other") {
                    updated.remove(app.packageName)
                }
            }
            state.copy(assignments = updated)
        }
        persistCurrentState()
    }

    fun addCategory(name: String, description: String = "") {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return
        val newCategory = AppCategory(
            id = "custom_${UUID.randomUUID().toString().take(8)}",
            name = cleanName,
            description = description.trim()
        )
        _uiState.update { state ->
            val sorted = (state.categories + newCategory).sortedWith(
                compareBy<AppCategory> { it.id == "other" }.thenBy { it.name.lowercase() }
            )
            state.copy(categories = sorted)
        }
        persistCurrentState()
    }

    fun renameCategory(categoryId: String, newName: String) {
        val cleanName = newName.trim()
        if (cleanName.isEmpty()) return
        _uiState.update { state ->
            state.copy(
                categories = state.categories.map { cat ->
                    if (cat.id == categoryId) cat.copy(name = cleanName) else cat
                }
            )
        }
        persistCurrentState()
    }

    fun deleteCategory(categoryId: String) {
        _uiState.update { state ->
            state.copy(
                categories = state.categories.filterNot { it.id == categoryId },
                assignments = state.assignments.filterValues { it != categoryId },
                expandedCategoryId = if (state.expandedCategoryId == categoryId) null else state.expandedCategoryId
            )
        }
        persistCurrentState()
    }

    fun togglePin(packageName: String) {
        _uiState.update { state ->
            val isOnHome =
                packageName in state.pinnedPackages || state.homeFolders.any { packageName in it.packages }
            if (isOnHome) {
                val updatedFolders = state.homeFolders.mapNotNull { folder ->
                    val remaining = folder.packages.filterNot { it == packageName }
                    if (remaining.isEmpty()) null else folder.copy(packages = remaining)
                }
                state.copy(
                    pinnedPackages = state.pinnedPackages.filterNot { it == packageName },
                    homeFolders = updatedFolders
                )
            } else {
                addAppsBottomRightToTopLeftState(
                    state = state,
                    packageNames = listOf(packageName),
                    preferredStartPage = 0
                )
            }
        }
        persistCurrentState()
    }

    fun hideApp(packageName: String) {
        _uiState.update { state ->
            state.copy(
                hiddenPackages = state.hiddenPackages + packageName,
                pinnedPackages = state.pinnedPackages - packageName
            )
        }
        persistCurrentState()
    }

    fun unhideApp(packageName: String) {
        _uiState.update { state ->
            state.copy(hiddenPackages = state.hiddenPackages - packageName)
        }
        persistCurrentState()
    }

    fun setThemeMode(mode: LauncherThemeMode) {
        _uiState.update { it.copy(themeMode = mode) }
        persistCurrentState()
    }

    fun setBottomAlignedApps(enabled: Boolean) {
        _uiState.update { it.copy(bottomAlignedApps = enabled) }
        persistCurrentState()
    }

    fun setDrawerTransparencyPercent(percent: Int) {
        val clamped = percent.coerceIn(0, 100)
        _uiState.update {
            it.copy(
                drawerTransparencyPercent = clamped,
                folderTransparencyPercent = clamped
            )
        }
        persistCurrentState()
    }

    fun setFolderTransparencyPercent(percent: Int) {
        val clamped = percent.coerceIn(0, 100)
        _uiState.update {
            it.copy(
                drawerTransparencyPercent = clamped,
                folderTransparencyPercent = clamped
            )
        }
        persistCurrentState()
    }

    fun setFolderSortMode(mode: FolderSortMode) {
        _uiState.update { it.copy(folderSortMode = mode) }
        persistCurrentState()
    }

    fun setDrawerBackgroundMode(mode: DrawerBackgroundMode) {
        _uiState.update { it.copy(drawerBackgroundMode = mode) }
        persistCurrentState()
    }

    fun setIconPackMode(mode: IconPackMode) {
        val hadThirdParty = _uiState.value.thirdPartyIconPackPackage != null
        _uiState.update {
            it.copy(
                iconPackMode = mode,
                thirdPartyIconPackPackage = null
            )
        }
        persistCurrentState()
        if (hadThirdParty) {
            refreshApps()
        }
    }

    fun setIconPackTonePercent(percent: Int) {
        val hadThirdParty = _uiState.value.thirdPartyIconPackPackage != null
        _uiState.update {
            it.copy(
                iconPackMode = IconPackMode.MINIMAL_CUSTOM,
                iconPackTonePercent = percent.coerceIn(0, 100),
                thirdPartyIconPackPackage = null
            )
        }
        persistCurrentState()
        if (hadThirdParty) {
            refreshApps()
        }
    }

    fun setIconPackUseMaterialYou(enabled: Boolean) {
        val hadThirdParty = _uiState.value.thirdPartyIconPackPackage != null
        _uiState.update {
            it.copy(
                iconPackMode = IconPackMode.MINIMAL_CUSTOM,
                iconPackUseMaterialYou = enabled,
                thirdPartyIconPackPackage = null
            )
        }
        persistCurrentState()
        if (hadThirdParty) {
            refreshApps()
        }
    }

    fun setThirdPartyIconPack(packageName: String) {
        _uiState.update {
            it.copy(
                iconPackMode = IconPackMode.DEFAULT,
                thirdPartyIconPackPackage = packageName
            )
        }
        persistCurrentState()
        refreshApps()
    }

    fun setWallpaperId(wallpaperId: String) {
        _uiState.update { it.copy(wallpaperId = wallpaperId) }
        persistCurrentState()
    }

    fun bumpWallpaperRevision() {
        _uiState.update {
            it.copy(
                wallpaperId = "custom_image",
                wallpaperRevision = it.wallpaperRevision + 1
            )
        }
        persistCurrentState()
    }

    fun addHomePage() {
        _uiState.update { it.copy(homePageCount = (it.homePageCount + 1).coerceAtMost(8)) }
        persistCurrentState()
    }

    fun removeHomePage(pageIndex: Int): List<Int> {
        val currentCount = _uiState.value.homePageCount
        if (currentCount <= 1 || pageIndex <= 0) return emptyList()
        val removedWidgetIds = _uiState.value.homeWidgets
            .filter { it.pageIndex == pageIndex }
            .map { it.appWidgetId }
        _uiState.update { state ->
            val updatedWidgets = state.homeWidgets
                .filterNot { it.pageIndex == pageIndex }
                .map { item ->
                    if (item.pageIndex > pageIndex) item.copy(pageIndex = item.pageIndex - 1) else item
                }
            val updatedAppPages = state.homeAppPages.mapValues { (_, p) ->
                when {
                    p == pageIndex -> 0
                    p > pageIndex -> p - 1
                    else -> p
                }
            }
            val updatedFolders = state.homeFolders.map { folder ->
                when {
                    folder.pageIndex == pageIndex -> folder.copy(pageIndex = 0)
                    folder.pageIndex > pageIndex -> folder.copy(pageIndex = folder.pageIndex - 1)
                    else -> folder
                }
            }
            state.copy(
                homePageCount = (state.homePageCount - 1).coerceAtLeast(1),
                homeWidgets = updatedWidgets,
                homeAppPages = updatedAppPages,
                homeFolders = updatedFolders
            )
        }
        persistCurrentState()
        return removedWidgetIds
    }

    fun shouldAttemptDefaultClock(): Boolean = !storage.isDefaultClockAttempted()

    fun markDefaultClockAttempted() {
        storage.setDefaultClockAttempted(true)
    }

    fun addHomeWidget(
        appWidgetId: Int,
        pageIndex: Int,
        colSpan: Int = 4,
        rowSpan: Int = 2
    ) {
        _uiState.update { state ->
            addHomeWidgetToGridState(
                state = state,
                appWidgetId = appWidgetId,
                pageIndex = pageIndex,
                colSpan = colSpan,
                rowSpan = rowSpan
            )
        }
        persistCurrentState()
    }

    fun removeHomeWidget(appWidgetId: Int) {
        _uiState.update { state ->
            state.copy(homeWidgets = state.homeWidgets.filterNot { it.appWidgetId == appWidgetId })
        }
        persistCurrentState()
    }

    fun setShowHomeApps(show: Boolean) {
        _uiState.update { it.copy(showHomeApps = show) }
        persistCurrentState()
    }

    fun setUseHomeSubgrid(enabled: Boolean) {
        _uiState.update { it.copy(useHomeSubgrid = enabled) }
        persistCurrentState()
    }

    fun setAllowHomeOverlap(enabled: Boolean) {
        _uiState.update { it.copy(allowHomeOverlap = enabled) }
        persistCurrentState()
    }

    fun setAutoAddNewAppsToHome(enabled: Boolean) {
        _uiState.update { it.copy(autoAddNewAppsToHome = enabled) }
        persistCurrentState()
    }

    fun toggleDockApp(packageName: String) {
        _uiState.update { state ->
            val maxAllowed = state.maxDockApps
            val active = state.dockPackages.take(maxAllowed)
            val next = if (packageName in active) {
                active - packageName
            } else {
                (active + packageName).take(maxAllowed)
            }
            state.copy(dockPackages = next)
        }
        persistCurrentState()
    }

    fun addAppsToDock(packages: Collection<String>) {
        if (packages.isEmpty()) return
        _uiState.update { state ->
            val maxAllowed = state.maxDockApps
            val current = state.dockPackages.take(maxAllowed).toMutableList()
            for (pkg in packages) {
                if (pkg !in current && current.size < maxAllowed) {
                    current.add(pkg)
                }
            }
            state.copy(dockPackages = current)
        }
        persistCurrentState()
    }

    fun insertAppsToDock(packages: Collection<String>, targetIndex: Int) {
        if (packages.isEmpty()) return
        _uiState.update { state ->
            val maxAllowed = state.maxDockApps
            val current = state.dockPackages.take(maxAllowed).toMutableList()
            var insertAt = targetIndex.coerceIn(0, current.size)
            for (pkg in packages) {
                val existingIdx = current.indexOf(pkg)
                if (existingIdx >= 0) {
                    if (existingIdx < insertAt) insertAt = (insertAt - 1).coerceAtLeast(0)
                    current.removeAt(existingIdx)
                }
                if (current.size < maxAllowed) {
                    current.add(insertAt.coerceIn(0, current.size), pkg)
                    insertAt++
                }
            }
            state.copy(dockPackages = current)
        }
        persistCurrentState()
    }

    fun removeDockApp(packageName: String) {
        _uiState.update { state ->
            state.copy(dockPackages = state.dockPackages - packageName)
        }
        persistCurrentState()
    }

    fun moveDockApp(packageName: String, targetIndex: Int) {
        _uiState.update { state ->
            val maxAllowed = state.maxDockApps
            val list = state.dockPackages.take(maxAllowed).toMutableList()
            val fromIndex = list.indexOf(packageName)
            if (fromIndex < 0) return@update state
            val clampedTarget = targetIndex.coerceIn(0, list.lastIndex)
            if (fromIndex == clampedTarget) return@update state
            val item = list.removeAt(fromIndex)
            list.add(clampedTarget, item)
            state.copy(dockPackages = list)
        }
        persistCurrentState()
    }

    fun autoFillCommonDockApps() {
        _uiState.update { state ->
            val commonKeywords = listOf("phone", "dialer", "messages", "sms", "whatsapp", "chrome", "browser", "camera", "gmail", "mail", "maps", "spotify")
            val candidates = state.visibleApps.filter { app ->
                val haystack = "${app.packageName.lowercase()} ${app.label.lowercase()}"
                commonKeywords.any { haystack.contains(it) }
            }
            val filled = (candidates + state.visibleApps)
                .distinctBy { it.packageName }
                .take(state.maxDockApps)
                .map { it.packageName }
            state.copy(dockPackages = filled)
        }
        persistCurrentState()
    }

    fun movePinnedApp(fromIndex: Int, toIndex: Int) {
        _uiState.update { state ->
            val list = state.pinnedPackages.toMutableList()
            if (fromIndex !in list.indices || toIndex !in list.indices || fromIndex == toIndex) {
                return@update state
            }
            val item = list.removeAt(fromIndex)
            list.add(toIndex, item)
            state.copy(pinnedPackages = list)
        }
        persistCurrentState()
    }

    fun setHomeFreeMode(enabled: Boolean) {
        _uiState.update { it.copy(homeFreeMode = enabled) }
        persistCurrentState()
    }

    fun setDrawerStyle(style: AppDrawerStyle) {
        val current = _uiState.value
        val shouldRestoreDefaultCategories = style.usesCategories && current.categories.isEmpty()
        val needsAutoSort = style == AppDrawerStyle.FOLDERS &&
            (shouldRestoreDefaultCategories || current.assignments.values.none { it != "other" })
        _uiState.update {
            it.copy(
                categories = if (shouldRestoreDefaultCategories) DefaultCategories.initial else it.categories,
                drawerStyle = style,
                useDrawerFolders = style == AppDrawerStyle.FOLDERS,
                expandedCategoryId = null
            )
        }
        if (needsAutoSort) {
            autoSortFolders()
        } else {
            persistCurrentState()
        }
    }

    fun setHomeAppPosition(packageName: String, xFraction: Float, yFraction: Float) {
        _uiState.update { state ->
            val updated = state.homeAppPositions.toMutableMap().apply {
                put(
                    packageName,
                    HomeAppPosition(
                        xFraction = xFraction.coerceIn(0f, 1f),
                        yFraction = yFraction.coerceIn(0f, 1f)
                    )
                )
            }
            state.copy(homeAppPositions = updated)
        }
        persistCurrentState()
    }

    fun unpinApps(packageNames: Set<String>) {
        if (packageNames.isEmpty()) return
        _uiState.update { state ->
            val updatedFolders = state.homeFolders.mapNotNull { folder ->
                val remaining = folder.packages.filterNot { it in packageNames }
                if (remaining.isEmpty()) null else folder.copy(packages = remaining)
            }
            state.copy(
                pinnedPackages = state.pinnedPackages.filterNot { it in packageNames },
                homeFolders = updatedFolders
            )
        }
        persistCurrentState()
    }

    fun createHomeFolderWithApps(
        name: String,
        pageIndex: Int,
        packageNames: Set<String>,
        xFraction: Float,
        yFraction: Float,
        style: HomeFolderStyle = HomeFolderStyle.TRADITIONAL
    ) {
        val cleanName = name.trim()
        if (cleanName.isEmpty() || packageNames.isEmpty()) return
        val folder = HomeFolderItem(
            id = "hf_${UUID.randomUUID().toString().take(8)}",
            name = cleanName,
            pageIndex = pageIndex.coerceAtLeast(0),
            packages = packageNames.toList(),
            xFraction = xFraction.coerceIn(0f, 1f),
            yFraction = yFraction.coerceIn(0f, 1f),
            style = style
        )
        _uiState.update { state ->
            val cleanedExisting = state.homeFolders.mapNotNull { existing ->
                val rem = existing.packages.filterNot { it in packageNames }
                if (rem.isEmpty()) null else existing.copy(packages = rem)
            }
            state.copy(
                homeFolders = cleanedExisting + folder,
                pinnedPackages = (state.pinnedPackages + packageNames.filter { it !in state.pinnedPackages })
            )
        }
        persistCurrentState()
    }

    fun moveAppsToHomeFolder(packageNames: Set<String>, folderId: String) {
        if (packageNames.isEmpty()) return
        _uiState.update { state ->
            val updatedFolders = state.homeFolders.mapNotNull { folder ->
                when (folder.id) {
                    folderId -> {
                        val merged = (folder.packages + packageNames).distinct()
                        folder.copy(packages = merged)
                    }
                    else -> {
                        val rem = folder.packages.filterNot { it in packageNames }
                        if (rem.isEmpty()) null else folder.copy(packages = rem)
                    }
                }
            }
            state.copy(
                homeFolders = updatedFolders,
                pinnedPackages = (state.pinnedPackages + packageNames.filter { it !in state.pinnedPackages })
            )
        }
        persistCurrentState()
    }

    fun removeAppFromHomeFolder(folderId: String, packageName: String, pageIndex: Int, xFraction: Float, yFraction: Float) {
        _uiState.update { state ->
            val updatedFolders = state.homeFolders.mapNotNull { folder ->
                if (folder.id == folderId) {
                    val rem = folder.packages.filterNot { it == packageName }
                    if (rem.isEmpty()) null else folder.copy(packages = rem)
                } else {
                    folder
                }
            }
            val updatedPages = state.homeAppPages.toMutableMap().apply { put(packageName, pageIndex) }
            val updatedPositions = state.homeAppPositions.toMutableMap().apply {
                put(packageName, HomeAppPosition(xFraction.coerceIn(0f, 1f), yFraction.coerceIn(0f, 1f)))
            }
            val nextPinned = if (packageName in state.pinnedPackages) state.pinnedPackages else state.pinnedPackages + packageName
            state.copy(
                homeFolders = updatedFolders,
                homeAppPages = updatedPages,
                homeAppPositions = updatedPositions,
                pinnedPackages = nextPinned
            )
        }
        persistCurrentState()
    }

    fun moveHomeFolderPosition(folderId: String, pageIndex: Int, xFraction: Float, yFraction: Float) {
        _uiState.update { state ->
            val clamped = pageIndex.coerceIn(0, (state.homePageCount - 1).coerceAtLeast(0))
            val updated = state.homeFolders.map { folder ->
                if (folder.id == folderId) {
                    folder.copy(
                        pageIndex = clamped,
                        xFraction = xFraction.coerceIn(0f, 1f),
                        yFraction = yFraction.coerceIn(0f, 1f)
                    )
                } else {
                    folder
                }
            }
            state.copy(homeFolders = updated)
        }
        persistCurrentState()
    }

    fun renameHomeFolder(folderId: String, newName: String) {
        val clean = newName.trim()
        if (clean.isEmpty()) return
        _uiState.update { state ->
            state.copy(
                homeFolders = state.homeFolders.map { if (it.id == folderId) it.copy(name = clean) else it }
            )
        }
        persistCurrentState()
    }

    fun deleteHomeFolder(folderId: String) {
        _uiState.update { state ->
            val target = state.homeFolders.firstOrNull { it.id == folderId } ?: return@update state
            val updatedPages = state.homeAppPages.toMutableMap()
            target.packages.forEach { pkg -> updatedPages[pkg] = target.pageIndex }
            state.copy(
                homeFolders = state.homeFolders.filterNot { it.id == folderId },
                homeAppPages = updatedPages
            )
        }
        persistCurrentState()
    }

    fun moveHomeAppToPage(packageName: String, targetPage: Int) {
        moveHomeAppsToPage(setOf(packageName), targetPage)
    }

    fun moveHomeAppsToPage(packageNames: Set<String>, targetPage: Int) {
        if (packageNames.isEmpty()) return
        _uiState.update { state ->
            val clamped = targetPage.coerceIn(0, (state.homePageCount - 1).coerceAtLeast(0))
            val updatedPages = state.homeAppPages.toMutableMap().apply {
                packageNames.forEach { put(it, clamped) }
            }
            state.copy(homeAppPages = updatedPages)
        }
        persistCurrentState()
    }

    fun moveHomeAppsBatch(
        orderedPackages: List<String>,
        targetPage: Int,
        targetCol: Int,
        targetRow: Int,
        sourcePage: Int,
        sourceCol: Int,
        sourceRow: Int
    ) {
        if (orderedPackages.isEmpty()) return
        _uiState.update { state ->
            moveHomeAppsOnGridState(
                state = state,
                orderedPackages = orderedPackages,
                targetPage = targetPage,
                targetCol = targetCol,
                targetRow = targetRow,
                sourcePage = sourcePage,
                sourceCol = sourceCol,
                sourceRow = sourceRow
            )
        }
        persistCurrentState()
    }

    fun moveHomeWidgetToPage(appWidgetId: Int, targetPage: Int) {
        _uiState.update { state ->
            val widget = state.homeWidgets.firstOrNull { it.appWidgetId == appWidgetId } ?: return@update state
            val clamped = targetPage.coerceIn(0, (state.homePageCount - 1).coerceAtLeast(0))
            moveHomeWidgetOnGridState(
                state = state,
                appWidgetId = appWidgetId,
                targetPage = clamped,
                targetCol = widget.col,
                targetRow = widget.row
            )
        }
        persistCurrentState()
    }

    fun moveHomeWidgetGrid(
        appWidgetId: Int,
        targetPage: Int,
        targetCol: Int,
        targetRow: Int,
        targetColSpan: Int? = null,
        targetRowSpan: Int? = null
    ) {
        _uiState.update { state ->
            moveHomeWidgetOnGridState(
                state = state,
                appWidgetId = appWidgetId,
                targetPage = targetPage,
                targetCol = targetCol,
                targetRow = targetRow,
                targetColSpan = targetColSpan,
                targetRowSpan = targetRowSpan
            )
        }
        persistCurrentState()
    }

    fun setFolderMatrixSize(size: Int) {
        _uiState.update { it.copy(folderMatrixSize = if (size == 3) 3 else 2) }
        persistCurrentState()
    }

    fun setHomeGridDimensions(cols: Int, rows: Int) {
        val safeCols = cols.coerceIn(MIN_HOME_GRID_COLS, MAX_HOME_GRID_COLS)
        val safeRows = rows.coerceIn(MIN_HOME_GRID_ROWS, MAX_HOME_GRID_ROWS)
        _uiState.update { state ->
            if (state.homeGridCols == safeCols && state.homeGridRows == safeRows) {
                state
            } else {
                state.copy(
                    homeGridCols = safeCols,
                    homeGridRows = safeRows
                )
            }
        }
        persistCurrentState()
    }

    fun setDrawerGridDimensions(cols: Int, rows: Int) {
        val safeCols = cols.coerceIn(2, 8)
        val safeRows = rows.coerceIn(2, 12)
        _uiState.update { state ->
            if (state.drawerGridCols == safeCols && state.drawerGridRows == safeRows) {
                state
            } else {
                state.copy(
                    drawerGridCols = safeCols,
                    drawerGridRows = safeRows
                )
            }
        }
        persistCurrentState()
    }

    fun setDockGridDimensions(cols: Int, rows: Int) {
        val safeCols = cols.coerceIn(1, 8)
        val safeRows = rows.coerceIn(1, 3)
        _uiState.update { state ->
            if (state.dockGridCols == safeCols && state.dockGridRows == safeRows) {
                state
            } else {
                state.copy(
                    dockGridCols = safeCols,
                    dockGridRows = safeRows
                )
            }
        }
        persistCurrentState()
    }

    fun setDockIconSizeDp(dp: Int) {
        _uiState.update { it.copy(dockIconSizeDp = dp.coerceIn(20, 64)) }
        persistCurrentState()
    }

    fun setHomeIconSizeDp(dp: Int) {
        _uiState.update { it.copy(homeIconSizeDp = dp.coerceIn(20, 72)) }
        persistCurrentState()
    }

    fun setDrawerIconSizeDp(dp: Int) {
        _uiState.update { it.copy(drawerIconSizeDp = dp.coerceIn(20, 72)) }
        persistCurrentState()
    }

    fun setShowDock(show: Boolean) {
        _uiState.update { it.copy(showDock = show) }
        persistCurrentState()
    }

    fun setGestureAction(slot: String, action: GestureAction) {
        _uiState.update { state ->
            when (slot) {
                "swipe_up" -> state.copy(swipeUpAction = action)
                "swipe_down" -> state.copy(swipeDownAction = action)
                "double_tap" -> state.copy(doubleTapAction = action)
                "pinch_in" -> state.copy(pinchInAction = action)
                "pinch_out" -> state.copy(pinchOutAction = action)
                "two_finger_swipe_up" -> state.copy(twoFingerSwipeUpAction = action)
                "two_finger_swipe_down" -> state.copy(twoFingerSwipeDownAction = action)
                else -> state
            }
        }
        persistCurrentState()
    }

    fun setGestureAppTarget(slot: String, packageName: String?) {
        _uiState.update { state ->
            val updated = state.gestureAppTargets.toMutableMap()
            if (packageName.isNullOrBlank()) {
                updated.remove(slot)
            } else {
                updated[slot] = packageName
            }
            state.copy(gestureAppTargets = updated)
        }
        persistCurrentState()
    }

    fun setMinimalMode(enabled: Boolean) {
        _uiState.update { it.copy(minimalMode = enabled) }
        persistCurrentState()
    }

    fun setEnableBlurBehindOverlays(enabled: Boolean) {
        _uiState.update { it.copy(enableBlurBehindOverlays = enabled) }
        persistCurrentState()
    }

    fun setWorkProfileMode(mode: WorkProfileDisplayMode) {
        _uiState.update { it.copy(workProfileMode = mode) }
        persistCurrentState()
    }

    fun updateHomeSpacing(transform: (HomeSpacingConfig) -> HomeSpacingConfig) {
        _uiState.update { state ->
            state.copy(spacingConfig = state.spacingConfig.copy(home = transform(state.spacingConfig.home)))
        }
        persistCurrentState()
    }

    fun resetHomeSpacing() {
        _uiState.update { state ->
            state.copy(spacingConfig = state.spacingConfig.copy(home = HomeSpacingConfig()))
        }
        persistCurrentState()
    }

    fun updateFolderSpacing(transform: (FolderSpacingConfig) -> FolderSpacingConfig) {
        _uiState.update { state ->
            state.copy(spacingConfig = state.spacingConfig.copy(folder = transform(state.spacingConfig.folder)))
        }
        persistCurrentState()
    }

    fun resetFolderSpacing() {
        _uiState.update { state ->
            state.copy(spacingConfig = state.spacingConfig.copy(folder = FolderSpacingConfig()))
        }
        persistCurrentState()
    }

    fun updateDrawerSpacing(transform: (DrawerSpacingConfig) -> DrawerSpacingConfig) {
        _uiState.update { state ->
            state.copy(spacingConfig = state.spacingConfig.copy(drawer = transform(state.spacingConfig.drawer)))
        }
        persistCurrentState()
    }

    fun resetDrawerSpacing() {
        _uiState.update { state ->
            state.copy(spacingConfig = state.spacingConfig.copy(drawer = DrawerSpacingConfig()))
        }
        persistCurrentState()
    }

    fun setHomeFolderStyle(folderId: String, style: HomeFolderStyle) {
        _uiState.update { state ->
            state.copy(
                homeFolders = state.homeFolders.map {
                    if (it.id == folderId) it.copy(style = style) else it
                }
            )
        }
        persistCurrentState()
    }

    fun createDrawerFolder(name: String, packages: Set<String> = emptySet()) {
        val clean = name.trim()
        if (clean.isEmpty()) return
        val folder = DrawerFolderItem(
            id = "df_${UUID.randomUUID().toString().take(8)}",
            name = clean,
            packages = packages.toList()
        )
        _uiState.update { state ->
            state.copy(drawerFolders = state.drawerFolders + folder)
        }
        persistCurrentState()
    }

    fun renameDrawerFolder(folderId: String, newName: String) {
        val clean = newName.trim()
        if (clean.isEmpty()) return
        _uiState.update { state ->
            state.copy(
                drawerFolders = state.drawerFolders.map {
                    if (it.id == folderId) it.copy(name = clean) else it
                }
            )
        }
        persistCurrentState()
    }

    fun deleteDrawerFolder(folderId: String) {
        _uiState.update { state ->
            state.copy(drawerFolders = state.drawerFolders.filterNot { it.id == folderId })
        }
        persistCurrentState()
    }

    fun addAppsToDrawerFolder(folderId: String, packages: Set<String>) {
        if (packages.isEmpty()) return
        _uiState.update { state ->
            state.copy(
                drawerFolders = state.drawerFolders.map { folder ->
                    if (folder.id == folderId) {
                        folder.copy(packages = (folder.packages + packages).distinct())
                    } else {
                        folder
                    }
                }
            )
        }
        persistCurrentState()
    }

    fun removeAppFromDrawerFolder(folderId: String, packageName: String) {
        _uiState.update { state ->
            state.copy(
                drawerFolders = state.drawerFolders.map { folder ->
                    if (folder.id == folderId) {
                        folder.copy(packages = folder.packages.filterNot { it == packageName })
                    } else {
                        folder
                    }
                }
            )
        }
        persistCurrentState()
    }

    fun cloneApp(app: InstalledApp): Boolean {
        val current = _uiState.value.clonedApps
        if (current.size >= MAX_CLONES) return false
        val basePackage = app.packageName.substringBefore("#")
        val nextIndex = (current.count { it.packageName == basePackage } + 2).coerceAtLeast(2)
        val entry = ClonedAppEntry(
            id = UUID.randomUUID().toString().take(8),
            packageName = basePackage,
            label = "${app.label} ($nextIndex)",
            profileIndex = nextIndex
        )
        _uiState.update { state ->
            if (state.clonedApps.size >= MAX_CLONES) state
            else state.copy(clonedApps = (state.clonedApps + entry).take(MAX_CLONES))
        }
        persistCurrentState()
        return true
    }

    fun removeClonedApp(cloneId: String) {
        _uiState.update { state ->
            val targetPkgSuffix = "#clone_$cloneId"
            state.copy(
                clonedApps = state.clonedApps.filterNot { it.id == cloneId },
                pinnedPackages = state.pinnedPackages.filterNot { it.endsWith(targetPkgSuffix) },
                dockPackages = state.dockPackages.filterNot { it.endsWith(targetPkgSuffix) }
            )
        }
        persistCurrentState()
    }

    fun markChangelogSeen(versionCode: Int) {
        _uiState.update { it.copy(lastSeenChangelogVersionCode = versionCode) }
        persistCurrentState()
    }

    fun replaceWidgetPlaceholder(placeholderId: Int, realAppWidgetId: Int) {
        _uiState.update { state ->
            state.copy(
                homeWidgets = state.homeWidgets.map { widget ->
                    if (widget.appWidgetId == placeholderId) {
                        widget.copy(
                            appWidgetId = realAppWidgetId,
                            isPlaceholder = false,
                            placeholderLabel = ""
                        )
                    } else {
                        widget
                    }
                }
            )
        }
        persistCurrentState()
    }

    fun exportBackupToUri(uri: Uri, asZip: Boolean, versionCode: Int, onResult: (Result<Unit>) -> Unit) {
        val data = buildStateData(_uiState.value)
        controllerScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    LauncherBackupManager.writeBackupToUri(appContext, uri, data, versionCode, asZip)
                }
            }
            onResult(result)
        }
    }

    fun importBackupFromUri(uri: Uri, onResult: (Result<Int>) -> Unit) {
        controllerScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    LauncherBackupManager.readBackupFromUri(appContext, uri)
                }
            }
            result.onSuccess { imported ->
                val data = imported.stateData
                withContext(Dispatchers.IO) { storage.save(data) }
                _uiState.update { current ->
                    current.copy(
                        setupCompleted = data.setupCompleted,
                        categories = data.categories,
                        assignments = data.assignments,
                        pinnedPackages = data.pinnedPackages,
                        dockPackages = data.dockPackages,
                        hiddenPackages = data.hiddenPackages,
                        bottomAlignedApps = data.bottomAlignedApps,
                        drawerTransparencyPercent = data.drawerTransparencyPercent,
                        folderTransparencyPercent = data.drawerTransparencyPercent,
                        folderSortMode = data.folderSortMode,
                        themeMode = data.themeMode,
                        drawerBackgroundMode = data.drawerBackgroundMode,
                        iconPackMode = data.iconPackMode,
                        iconPackTonePercent = data.iconPackTonePercent,
                        iconPackUseMaterialYou = data.iconPackUseMaterialYou,
                        thirdPartyIconPackPackage = data.thirdPartyIconPackPackage,
                        dockIconSizeDp = data.dockIconSizeDp,
                        homeIconSizeDp = data.homeIconSizeDp,
                        drawerIconSizeDp = data.drawerIconSizeDp,
                        showDock = data.showDock,
                        wallpaperId = data.wallpaperId,
                        swipeUpAction = data.swipeUpAction,
                        swipeDownAction = data.swipeDownAction,
                        doubleTapAction = data.doubleTapAction,
                        pinchInAction = data.pinchInAction,
                        pinchOutAction = data.pinchOutAction,
                        twoFingerSwipeUpAction = data.twoFingerSwipeUpAction,
                        twoFingerSwipeDownAction = data.twoFingerSwipeDownAction,
                        gestureAppTargets = data.gestureAppTargets,
                        homePageCount = data.homePageCount,
                        homeAppPages = data.homeAppPages,
                        homeWidgets = data.homeWidgets,
                        showHomeApps = data.showHomeApps,
                        useHomeSubgrid = data.useHomeSubgrid,
                        allowHomeOverlap = data.allowHomeOverlap,
                        autoAddNewAppsToHome = data.autoAddNewAppsToHome,
                        homeFreeMode = data.homeFreeMode,
                        homeAppPositions = data.homeAppPositions,
                        homeFolders = data.homeFolders,
                        homeGridCols = data.homeGridCols,
                        homeGridRows = data.homeGridRows,
                        drawerGridCols = data.drawerGridCols,
                        drawerGridRows = data.drawerGridRows,
                        dockGridCols = data.dockGridCols,
                        dockGridRows = data.dockGridRows,
                        drawerStyle = data.drawerStyle,
                        useDrawerFolders = data.useDrawerFolders,
                        minimalMode = data.minimalMode,
                        enableBlurBehindOverlays = data.enableBlurBehindOverlays,
                        workProfileMode = data.workProfileMode,
                        spacingConfig = data.spacingConfig,
                        drawerFolders = data.drawerFolders,
                        clonedApps = data.clonedApps,
                        lastSeenChangelogVersionCode = data.lastSeenChangelogVersionCode
                    )
                }
                onResult(Result.success(imported.schemaVersion))
            }.onFailure { err ->
                onResult(Result.failure(err))
            }
        }
    }

    fun previewHandoverFromUri(uri: Uri, onResult: (Result<LauncherHandoverImporter.ImportedLayoutPreview>) -> Unit) {
        val installed = _uiState.value.installedApps.map { it.packageName.substringBefore("#") }.toSet()
        controllerScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    LauncherHandoverImporter.parseFromUri(appContext, uri, installed)
                }
            }
            onResult(result)
        }
    }

    fun applyHandoverPreview(preview: LauncherHandoverImporter.ImportedLayoutPreview) {
        _uiState.update { state ->
            val cols = preview.gridCols.coerceIn(MIN_HOME_GRID_COLS, MAX_HOME_GRID_COLS)
            val rows = preview.gridRows.coerceIn(MIN_HOME_GRID_ROWS, MAX_HOME_GRID_ROWS)
            val pinned = preview.homeApps.map { it.packageName }.distinct()
            val pages = preview.homeApps.associate { it.packageName to it.pageIndex }
            val positions = preview.homeApps.associate { item ->
                val x = (item.col.toFloat() / (cols - 1).coerceAtLeast(1)).coerceIn(0f, 1f)
                val y = (item.row.toFloat() / (rows - 1).coerceAtLeast(1)).coerceIn(0f, 1f)
                item.packageName to HomeAppPosition(xFraction = x, yFraction = y)
            }
            state.copy(
                setupCompleted = true,
                homePageCount = preview.pageCount.coerceAtLeast(1),
                homeGridCols = cols,
                homeGridRows = rows,
                pinnedPackages = pinned,
                homeAppPages = pages,
                homeAppPositions = positions,
                dockPackages = preview.dockPackages.take(state.maxDockApps),
                homeFolders = preview.folders,
                homeWidgets = preview.widgetPlaceholders
            )
        }
        persistCurrentState()
    }

    fun checkForUpdates(manual: Boolean = true) {
        val currentStatus = _uiState.value.updateStatus
        if (currentStatus is UpdateUiStatus.Checking || currentStatus is UpdateUiStatus.Downloading) {
            return
        }
        controllerScope.launch {
            if (manual) {
                _uiState.update { it.copy(updateStatus = UpdateUiStatus.Checking) }
            }
            val result = withContext(Dispatchers.IO) {
                updater.checkForUpdate(_uiState.value.currentVersionName)
            }
            _uiState.update { state ->
                val nextStatus = when (result) {
                    is UpdateCheckResult.UpToDate ->
                        if (manual) UpdateUiStatus.UpToDate else UpdateUiStatus.Idle
                    is UpdateCheckResult.UpdateAvailable ->
                        UpdateUiStatus.Available(result.version, result.downloadUrl, result.releaseNotes)
                    is UpdateCheckResult.Error ->
                        if (manual) UpdateUiStatus.Error(result.message) else UpdateUiStatus.Idle
                }
                state.copy(updateStatus = nextStatus)
            }
        }
    }

    fun downloadAndInstallUpdate() {
        val available = _uiState.value.updateStatus as? UpdateUiStatus.Available ?: return
        val context = appContext

        if (!updater.canInstallPackages()) {
            _uiState.update { it.copy(updateStatus = UpdateUiStatus.NeedsInstallPermission) }
            context.startActivity(updater.createUnknownSourcesSettingsIntent())
            return
        }

        controllerScope.launch {
            _uiState.update { it.copy(updateStatus = UpdateUiStatus.Downloading(0)) }
            try {
                val apkFile = withContext(Dispatchers.IO) {
                    updater.downloadApk(available.downloadUrl) { progress ->
                        _uiState.update { it.copy(updateStatus = UpdateUiStatus.Downloading(progress)) }
                    }
                }
                _uiState.update { it.copy(updateStatus = available) }
                withContext(Dispatchers.Main) {
                    updater.installApkAutomatically(apkFile)
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(updateStatus = UpdateUiStatus.Error(e.message ?: "Download failed"))
                }
            }
        }
    }

    fun completeSetup() {
        _uiState.update { it.copy(setupCompleted = true) }
        if (_uiState.value.dockPackages.isEmpty()) {
            autoFillCommonDockApps()
        } else {
            persistCurrentState()
        }
    }

    fun resetSetup() {
        _uiState.update { it.copy(setupCompleted = false) }
        persistCurrentState()
    }

    /**
     * Resets all launcher preferences, Home screen layouts, Dock, folders, gestures,
     * and hidden apps back to factory defaults.
     */
    fun resetToFactoryDefaults() {
        settingsScrollPositions.clear()
        _activeSettingsSubMenu.value = SettingsSubMenu.ROOT
        controllerScope.launch {
            withContext(Dispatchers.IO) {
                storage.clearAll()
            }
            _uiState.update {
                LauncherUiState(
                    isLoading = false,
                    setupCompleted = false,
                    categories = DefaultCategories.initial,
                    installedApps = it.installedApps,
                    installedIconPacks = it.installedIconPacks,
                    currentVersionName = updater.currentVersionName(),
                    isDefaultLauncher = repository.isDefaultLauncher()
                )
            }
            refreshApps()
        }
    }

    fun launchApp(app: InstalledApp) {
        repository.launchApp(app)
    }

    fun openAppInfo(packageName: String) {
        repository.openAppInfo(packageName)
    }

    fun requestUninstall(packageName: String) {
        repository.requestUninstall(packageName)
    }

    fun createSetDefaultLauncherIntent(): Intent = repository.createSetDefaultLauncherIntent()

    private fun buildStateData(s: LauncherUiState): LauncherStateData = LauncherStateData(
        setupCompleted = s.setupCompleted,
        categories = s.categories,
        assignments = s.assignments,
        pinnedPackages = s.pinnedPackages,
        dockPackages = s.dockPackages,
        hiddenPackages = s.hiddenPackages,
        bottomAlignedApps = s.bottomAlignedApps,
        folderMatrixSize = s.folderMatrixSize,
        drawerTransparencyPercent = s.drawerTransparencyPercent,
        folderTransparencyPercent = s.drawerTransparencyPercent,
        folderSortMode = s.folderSortMode,
        themeMode = s.themeMode,
        drawerBackgroundMode = s.drawerBackgroundMode,
        iconPackMode = s.iconPackMode,
        iconPackTonePercent = s.iconPackTonePercent,
        iconPackUseMaterialYou = s.iconPackUseMaterialYou,
        thirdPartyIconPackPackage = s.thirdPartyIconPackPackage,
        dockIconSizeDp = s.dockIconSizeDp,
        homeIconSizeDp = s.homeIconSizeDp,
        drawerIconSizeDp = s.drawerIconSizeDp,
        showDock = s.showDock,
        wallpaperId = s.wallpaperId,
        swipeUpAction = s.swipeUpAction,
        swipeDownAction = s.swipeDownAction,
        doubleTapAction = s.doubleTapAction,
        pinchInAction = s.pinchInAction,
        pinchOutAction = s.pinchOutAction,
        twoFingerSwipeUpAction = s.twoFingerSwipeUpAction,
        twoFingerSwipeDownAction = s.twoFingerSwipeDownAction,
        gestureAppTargets = s.gestureAppTargets,
        homePageCount = s.homePageCount,
        homeAppPages = s.homeAppPages,
        homeWidgets = s.homeWidgets,
        showHomeApps = s.showHomeApps,
        useHomeSubgrid = s.useHomeSubgrid,
        allowHomeOverlap = s.allowHomeOverlap,
        autoAddNewAppsToHome = s.autoAddNewAppsToHome,
        homeFreeMode = s.homeFreeMode,
        homeAppPositions = s.homeAppPositions,
        homeFolders = s.homeFolders,
        homeGridCols = s.homeGridCols,
        homeGridRows = s.homeGridRows,
        drawerGridCols = s.drawerGridCols,
        drawerGridRows = s.drawerGridRows,
        dockGridCols = s.dockGridCols,
        dockGridRows = s.dockGridRows,
        drawerStyle = s.drawerStyle,
        useDrawerFolders = s.drawerStyle == AppDrawerStyle.FOLDERS,
        minimalMode = s.minimalMode,
        enableBlurBehindOverlays = s.enableBlurBehindOverlays,
        workProfileMode = s.workProfileMode,
        spacingConfig = s.spacingConfig,
        drawerFolders = s.drawerFolders,
        clonedApps = s.clonedApps,
        lastSeenChangelogVersionCode = s.lastSeenChangelogVersionCode
    )

    private fun persistCurrentState() {
        val data = buildStateData(_uiState.value)
        controllerScope.launch(Dispatchers.IO) {
            storage.save(data)
        }
    }

    companion object {
        @Volatile
        private var instance: LauncherController? = null

        fun getInstance(application: Application): LauncherController =
            instance ?: synchronized(this) {
                instance ?: LauncherController(application.applicationContext as Application)
                    .also { instance = it }
            }
    }
}
