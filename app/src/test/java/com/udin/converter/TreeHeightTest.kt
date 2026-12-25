package com.udin.converter

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TreeHeightTest {

    @Test
    fun baseBelowEye_addsBothParts() {
        assertEquals(11.58, TreeHeight.calculate(10.0, 45.0, 9.0, BasePosition.BELOW_EYE), 0.005)
    }

    @Test
    fun baseAboveEye_subtractsBasePart() {
        assertEquals(8.42, TreeHeight.calculate(10.0, 45.0, 9.0, BasePosition.ABOVE_EYE), 0.005)
    }

    @Test
    fun baseAtEyeLevel_isTheSameEitherWay() {
        BasePosition.values().forEach {
            assertEquals(10.0, TreeHeight.calculate(10.0, 45.0, 0.0, it), 0.005)
        }
    }

    @Test
    fun impossibleAngles_giveNoPositiveHeight() {
        assertTrue(TreeHeight.calculate(10.0, 9.0, 45.0, BasePosition.ABOVE_EYE) <= 0)
        assertTrue(TreeHeight.calculate(10.0, 0.0, 0.0, BasePosition.BELOW_EYE) <= 0)
    }

    @Test
    fun parseDecimal_acceptsCommaAndDot() {
        assertEquals(12.5, TreeHeight.parseDecimal("12,5")!!, 0.0)
        assertEquals(12.5, TreeHeight.parseDecimal(" 12.5 ")!!, 0.0)
        assertNull(TreeHeight.parseDecimal(""))
        assertNull(TreeHeight.parseDecimal("1.000,5"))
    }
}
