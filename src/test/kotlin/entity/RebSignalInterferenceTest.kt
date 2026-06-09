package ru.lavafrai.uncomplicatedfpv.entity

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class RebSignalInterferenceTest {
    @Test
    fun defaultCubeHalfSizesComeFromSideLengths() {
        assertEquals(25.0, RebSignalInterference.largeHalfSize(), 1.0e-9)
        assertEquals(10.0, RebSignalInterference.miniHalfSize(), 1.0e-9)
        assertEquals(7.5, RebSignalInterference.backpackHalfSize(), 1.0e-9)
    }

    @Test
    fun factorIsFullInsideCoverageCubeThenFallsSmoothlyOutside() {
        val center = RebSignalInterference.factorAtDistance(0.0, 25.0)
        val cubeEdge = RebSignalInterference.factorAtDistance(25.0, 25.0)
        val midFalloff = RebSignalInterference.factorAtDistance(35.0, 25.0)
        val falloffEdge = RebSignalInterference.factorAtDistance(45.0, 25.0)

        assertEquals(1.0, center, 1.0e-9)
        assertEquals(1.0, cubeEdge, 1.0e-9)
        assertEquals(0.5, midFalloff, 1.0e-9)
        assertEquals(0.0, falloffEdge, 1.0e-9)
    }

    @Test
    fun largeRebFullyBlocksFiftyBlockCube() {
        val cornerDistance = RebSignalInterference.cubeDistance(
            25.0,
            25.0,
            25.0,
            0.0,
            0.0,
            0.0,
        )

        assertEquals(25.0, cornerDistance, 1.0e-9)
        assertEquals(1.0, RebSignalInterference.factorAtDistance(cornerDistance, 25.0), 1.0e-9)
    }

    @Test
    fun miniRebFullyBlocksTwentyBlockCube() {
        val cornerDistance = RebSignalInterference.cubeDistance(
            10.0,
            10.0,
            10.0,
            0.0,
            0.0,
            0.0,
        )

        assertEquals(10.0, cornerDistance, 1.0e-9)
        assertEquals(1.0, RebSignalInterference.factorAtDistance(cornerDistance, 10.0), 1.0e-9)
    }

    @Test
    fun rebBackpackFullyBlocksFifteenBlockCube() {
        val cornerDistance = RebSignalInterference.cubeDistance(
            7.5,
            7.5,
            7.5,
            0.0,
            0.0,
            0.0,
        )

        assertEquals(7.5, cornerDistance, 1.0e-9)
        assertEquals(1.0, RebSignalInterference.factorAtDistance(cornerDistance, 7.5), 1.0e-9)
    }

    @Test
    fun factorIsZeroOutsideRadiusOrInvalidRadius() {
        assertEquals(0.0, RebSignalInterference.factorAtDistance(46.0, 25.0), 1.0e-9)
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

    @Test
    fun largeRebLossIsEnoughToCutSignalAroundThreeBlocks() {
        val lossDb = RebSignalInterference.lossDb(
            RebSignalInterference.factorAtDistance(3.0, 25.0),
            60.0,
        )

        assertTrue(lossDb >= 52.0)
    }

    @Test
    fun miniRebLossIsEnoughToCutSignalAroundThreeBlocks() {
        val lossDb = RebSignalInterference.lossDb(
            RebSignalInterference.factorAtDistance(3.0, 10.0),
            70.0,
        )

        assertTrue(lossDb >= 52.0)
    }
}
