package ru.lavafrai.uncomplicatedfpv.util

import com.atsuishio.superbwarfare.tools.EntityFindUtil
import net.minecraft.world.entity.Entity
import ru.lavafrai.uncomplicatedfpv.config.ServerConfig
import ru.lavafrai.uncomplicatedfpv.entity.RebSignalInterference
import ru.lavafrai.uncomplicatedfpv.entity.RebEntity
import ru.lavafrai.uncomplicatedfpv.entity.RebMiniEntity
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

object RebUtils {
    @JvmStatic
    fun getRebFactor(entity: Entity): Double {
        val rebRadius = ServerConfig.REB_RADIUS!!.get()
        val rebMiniRadius = ServerConfig.REB_MINI_RADIUS!!.get()
        var maxFactor = 0.0

        for (candidate in EntityFindUtil.getEntities(entity.level()).all) {
            when (candidate) {
                is RebEntity -> if (!candidate.isRemoved && candidate.isEnabled()) {
                    val distance = sqrt(entity.distanceToSqr(candidate))
                    if (distance <= rebRadius) {
                        maxFactor = max(maxFactor, RebSignalInterference.factorAtDistance(distance, rebRadius))
                    }
                }
                is RebMiniEntity -> if (!candidate.isRemoved && candidate.isEnabled()) {
                    val distance = sqrt(entity.distanceToSqr(candidate))
                    if (distance <= rebMiniRadius) {
                        maxFactor = max(maxFactor, RebSignalInterference.factorAtDistance(distance, rebMiniRadius))
                    }
                }
            }
        }

        return min(1.0, maxFactor)
    }

    @JvmStatic
    fun isInRebZone(entity: Entity): Boolean = getRebFactor(entity) > 0.0

    @JvmStatic
    fun isFullyJammed(entity: Entity): Boolean = getRebFactor(entity) >= 0.9
}
