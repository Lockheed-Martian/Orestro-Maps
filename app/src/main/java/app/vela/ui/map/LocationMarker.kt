package app.vela.ui.map

/** MapLibre draws the location unless the screen-space navigation overlay already does. */
internal enum class LocationMarker(val dot: Boolean, val symbol: Boolean) {
    HIDDEN(false, false),
    DOT(true, false),
    STALE_DOT(true, false),
    DOT_WITH_BEAM(true, true),
    ARROW(false, true),
}

internal fun locationMarker(
    navigating: Boolean,
    hasFix: Boolean,
    hasBearing: Boolean,
    stale: Boolean,
    overlay: Boolean,
): LocationMarker = when {
    // The overlay can use the camera heading even when a stationary fix has no GPS course.
    overlay || !hasFix -> LocationMarker.HIDDEN
    stale -> LocationMarker.STALE_DOT
    !hasBearing -> LocationMarker.DOT
    navigating -> LocationMarker.ARROW
    else -> LocationMarker.DOT_WITH_BEAM
}
