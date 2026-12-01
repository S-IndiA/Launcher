package com.minimal.launcher.ui

import android.content.pm.ApplicationInfo
import com.minimal.launcher.data.AppCategory
import com.minimal.launcher.data.DefaultCategories
import com.minimal.launcher.data.InstalledApp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LauncherUiStateTest {

    private val bankApp = InstalledApp("com.chase.sig.android", "Main", "Chase", ApplicationInfo.CATEGORY_UNDEFINED, false)
    private val shopApp = InstalledApp("in.amazon.mShop.android.shopping", "Main", "Amazon", ApplicationInfo.CATEGORY_UNDEFINED, false)
    private val hiddenBloat = InstalledApp("com.vendor.bloat", "Main", "Bloat", ApplicationInfo.CATEGORY_UNDEFINED, true)
    private val newApp = InstalledApp("com.example.newapp", "Main", "NewApp", ApplicationInfo.CATEGORY_PRODUCTIVITY, false)

    private val baseState = LauncherUiState(
        isLoading = false,
        setupCompleted = true,
        categories = DefaultCategories.initial,
        installedApps = listOf(bankApp, shopApp, hiddenBloat, newApp),
        assignments = mapOf(
            bankApp.packageName to "banking",
            shopApp.packageName to "shopping",
            hiddenBloat.packageName to "utilities"
        ),
        pinnedPackages = listOf(shopApp.packageName, bankApp.packageName, hiddenBloat.packageName, "com.uninstalled.app"),
        hiddenPackages = setOf(hiddenBloat.packageName)
    )

    @Test
    fun `visibleApps excludes hidden packages`() {
        assertEquals(
            listOf(bankApp, shopApp, newApp),
            baseState.visibleApps
        )
    }

    @Test
    fun `uncategorizedApps includes unassigned and orphaned apps`() {
        val stateWithDeletedCategory = baseState.copy(
            categories = listOf(AppCategory("banking", "Banking")),
            assignments = mapOf(
                bankApp.packageName to "banking",
                shopApp.packageName to "shopping"
            )
        )
        assertEquals(
            listOf(shopApp, newApp),
            stateWithDeletedCategory.uncategorizedApps
        )
    }

    @Test
    fun `pinnedApps preserves pin order and filters hidden or uninstalled apps`() {
        assertEquals(
            listOf(shopApp, bankApp),
            baseState.pinnedApps
        )
    }

    @Test
    fun `appsForCategory returns only visible apps in that category`() {
        assertEquals(listOf(bankApp), baseState.appsForCategory("banking"))
        assertEquals(emptyList<InstalledApp>(), baseState.appsForCategory("utilities"))
    }

    @Test
    fun `suggestCategoryFor returns matching category or null if removed`() {
        assertEquals("productivity", baseState.suggestCategoryFor(newApp)?.id)

        val withoutProductivity = baseState.copy(
            categories = baseState.categories.filterNot { it.id == "productivity" }
        )
        assertNull(withoutProductivity.suggestCategoryFor(newApp))
    }
}
