package app.vela.ui.map

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BuildingElevationTest {
    @Test fun `roof and base rise together at the normal browse zoom`() {
        val roof = buildingElevation("render_height", car = false).toArray()
        val base = buildingElevation("render_min_height", car = false).toArray()
        assertEquals(14f, roof[3])
        assertEquals(0f, roof[4])
        assertEquals(15.5f, roof[5])
        val fraction = (roof[6] as Array<*>)[2] as Number
        assertTrue(fraction.toFloat() in 0.4f..0.8f)
        assertEquals(17f, roof[7])
        assertEquals(18.5f, roof[9])
        assertTrue(roof.contentDeepToString().contains("render_height"))
        assertEquals(roof.contentDeepToString().replace("render_height", "render_min_height"), base.contentDeepToString())
    }

    @Test fun `car snapshots retain the close zoom range`() {
        val roof = buildingElevation("render_height", car = true).toArray()
        assertEquals(17f, roof[3])
        assertEquals(19f, roof[5])
    }
}
