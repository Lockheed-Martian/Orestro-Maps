package app.vela.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import app.vela.ui.SheetPalette
import org.junit.Assert.assertTrue
import org.junit.Test

class AtlasContrastTest {
    private fun checkInk(ink: Color, background: Color) {
        val a = ink.luminance()
        val b = background.luminance()
        val ratio = (maxOf(a, b) + .05f) / (minOf(a, b) + .05f)
        assertTrue("$ink on $background is only $ratio:1", ratio >= 4.5f)
    }

    @Test fun continuousCameraMotionNeverPostponesGlass() {
        val clock = GlassFrameClock()
        assertTrue(clock.request(1000) == 1000L)
        clock.begin(1000, true)
        assertTrue(!clock.finish())
        assertTrue(clock.request(1008) == 1033L)
        for (time in 1009L..1032L) assertTrue(clock.request(time) == null)
        clock.begin(1033, true)
        assertTrue(!clock.finish())
        assertTrue(clock.request(1069) == 1069L)
    }

    @Test fun coalesceWhileBusyAndKeepTheFinalMapFrame() {
        val clock = GlassFrameClock()
        assertTrue(clock.request(1000) == 1000L)
        clock.begin(1000, true)
        for (time in 1001L..1059L) assertTrue(clock.request(time) == null)
        assertTrue(clock.finish())
        assertTrue(clock.request(1060) == 1060L)
        clock.begin(1060, true)
        assertTrue(!clock.finish())
    }

    @Test fun hiddenSurfaceDoesNotBlockNextVisibleFrame() {
        val clock = GlassFrameClock()
        assertTrue(clock.request(1000) == 1000L)
        clock.begin(1000, false)
        assertTrue(clock.request(1005) == 1005L)
    }

    @Test fun edgeLightRespondsToMapColorAndBrightnessInBothThemes() {
        for (dark in listOf(false, true)) {
            val water = glassLight(Color(0xFF208BFF), dark)
            val land = glassLight(Color(0xFFFFB240), dark)
            assertTrue(water.blue > water.red && land.red > land.blue)
            assertTrue(glassLight(Color.White, dark).alpha > glassLight(Color.Black, dark).alpha)
        }
        assertTrue(glassLight(Color.Black, true).alpha < glassLight(Color.Black, false).alpha)
    }

    @Test fun actionLabels() {
        checkInk(Color.White, AtlasControls.direction)
        checkInk(Color.White, AtlasControls.go)
        checkInk(Color.White, AtlasControls.end)
        // The brightest possible Street View photo is white, even before the tile loads.
        checkInk(Color.White, AtlasControls.previewScrim.compositeOver(Color.White))
        for (dark in listOf(false, true)) {
            checkInk(AtlasControls.onSecondary(dark), AtlasControls.secondary(dark))
            checkInk(SheetPalette.ink(dark), AtlasControls.field(dark))
            checkInk(SheetPalette.dim(dark), AtlasControls.field(dark))
            checkInk(if (dark) AtlasBlueNight else AtlasBlue, AtlasControls.field(dark))
        }
    }

    @Test fun guidancePanelAndSecondaryInstructions() {
        for (dark in listOf(false, true)) {
            val panel = AtlasControls.turnPanel(dark)
            checkInk(Color.White, panel)
            checkInk(Color.White.copy(alpha = .8f).compositeOver(panel), panel)
        }
    }

    @Test fun glassLabelsAtWorstMapBrightness() {
        // Lighten and Darken set a lower or upper bound per channel before the blur.
        // The limit gray is therefore the least favorable tile for each theme.
        for (dark in listOf(false, true)) {
            val surface = if (dark) Color(0xFF1C1C1E) else SheetPalette.Light
            for (panel in listOf(false, true)) {
                val glass = surface.copy(alpha = AtlasControls.tint(dark, panel))
                    .compositeOver(AtlasControls.mapLimit)
                checkInk(SheetPalette.ink(dark), glass)
                checkInk(SheetPalette.dim(dark), glass)
                checkInk(if (dark) AtlasBlueNight else AtlasBlue, glass)
                checkInk(SheetPalette.statusGreen(dark), glass)
                checkInk(SheetPalette.statusAmber(dark), glass)
                checkInk(SheetPalette.statusRed(dark), glass)
            }
        }
    }
}
