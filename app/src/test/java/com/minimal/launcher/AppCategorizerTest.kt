package com.minimal.launcher.data

import android.content.pm.ApplicationInfo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AppCategorizerTest {

    private val defaultIds = DefaultCategories.initial.map { it.id }.toSet()

    @Test
    fun `suggests banking for banking and payment apps`() {
        assertEquals(
            "banking",
            AppCategorizer.suggestCategoryId(
                packageName = "com.google.android.apps.nbu.paisa.user",
                label = "GPay",
                androidCategory = ApplicationInfo.CATEGORY_UNDEFINED,
                availableCategoryIds = defaultIds
            )
        )
        assertEquals(
            "banking",
            AppCategorizer.suggestCategoryId(
                packageName = "com.chase.sig.android",
                label = "Chase Mobile",
                androidCategory = ApplicationInfo.CATEGORY_UNDEFINED,
                availableCategoryIds = defaultIds
            )
        )
    }

    @Test
    fun `suggests shopping for marketplace and delivery apps`() {
        assertEquals(
            "shopping",
            AppCategorizer.suggestCategoryId(
                packageName = "in.amazon.mShop.android.shopping",
                label = "Amazon Shopping",
                androidCategory = ApplicationInfo.CATEGORY_UNDEFINED,
                availableCategoryIds = defaultIds
            )
        )
    }

    @Test
    fun `suggests utilities for Foldr Launcher`() {
        assertEquals(
            "utilities",
            AppCategorizer.suggestCategoryId(
                packageName = "com.minimal.launcher",
                label = "Foldr Launcher",
                androidCategory = ApplicationInfo.CATEGORY_UNDEFINED,
                availableCategoryIds = defaultIds
            )
        )
    }

    @Test
    fun `falls back to Android category when no keyword matches`() {
        assertEquals(
            "entertainment",
            AppCategorizer.suggestCategoryId(
                packageName = "com.unknown.puzzle",
                label = "Puzzle Quest",
                androidCategory = ApplicationInfo.CATEGORY_GAME,
                availableCategoryIds = defaultIds
            )
        )
    }

    @Test
    fun `returns null when suggested category was removed by user`() {
        val withoutBanking = defaultIds - "banking"
        assertNull(
            AppCategorizer.suggestCategoryId(
                packageName = "com.hdfc.bank",
                label = "HDFC Bank",
                androidCategory = ApplicationInfo.CATEGORY_UNDEFINED,
                availableCategoryIds = withoutBanking
            )
        )
    }
}
