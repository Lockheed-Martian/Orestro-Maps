package app.vela.ui.place

import org.junit.Assert.assertEquals
import org.junit.Test

class PlaceTabTransitionTest {
    // The trailing gap is included in each edge, including the last one.
    private val edges = intArrayOf(0, 102, 264, 356)

    @Test fun `the pill moves and widens between labels of unequal lengths`() {
        assertEquals(51, placeTabEdge(edges, .5f))
        assertEquals(181, placeTabEdge(edges, 1.5f) - 2)
        assertEquals(102, placeTabEdge(edges, 1f))
        assertEquals(262, placeTabEdge(edges, 2f) - 2)
    }

    @Test fun `a shrinking tab list keeps the highlight inside its new bounds`() {
        assertEquals(0, placeTabEdge(edges, -.2f))
        assertEquals(354, placeTabEdge(edges, 4f) - 2)
    }
}
