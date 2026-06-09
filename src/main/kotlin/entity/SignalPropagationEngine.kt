package ru.lavafrai.uncomplicatedfpv.entity

import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sqrt

data class SignalPoint(
    val x: Double,
    val y: Double,
    val z: Double,
)

fun interface SignalBlockLossSampler {
    fun lossDbPerBlock(x: Int, y: Int, z: Int): Double

    fun isAvailable(x: Int, y: Int, z: Int): Boolean = true
}

data class SignalPropagationConfig(
    val maxDistanceBlocks: Double,
    val obstructionsEnabled: Boolean = true,
    val obstructionLossMultiplier: Double = 1.0,
    val linkMarginDb: Double = 4.0,
    val fadeRangeDb: Double = 20.0,
    val frequencyMhz: Double = 2400.0,
    val baseRayCount: Int = 5,
    val maxRaySegments: Int = 13,
    val diffractionEnabled: Boolean = true,
    val diffractionPenaltyDb: Double = 8.0,
    val diffractionOffsetBlocks: Double = 8.0,
    val maxBlocksPerSegment: Int = 2048,
    val earlyExitMarginDb: Double = 12.0,
)

data class SignalPropagationResult(
    val quality: Double,
    val distanceBlocks: Double,
    val effectiveDistanceBlocks: Double,
    val distanceLossDb: Double,
    val obstructionLossDb: Double,
    val totalLossDb: Double,
    val maxLossDb: Double,
    val directLossDb: Double,
    val diffractedLossDb: Double?,
    val raySegments: Int,
    val visitedBlocks: Int,
)

object SignalPropagationEngine {
    private const val REFERENCE_DISTANCE_BLOCKS = 1.0
    private const val LIGHT_SPEED_METERS_PER_SECOND = 299_792_458.0
    private const val MAX_COMBINING_GAIN_DB = 1.0
    private const val DIFFRACTED_POWER_WEIGHT = 0.35

    fun evaluate(
        sampler: SignalBlockLossSampler,
        start: SignalPoint,
        end: SignalPoint,
        config: SignalPropagationConfig,
    ): SignalPropagationResult {
        val directDistance = start.distanceTo(end)
        val distanceLossDb = distanceLossDb(directDistance)
        val maxLossDb = distanceLossDb(config.maxDistanceBlocks)
        val linkBudgetDb = maxLossDb + config.linkMarginDb
        val fadeRangeDb = config.fadeRangeDb.coerceAtLeast(1.0)

        if (directDistance <= 0.0 || config.maxDistanceBlocks <= 0.0 || !config.obstructionsEnabled) {
            val quality = qualityFromLoss(distanceLossDb, linkBudgetDb, fadeRangeDb)
            return SignalPropagationResult(
                quality = quality,
                distanceBlocks = directDistance,
                effectiveDistanceBlocks = distanceFromLossDb(distanceLossDb),
                distanceLossDb = distanceLossDb,
                obstructionLossDb = 0.0,
                totalLossDb = distanceLossDb,
                maxLossDb = maxLossDb,
                directLossDb = distanceLossDb,
                diffractedLossDb = null,
                raySegments = 0,
                visitedBlocks = 0,
            )
        }

        val basis = RayBasis.forLine(start, end)
        val fresnelRadius = fresnelRadiusBlocks(directDistance, config.frequencyMhz)
        val earlyExitLossDb = linkBudgetDb + fadeRangeDb + config.earlyExitMarginDb
        val centralTrace = tracePath(
            sampler = sampler,
            points = listOf(start, end),
            addedLossDb = 0.0,
            weight = 1.0,
            config = config,
            earlyExitLossDb = earlyExitLossDb,
        )
        val centralQuality = qualityFromLoss(centralTrace.lossDb, linkBudgetDb, fadeRangeDb)
        val directRayCount = chooseDirectRayCount(
            centralQuality = centralQuality,
            centralObstructionLossDb = centralTrace.obstructionLossDb,
            baseRayCount = config.baseRayCount,
            maxRaySegments = config.maxRaySegments,
        )
        val directPaths = mutableListOf(centralTrace)
        for (offset in directOffsets(basis, fresnelRadius, directRayCount).drop(1)) {
            directPaths += tracePath(
                sampler = sampler,
                points = listOf(start.offset(offset.vector), end.offset(offset.vector)),
                addedLossDb = 0.0,
                weight = offset.weight,
                config = config,
                earlyExitLossDb = earlyExitLossDb,
            )
        }

        val remainingSegments = (config.maxRaySegments.coerceAtLeast(1) - directPaths.sumOf { it.segments }).coerceAtLeast(0)
        val detourPaths = if (
            config.diffractionEnabled &&
            remainingSegments >= 2 &&
            shouldTryDiffraction(centralQuality, centralTrace.obstructionLossDb)
        ) {
            detourPaths(
                sampler = sampler,
                start = start,
                end = end,
                basis = basis,
                fresnelRadius = fresnelRadius,
                maxPaths = remainingSegments / 2,
                config = config,
                earlyExitLossDb = earlyExitLossDb,
            )
        } else {
            emptyList()
        }

        val directPower = weightedAveragePower(directPaths)
        val detourPower = weightedAveragePower(detourPaths)
        val combinedPower = directPower + detourPower * DIFFRACTED_POWER_WEIGHT
        val rawCombinedLossDb = powerToLossDb(combinedPower)
        val bestCandidateLossDb = (directPaths + detourPaths).minOfOrNull { it.lossDb } ?: distanceLossDb
        val totalLossDb = rawCombinedLossDb.coerceAtLeast(bestCandidateLossDb - MAX_COMBINING_GAIN_DB)
        val quality = qualityFromLoss(totalLossDb, linkBudgetDb, fadeRangeDb)
        val directLossDb = powerToLossDb(directPower)
        val diffractedLossDb = if (detourPaths.isNotEmpty()) powerToLossDb(detourPower) else null
        val visitedBlocks = directPaths.sumOf { it.visitedBlocks } + detourPaths.sumOf { it.visitedBlocks }
        val raySegments = directPaths.sumOf { it.segments } + detourPaths.sumOf { it.segments }

        return SignalPropagationResult(
            quality = quality,
            distanceBlocks = directDistance,
            effectiveDistanceBlocks = distanceFromLossDb(totalLossDb),
            distanceLossDb = distanceLossDb,
            obstructionLossDb = (totalLossDb - distanceLossDb).coerceAtLeast(0.0),
            totalLossDb = totalLossDb,
            maxLossDb = maxLossDb,
            directLossDb = directLossDb,
            diffractedLossDb = diffractedLossDb,
            raySegments = raySegments,
            visitedBlocks = visitedBlocks,
        )
    }

    fun distanceLossDb(distanceBlocks: Double): Double {
        val normalized = max(distanceBlocks, REFERENCE_DISTANCE_BLOCKS) / REFERENCE_DISTANCE_BLOCKS
        return 20.0 * log10(normalized)
    }

    fun distanceFromLossDb(lossDb: Double): Double =
        REFERENCE_DISTANCE_BLOCKS * 10.0.pow(lossDb / 20.0)

    private fun chooseDirectRayCount(
        centralQuality: Double,
        centralObstructionLossDb: Double,
        baseRayCount: Int,
        maxRaySegments: Int,
    ): Int {
        val adaptiveCount = when {
            centralObstructionLossDb <= 0.0 && centralQuality >= 0.75 -> 3
            centralQuality >= 0.45 -> 5
            else -> 9
        }
        return max(baseRayCount, adaptiveCount).coerceIn(1, maxRaySegments.coerceAtLeast(1))
    }

    private fun shouldTryDiffraction(centralQuality: Double, centralObstructionLossDb: Double): Boolean =
        centralObstructionLossDb > 0.0 && centralQuality < 0.95

    private fun detourPaths(
        sampler: SignalBlockLossSampler,
        start: SignalPoint,
        end: SignalPoint,
        basis: RayBasis,
        fresnelRadius: Double,
        maxPaths: Int,
        config: SignalPropagationConfig,
        earlyExitLossDb: Double,
    ): List<PathTrace> {
        if (maxPaths <= 0) {
            return emptyList()
        }

        val midpoint = start.midpoint(end)
        val offsetDistance = max(config.diffractionOffsetBlocks, fresnelRadius * 1.75)
        val directions = listOf(
            WORLD_UP,
            basis.u,
            basis.u.negate(),
            basis.v,
            basis.v.negate(),
            WORLD_UP.add(basis.u).normalizeOrNull(),
            WORLD_UP.add(basis.u.negate()).normalizeOrNull(),
        ).filterNotNull()

        return directions.take(maxPaths).map { direction ->
            val waypoint = midpoint.offset(direction.scale(offsetDistance))
            tracePath(
                sampler = sampler,
                points = listOf(start, waypoint, end),
                addedLossDb = config.diffractionPenaltyDb,
                weight = 0.35,
                config = config,
                earlyExitLossDb = earlyExitLossDb,
            )
        }
    }

    private fun directOffsets(basis: RayBasis, fresnelRadius: Double, count: Int): List<RayOffset> {
        val radius = max(0.35, fresnelRadius * 0.55)
        val diagonalRadius = radius * 0.75
        val candidates = listOf(
            RayOffset(Vector3.ZERO, 1.0),
            RayOffset(basis.u.scale(radius), 0.62),
            RayOffset(basis.u.scale(-radius), 0.62),
            RayOffset(basis.v.scale(radius), 0.62),
            RayOffset(basis.v.scale(-radius), 0.62),
            RayOffset(basis.u.add(basis.v).normalize().scale(diagonalRadius), 0.38),
            RayOffset(basis.u.add(basis.v.negate()).normalize().scale(diagonalRadius), 0.38),
            RayOffset(basis.u.negate().add(basis.v).normalize().scale(diagonalRadius), 0.38),
            RayOffset(basis.u.negate().add(basis.v.negate()).normalize().scale(diagonalRadius), 0.38),
        )
        return candidates.take(count.coerceAtLeast(1))
    }

    private fun tracePath(
        sampler: SignalBlockLossSampler,
        points: List<SignalPoint>,
        addedLossDb: Double,
        weight: Double,
        config: SignalPropagationConfig,
        earlyExitLossDb: Double,
    ): PathTrace {
        var pathLength = 0.0
        var obstructionLossDb = 0.0
        var visitedBlocks = 0
        val segments = (points.size - 1).coerceAtLeast(0)

        for (index in 0 until segments) {
            val segment = traceSegment(
                sampler = sampler,
                start = points[index],
                end = points[index + 1],
                config = config,
                earlyExitLossDb = earlyExitLossDb,
            )
            pathLength += segment.lengthBlocks
            obstructionLossDb += segment.obstructionLossDb
            visitedBlocks += segment.visitedBlocks
        }

        val lossDb = distanceLossDb(pathLength) + obstructionLossDb + addedLossDb
        return PathTrace(
            lossDb = lossDb,
            obstructionLossDb = obstructionLossDb + addedLossDb,
            weight = weight,
            segments = segments,
            visitedBlocks = visitedBlocks,
        )
    }

    private fun traceSegment(
        sampler: SignalBlockLossSampler,
        start: SignalPoint,
        end: SignalPoint,
        config: SignalPropagationConfig,
        earlyExitLossDb: Double,
    ): SegmentTrace {
        val delta = end.minus(start)
        val rayLength = delta.length()
        if (rayLength <= 0.0) {
            return SegmentTrace(0.0, 0.0, 0)
        }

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
        var obstructionLossDb = 0.0
        val maxBlocks = config.maxBlocksPerSegment.coerceAtLeast(1)
        val multiplier = config.obstructionLossMultiplier.coerceAtLeast(0.0)

        while (t < 1.0 && visitedBlocks < maxBlocks) {
            val isEndBlock = blockX == endBlockX && blockY == endBlockY && blockZ == endBlockZ
            val nextT = if (isEndBlock) 1.0 else min(min(tMaxX, tMaxY), min(tMaxZ, 1.0))
            val segmentLength = ((nextT - t).coerceAtLeast(0.0)) * rayLength
            if (segmentLength > 0.0 && sampler.isAvailable(blockX, blockY, blockZ)) {
                obstructionLossDb += sampler.lossDbPerBlock(blockX, blockY, blockZ) * segmentLength * multiplier
            }
            visitedBlocks += 1

            if (obstructionLossDb > earlyExitLossDb || nextT >= 1.0 || isEndBlock) {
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
        }

        return SegmentTrace(obstructionLossDb, rayLength, visitedBlocks)
    }

    private fun fresnelRadiusBlocks(distanceBlocks: Double, frequencyMhz: Double): Double {
        val frequencyHz = frequencyMhz.coerceAtLeast(1.0) * 1_000_000.0
        val wavelengthMeters = LIGHT_SPEED_METERS_PER_SECOND / frequencyHz
        return sqrt(wavelengthMeters * distanceBlocks.coerceAtLeast(0.0) / 4.0)
    }

    private fun qualityFromLoss(totalLossDb: Double, linkBudgetDb: Double, fadeRangeDb: Double): Double =
        ((linkBudgetDb - totalLossDb) / fadeRangeDb).coerceIn(0.0, 1.0)

    private fun weightedAveragePower(paths: List<PathTrace>): Double {
        if (paths.isEmpty()) {
            return 0.0
        }
        val totalWeight = paths.sumOf { it.weight }.coerceAtLeast(0.0001)
        return paths.sumOf { it.weight * lossToPower(it.lossDb) } / totalWeight
    }

    private fun lossToPower(lossDb: Double): Double =
        10.0.pow(-lossDb / 10.0)

    private fun powerToLossDb(power: Double): Double =
        if (power <= 0.0) Double.POSITIVE_INFINITY else -10.0 * log10(power)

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

    private data class SegmentTrace(
        val obstructionLossDb: Double,
        val lengthBlocks: Double,
        val visitedBlocks: Int,
    )

    private data class PathTrace(
        val lossDb: Double,
        val obstructionLossDb: Double,
        val weight: Double,
        val segments: Int,
        val visitedBlocks: Int,
    )

    private data class RayOffset(
        val vector: Vector3,
        val weight: Double,
    )

    private data class RayBasis(
        val u: Vector3,
        val v: Vector3,
    ) {
        companion object {
            fun forLine(start: SignalPoint, end: SignalPoint): RayBasis {
                val direction = end.minus(start).normalizeOrNull() ?: Vector3(1.0, 0.0, 0.0)
                val primary = direction.cross(WORLD_UP).normalizeOrNull()
                    ?: direction.cross(Vector3(1.0, 0.0, 0.0)).normalizeOrNull()
                    ?: Vector3(0.0, 0.0, 1.0)
                val secondary = direction.cross(primary).normalizeOrNull() ?: WORLD_UP
                return RayBasis(primary, secondary)
            }
        }
    }

    private data class Vector3(
        val x: Double,
        val y: Double,
        val z: Double,
    ) {
        fun length(): Double = sqrt(x * x + y * y + z * z)

        fun add(other: Vector3): Vector3 =
            Vector3(x + other.x, y + other.y, z + other.z)

        fun scale(value: Double): Vector3 =
            Vector3(x * value, y * value, z * value)

        fun negate(): Vector3 =
            Vector3(-x, -y, -z)

        fun normalize(): Vector3 =
            normalizeOrNull() ?: ZERO

        fun normalizeOrNull(): Vector3? {
            val length = length()
            if (length <= 0.0) {
                return null
            }
            return scale(1.0 / length)
        }

        fun cross(other: Vector3): Vector3 =
            Vector3(
                y * other.z - z * other.y,
                z * other.x - x * other.z,
                x * other.y - y * other.x,
            )

        companion object {
            val ZERO = Vector3(0.0, 0.0, 0.0)
        }
    }

    private fun SignalPoint.minus(other: SignalPoint): Vector3 =
        Vector3(x - other.x, y - other.y, z - other.z)

    private fun SignalPoint.distanceTo(other: SignalPoint): Double =
        minus(other).length()

    private fun SignalPoint.midpoint(other: SignalPoint): SignalPoint =
        SignalPoint((x + other.x) * 0.5, (y + other.y) * 0.5, (z + other.z) * 0.5)

    private fun SignalPoint.offset(vector: Vector3): SignalPoint =
        SignalPoint(x + vector.x, y + vector.y, z + vector.z)

    private val WORLD_UP = Vector3(0.0, 1.0, 0.0)
}
