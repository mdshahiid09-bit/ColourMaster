package com.colourmaster.shahid.free

import com.colourmaster.shahid.free.core.update.AppUpdateManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppUpdateManagerTest {

    @Test
    fun `normalizeVersion strips leading v prefix`() {
        assertEquals("1.0.1", AppUpdateManager.normalizeVersion("v1.0.1"))
        assertEquals("2.1.0", AppUpdateManager.normalizeVersion(" V2.1.0 "))
        assertEquals("1.0.0", AppUpdateManager.normalizeVersion("1.0.0"))
    }

    @Test
    fun `isNewerVersion detects higher patch minor and major versions`() {
        assertTrue(AppUpdateManager.isNewerVersion("v1.0.1", "1.0.0"))
        assertTrue(AppUpdateManager.isNewerVersion("v1.1.0", "1.0.9"))
        assertTrue(AppUpdateManager.isNewerVersion("v2.0.0", "1.9.9"))
        assertTrue(AppUpdateManager.isNewerVersion("1.0.0.1", "1.0.0"))
    }

    @Test
    fun `isNewerVersion returns false for equal or older versions`() {
        assertFalse(AppUpdateManager.isNewerVersion("v1.0.0", "1.0.0"))
        assertFalse(AppUpdateManager.isNewerVersion("1.0.0", "1.0.1"))
        assertFalse(AppUpdateManager.isNewerVersion("v1.2.3", "1.3.0"))
        assertFalse(AppUpdateManager.isNewerVersion("v0.9.9", "1.0.0"))
    }
}
