package ru.lavafrai.uncomplicatedfpv.entity

import net.minecraft.world.phys.Vec3
import ru.lavafrai.uncomplicatedfpv.config.ServerConfig
import kotlin.math.roundToInt
import kotlin.math.sqrt

object DroneSignalRules {
    fun maxDistance(drone: AddonDroneEntity): Double? = when (drone) {
        is FpvDroneEntity -> ServerConfig.FPV_MAX_DISTANCE!!.get()
        is MavicDroneWithDropEntity, is MavicDroneNoDropEntity -> ServerConfig.MAVIC_MAX_DISTANCE!!.get()
        else -> null
    }

    fun distanceFromOrigin(drone: AddonDroneEntity, origin: Vec3?): Double? =
        origin?.let { sqrt(drone.position().distanceToSqr(it)) }

    fun signalPercent(drone: AddonDroneEntity, origin: Vec3?): Int {
        return signalPercent(drone.getSignalQuality())
    }

    fun signalPercent(distance: Double, maxDistance: Double): Int {
        if (maxDistance <= 0.0) {
            return 100
        }
        return ((1.0 - distance / maxDistance).coerceIn(0.0, 1.0) * 100.0).roundToInt()
    }

    fun signalPercent(quality: Double): Int =
        (quality.coerceIn(0.0, 1.0) * 100.0).roundToInt()

    fun signalLossRatio(quality: Double): Double =
        (1.0 - quality).coerceIn(0.0, 1.0)

    fun smoothSignalQuality(current: Double, target: Double, smoothing: Double, force: Boolean): Double {
        val clampedTarget = target.coerceIn(0.0, 1.0)
        val clampedSmoothing = smoothing.coerceIn(0.0, 1.0)
        if (force || clampedTarget <= SIGNAL_LOST_QUALITY_THRESHOLD || clampedSmoothing >= 1.0) {
            return clampedTarget
        }
        return current.coerceIn(0.0, 1.0) + (clampedTarget - current.coerceIn(0.0, 1.0)) * clampedSmoothing
    }

    fun isPastMaxDistance(drone: AddonDroneEntity, origin: Vec3?): Boolean {
        if (origin == null) {
            return false
        }
        return drone.getSignalQuality() <= 0.0
    }

    private const val SIGNAL_LOST_QUALITY_THRESHOLD = 0.0001
}
