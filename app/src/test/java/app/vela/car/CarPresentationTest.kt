package app.vela.car

import androidx.car.app.model.Action
import androidx.car.app.model.ActionStrip
import androidx.car.app.model.CarColor
import androidx.car.app.model.CarIcon
import androidx.car.app.navigation.model.NavigationTemplate
import androidx.car.app.navigation.model.PlaceListNavigationTemplate
import app.vela.car.screen.primaryBlue
import app.vela.car.screen.routeDetail
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CarPresentationTest {
    @Test fun `route alternatives name the road without repeating the destination`() {
        assertEquals("Spur Road", routeDetail("Spur Road", "20 Birch St", "Cafe"))
        assertEquals("20 Birch St", routeDetail(" CAFE ", " 20 Birch St ", "Cafe"))
        assertNull(routeDetail("  ", "Cafe", "Cafe"))
        assertNull(routeDetail(null, null, "Cafe"))
    }

    @Test fun `search stays within the host action budget on old and new cars`() {
        for (apiLevel in listOf(1, 3, 4, 8)) {
            val search = Action.Builder().setTitle("Search").setIcon(CarIcon.ALERT)
                .primaryBlue(apiLevel).setOnClickListener {}.build()
            assertEquals(if (apiLevel >= 4) Action.FLAG_PRIMARY else 0, search.flags)
            assertEquals(if (apiLevel >= 4) CarColor.BLUE else CarColor.DEFAULT, search.backgroundColor)
            val strip = ActionStrip.Builder().addAction(search).apply {
                repeat(3) { addAction(Action.Builder().setIcon(CarIcon.ALERT).setOnClickListener {}.build()) }
            }.build()
            NavigationTemplate.Builder().setActionStrip(strip).build()
            PlaceListNavigationTemplate.Builder().setActionStrip(strip).setLoading(true).build()
        }
    }
}
