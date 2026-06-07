package ru.lavafrai.uncomplicatedfpv.entity

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class RebSignalInterferenceTest {
    @Test
    fun factorFallsQuadraticallyWithDistance() {
        val center = RebSignalInterference.factorAtDistance(0.0, 100.0)
        val halfRadius = RebSignalInterference.factorAtDistance(50.0, 100.0)
        val edge = RebSignalInterference.factorAtDistance(100.0, 100.0)

        assertEquals(1.0, center, 1.0e-9)
        assertEquals(0.25, halfRadius, 1.0e-9)
        assertEquals(0.0, edge, 1.0e-9)
    }

    @Test
    fun factorIsZeroOutsideRadiusOrInvalidRadius() {
        assertEquals(0.0, RebSignalInterference.factorAtDistance(101.0, 100.0), 1.0e-9)
        assertEquals(0.0, RebSignalInterference.factorAtDistance(0.0, 0.0), 1.0e-9)
        assertEquals(0.0, RebSignalInterference.factorAtDistance(0.0, -1.0), 1.0e-9)
    }

    @Test
    fun lossDbScalesWithClampedFactor() {
        assertEquals(0.0, RebSignalInterference.lossDb(0.0, 36.0), 1.0e-9)
        assertEquals(18.0, RebSignalInterference.lossDb(0.5, 36.0), 1.0e-9)
        assertEquals(36.0, RebSignalInterference.lossDb(2.0, 36.0), 1.0e-9)
        assertTrue(RebSignalInterference.lossDb(1.0, -10.0) == 0.0)
    }
}
