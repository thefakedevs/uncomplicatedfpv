package ru.lavafrai.uncomplicatedfpv.entity

import net.minecraft.core.BlockPos
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.Vec3
import net.minecraftforge.registries.ForgeRegistries
import ru.lavafrai.uncomplicatedfpv.config.ServerConfig
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

object DroneSignalModel {
    private const val REFERENCE_DISTANCE_BLOCKS = 1.0
    private const val MAX_BLOCKS_PER_RAY = 2048

    fun evaluate(level: Level, drone: AddonDroneEntity, origin: Vec3?): DroneSignalSample {
        origin ?: return DroneSignalSample.full

        val maxDistance = DroneSignalRules.maxDistance(drone) ?: return DroneSignalSample.full
        if (maxDistance <= 0.0) {
            return DroneSignalSample.full
        }

        val distance = drone.position().distanceTo(origin)
        val distanceLossDb = distanceLossDb(distance)
        val maxDistanceLossDb = distanceLossDb(maxDistance)
        val obstructionLossDb = if (ServerConfig.SIGNAL_OBSTRUCTIONS_ENABLED?.get() == false) {
            0.0
        } else {
            traceObstructionLossDb(level, origin, drone.position())
        }
        val totalLossDb = distanceLossDb + obstructionLossDb
        val effectiveDistance = distanceFromLossDb(totalLossDb)
        val linkBudgetDb = maxDistanceLossDb + (ServerConfig.SIGNAL_LINK_MARGIN_DB?.get() ?: 4.0)
        val fadeRangeDb = (ServerConfig.SIGNAL_FADE_RANGE_DB?.get() ?: 20.0).coerceAtLeast(1.0)
        val quality = ((linkBudgetDb - totalLossDb) / fadeRangeDb).coerceIn(0.0, 1.0)

        return DroneSignalSample(
            quality = quality,
            distanceBlocks = distance,
            effectiveDistanceBlocks = effectiveDistance,
            distanceLossDb = distanceLossDb,
            obstructionLossDb = obstructionLossDb,
            totalLossDb = totalLossDb,
            maxLossDb = maxDistanceLossDb,
        )
    }

    fun distanceLossDb(distanceBlocks: Double): Double {
        val normalized = max(distanceBlocks, REFERENCE_DISTANCE_BLOCKS) / REFERENCE_DISTANCE_BLOCKS
        return 20.0 * log10(normalized)
    }

    fun distanceFromLossDb(lossDb: Double): Double =
        REFERENCE_DISTANCE_BLOCKS * 10.0.pow(lossDb / 20.0)

    private fun traceObstructionLossDb(level: Level, start: Vec3, end: Vec3): Double {
        val delta = end.subtract(start)
        val rayLength = delta.length()
        if (rayLength <= 0.0) {
            return 0.0
        }

        val mutablePos = BlockPos.MutableBlockPos()
        var blockX = floor(start.x).toInt()
        var blockY = floor(start.y).toInt()
        var blockZ = floor(start.z).toInt()
        val endBlockX = floor(end.x).toInt()
        val endBlockY = floor(end.y).toInt()
        val endBlockZ = floor(end.z).toInt()
        val stepX = sign(delta.x)
        val stepY = sign(delta.y)
        val stepZ = sign(delta.z)
        var tMaxX = firstBoundaryT(start.x, delta.x, blockX, stepX)
        var tMaxY = firstBoundaryT(start.y, delta.y, blockY, stepY)
        var tMaxZ = firstBoundaryT(start.z, delta.z, blockZ, stepZ)
        val tDeltaX = axisDeltaT(delta.x)
        val tDeltaY = axisDeltaT(delta.y)
        val tDeltaZ = axisDeltaT(delta.z)
        var t = 0.0
        var visitedBlocks = 0
        var lossDb = 0.0
        val multiplier = ServerConfig.SIGNAL_OBSTRUCTION_LOSS_MULTIPLIER?.get() ?: 1.0

        while (t < 1.0 && visitedBlocks < MAX_BLOCKS_PER_RAY) {
            val isEndBlock = blockX == endBlockX && blockY == endBlockY && blockZ == endBlockZ
            val nextT = if (isEndBlock) 1.0 else min(min(tMaxX, tMaxY), min(tMaxZ, 1.0))
            val segmentLength = ((nextT - t).coerceAtLeast(0.0)) * rayLength
            mutablePos.set(blockX, blockY, blockZ)

            if (segmentLength > 0.0 && level.hasChunkAt(mutablePos)) {
                lossDb += blockLossDb(level, mutablePos, level.getBlockState(mutablePos)) * segmentLength * multiplier
            }

            if (nextT >= 1.0 || isEndBlock) {
                break
            }

            t = nextT
            if (tMaxX == nextT) {
                blockX += stepX
                tMaxX += tDeltaX
            }
            if (tMaxY == nextT) {
                blockY += stepY
                tMaxY += tDeltaY
            }
            if (tMaxZ == nextT) {
                blockZ += stepZ
                tMaxZ += tDeltaZ
            }
            visitedBlocks += 1
        }

        return lossDb
    }

    private fun sign(value: Double): Int = when {
        value > 0.0 -> 1
        value < 0.0 -> -1
        else -> 0
    }

    private fun firstBoundaryT(startAxis: Double, deltaAxis: Double, blockAxis: Int, step: Int): Double {
        if (step == 0) {
            return Double.POSITIVE_INFINITY
        }
        val boundary = if (step > 0) blockAxis + 1.0 else blockAxis.toDouble()
        return ((boundary - startAxis) / deltaAxis).coerceAtLeast(0.0)
    }

    private fun axisDeltaT(deltaAxis: Double): Double =
        if (deltaAxis == 0.0) Double.POSITIVE_INFINITY else 1.0 / abs(deltaAxis)

    private fun blockLossDb(level: Level, pos: BlockPos, state: BlockState): Double {
        if (state.isAir) {
            return 0.0
        }

        val id = ForgeRegistries.BLOCKS.getKey(state.block) ?: return 1.0
        val path = id.path
        if (isRadioTransparentVegetation(path) || state.getCollisionShape(level, pos).isEmpty) {
            return 0.0
        }

        return when {
            !state.fluidState.isEmpty -> 0.1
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
        )
    }
}
