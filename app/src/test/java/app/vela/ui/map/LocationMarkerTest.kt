package app.vela.ui.map

import org.junit.Assert.assertEquals
import org.junit.Test

class LocationMarkerTest {
    @Test fun stationaryNavigationOverlayReplacesTheDotEvenWithoutCourse() {
        assertEquals(LocationMarker.HIDDEN, locationMarker(navigating = true, hasFix = true, hasBearing = false, stale = false, overlay = true))
    }

    @Test fun overlayKeepsBothMapLayersHiddenAcrossFixAndStyleChanges() {
        for (hasFix in listOf(true, false)) for (bearing in listOf(true, false)) for (stale in listOf(true, false)) {
            assertEquals(LocationMarker.HIDDEN, locationMarker(true, hasFix, bearing, stale, overlay = true))
        }
    }

    @Test fun returningControlToTheMapRestoresOneAppropriateMarker() {
        assertEquals(LocationMarker.ARROW, locationMarker(true, true, true, false, overlay = false))
        assertEquals(LocationMarker.DOT, locationMarker(true, true, false, false, overlay = false))
        assertEquals(LocationMarker.STALE_DOT, locationMarker(true, true, true, true, overlay = false))
        assertEquals(LocationMarker.HIDDEN, locationMarker(true, false, true, false, overlay = false))
    }

    @Test fun browsingAndPausedDrivesUseTheDotWithAnOptionalHeadingBeam() {
        assertEquals(LocationMarker.DOT, locationMarker(false, true, false, false, overlay = false))
        assertEquals(LocationMarker.DOT_WITH_BEAM, locationMarker(false, true, true, false, overlay = false))
        assertEquals(LocationMarker.STALE_DOT, locationMarker(false, true, true, true, overlay = false))
        assertEquals(LocationMarker.HIDDEN, locationMarker(false, false, false, false, overlay = false))
    }
}
