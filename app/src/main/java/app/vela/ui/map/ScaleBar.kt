package app.vela.ui.map

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Text
import app.vela.ui.Units

/** Keep the scale legible over place labels without changing the measured span. */
@Composable
fun ScaleBar(
    metersPerPixel: Double,
    dark: Boolean,
    modifier: Modifier = Modifier,
) {
    if (metersPerPixel <= 0.0 || metersPerPixel.isNaN() || metersPerPixel.isInfinite()) return
    val imperial = Units.imperial.value
    // MapLibre's meters per pixel are per density-independent pixel, so the bar is sized in dp.
    // Sized in physical pixels its label was too large by the screen's density: a bar marked
    // 1000 ft covered 383 ft on a Pixel 4a.
    val (meters, label) = remember(metersPerPixel, imperial) {
        niceScale(metersPerPixel * MAX_BAR_DP, imperial)
    }
    val barDp = (meters / metersPerPixel).toFloat().dp
    val ink = if (dark) Color(0xFFE8EAED) else Color(0xFF3C4043)
    val backing = if (dark) Color(0xEB1C1C1E) else Color(0xEBFFFFFF)
    Row(
        modifier.background(backing, RoundedCornerShape(7.dp)).padding(horizontal = 6.dp, vertical = 3.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Canvas(Modifier.width(barDp).height(7.dp)) { drawScale(ink) }
        Text(label, color = ink, fontSize = 11.sp, lineHeight = 14.sp,
            fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}

/** End marks span the exact ground distance. The midpoint splits it into halves. */
private fun DrawScope.drawScale(ink: Color) {
    val stroke = 1.5.dp.toPx()
    val inset = stroke / 2
    drawLine(ink, Offset(inset, center.y), Offset(size.width - inset, center.y), stroke)
    for (x in listOf(inset, center.x, size.width - inset)) {
        val y = if (x == center.x) 2.dp.toPx() else inset
        drawLine(ink, Offset(x, y), Offset(x, size.height - y), stroke, StrokeCap.Round)
    }
}

/** The widest the bar may be, in dp. */
private const val MAX_BAR_DP = 96.0

private val METRIC = doubleArrayOf(
    1.0, 2.0, 5.0, 10.0, 20.0, 50.0, 100.0, 200.0, 500.0,
    1000.0, 2000.0, 5000.0, 10_000.0, 20_000.0, 50_000.0,
    100_000.0, 200_000.0, 500_000.0, 1_000_000.0, 2_000_000.0, 5_000_000.0,
)
private val FEET = doubleArrayOf(10.0, 20.0, 50.0, 100.0, 200.0, 500.0, 1000.0, 2000.0)
private val MILES = doubleArrayOf(1.0, 2.0, 5.0, 10.0, 20.0, 50.0, 100.0, 200.0, 500.0, 1000.0, 2000.0)

/** Largest round distance whose bar is no wider than [maxMeters]; returns (meters, label). */
private fun niceScale(maxMeters: Double, imperial: Boolean): Pair<Double, String> {
    if (imperial) {
        val maxFeet = maxMeters * 3.280839895
        if (maxFeet < 5280.0) {
            var pick = FEET[0]
            for (s in FEET) if (s <= maxFeet) pick = s
            return (pick / 3.280839895) to "${pick.toInt()} ft"
        }
        val maxMiles = maxFeet / 5280.0
        var pick = MILES[0]
        for (s in MILES) if (s <= maxMiles) pick = s
        return (pick * 1609.344) to "${pick.toInt()} mi"
    }
    var pick = METRIC[0]
    for (s in METRIC) if (s <= maxMeters) pick = s
    val label = if (pick < 1000.0) "${pick.toInt()} m" else "${(pick / 1000).toInt()} km"
    return pick to label
}
