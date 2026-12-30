package app.vela.car

/** Nearly opaque surfaces keep small labels legible even over a bright satellite tile at night. */
internal class CarMapPalette private constructor(
    val surface: Int,
    val ink: Int,
    val secondary: Int,
    val edge: Int,
) {
    companion object {
        val DAY = CarMapPalette(0xF7FCFCFE.toInt(), 0xFF17171B.toInt(), 0xFF464952.toInt(), 0x300C101B)
        val NIGHT = CarMapPalette(0xF5232429.toInt(), 0xFFF8F8FA.toInt(), 0xFFD2D4DC.toInt(), 0x3DFFFFFF)
        const val HEADING_BLUE = 0xFF005DD8.toInt()
        const val ROUTE_BLUE = "#086FE7"
        const val TURN_EDGE = "#092F6B"
        const val RED = "#D82D45"
    }
}
