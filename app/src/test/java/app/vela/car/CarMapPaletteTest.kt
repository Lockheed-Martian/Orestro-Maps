package app.vela.car

import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.pow

class CarMapPaletteTest {
    @Test fun `speed road and time labels remain readable over black and white tiles`() {
        for (palette in listOf(CarMapPalette.DAY, CarMapPalette.NIGHT)) {
            for (tile in listOf(0, 255)) {
                val surface = luminance(palette.surface, tile)
                checkContrast(luminance(palette.ink), surface, 4.5)
                checkContrast(luminance(palette.secondary), surface, 4.5)
            }
        }
    }

    @Test fun `white route times result numbers and heading glyphs have enough contrast`() {
        checkContrast(1.0, luminance(rgb(CarMapPalette.ROUTE_BLUE)), 4.5)
        checkContrast(1.0, luminance(rgb(CarMapPalette.RED)), 4.5)
        checkContrast(1.0, luminance(CarMapPalette.HEADING_BLUE), 4.5)
        checkContrast(1.0, luminance(rgb(CarMapPalette.TURN_EDGE)), 4.5)
    }

    @Test fun `active route stands out on light and dark map backgrounds`() {
        val route = luminance(rgb(CarMapPalette.ROUTE_BLUE))
        checkContrast(route, luminance(CarMapRenderer.COVER_DAY), 3.0)
        checkContrast(route, luminance(CarMapRenderer.COVER_NIGHT), 3.0)
    }

    private fun rgb(hex: String) = 0xFF000000.toInt() or hex.removePrefix("#").toInt(16)

    private fun checkContrast(a: Double, b: Double, minimum: Double) {
        val ratio = (maxOf(a, b) + 0.05) / (minOf(a, b) + 0.05)
        assertTrue("Contrast $ratio is below $minimum", ratio >= minimum)
    }

    // Composite in sRGB, then linearize the result for relative luminance.
    private fun luminance(color: Int, tile: Int = 0): Double {
        val alpha = (color ushr 24) / 255.0
        fun channel(shift: Int): Double {
            val component = (color ushr shift) and 255
            val s = (component * alpha + tile * (1 - alpha)) / 255.0
            return if (s <= 0.04045) s / 12.92 else ((s + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * channel(16) + 0.7152 * channel(8) + 0.0722 * channel(0)
    }
}
