package app.vela.car

import androidx.car.app.model.Distance
import androidx.car.app.navigation.model.Maneuver as CarManeuver
import app.vela.core.model.LatLng
import app.vela.core.model.Maneuver
import app.vela.core.model.ManeuverType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Exercise the AndroidX turn card model supplied by ActiveNavCarScreen, without a head unit. */
class CarRoutingInfoTest {
    private val turn = Maneuver(ManeuverType.TURN_LEFT, "Turn left", LatLng(38.54, -121.74), 150.0, 20.0)
    private val following = turn.copy(type = ManeuverType.TURN_RIGHT, instruction = "Turn right")

    @Test fun `waiting for guidance clears any upcoming turn and its distance`() {
        val info = ManeuverMapper.routingInfo(null, following, 300.0, imperial = false)
        assertTrue(info.isLoading)
        assertNull(info.currentStep)
        assertNull(info.currentDistance)
        assertNull(info.nextStep)
    }

    @Test fun `a narrow display receives the following turn only on approach`() {
        fun card(meters: Double) = ManeuverMapper.routingInfo(
            turn, following, meters, imperial = false, narrow = true, laneShow = 800.0,
        )
        val far = card(1200.0)
        assertFalse(far.isLoading)
        assertEquals(CarManeuver.TYPE_TURN_NORMAL_LEFT, far.currentStep?.maneuver?.type)
        assertEquals(Distance.create(1.2, Distance.UNIT_KILOMETERS_P1), far.currentDistance)
        assertNull(far.nextStep)

        val near = card(200.0)
        assertEquals(CarManeuver.TYPE_TURN_NORMAL_LEFT, near.currentStep?.maneuver?.type)
        assertEquals(Distance.create(200.0, Distance.UNIT_METERS), near.currentDistance)
        assertEquals(CarManeuver.TYPE_TURN_NORMAL_RIGHT, near.nextStep?.maneuver?.type)
    }
}
