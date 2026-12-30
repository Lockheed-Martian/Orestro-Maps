package app.vela.ui

import android.content.Context
import androidx.compose.runtime.mutableStateOf
import org.maplibre.android.style.sources.TileSet

// Traffic tiles are 256 px, so a z21 street view needs z22 imagery. The provider
// returns HTTP 400 at z23. Cap requests at its last usable level.
internal fun trafficTileSet(template: String) = TileSet("2.2.0", template).apply {
    maxZoom = 22f
}

/**
 * Whether Google's live-traffic overlay is drawn on the map. A process-wide
 * reactive holder (like [Units] / [app.vela.ui.theme.AppTheme]) so a toggle
 * anywhere flips it everywhere; persisted across launches. Off by default
 * (it's a network overlay).
 */
object Traffic {
    val on = mutableStateOf(false)

    fun init(context: Context) {
        on.value = prefs(context).getBoolean(KEY, false)
    }

    fun set(context: Context, value: Boolean) {
        on.value = value
        prefs(context).edit().putBoolean(KEY, value).apply()
    }

    private fun prefs(c: Context) = c.getSharedPreferences("vela_settings", Context.MODE_PRIVATE)
    private const val KEY = "traffic_on"
}
