package com.colourmaster.shahid.free

import com.colourmaster.shahid.free.core.common.ColorUtils
import com.colourmaster.shahid.free.features.customization.PredefinedThemes
import com.colourmaster.shahid.free.features.customization.ThemeValidation
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeAndColorValidationTest {

    @Test
    fun predefinedThemesContainAtLeast12DistinctThemes() {
        assertTrue(PredefinedThemes.all.size >= 12)
        val ids = PredefinedThemes.all.map { it.id }.toSet()
        assertEquals(PredefinedThemes.all.size, ids.size)
        PredefinedThemes.all.forEach { theme ->
            assertTrue(theme.ballColors.size >= 12)
        }
    }

    @Test
    fun hexAndRgbValidationHandlesInvalidAndValidInputs() {
        assertEquals(0xFFFF4D6DL, ColorUtils.parseHexColor("#FF4D6D"))
        assertEquals(0x80FF4D6DL, ColorUtils.parseHexColor("80FF4D6D"))
        assertNull(ColorUtils.parseHexColor("#ZZZZZZ"))
        assertNull(ColorUtils.parseHexColor("123"))

        val rgb = ColorUtils.toRgbTriple(0xFF123456L)
        assertEquals(Triple(0x12, 0x34, 0x56), rgb)
    }

    @Test
    fun themeJsonExportAndImportRoundtripValidatesCorrectly() {
        val sample = PredefinedThemes.all.first()
        val jsonStr = Json.encodeToString(sample)
        val parsed = ThemeValidation.validateAndParseJson(jsonStr)
        assertTrue(parsed.isSuccess)
        assertNotNull(parsed.getOrNull())
        assertEquals(sample.name, parsed.getOrNull()?.name)

        val invalid = ThemeValidation.validateAndParseJson("{bad json}")
        assertTrue(invalid.isFailure)
    }
}
