package com.colourmaster.shahid.free

import com.colourmaster.shahid.free.game.engine.ProgressionManager
import com.colourmaster.shahid.free.game.models.GameMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressionManagerTest {

    @Test
    fun freshInstall_onlyLevel1UnlockedAcrossAllModes() {
        val empty = emptySet<Int>()
        for (mode in listOf(GameMode.CLASSIC, GameMode.MYSTERY, GameMode.CHALLENGE, GameMode.TIME_ATTACK)) {
            assertEquals(1, ProgressionManager.computeHighestUnlocked(empty))
            assertTrue(ProgressionManager.isLevelUnlocked(mode, 1, empty))
            assertFalse(ProgressionManager.isLevelUnlocked(mode, 2, empty))
            assertFalse(ProgressionManager.isLevelUnlocked(mode, 10, empty))
        }
    }

    @Test
    fun completingLevel1_unlocksOnlyUpToLevel2() {
        val completed = setOf(1)
        assertEquals(2, ProgressionManager.computeHighestUnlocked(completed))
        assertTrue(ProgressionManager.isLevelUnlocked(GameMode.MYSTERY, 1, completed))
        assertTrue(ProgressionManager.isLevelUnlocked(GameMode.MYSTERY, 2, completed))
        assertFalse(ProgressionManager.isLevelUnlocked(GameMode.MYSTERY, 3, completed))
    }

    @Test
    fun completingLevel2_unlocksUpToLevel3() {
        val completed = setOf(1, 2)
        assertEquals(3, ProgressionManager.computeHighestUnlocked(completed))
        assertTrue(ProgressionManager.isLevelUnlocked(GameMode.CHALLENGE, 3, completed))
        assertFalse(ProgressionManager.isLevelUnlocked(GameMode.CHALLENGE, 4, completed))
        assertFalse(ProgressionManager.isLevelUnlocked(GameMode.CHALLENGE, 10, completed))
    }

    @Test
    fun gapInCompletedLevels_preventsSkippingAhead() {
        // E.g. bogus/corrupt record for level 50 without completing 2..49
        val completed = setOf(1, 50)
        assertEquals(2, ProgressionManager.computeHighestUnlocked(completed))
        assertTrue(ProgressionManager.isLevelUnlocked(GameMode.CLASSIC, 2, completed))
        assertFalse(ProgressionManager.isLevelUnlocked(GameMode.CLASSIC, 50, completed))
    }

    @Test
    fun invalidAndFinalLevelBounds_handledSafely() {
        val completed = (1..1200).toSet()
        assertEquals(1200, ProgressionManager.computeHighestUnlocked(completed))
        assertFalse(ProgressionManager.isLevelUnlocked(GameMode.CLASSIC, 0, completed))
        assertFalse(ProgressionManager.isLevelUnlocked(GameMode.CLASSIC, -5, completed))
        assertFalse(ProgressionManager.isLevelUnlocked(GameMode.CLASSIC, 1201, completed))
        assertNull(ProgressionManager.nextLevelIdIfAvailable(GameMode.CLASSIC, 1200, completed))
    }
}
