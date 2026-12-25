package com.udin.converter

import kotlin.math.tan

/** Where the tree base sits relative to the observer's eye level. */
enum class BasePosition { BELOW_EYE, ABOVE_EYE }

object TreeHeight {

    /**
     * Height in meters from a horizontal distance and two positive angles in degrees.
     * The eye-level line splits the tree when the base is below it, so the parts add up;
     * when the base is above eye level, the part under the base is subtracted.
     */
    fun calculate(distance: Double, topAngle: Double, baseAngle: Double, base: BasePosition): Double {
        val top = tan(Math.toRadians(topAngle))
        val bottom = tan(Math.toRadians(baseAngle))
        return distance * if (base == BasePosition.BELOW_EYE) top + bottom else top - bottom
    }

    /** Accepts a comma or a dot as the decimal separator. */
    fun parseDecimal(value: String): Double? =
        value.trim().replace(',', '.').toDoubleOrNull()
}
