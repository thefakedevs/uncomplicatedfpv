package ru.lavafrai.uncomplicatedfpv.entity

import net.minecraft.world.phys.Vec3
import ru.lavafrai.uncomplicatedfpv.config.ServerConfig

object DroneSignalRules {
    fun maxDistance(drone: AddonDroneEntity): Double? = when (drone) {
        is FpvDroneEntity -> ServerConfig.FPV_MAX_DISTANCE!!.get()
        is MavicDroneWithDropEntity, is MavicDroneNoDropEntity -> ServerConfig.MAVIC_MAX_DISTANCE!!.get()
        else -> null
    }

    fun isPastMaxDistance(drone: AddonDroneEntity, origin: Vec3?): Boolean {
        val maxDistance = maxDistance(drone) ?: return false
        return origin != null && drone.position().distanceToSqr(origin) > maxDistance * maxDistance
    }
}
