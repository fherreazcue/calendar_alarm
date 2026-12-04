package calendar.alarm

import calendar.alarm.ui.components.hexToRgb
import calendar.alarm.ui.components.presetColors
import calendar.alarm.ui.components.rgbToHex
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ColorPickerLogicTest {
    @Test fun hexRoundTrip() {
        assertEquals(Triple(0xEE, 0xFF, 0xFF), hexToRgb("#EEFFFF"))
        assertEquals("#EEFFFF", rgbToHex(0xEE, 0xFF, 0xFF))
        val (r, g, b) = hexToRgb("#c21460")
        assertEquals("#C21460", rgbToHex(r, g, b))
    }

    @Test fun argbIgnoresAlpha() {
        assertEquals(Triple(0xAA, 0xCC, 0xEE), hexToRgb("#11aaccee"))
    }

    @Test fun valuesAreClamped() {
        assertEquals("#FF0000", rgbToHex(300, -5, 0))
    }

    @Test fun presetsAreOpaqueAndUnique() {
        assertEquals(21, presetColors.size)
        assertTrue(presetColors.all { Regex("^#[0-9A-Fa-f]{6}$").matches(it) })
        assertEquals(presetColors.size, presetColors.map { it.uppercase() }.distinct().size)
    }
}
