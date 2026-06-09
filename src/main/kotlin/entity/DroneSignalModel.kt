package ru.lavafrai.uncomplicatedfpv.entity

import net.minecraft.core.BlockPos
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.Vec3
import net.minecraftforge.registries.ForgeRegistries
import ru.lavafrai.uncomplicatedfpv.config.ServerConfig
import java.util.concurrent.ConcurrentHashMap

object DroneSignalModel {
    private val blockLossCache = ConcurrentHashMap<Block, Double>()

    fun evaluate(level: Level, drone: AddonDroneEntity, origin: Vec3?): DroneSignalSample {
        origin ?: return DroneSignalSample.full

        val maxDistance = DroneSignalRules.maxDistance(drone) ?: return DroneSignalSample.full
        if (maxDistance <= 0.0) {
            return DroneSignalSample.full
        }

        val result = SignalPropagationEngine.evaluate(
            sampler = LevelSignalBlockSampler(level),
            start = origin.toSignalPoint(),
            end = drone.position().toSignalPoint(),
            config = SignalPropagationConfig(
                maxDistanceBlocks = maxDistance,
                obstructionsEnabled = ServerConfig.SIGNAL_OBSTRUCTIONS_ENABLED?.get() != false,
                obstructionLossMultiplier = ServerConfig.SIGNAL_OBSTRUCTION_LOSS_MULTIPLIER?.get() ?: 1.0,
                linkMarginDb = ServerConfig.SIGNAL_LINK_MARGIN_DB?.get() ?: 4.0,
                fadeRangeDb = ServerConfig.SIGNAL_FADE_RANGE_DB?.get() ?: 20.0,
                frequencyMhz = ServerConfig.SIGNAL_FREQUENCY_MHZ?.get() ?: 2400.0,
                baseRayCount = ServerConfig.SIGNAL_BASE_RAY_COUNT?.get() ?: 5,
                maxRaySegments = ServerConfig.SIGNAL_MAX_RAY_SEGMENTS?.get() ?: 13,
                diffractionEnabled = ServerConfig.SIGNAL_DIFFRACTION_ENABLED?.get() != false,
                diffractionPenaltyDb = ServerConfig.SIGNAL_DIFFRACTION_PENALTY_DB?.get() ?: 8.0,
                diffractionOffsetBlocks = ServerConfig.SIGNAL_DIFFRACTION_OFFSET_BLOCKS?.get() ?: 8.0,
            ),
        )
        val rebInterference = RebSignalInterference.evaluate(drone)
        val totalLossDb = result.totalLossDb + rebInterference.lossDb
        val quality = signalQuality(totalLossDb, result.maxLossDb)

        return DroneSignalSample(
            quality = quality,
            distanceBlocks = result.distanceBlocks,
            effectiveDistanceBlocks = distanceFromLossDb(totalLossDb),
            distanceLossDb = result.distanceLossDb,
            obstructionLossDb = result.obstructionLossDb + rebInterference.lossDb,
            totalLossDb = totalLossDb,
            maxLossDb = result.maxLossDb,
            directLossDb = result.directLossDb,
            diffractedLossDb = result.diffractedLossDb,
            raySegments = result.raySegments,
            visitedBlocks = result.visitedBlocks,
            rebFactor = rebInterference.factor,
            rebLossDb = rebInterference.lossDb,
        )
    }

    fun distanceLossDb(distanceBlocks: Double): Double =
        SignalPropagationEngine.distanceLossDb(distanceBlocks)

    fun distanceFromLossDb(lossDb: Double): Double =
        SignalPropagationEngine.distanceFromLossDb(lossDb)

    private fun signalQuality(totalLossDb: Double, maxLossDb: Double): Double {
        val linkBudgetDb = maxLossDb + (ServerConfig.SIGNAL_LINK_MARGIN_DB?.get() ?: 4.0)
        val fadeRangeDb = (ServerConfig.SIGNAL_FADE_RANGE_DB?.get() ?: 20.0).coerceAtLeast(1.0)
        return ((linkBudgetDb - totalLossDb) / fadeRangeDb).coerceIn(0.0, 1.0)
    }

    private fun Vec3.toSignalPoint(): SignalPoint =
        SignalPoint(x, y, z)

    private class LevelSignalBlockSampler(private val level: Level) : SignalBlockLossSampler {
        private val mutablePos = BlockPos.MutableBlockPos()

        override fun isAvailable(x: Int, y: Int, z: Int): Boolean {
            mutablePos.set(x, y, z)
            return level.hasChunkAt(mutablePos)
        }

        override fun lossDbPerBlock(x: Int, y: Int, z: Int): Double {
            mutablePos.set(x, y, z)
            return blockLossDb(level, mutablePos, level.getBlockState(mutablePos))
        }
    }

    private fun blockLossDb(level: Level, pos: BlockPos, state: BlockState): Double {
        if (state.isAir) {
            return 0.0
        }

        if (!state.fluidState.isEmpty) {
            return 0.1
        }

        if (state.getCollisionShape(level, pos).isEmpty) {
            return 0.0
        }

        return blockLossCache.computeIfAbsent(state.block, ::baseBlockLossDb)
    }

    private fun baseBlockLossDb(block: Block): Double {
        val id = ForgeRegistries.BLOCKS.getKey(block) ?: return 1.0
        val path = id.path
        if (isRadioTransparentVegetation(path)) {
            return 0.0
        }
        return when {
            path.contains("glass") -> 0.15
            path.contains("wool") || path.contains("carpet") -> 0.25
            path.contains("planks") || path.contains("log") || path.contains("wood") -> 0.6
            path.contains("dirt") || path.contains("grass") || path.contains("mud") -> 0.9
            path.contains("sand") || path.contains("gravel") -> 1.0
            path.contains("stone") || path.contains("brick") || path.contains("slate") || path.contains("concrete") -> 1.2
            path.contains("iron") || path.contains("steel") || path.contains("copper") || path.contains("gold") || path.contains("netherite") -> 5.0
            else -> 1.0
        }
    }

    private fun isRadioTransparentVegetation(path: String): Boolean =
        path != "grass_block" && (
            path.contains("grass") ||
                path.contains("fern") ||
                path.contains("flower") ||
                path.contains("leaves") ||
                path.contains("vine") ||
                path.contains("sapling") ||
                path.contains("bush") ||
                path.contains("crop") ||
                path.contains("wheat") ||
                path.contains("carrot") ||
                path.contains("potato") ||
                path.contains("beetroot") ||
                path.contains("kelp") ||
                path.contains("seagrass") ||
                path.contains("sugar_cane") ||
                path.contains("bamboo") ||
                path == "moss_carpet"
            )
}

data class DroneSignalSample(
    val quality: Double,
    val distanceBlocks: Double,
    val effectiveDistanceBlocks: Double,
    val distanceLossDb: Double,
    val obstructionLossDb: Double,
    val totalLossDb: Double,
    val maxLossDb: Double,
    val directLossDb: Double = totalLossDb,
    val diffractedLossDb: Double? = null,
    val raySegments: Int = 0,
    val visitedBlocks: Int = 0,
    val rebFactor: Double = 0.0,
    val rebLossDb: Double = 0.0,
) {
    companion object {
        val full = DroneSignalSample(
            quality = 1.0,
            distanceBlocks = 0.0,
            effectiveDistanceBlocks = 0.0,
            distanceLossDb = 0.0,
            obstructionLossDb = 0.0,
            totalLossDb = 0.0,
            maxLossDb = 0.0,
            directLossDb = 0.0,
            diffractedLossDb = null,
            raySegments = 0,
            visitedBlocks = 0,
            rebFactor = 0.0,
            rebLossDb = 0.0,
        )
    }
}
