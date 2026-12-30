package app.vela.car.screen

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.text.SpannableString
import android.text.Spanned
import androidx.annotation.DrawableRes
import androidx.car.app.CarContext
import androidx.car.app.model.Action
import androidx.car.app.model.CarColor
import androidx.car.app.model.CarIcon
import androidx.car.app.model.DistanceSpan
import androidx.car.app.model.Row
import androidx.core.graphics.drawable.IconCompat
import app.vela.R
import app.vela.car.CarMapPalette
import app.vela.car.ManeuverMapper
import app.vela.car.appString
import app.vela.core.model.LatLng
import app.vela.core.model.ShortcutKind
import app.vela.core.model.distanceTo
import app.vela.ui.Units

/** Only a primary strip action can request a background, and older hosts have no primary flag. */
internal fun Action.Builder.primaryBlue(apiLevel: Int) = apply {
    if (apiLevel >= 4) {
        setFlags(Action.FLAG_PRIMARY)
        setBackgroundColor(CarColor.BLUE)
    }
}

internal data class CarDestination(
    val name: String,
    val location: LatLng,
    val address: String?,
    @DrawableRes val icon: Int,
)

/** Use the same shortcuts and ordering on the map, in search and in Saved. */
internal fun carDestinations(ctx: CarContext, deps: CarDeps, includeRecents: Boolean = true): List<CarDestination> =
    buildList {
        deps.shortcuts.get(ShortcutKind.HOME)?.let {
            add(CarDestination(ctx.appString(R.string.car_home), it.location, it.address, R.drawable.ic_car_home))
        }
        deps.shortcuts.get(ShortcutKind.WORK)?.let {
            add(CarDestination(ctx.appString(R.string.car_work), it.location, it.address, R.drawable.ic_car_work))
        }
        if (includeRecents) deps.recentPlaces.recent().forEach {
            add(CarDestination(it.place.name, it.place.location, it.place.address, R.drawable.ic_car_history))
        }
        deps.savedPlaces.saved().forEach { add(CarDestination(it.name, it.location, it.address, R.drawable.ic_car_saved)) }
    }.distinctBy { it.location.lat to it.location.lng }

internal fun CarDestination.row(ctx: CarContext, here: LatLng?, browsable: Boolean, onClick: () -> Unit): Row =
    Row.Builder()
        .setTitle(name)
        .badge(ctx, icon)
        .placeDetails(name, address, location, here)
        .apply { if (browsable) setBrowsable(true) }
        .setOnClickListener(onClick)
        .build()

/** Keep distance visible even when the host truncates a long address. Leave the second line for fuel. */
internal fun Row.Builder.placeDetails(name: String, address: String?, location: LatLng, here: LatLng?) = apply {
    val street = address.detailFor(name)
    if (here != null) {
        val text = SpannableString(if (street == null) "\u00a0" else "\u00a0 · $street")
        val distance = ManeuverMapper.carDistance(location.distanceTo(here), Units.imperial.value)
        text.setSpan(DistanceSpan.create(distance), 0, 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        addText(text)
    } else if (street != null) {
        addText(street)
    }
}

// Fixed vector glyphs. Cache the finished artwork across keystrokes without retaining the car context.
private val badges = mutableMapOf<Int, CarIcon>()

internal fun Row.Builder.badge(ctx: CarContext, @DrawableRes icon: Int) = apply {
    val image = badges.getOrPut(icon) {
        // Match the optical size and white keyline of the nearby category markers.
        val bitmap = Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.color = Color.WHITE
        canvas.drawCircle(50f, 50f, 31f, paint)
        paint.color = when (icon) {
            R.drawable.ic_car_work -> 0xFF5856C8.toInt()
            R.drawable.ic_car_saved -> 0xFFCE2750.toInt()
            R.drawable.ic_car_lanes -> 0xFF5454C4.toInt()
            R.drawable.ic_car_traffic -> 0xFF087947.toInt()
            R.drawable.ic_car_tolls, R.drawable.ic_car_highways, R.drawable.ic_car_ferries -> 0xFF996016.toInt()
            R.drawable.ic_car_history -> 0xFF606773.toInt()
            else -> CarMapPalette.HEADING_BLUE
        }
        canvas.drawCircle(50f, 50f, 28f, paint)
        val glyph = ctx.getDrawable(icon) ?: return@apply
        glyph.setBounds(30, 30, 70, 70)
        glyph.draw(canvas)
        CarIcon.Builder(IconCompat.createWithBitmap(bitmap)).build()
    }
    setImage(image, Row.IMAGE_TYPE_SMALL)
}

/** The preview header already names the destination. Prefer a distinguishing road over the address. */
internal fun routeDetail(summary: String?, address: String?, destination: String): String? =
    summary.detailFor(destination) ?: address.detailFor(destination)

private fun String?.detailFor(title: String): String? =
    this?.trim()?.takeUnless { it.isEmpty() || it.equals(title.trim(), ignoreCase = true) }
