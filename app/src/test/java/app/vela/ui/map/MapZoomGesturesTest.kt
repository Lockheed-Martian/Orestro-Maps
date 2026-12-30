package app.vela.ui.map

import kotlin.math.exp
import org.junit.Assert.assertEquals
import org.junit.Test

class MapZoomGesturesTest {
    @Test fun `a coasting pan cannot undo the locate zoom or keep requesting frames`() {
        for (hz in listOf(60, 120)) {
            val panZoom = 10.0
            val locateZoom = 15.5
            val gain = 1.0 - exp(-1.0 / (hz * 0.22))
            var zoom = panZoom
            var pending = true
            repeat(hz * 2) { frame ->
                zoom += (locateZoom - zoom) * gain
                if (pending) {
                    val flinging = frame < hz / 2
                    val step = gestureZoomStep(zoomActive = false, flinging, panZoom - zoom)
                    zoom += step
                    pending = flinging || step != 0.0
                }
            }
            assertEquals("Locate at $hz Hz", locateZoom, zoom, 0.02)
            assertEquals("pan settled at $hz Hz", false, pending)
        }
    }

    @Test fun `the zoom gesture still eases fine pinches and applies fling motion in full`() {
        for (sign in listOf(1.0, -1.0)) {
            assertEquals(0.025 * sign, gestureZoomStep(true, false, 0.05 * sign), 1e-9)
            assertEquals(0.05 * sign, gestureZoomStep(true, true, 0.05 * sign), 1e-9)
            assertEquals(0.0, gestureZoomStep(true, false, 0.0001 * sign), 0.0)
        }
    }
}
