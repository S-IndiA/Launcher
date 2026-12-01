package com.minimal.launcher.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppUpdaterTest {

    @Test
    fun `parseSemVer strips v prefix and suffixes`() {
        assertEquals(listOf(1, 0, 4), AppUpdater.parseSemVer("v1.0.4"))
        assertEquals(listOf(2, 1, 0), AppUpdater.parseSemVer("V2.1.0-beta"))
        assertEquals(listOf(1, 2), AppUpdater.parseSemVer("1.2"))
    }

    @Test
    fun `isNewerVersion detects newer patch minor and major versions`() {
        assertTrue(AppUpdater.isNewerVersion("v1.0.5", "1.0.4"))
        assertTrue(AppUpdater.isNewerVersion("v1.1.0", "1.0.9"))
        assertTrue(AppUpdater.isNewerVersion("v2.0.0", "1.9.9"))
    }

    @Test
    fun `isNewerVersion returns false for same or older versions`() {
        assertFalse(AppUpdater.isNewerVersion("v1.0.4", "1.0.4"))
        assertFalse(AppUpdater.isNewerVersion("v1.0.3", "1.0.4"))
        assertFalse(AppUpdater.isNewerVersion("1.0", "1.0.0"))
    }
}
