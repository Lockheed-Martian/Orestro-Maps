package app.vela.ui.theme

import android.animation.ValueAnimator
import android.app.ActivityManager
import android.app.UiModeManager
import android.database.ContentObserver
import android.graphics.Bitmap
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.os.SystemClock
import android.provider.Settings
import android.view.PixelCopy
import android.view.SurfaceView
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.round
import androidx.core.view.descendants
import kotlin.math.roundToInt
import org.maplibre.android.maps.MapView

// Throttle from the start of a copy, never from the most recent camera movement.
// One outstanding request serves all panels. A burst during a copy needs just one follow-up.
internal class GlassFrameClock {
    private var nextAt = 0L
    private var scheduled = false
    private var copying = false
    private var pending = false

    fun request(now: Long): Long? {
        if (scheduled) return null
        if (copying) {
            pending = true
            return null
        }
        scheduled = true
        return maxOf(now, nextAt)
    }

    fun begin(now: Long, visible: Boolean) {
        scheduled = false
        if (!visible) return
        copying = true
        nextAt = now + 33L // About 30 updates per second, even on 120 Hz displays.
    }

    fun finish(): Boolean {
        copying = false
        val again = pending
        pending = false
        return again
    }
}

private const val HIGH_CONTRAST = "high_text_contrast_enabled"

@Composable
internal fun rememberAtlasContrast(): Boolean {
    val resolver = LocalContext.current.contentResolver
    fun enabled() = Settings.Secure.getInt(resolver, HIGH_CONTRAST, 0) == 1
    var high by remember(resolver) { mutableStateOf(enabled()) }
    DisposableEffect(resolver) {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) { high = enabled() }
        }
        resolver.registerContentObserver(Settings.Secure.getUriFor(HIGH_CONTRAST), false, observer)
        onDispose { resolver.unregisterContentObserver(observer) }
    }
    return (Build.VERSION.SDK_INT >= 34 && platformContrast()) || high
}

@RequiresApi(34)
@Composable
private fun platformContrast(): Boolean {
    val context = LocalContext.current
    val manager = remember(context) { context.getSystemService(UiModeManager::class.java) }
    var high by remember(manager) { mutableStateOf((manager?.contrast ?: 0f) > 0f) }
    DisposableEffect(manager) {
        val listener = UiModeManager.ContrastChangeListener { high = it > 0f }
        manager?.addContrastChangeListener(context.mainExecutor, listener)
        onDispose { manager?.removeContrastChangeListener(listener) }
    }
    return high
}

/** Keep the ambient and cast shadows soft even over light roads. */
internal fun Modifier.atlasPanelShadow(shape: Shape) = shadow(
    elevation = 9.dp, shape = shape, clip = true,
    ambientColor = Color(0x48112035), spotColor = Color(0x55101B2D),
)

/** The card owns its shape and content. Only the map bitmap underneath is blurred. */
@Composable
internal fun AtlasGlassCard(
    modifier: Modifier,
    shape: Shape,
    contentColor: Color,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(modifier.atlasPanelShadow(shape), propagateMinConstraints = true) {
        AtlasGlass(Modifier.matchParentSize(), shape, panel = true) {}
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            Column(content = content)
        }
    }
}

// A single low-resolution map readback feeds the blur and the light on every edge.
// Its state is read only while drawing, never when composing the screen or measuring a sheet.
private val LocalMapFrame = staticCompositionLocalOf<State<MapFrame?>?> { null }

private class MapFrame(val bitmap: Bitmap, val x: Int, val y: Int, width: Int, height: Int) {
    val image = bitmap.asImageBitmap()
    val scaleX = bitmap.width.toFloat() / width
    val scaleY = bitmap.height.toFloat() / height
    fun xAt(left: Int) = ((left - x) * scaleX).roundToInt().coerceIn(0, bitmap.width - 1)
    fun yAt(top: Int) = ((top - y) * scaleY).roundToInt().coerceIn(0, bitmap.height - 1)
}

@Composable
internal fun AtlasGlassHost(content: @Composable BoxScope.() -> Unit) {
    val context = LocalContext.current
    val view = LocalView.current
    val solid = Build.VERSION.SDK_INT < 31 || !view.isHardwareAccelerated ||
        LocalAtlasHighContrast.current || isAppInAmoled() || !ValueAnimator.areAnimatorsEnabled() ||
        context.getSystemService(PowerManager::class.java)?.isPowerSaveMode == true ||
        context.getSystemService(ActivityManager::class.java)?.isLowRamDevice == true
    val frame = remember(view, solid) { mutableStateOf<MapFrame?>(null) }
    if (!solid) {
        var source by remember(view) { mutableStateOf<Pair<MapView, SurfaceView>?>(null) }
        DisposableEffect(view) {
            val root = view.rootView as? ViewGroup
            val layout = ViewTreeObserver.OnGlobalLayoutListener {
                if (source?.second?.isAttachedToWindow != true) {
                    val map = root?.descendants?.filterIsInstance<MapView>()?.firstOrNull { it.isShown }
                    val surface = map?.descendants?.filterIsInstance<SurfaceView>()?.firstOrNull()
                    source = if (surface != null) map to surface else null
                }
            }
            layout.onGlobalLayout()
            view.viewTreeObserver.addOnGlobalLayoutListener(layout)
            onDispose {
                if (view.viewTreeObserver.isAlive) view.viewTreeObserver.removeOnGlobalLayoutListener(layout)
            }
        }
        val spacing = with(LocalDensity.current) { 2.5.dp.toPx() }
        source?.let { (map, surface) ->
            DisposableEffect(map, surface, spacing) {
                val handler = Handler(Looper.getMainLooper())
                val origin = IntArray(2)
                var active = true
                val clock = GlassFrameClock()
                lateinit var sample: Runnable
                fun request() {
                    if (!active) return
                    val at = clock.request(SystemClock.uptimeMillis()) ?: return
                    handler.postAtTime(sample, at)
                }
                sample = Runnable {
                    val w = surface.width
                    val h = surface.height
                    val visible = active && w > 0 && h > 0 && surface.isShown &&
                        view.windowVisibility == View.VISIBLE && surface.holder.surface.isValid
                    clock.begin(SystemClock.uptimeMillis(), visible)
                    if (!visible) return@Runnable
                    surface.getLocationInWindow(origin)
                    val tile = Bitmap.createBitmap(
                        (w / spacing).roundToInt().coerceIn(1, 512),
                        (h / spacing).roundToInt().coerceIn(1, 512),
                        Bitmap.Config.ARGB_8888,
                    )
                    try {
                        PixelCopy.request(surface, tile, { status ->
                            if (active && status == PixelCopy.SUCCESS && w == surface.width && h == surface.height) {
                                frame.value = MapFrame(tile, origin[0], origin[1], w, h)
                            } else tile.recycle()
                            // A final frame can arrive while the GPU is still copying the previous one.
                            if (clock.finish()) request()
                        }, handler)
                    } catch (_: IllegalArgumentException) {
                        tile.recycle()
                        if (clock.finish()) request()
                    }
                }
                val listener = MapView.OnDidFinishRenderingFrameListener { _, _, _ -> request() }
                map.addOnDidFinishRenderingFrameListener(listener)
                request()
                onDispose {
                    active = false
                    handler.removeCallbacks(sample)
                    map.removeOnDidFinishRenderingFrameListener(listener)
                    frame.value = null
                }
            }
        }
    }
    CompositionLocalProvider(LocalMapFrame provides if (solid) null else frame) {
        Box(Modifier.fillMaxSize(), content = content)
    }
}

/** Tint the reflected light with the nearby map while preserving the control's own fill. */
internal fun glassLight(ambient: Color, dark: Boolean): Color {
    val brightness = (ambient.red + 2f * ambient.green + ambient.blue) / 4f
    val white = if (dark) .54f else .68f
    val intensity = if (dark) .29f + .44f * brightness else .64f + .36f * brightness
    return lerp(ambient, Color.White, white).copy(alpha = intensity)
}

@Composable
private fun rememberWindowOrigin() = remember { mutableStateOf(IntOffset.Zero) }

@Composable
internal fun Modifier.atlasReflection(shape: Shape): Modifier {
    val source = LocalMapFrame.current ?: return this
    val dark = isAppInDarkTheme()
    val origin = rememberWindowOrigin()
    return onGloballyPositioned { origin.value = it.positionInWindow().round() }
        .reflectedEdge(shape, source, origin, dark, outer = false)
}

private fun Modifier.reflectedEdge(
    shape: Shape,
    source: State<MapFrame?>?,
    origin: State<IntOffset>,
    dark: Boolean,
    outer: Boolean,
): Modifier {
    if (source == null) return this
    return drawWithCache {
        val map = source.value
        val w = size.width
        val h = size.height
        val width = (if (outer) 1.dp else .65.dp).toPx()
        if (map == null || w <= width || h <= width) return@drawWithCache onDrawWithContent { drawContent() }
        val location = origin.value
        // Average a small patch along the rim to soften changes as thin road labels pass by.
        fun light(dx: Float, dy: Float): Color {
            val x = map.xAt(location.x + dx.roundToInt())
            val y = map.yAt(location.y + dy.roundToInt())
            val right = (x + 1).coerceAtMost(map.bitmap.width - 1)
            val bottom = (y + 1).coerceAtMost(map.bitmap.height - 1)
            fun row(yy: Int) = lerp(Color(map.bitmap.getPixel(x, yy)), Color(map.bitmap.getPixel(right, yy)), .5f)
            val light = glassLight(lerp(row(y), row(bottom), .5f), dark)
            return if (outer) light else light.copy(alpha = light.alpha * .68f)
        }
        val dx = minOf(w * .17f, 24.dp.toPx())
        val dy = minOf(h * .15f, 10.dp.toPx())
        val start = light(dx, dy)
        val end = light(w - dx, h - dy)
        val shift = (start.alpha - end.alpha) * .19f
        // Normalize the incident light to the shape so a wide capsule has the same corner
        // highlights as a circle, with no continuous white line down either side.
        val d = 2 * w * h / (w * w + h * h)
        val brush = Brush.linearGradient(
            0f to start, .15f to start.copy(alpha = start.alpha * .65f),
            (.37f + shift) to Color.Transparent, (.52f + shift) to Color.Black.copy(alpha = if (dark) .10f else .055f),
            (.68f + shift) to Color.Transparent, .9f to end.copy(alpha = end.alpha * .62f), 1f to end,
            end = Offset(h * d, w * d),
        )
        val path = shape.createOutline(Size(w - width, h - width), layoutDirection, this)
        val stroke = Stroke(width)
        onDrawWithContent {
            drawContent()
            translate(width / 2, width / 2) { drawOutline(path, brush, style = stroke) }
        }
    }
}

/** Crop the common map frame to this control before applying its local blur. */
@Composable
fun AtlasGlass(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    panel: Boolean = false,
    content: @Composable () -> Unit,
) {
    val source = LocalMapFrame.current
    val origin = rememberWindowOrigin()
    val dark = isAppInDarkTheme()
    val base = MaterialTheme.colorScheme.surface
    val tint = AtlasControls.tint(dark, panel)
    // The top catches a little more light. All stops stay on the safe side of the
    // contrast floor, regardless of the map under the panel or the selected theme.
    val wash = remember(base, tint, panel) {
        // Keep the light falloff near the lip on the full-height sheet, away from its rows.
        Brush.verticalGradient(
            0f to base.copy(alpha = tint + .18f),
            (if (panel) .12f else .34f) to base.copy(alpha = tint),
            .84f to base.copy(alpha = tint + .02f),
            1f to base.copy(alpha = tint + .09f),
        )
    }
    val limit = remember(dark) {
        ColorFilter.tint(AtlasControls.mapLimit, if (dark) BlendMode.Darken else BlendMode.Lighten)
    }
    Box(modifier.onGloballyPositioned { origin.value = it.positionInWindow().round() }
        .clip(shape).background(base).reflectedEdge(shape, source, origin, dark, outer = true)) {
        if (source != null) {
            Canvas(Modifier.matchParentSize().blur(if (panel) 17.dp else 12.dp)) {
                val map = source.value ?: return@Canvas
                val x = map.xAt(origin.value.x)
                val y = map.yAt(origin.value.y)
                drawImage(
                    map.image, srcOffset = IntOffset(x, y),
                    srcSize = IntSize(
                        (size.width * map.scaleX).roundToInt().coerceIn(1, map.bitmap.width - x),
                        (size.height * map.scaleY).roundToInt().coerceIn(1, map.bitmap.height - y),
                    ),
                    dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt()),
                    filterQuality = FilterQuality.Medium, colorFilter = limit,
                )
            }
            Box(Modifier.matchParentSize().background(wash))
        }
        content()
    }
}
