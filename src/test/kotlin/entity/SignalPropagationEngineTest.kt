package ru.lavafrai.uncomplicatedfpv.entity

import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlin.system.measureNanoTime

class SignalPropagationEngineTest {
    @Test
    fun clearAirUsesOnlyDistanceLoss() {
        val result = evaluate(MutableGridSampler(), end = SignalPoint(120.5, 64.5, 0.5))

        assertEquals(0.0, result.obstructionLossDb, 1.0e-9)
        assertEquals(result.distanceLossDb, result.totalLossDb, 1.0e-9)
        assertTrue(result.quality > 0.45)
        assertTrue(result.raySegments > 0)
    }

    @Test
    fun materialAbsorptionOrdersLossByBlockType() {
        val glass = MutableGridSampler()
        glass.fillBox(50..55, 64..64, 0..0, GLASS_LOSS)
        val stone = MutableGridSampler()
        stone.fillBox(50..55, 64..64, 0..0, STONE_LOSS)
        val metal = MutableGridSampler()
        metal.fillBox(50..55, 64..64, 0..0, METAL_LOSS)

        val glassResult = evaluate(glass, singleRayConfig())
        val stoneResult = evaluate(stone, singleRayConfig())
        val metalResult = evaluate(metal, singleRayConfig())

        assertTrue(glassResult.obstructionLossDb < stoneResult.obstructionLossDb)
        assertTrue(stoneResult.obstructionLossDb < metalResult.obstructionLossDb)
        assertTrue(glassResult.quality > stoneResult.quality)
        assertTrue(stoneResult.quality > metalResult.quality)
    }

    @Test
    fun fresnelRaysKeepPartialObstructionFromActingLikeFullBlockage() {
        val grid = MutableGridSampler()
        grid.fillBox(60..60, 64..64, 0..0, METAL_LOSS)

        val centralOnly = evaluate(grid, singleRayConfig())
        val fresnel = evaluate(
            grid,
            config = singleRayConfig(baseRayCount = 5, maxRaySegments = 5),
        )

        assertTrue(fresnel.quality > centralOnly.quality)
        assertTrue(fresnel.obstructionLossDb < centralOnly.obstructionLossDb)
    }

    @Test
    fun diffractionDetoursRecoverSomeSignalAroundWideObstacle() {
        val grid = MutableGridSampler()
        grid.fillBox(55..65, 60..70, -8..8, METAL_LOSS)
        val blocked = evaluate(
            grid,
            config = defaultConfig(
                baseRayCount = 5,
                maxRaySegments = 5,
                diffractionEnabled = false,
            ),
        )
        val detoured = evaluate(
            grid,
            config = defaultConfig(
                baseRayCount = 5,
                maxRaySegments = 13,
                diffractionEnabled = true,
                diffractionPenaltyDb = 4.0,
                diffractionOffsetBlocks = 18.0,
            ),
        )

        assertNotNull(detoured.diffractedLossDb)
        assertTrue(detoured.raySegments > blocked.raySegments)
        assertTrue(detoured.quality > blocked.quality)
    }

    @Test
    fun obstructionToggleDisablesWorldSamplingLoss() {
        val blockedGrid = MutableGridSampler()
        blockedGrid.fillBox(40..80, 64..64, 0..0, METAL_LOSS)
        val clearGrid = MutableGridSampler()
        val disabledConfig = defaultConfig(obstructionsEnabled = false)

        val blocked = evaluate(blockedGrid, disabledConfig)
        val clear = evaluate(clearGrid, disabledConfig)

        assertEquals(0.0, blocked.obstructionLossDb, 1.0e-9)
        assertEquals(clear.totalLossDb, blocked.totalLossDb, 1.0e-9)
        assertEquals(0, blocked.raySegments)
    }

    @Test
    fun mapMutationIsVisibleAfterRepeatedCalculations() {
        val grid = MutableGridSampler()
        val config = singleRayConfig()
        val clear = evaluate(grid, config)

        grid.fillBox(50..70, 64..64, 0..0, STONE_LOSS)
        val blocked = evaluate(grid, config)

        grid.clearBox(50..70, 64..64, 0..0)
        val restored = evaluate(grid, config)

        assertTrue(blocked.quality < clear.quality)
        assertTrue(abs(restored.quality - clear.quality) < 1.0e-9)
        assertTrue(abs(restored.totalLossDb - clear.totalLossDb) < 1.0e-9)
    }

    @Test
    fun stressHandlesFortyConcurrentDroneScenarios() {
        val grid = MutableGridSampler()
        buildMixedStressMap(grid)
        val config = defaultConfig(
            baseRayCount = 5,
            maxRaySegments = 13,
            diffractionEnabled = true,
            diffractionPenaltyDb = 7.0,
            diffractionOffsetBlocks = 12.0,
        )
        val queries = (0 until 40).map { index ->
            SignalPoint(
                x = 90.5 + (index % 10) * 13.0,
                y = 58.5 + (index % 6) * 3.0,
                z = -28.5 + index * 1.5,
            )
        }
        var qualitySum = 0.0
        var visitedBlocks = 0
        var raySegments = 0
        val calculations = 2_000
        val elapsedNs = measureNanoTime {
            repeat(calculations / queries.size) {
                for (end in queries) {
                    val result = evaluate(grid, config, end)
                    qualitySum += result.quality
                    visitedBlocks += result.visitedBlocks
                    raySegments += result.raySegments
                }
            }
        }
        val elapsedMs = elapsedNs / 1_000_000.0

        println(
            "Signal stress: ${calculations} calculations, " +
                "${visitedBlocks} visited blocks, ${raySegments} ray segments, " +
                String.format("%.2f ms", elapsedMs),
        )
        assertTrue(qualitySum > 0.0)
        assertTrue(visitedBlocks > calculations)
        assertTrue(raySegments <= calculations * config.maxRaySegments)
        assertTrue(elapsedMs < 8_000.0)
    }

    @Test
    fun stressMapMutationDoesNotDependOnCoordinateCache() {
        val grid = MutableGridSampler()
        val config = defaultConfig(baseRayCount = 5, maxRaySegments = 9, diffractionEnabled = false)
        val endpoints = (0 until 24).map { index ->
            SignalPoint(80.5 + index * 4.0, 64.5, -12.5 + index)
        }
        var qualityWithWalls = 0.0
        var qualityWithoutWalls = 0.0
        val elapsedNs = measureNanoTime {
            repeat(120) { cycle ->
                if (cycle % 2 == 0) {
                    grid.fillBox(42..62, 60..72, -18..18, STONE_LOSS)
                } else {
                    grid.clearBox(42..62, 60..72, -18..18)
                }
                for (end in endpoints) {
                    val quality = evaluate(grid, config, end).quality
                    if (cycle % 2 == 0) {
                        qualityWithWalls += quality
                    } else {
                        qualityWithoutWalls += quality
                    }
                }
            }
        }
        val elapsedMs = elapsedNs / 1_000_000.0

        println(
            "Signal mutation stress: ${120 * endpoints.size} calculations, " +
                String.format("%.2f ms", elapsedMs),
        )
        assertTrue(qualityWithoutWalls > qualityWithWalls)
        assertTrue(elapsedMs < 8_000.0)
    }

    private fun evaluate(
        sampler: SignalBlockLossSampler,
        config: SignalPropagationConfig = defaultConfig(),
        end: SignalPoint = SignalPoint(120.5, 64.5, 0.5),
    ): SignalPropagationResult =
        SignalPropagationEngine.evaluate(
            sampler = sampler,
            start = SignalPoint(0.5, 64.5, 0.5),
            end = end,
            config = config,
        )

    private fun defaultConfig(
        obstructionsEnabled: Boolean = true,
        baseRayCount: Int = 5,
        maxRaySegments: Int = 13,
        diffractionEnabled: Boolean = true,
        diffractionPenaltyDb: Double = 8.0,
        diffractionOffsetBlocks: Double = 8.0,
    ): SignalPropagationConfig =
        SignalPropagationConfig(
            maxDistanceBlocks = 250.0,
            obstructionsEnabled = obstructionsEnabled,
            obstructionLossMultiplier = 1.0,
            linkMarginDb = 4.0,
            fadeRangeDb = 20.0,
            frequencyMhz = 2400.0,
            baseRayCount = baseRayCount,
            maxRaySegments = maxRaySegments,
            diffractionEnabled = diffractionEnabled,
            diffractionPenaltyDb = diffractionPenaltyDb,
            diffractionOffsetBlocks = diffractionOffsetBlocks,
        )

    private fun singleRayConfig(
        baseRayCount: Int = 1,
        maxRaySegments: Int = 1,
    ): SignalPropagationConfig =
        defaultConfig(
            baseRayCount = baseRayCount,
            maxRaySegments = maxRaySegments,
            diffractionEnabled = false,
        )

    private fun buildMixedStressMap(grid: MutableGridSampler) {
        for (x in 18..190 step 7) {
            for (y in 56..76) {
                for (z in -36..36) {
                    val hash = x * 31 + y * 17 + z * 13
                    val loss = when {
                        hash % 29 == 0 -> METAL_LOSS
                        hash % 17 == 0 -> STONE_LOSS
                        hash % 11 == 0 -> WOOD_LOSS
                        hash % 7 == 0 -> GLASS_LOSS
                        else -> null
                    }
                    if (loss != null) {
                        grid.set(x, y, z, loss)
                    }
                }
            }
        }
        grid.fillBox(72..84, 60..74, -10..10, STONE_LOSS)
        grid.fillBox(126..130, 55..90, -30..30, METAL_LOSS)
    }

    private class MutableGridSampler : SignalBlockLossSampler {
        private val losses = HashMap<BlockKey, Double>()

        override fun lossDbPerBlock(x: Int, y: Int, z: Int): Double =
            losses[BlockKey(x, y, z)] ?: 0.0

        fun set(x: Int, y: Int, z: Int, lossDb: Double) {
            losses[BlockKey(x, y, z)] = lossDb
        }

        fun fillBox(xRange: IntRange, yRange: IntRange, zRange: IntRange, lossDb: Double) {
            for (x in xRange) {
                for (y in yRange) {
                    for (z in zRange) {
                        set(x, y, z, lossDb)
                    }
                }
            }
        }

        fun clearBox(xRange: IntRange, yRange: IntRange, zRange: IntRange) {
            for (x in xRange) {
                for (y in yRange) {
                    for (z in zRange) {
                        losses.remove(BlockKey(x, y, z))
                    }
                }
            }
        }
    }

    private data class BlockKey(
        val x: Int,
        val y: Int,
        val z: Int,
    )

    private companion object {
        private const val GLASS_LOSS = 0.15
        private const val WOOD_LOSS = 0.6
        private const val STONE_LOSS = 1.2
        private const val METAL_LOSS = 5.0
    }
}
