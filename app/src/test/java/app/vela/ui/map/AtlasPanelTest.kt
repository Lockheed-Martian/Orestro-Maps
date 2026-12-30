package app.vela.ui.map

import app.vela.ui.place.actionRowSizes
import app.vela.ui.place.placeSheetHeights
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AtlasPanelTest {
    private val actionGap = 8

    @Test fun unfoldedPanelUsesHalfTheWindowAndLeavesRoomForMapControls() {
        assertEquals(420f, mapPanelWidthDp(840, 700), .01f)
        assertEquals(350f, mapPanelWidthDp(700, 840), .01f)
        assertEquals(480f, mapPanelWidthDp(1280, 800), .01f)
        assertEquals(367.08f, mapPanelWidthDp(874, 402), .01f)
    }

    @Test fun placeButtonsHaveBalancedRowsAtPhoneAndLargeTextWidths() {
        assertEquals(listOf(4, 3), actionRowSizes(7, 346, 76, actionGap))
        assertEquals(listOf(3, 3), actionRowSizes(6, 346, 76, actionGap))
        assertEquals(listOf(3, 2, 2), actionRowSizes(7, 346, 106, actionGap))
        assertEquals(listOf(2, 2, 2), actionRowSizes(6, 252, 106, actionGap))
    }

    @Test fun fourColumnsRequireRoomForAllThreeGaps() {
        // Four 76dp actions fit at 328dp. One pixel less at mdpi must trigger a third row.
        assertEquals(listOf(4, 3), actionRowSizes(7, 328, 76, actionGap))
        assertEquals(listOf(3, 2, 2), actionRowSizes(7, 327, 76, actionGap))
        assertEquals(listOf(4, 3), actionRowSizes(7, 327, 76, gap = 6))
    }

    @Test fun twoColumnsFitTheLastRowAndGrowWhenMoreActionsLoad() {
        val rows = actionRowSizes(7, 346, 122, actionGap)
        assertEquals(listOf(2, 2, 2, 1), rows)
        val rowHeight = 70f
        val grid = 14f + rows.size * rowHeight + rows.lastIndex * actionGap
        val header = 108f
        val details = 86f
        val height = placeSheetHeights(750f, false, false, header + grid, details)
        assertTrue(height.minimized >= 36f + header + grid + 20f)
        assertEquals(height.minimized + details, height.peek, .01f)
        assertTrue(height.peek < height.expanded)
        val initial = placeSheetHeights(750f, false, false, header + grid - rowHeight - actionGap, details)
        assertEquals(rowHeight + actionGap, height.peek - initial.peek, .01f)
    }

    @Test fun placePeekAvoidsCuttingThroughPhotosAndTabs() {
        // At 840dp the ordinary 56% stop is 470.4dp. The strip is 132dp and the tabs are 62dp.
        fun peek(before: Float) = placeSheetHeights(840f, false, false, before - 76f, 20f,
            gallery = 132f, tabs = 62f).peek
        assertEquals(420f, peek(420f), .01f) // above photos
        assertEquals(512f, peek(380f), .01f) // after photos
        assertEquals(452f, peek(320f), .01f) // above tabs
        assertEquals(474f, peek(280f), .01f) // after tabs
        assertEquals(470.4f, peek(230f), .01f) // overview content can scroll
        val short = placeSheetHeights(300f, false, false, 100f, 20f, gallery = 132f, tabs = 62f)
        assertTrue(short.peek <= 240f)
    }

    @Test fun shortAndWideWindowsKeepTheMapAccessible() {
        for (available in listOf(216f, 340f, 690f)) for (sidebar in listOf(false, true)) {
            val height = placeSheetHeights(available, sidebar, false, 416f, 108f)
            assertTrue(height.minimized < height.peek)
            assertTrue(height.peek <= height.expanded)
            assertEquals(if (sidebar) available else available - 60f, height.expanded, .01f)
        }
    }

    @Test fun parkingHasOneStopThatAlsoFitsWrappedActions() {
        val height = placeSheetHeights(700f, false, true, 320f, 63f)
        assertEquals(height.peek, height.minimized, .01f)
        assertEquals(height.peek, height.expanded, .01f)
        assertTrue(height.peek >= 36f + 320f + 63f + 20f)
    }

    @Test fun rowsFitAndRetainEveryAction() {
        for (width in 168..480 step 8) for (minimum in listOf(76, 106, 152)) for (count in 0..9) {
            val rows = actionRowSizes(count, width, minimum, actionGap)
            assertEquals(count, rows.sum())
            assertTrue(rows.all { it in 1..4 && it * minimum + (it - 1) * actionGap <= width })
        }
    }
}
