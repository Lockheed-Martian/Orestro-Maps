package app.vela.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class TrafficTilesTest {
    @Test fun `traffic keeps native detail at street zoom and uses the calibrated tile URL`() {
        val template = "https://example.org/traffic/{z}/{x}/{y}.png"
        val source = trafficTileSet(template)
        assertEquals(template, source.tiles.single())
        // Check the actual TileJSON passed to MapLibre, including the lowercase key.
        assertEquals(22f, source.toValueObject()["maxzoom"])
    }
}
