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
        val maxDistance = maxDistance(drone) ?: return 100
        val distance = distanceFromOrigin(drone, origin) ?: return 100
        return signalPercent(distance, maxDistance)
    }

    fun signalPercent(distance: Double, maxDistance: Double): Int {
        if (maxDistance <= 0.0) {
            return 100
        }
        return ((1.0 - distance / maxDistance).coerceIn(0.0, 1.0) * 100.0).roundToInt()
    }

    fun isPastMaxDistance(drone: AddonDroneEntity, origin: Vec3?): Boolean {
        val maxDistance = maxDistance(drone) ?: return false
        val distance = distanceFromOrigin(drone, origin) ?: return false
        return distance > maxDistance
    }
}
