package app.vela.ui.place

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import org.junit.Assert.assertEquals
import org.junit.Test

class PlaceTabTransitionTest {
    // The trailing gap is included in each edge, including the last one.
    private val edges = intArrayOf(0, 102, 264, 356)

    @Test fun `the scroll viewport leaves the entire measured tab strip clear across the card`() {
        val size = Size(1040f, 1828f)
        for (measuredPx in listOf(150, 204)) {
            val viewport = PlaceBodyViewport(measuredPx)
            val bounds = viewport.createOutline(size, LayoutDirection.Ltr, Density(2.5f)).rect
            assertEquals(Rect(0f, measuredPx.toFloat(), size.width, size.height), bounds)
        }
    }

    @Test fun `a collapsing card never inverts the clip or exposes content behind the tabs`() {
        val viewport = PlaceBodyViewport(150)
        val bounds = viewport.createOutline(Size(800f, 92f), LayoutDirection.Rtl, Density(2f)).rect
        assertEquals(Rect(0f, 92f, 800f, 92f), bounds)
    }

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
