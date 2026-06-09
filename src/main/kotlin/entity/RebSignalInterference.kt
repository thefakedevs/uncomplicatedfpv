package ru.lavafrai.uncomplicatedfpv.entity

import com.atsuishio.superbwarfare.tools.EntityFindUtil
import net.minecraft.world.entity.Entity
import ru.lavafrai.uncomplicatedfpv.config.ServerConfig
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

data class RebInterferenceSample(
    val factor: Double,
    val lossDb: Double,
)

object RebSignalInterference {
    private const val FALLOFF_WIDTH_RATIO = 0.8
    private const val MAX_FALLOFF_WIDTH_BLOCKS = 20.0

    fun evaluate(entity: Entity): RebInterferenceSample {
        val largeRadius = largeHalfSize()
        val miniRadius = miniHalfSize()
        val largeMaxLossDb = ServerConfig.REB_SIGNAL_LOSS_DB?.get() ?: 60.0
        val miniMaxLossDb = ServerConfig.REB_MINI_SIGNAL_LOSS_DB?.get() ?: 70.0
        var strongestFactor = 0.0
        var strongestLossDb = 0.0

        for (candidate in EntityFindUtil.getEntities(entity.level()).all) {
            when (candidate) {
                is RebEntity -> if (!candidate.isRemoved && candidate.isEnabled()) {
                    val distance = cubeDistance(entity, candidate)
                    val factor = factorAtDistance(distance, largeRadius)
                    strongestFactor = max(strongestFactor, factor)
                    strongestLossDb = max(strongestLossDb, lossDb(factor, largeMaxLossDb))
                }
                is RebMiniEntity -> if (!candidate.isRemoved && candidate.isEnabled()) {
                    val distance = cubeDistance(entity, candidate)
                    val factor = factorAtDistance(distance, miniRadius)
                    strongestFactor = max(strongestFactor, factor)
                    strongestLossDb = max(strongestLossDb, lossDb(factor, miniMaxLossDb))
                }
            }
        }

        return RebInterferenceSample(
            factor = min(1.0, strongestFactor),
            lossDb = strongestLossDb,
        )
    }

    fun factorAtDistance(distance: Double, radius: Double): Double {
        if (radius <= 0.0) {
            return 0.0
        }
        if (distance <= radius) {
            return 1.0
        }
        val normalizedFalloff = ((distance - radius) / falloffWidth(radius)).coerceIn(0.0, 1.0)
        val smooth = normalizedFalloff * normalizedFalloff * (3.0 - 2.0 * normalizedFalloff)
        return 1.0 - smooth
    }

    fun lossDb(factor: Double, maxLossDb: Double): Double =
        factor.coerceIn(0.0, 1.0) * maxLossDb.coerceAtLeast(0.0)

    fun largeHalfSize(): Double =
        ((ServerConfig.REB_CUBE_SIZE?.get() ?: 50.0) * 0.5).coerceAtLeast(0.5)

    fun miniHalfSize(): Double =
        ((ServerConfig.REB_MINI_CUBE_SIZE?.get() ?: 20.0) * 0.5).coerceAtLeast(0.5)

    fun maxInfluenceDistance(radius: Double): Double =
        if (radius <= 0.0) 0.0 else radius + falloffWidth(radius)

    private fun falloffWidth(radius: Double): Double =
        min(radius * FALLOFF_WIDTH_RATIO, MAX_FALLOFF_WIDTH_BLOCKS).coerceAtLeast(1.0)

    fun cubeDistance(
        ax: Double,
        ay: Double,
        az: Double,
        bx: Double,
        by: Double,
        bz: Double,
    ): Double =
        max(max(abs(ax - bx), abs(ay - by)), abs(az - bz))

    private fun cubeDistance(entity: Entity, candidate: Entity): Double =
        cubeDistance(entity.x, entity.y, entity.z, candidate.x, candidate.y, candidate.z)
}
