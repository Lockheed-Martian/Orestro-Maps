package app.vela.ui.place

import app.vela.ui.theme.atlasReflection
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.vela.R
import app.vela.core.model.Route
import app.vela.core.model.TollNote
import app.vela.core.model.TrafficGrade
import app.vela.ui.DemoClock
import app.vela.ui.SheetPalette
import app.vela.ui.clockTimeFormatter
import app.vela.ui.dpadHighlight
import app.vela.ui.formatDistance
import app.vela.ui.formatDuration
import app.vela.ui.icons.Sym
import app.vela.ui.theme.AtlasControls
import app.vela.ui.theme.isAppInDarkTheme
import java.time.Instant
import java.time.ZoneId
import kotlinx.coroutines.delay

@Composable
internal fun DirectionsHeader(
    onShare: () -> Unit,
    onClose: () -> Unit,
    onOptions: (() -> Unit)? = null,
) {
    val dark = isAppInDarkTheme()
    Row(
        Modifier.fillMaxWidth().padding(start = 19.dp, end = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            stringResource(R.string.place_directions),
            style = when {
                LocalDensity.current.fontScale > 1.2f -> MaterialTheme.typography.titleMedium
                androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp < 390 -> MaterialTheme.typography.headlineSmall
                else -> MaterialTheme.typography.headlineMedium
            },
            color = SheetPalette.ink(dark),
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(end = 8.dp).semantics { heading() },
        )
        if (onOptions != null) {
            // The two related tools share a capsule. Close remains a separate dismissal target.
            Box {
                Box(Modifier.matchParentSize().padding(vertical = 5.dp).background(AtlasControls.field(dark), CircleShape))
                Row {
                    RouteTool(Sym.Tune, stringResource(R.string.exp_chooser_options), dark, onOptions)
                    RouteTool(Sym.Share, stringResource(R.string.place_share), dark, onShare)
                }
            }
            Spacer(Modifier.width(3.dp))
        } else {
            RoundAction(Sym.Share, stringResource(R.string.place_share), dark, onClick = onShare)
        }
        RoundAction(Sym.Close, stringResource(R.string.place_close_directions), dark, onClick = onClose)
    }
}

@Composable
private fun RouteTool(icon: ImageVector, label: String, dark: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.size(48.dp).dpadHighlight(CircleShape).clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, label, Modifier.size(21.dp), tint = SheetPalette.ink(dark))
    }
}

/** An action or choice in an inset toolbar. The inset keeps a 48dp touch target. */
@Composable
internal fun RoutePill(
    label: String,
    icon: ImageVector? = null,
    selected: Boolean? = null,
    onClick: () -> Unit,
) {
    val dark = isAppInDarkTheme()
    val color = if (selected == true) Color.White else MaterialTheme.colorScheme.primary
    val interaction = if (selected == null) Modifier.clickable(role = Role.Button, onClick = onClick)
    else Modifier.selectable(selected = selected, role = Role.Button, onClick = onClick)
    Row(
        Modifier.heightIn(min = 48.dp).clip(CircleShape).dpadHighlight(CircleShape)
            .then(interaction).padding(vertical = 5.dp)
            .background(if (selected == true) AtlasControls.direction else AtlasControls.field(dark), CircleShape).atlasReflection(CircleShape)
            .heightIn(min = 38.dp).padding(horizontal = 13.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        val symbol = if (selected == true) Sym.Check else icon
        if (symbol != null) Icon(symbol, null, Modifier.size(17.dp), tint = color)
        Text(label, color = color, style = MaterialTheme.typography.titleSmall)
    }
}

@Composable
internal fun RouteGo(duration: String, distance: String, via: String?, onClick: () -> Unit) {
    val go = stringResource(R.string.place_start)
    val label = listOfNotNull(go, duration, distance, via).filter { it.isNotBlank() }.joinToString(", ")
    // One compact, high-contrast target alongside the time. Allow longer translations to wrap.
    val shape = RoundedCornerShape(16.dp)
    Box(
        Modifier.widthIn(min = 62.dp, max = 128.dp).heightIn(min = 58.dp)
            .clip(shape).background(AtlasControls.go).atlasReflection(shape)
            .dpadHighlight(shape).semantics { contentDescription = label }
            .clickable(role = Role.Button, onClick = onClick).padding(horizontal = 12.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(go, style = if (go.length <= 3) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold, color = Color.White, textAlign = TextAlign.Center)
    }
}

/** The list and single-route summary draw from the same model. Tapping the route
 *  previews it on the map. Its separate Go button starts that exact route. */
@Composable
internal fun AtlasRouteChoices(
    routes: List<Route>,
    active: Route?,
    cameras: List<Int>,
    showAll: Boolean,
    start: RouteStarter,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (routes.isEmpty()) return
    val dark = isAppInDarkTheme()
    val ink = SheetPalette.ink(dark)
    val dim = SheetPalette.dim(dark)
    val fastest = routes.indices.minBy { routes[it].durationInTrafficSeconds ?: routes[it].durationSeconds }
    val fastestTime = routes[fastest].durationInTrafficSeconds ?: routes[fastest].durationSeconds
    val cameraCounts = cameras.takeIf { it.size == routes.size }
    val fewest = cameraCounts?.takeIf { it.distinct().size > 1 }?.let { c -> c.indices.minBy { c[it] } }
    val current = routes.indexOfFirst { it === active }.coerceAtLeast(0)
    val choosing = showAll && routes.size > 1
    // All alternatives use one clock. A scheduled trip has a separate predicted
    // window in DepartTimeChooser, so don't show a "leave now" ETA for it.
    val now by produceState(initialValue = DemoClock.nowSec()) {
        while (true) {
            delay(30_000L)
            value = DemoClock.nowSec()
        }
    }
    val clock = clockTimeFormatter()
    Column(modifier.fillMaxWidth().then(if (choosing) Modifier.selectableGroup() else Modifier)) {
        routes.forEachIndexed { i, route ->
            val selected = current == i
            if (!choosing && !selected) return@forEachIndexed
            key(i) {
                val seconds = route.durationInTrafficSeconds ?: route.durationSeconds
                val duration = formatDuration(seconds)
                val distance = formatDistance(route.distanceMeters)
                val arrival = if (DepartPick.timed.value == null) stringResource(
                    R.string.place_arrive_approx,
                    Instant.ofEpochSecond(now + seconds.toLong()).atZone(ZoneId.systemDefault()).format(clock),
                ) else null
                val via = route.summary?.takeIf { it.isNotBlank() }?.let { stringResource(R.string.exp_chooser_via, it) }
                val price = key(System.identityHashCode(route.polyline)) { routeTollText(route) }
                val toll = price ?: route.tolls?.let {
                    stringResource(if (it == TollNote.NO_TOLLS) R.string.route_no_tolls else R.string.route_may_have_tolls)
                }
                val difference = if (routes.size == 1) null else when (routeTimeWord(i == fastest, seconds, fastestTime)) {
                    RouteTimeWord.FASTEST -> stringResource(R.string.place_fastest)
                    RouteTimeWord.SAME -> stringResource(R.string.exp_chooser_alts_same)
                    RouteTimeWord.SLOWER -> stringResource(R.string.exp_chooser_slower, formatDuration(seconds - fastestTime))
                }
                val traffic = when {
                    route.offline -> stringResource(R.string.place_route_offline)
                    !route.hasLiveTraffic -> null
                    else -> stringResource(when (route.trafficGrade) {
                        TrafficGrade.HEAVY -> R.string.place_traffic_heavy
                        TrafficGrade.MODERATE -> R.string.place_traffic_moderate
                        TrafficGrade.LIGHT -> R.string.place_traffic_light
                        null -> R.string.place_live_traffic
                    })
                }
                val count = cameras.getOrElse(i) { 0 }
                val avoided = (cameraCounts?.get(fastest) ?: 0) - count
                val shape = RoundedCornerShape(20.dp)
                if (choosing && i != 0) Spacer(Modifier.size(8.dp))
                val preview = if (choosing) Modifier.dpadHighlight(shape)
                    .selectable(selected, role = Role.RadioButton) { onSelect(i) } else Modifier
                val fill = when {
                    choosing && selected -> AtlasControls.secondary(dark)
                    dark -> MaterialTheme.colorScheme.surfaceContainerHigh
                    else -> Color.White
                }
                Column(Modifier.fillMaxWidth().clip(shape).background(fill)
                    .then(preview).padding(horizontal = 14.dp, vertical = 12.dp)) {
                    route.savedName?.let { SavedRouteChip(it, Modifier.padding(bottom = 5.dp)) }
                    val summary: @Composable () -> Unit = {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (choosing && selected) {
                                    Icon(Sym.CheckCircle, null, Modifier.size(19.dp), tint = MaterialTheme.colorScheme.primary)
                                    Spacer(Modifier.width(6.dp))
                                }
                                Text(duration, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold,
                                    color = trafficEtaColor(route, dark) ?: ink)
                            }
                            Text(listOfNotNull(arrival, distance).joinToString(" · "),
                                color = dim, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    val go: @Composable () -> Unit = {
                        RouteGo(duration, distance, via) {
                            if (!selected) onSelect(i)
                            start.forRoute(route, price)
                        }
                    }
                    // Keep the time and button intact for large fonts and very narrow windows.
                    BoxWithConstraints(Modifier.fillMaxWidth()) {
                        if (maxWidth < 200.dp * LocalDensity.current.fontScale) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) { summary(); go() }
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Box(Modifier.weight(1f)) { summary() }
                                go()
                            }
                        }
                    }
                    val notes = listOfNotNull(difference, via, toll, traffic)
                    if (notes.isNotEmpty()) Text(
                        notes.joinToString(" · "), style = MaterialTheme.typography.bodySmall, color = dim,
                        modifier = Modifier.padding(top = 3.dp),
                    )
                    if (count > 0) Text(
                        pluralStringResource(R.plurals.dir_cameras_on_route, count, count),
                        style = MaterialTheme.typography.bodySmall, color = SheetPalette.statusAmber(dark),
                    )
                    val benefits = listOfNotNull(
                        if (avoided > 0) pluralStringResource(R.plurals.dir_cameras_avoided, avoided, avoided) else null,
                        if (i == fewest) stringResource(R.string.exp_chooser_fewest_cams) else null,
                    )
                    if (benefits.isNotEmpty()) Text(
                        benefits.joinToString(" · "), style = MaterialTheme.typography.bodySmall,
                        color = SheetPalette.statusGreen(dark),
                    )
                }
            }
        }
    }
}
