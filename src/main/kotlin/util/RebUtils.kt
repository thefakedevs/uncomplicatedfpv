package ru.lavafrai.uncomplicatedfpv.util

import com.atsuishio.superbwarfare.tools.EntityFindUtil
import net.minecraft.world.entity.Entity
import ru.lavafrai.uncomplicatedfpv.entity.RebSignalInterference
import ru.lavafrai.uncomplicatedfpv.entity.RebEntity
import ru.lavafrai.uncomplicatedfpv.entity.RebMiniEntity
import kotlin.math.max
import kotlin.math.min

object RebUtils {
    @JvmStatic
    fun getRebFactor(entity: Entity): Double {
        val rebRadius = RebSignalInterference.largeHalfSize()
        val rebMiniRadius = RebSignalInterference.miniHalfSize()
        var maxFactor = 0.0

        val loadedEntities = EntityFindUtil.getEntities(entity.level())?.all ?: emptyList()
        for (candidate in loadedEntities) {
            when (candidate) {
                is RebEntity -> if (!candidate.isRemoved && candidate.isEnabled()) {
                    val distance = RebSignalInterference.cubeDistance(entity.x, entity.y, entity.z, candidate.x, candidate.y, candidate.z)
                    if (distance <= RebSignalInterference.maxInfluenceDistance(rebRadius)) {
                        maxFactor = max(maxFactor, RebSignalInterference.factorAtDistance(distance, rebRadius))
                    }
                }
                is RebMiniEntity -> if (!candidate.isRemoved && candidate.isEnabled()) {
                    val distance = RebSignalInterference.cubeDistance(entity.x, entity.y, entity.z, candidate.x, candidate.y, candidate.z)
                    if (distance <= RebSignalInterference.maxInfluenceDistance(rebMiniRadius)) {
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
