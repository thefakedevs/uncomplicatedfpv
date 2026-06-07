package ru.lavafrai.uncomplicatedfpv.entity

import com.atsuishio.superbwarfare.tools.EntityFindUtil
import net.minecraft.world.entity.Entity
import ru.lavafrai.uncomplicatedfpv.config.ServerConfig
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

data class RebInterferenceSample(
    val factor: Double,
    val lossDb: Double,
)

object RebSignalInterference {
    fun evaluate(entity: Entity): RebInterferenceSample {
        val largeRadius = ServerConfig.REB_RADIUS?.get() ?: 100.0
        val miniRadius = ServerConfig.REB_MINI_RADIUS?.get() ?: 50.0
        val largeMaxLossDb = ServerConfig.REB_SIGNAL_LOSS_DB?.get() ?: 36.0
        val miniMaxLossDb = ServerConfig.REB_MINI_SIGNAL_LOSS_DB?.get() ?: 24.0
        var strongestFactor = 0.0
        var strongestLossDb = 0.0

        for (candidate in EntityFindUtil.getEntities(entity.level()).all) {
            when (candidate) {
                is RebEntity -> if (!candidate.isRemoved && candidate.isEnabled()) {
                    val factor = factorAtDistance(sqrt(entity.distanceToSqr(candidate)), largeRadius)
                    strongestFactor = max(strongestFactor, factor)
                    strongestLossDb = max(strongestLossDb, lossDb(factor, largeMaxLossDb))
                }
                is RebMiniEntity -> if (!candidate.isRemoved && candidate.isEnabled()) {
                    val factor = factorAtDistance(sqrt(entity.distanceToSqr(candidate)), miniRadius)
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
        if (radius <= 0.0 || distance > radius) {
            return 0.0
        }
        val normalized = (distance / radius).coerceIn(0.0, 1.0)
        val factor = 1.0 - normalized
        return factor * factor
    }

    fun lossDb(factor: Double, maxLossDb: Double): Double =
        factor.coerceIn(0.0, 1.0) * maxLossDb.coerceAtLeast(0.0)
}
