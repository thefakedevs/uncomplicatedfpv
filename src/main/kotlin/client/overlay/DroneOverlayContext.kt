package ru.lavafrai.uncomplicatedfpv.client.overlay

import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.tools.EntityFindUtil
import net.minecraft.client.Minecraft
import net.minecraft.client.player.LocalPlayer
import ru.lavafrai.uncomplicatedfpv.config.ServerConfig
import ru.lavafrai.uncomplicatedfpv.entity.AddonDroneEntity
import ru.lavafrai.uncomplicatedfpv.entity.DroneSignalModel
import ru.lavafrai.uncomplicatedfpv.entity.DroneSignalRules
import ru.lavafrai.uncomplicatedfpv.entity.FpvDroneEntity
import ru.lavafrai.uncomplicatedfpv.entity.MavicDroneNoDropEntity
import ru.lavafrai.uncomplicatedfpv.entity.MavicDroneWithDropEntity
import kotlin.math.sqrt

data class DroneOverlayContext(
    val player: LocalPlayer,
    val drone: AddonDroneEntity,
    val distanceFromOperator: Double,
) {
    val noiseIntensity: Float
        get() = when (drone) {
            is FpvDroneEntity -> fpvNoiseIntensity(signalQuality)
            is MavicDroneWithDropEntity, is MavicDroneNoDropEntity -> mavicNoiseIntensity(signalQuality)
            else -> 0.0f
        }

    val signalBlackoutIntensity: Float
        get() {
            if (drone is FpvDroneEntity && ServerConfig.FPV_ENABLE_NOISE_EFFECT?.get() != true) {
                return 0.0f
            }
            val maxDistance = DroneSignalRules.maxDistance(drone) ?: return 0.0f
            return blackoutIntensity(signalQuality, maxDistance)
        }

    val signalQuality: Double
        get() = drone.getSignalQuality()

    val signalLost: Boolean
        get() = drone.isSignalLost()

    companion object {
        fun current(mc: Minecraft = Minecraft.getInstance()): DroneOverlayContext? {
            val player = mc.player ?: return null
            val stack = player.mainHandItem
            if (!stack.`is`(ModItems.MONITOR.get())) {
                return null
            }
            val tag = stack.tag ?: return null
            if (!tag.getBoolean("Using") || !tag.getBoolean("Linked")) {
                return null
            }
            val drone = EntityFindUtil.findDrone(player.level(), tag.getString("LinkedDrone")) as? AddonDroneEntity ?: return null
            return DroneOverlayContext(player, drone, distanceFromOperator(player, drone))
        }

        private fun distanceFromOperator(player: LocalPlayer, drone: AddonDroneEntity): Double {
            val operatorPos = drone.getOperatorPosition() ?: player.getEyePosition()
            return sqrt(drone.position().distanceToSqr(operatorPos))
        }

        private fun fpvNoiseIntensity(quality: Double): Float {
            if (ServerConfig.FPV_ENABLE_NOISE_EFFECT?.get() != true) {
                return 0.0f
            }
            val minDistance = ServerConfig.FPV_NOISE_MIN_DISTANCE!!.get()
            val maxDistance = ServerConfig.FPV_NOISE_MAX_DISTANCE!!.get()
            if (maxDistance <= minDistance) {
                return 0.0f
            }
            val signalMaxDistance = ServerConfig.FPV_MAX_DISTANCE!!.get()
            val startQuality = qualityAtDistance(minDistance, signalMaxDistance)
            val endQuality = qualityAtDistance(maxDistance, signalMaxDistance)
            val raw = intensityBetweenQualities(quality, startQuality, endQuality)
            val multiplier = ServerConfig.FPV_NOISE_INTENSITY_MULTIPLIER!!.get()
            return (raw * multiplier).coerceIn(0.0, 1.0).toFloat()
        }

        private fun mavicNoiseIntensity(quality: Double): Float {
            val minDistance = ServerConfig.MAVIC_SIGNAL_LOSS_DISTANCE!!.get()
            val maxDistance = ServerConfig.MAVIC_MAX_DISTANCE!!.get()
            if (maxDistance <= minDistance) {
                return 0.0f
            }
            val startQuality = qualityAtDistance(minDistance, maxDistance)
            val endQuality = qualityAtDistance(maxDistance, maxDistance)
            return intensityBetweenQualities(quality, startQuality, endQuality).toFloat()
        }

        private fun blackoutIntensity(quality: Double, maxDistance: Double): Float {
            val percent = ServerConfig.NOISE_BLACKOUT_DISTANCE_PERCENT?.get() ?: 3.0
            if (maxDistance <= 0.0 || percent <= 0.0) {
                return 0.0f
            }
            val blackoutDistance = maxDistance * (percent.coerceIn(0.0, 25.0) / 100.0)
            if (blackoutDistance <= 0.0) {
                return 0.0f
            }
            val startDistance = maxDistance - blackoutDistance
            val startQuality = qualityAtDistance(startDistance, maxDistance)
            val raw = intensityBetweenQualities(quality, startQuality, 0.0)
            return (raw * raw).toFloat()
        }

        private fun qualityAtDistance(distance: Double, maxDistance: Double): Double {
            if (maxDistance <= 0.0) {
                return 1.0
            }
            val linkBudgetDb = DroneSignalModel.distanceLossDb(maxDistance) +
                (ServerConfig.SIGNAL_LINK_MARGIN_DB?.get() ?: 4.0)
            val fadeRangeDb = (ServerConfig.SIGNAL_FADE_RANGE_DB?.get() ?: 20.0).coerceAtLeast(1.0)
            return ((linkBudgetDb - DroneSignalModel.distanceLossDb(distance)) / fadeRangeDb).coerceIn(0.0, 1.0)
        }

        private fun intensityBetweenQualities(quality: Double, startQuality: Double, endQuality: Double): Double {
            val span = (startQuality - endQuality).coerceAtLeast(0.0001)
            return ((startQuality - quality) / span).coerceIn(0.0, 1.0)
        }
    }
}
