package ru.lavafrai.uncomplicatedfpv.client.overlay

import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.tools.EntityFindUtil
import net.minecraft.client.Minecraft
import net.minecraft.client.player.LocalPlayer
import ru.lavafrai.uncomplicatedfpv.config.ServerConfig
import ru.lavafrai.uncomplicatedfpv.entity.AddonDroneEntity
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
            is FpvDroneEntity -> fpvNoiseIntensity(distanceFromOperator)
            is MavicDroneWithDropEntity, is MavicDroneNoDropEntity -> mavicNoiseIntensity(distanceFromOperator)
            else -> 0.0f
        }

    val signalBlackoutIntensity: Float
        get() {
            if (drone is FpvDroneEntity && ServerConfig.FPV_ENABLE_NOISE_EFFECT?.get() != true) {
                return 0.0f
            }
            val maxDistance = DroneSignalRules.maxDistance(drone) ?: return 0.0f
            return blackoutIntensity(distanceFromOperator, maxDistance)
        }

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
            val operatorPos = drone.getOperatorPosition() ?: player.position()
            return sqrt(drone.position().distanceToSqr(operatorPos))
        }

        private fun fpvNoiseIntensity(distance: Double): Float {
            if (ServerConfig.FPV_ENABLE_NOISE_EFFECT?.get() != true) {
                return 0.0f
            }
            val minDistance = ServerConfig.FPV_NOISE_MIN_DISTANCE!!.get()
            val maxDistance = ServerConfig.FPV_NOISE_MAX_DISTANCE!!.get()
            if (maxDistance <= minDistance || distance <= minDistance) {
                return 0.0f
            }
            val raw = ((distance - minDistance) / (maxDistance - minDistance)).coerceIn(0.0, 1.0)
            val multiplier = ServerConfig.FPV_NOISE_INTENSITY_MULTIPLIER!!.get()
            return (raw * multiplier).coerceIn(0.0, 1.0).toFloat()
        }

        private fun mavicNoiseIntensity(distance: Double): Float {
            val minDistance = ServerConfig.MAVIC_SIGNAL_LOSS_DISTANCE!!.get()
            val maxDistance = ServerConfig.MAVIC_MAX_DISTANCE!!.get()
            if (maxDistance <= minDistance || distance <= minDistance) {
                return 0.0f
            }
            return ((distance - minDistance) / (maxDistance - minDistance)).coerceIn(0.0, 1.0).toFloat()
        }

        private fun blackoutIntensity(distance: Double, maxDistance: Double): Float {
            val percent = ServerConfig.NOISE_BLACKOUT_DISTANCE_PERCENT?.get() ?: 3.0
            if (maxDistance <= 0.0 || percent <= 0.0) {
                return 0.0f
            }
            val blackoutDistance = maxDistance * (percent.coerceIn(0.0, 25.0) / 100.0)
            if (blackoutDistance <= 0.0) {
                return 0.0f
            }
            val startDistance = maxDistance - blackoutDistance
            val raw = ((distance - startDistance) / blackoutDistance).coerceIn(0.0, 1.0)
            return (raw * raw).toFloat()
        }
    }
}
