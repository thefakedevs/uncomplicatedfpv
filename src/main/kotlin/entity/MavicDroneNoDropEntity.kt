package ru.lavafrai.uncomplicatedfpv.entity

import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.EntityType
import net.minecraft.world.level.Level
import ru.lavafrai.uncomplicatedfpv.UncomplicatedFpv

class MavicDroneNoDropEntity(type: EntityType<out DroneEntity>, level: Level) : AddonDroneEntity(type, level) {
    override fun getModelResource(): ResourceLocation = UncomplicatedFpv.id("geo/mavic_drone_no_drop.geo.json")

    override fun getTextureResource(): ResourceLocation = UncomplicatedFpv.id("textures/entity/mavic_drone.png")

    override fun getAllowedAttachments(): Set<String> = emptySet()

    override fun baseTick() {
        val hadFire = fire
        fire = false
        if (!level().isClientSide && isSignalLost()) {
            prepareSignalLostFallTick()
        }
        super.baseTick()
        if (hadFire) {
            fire = false
        }
        if (!level().isClientSide && isSignalLost()) {
            applySignalLostFall(MAVIC_FAILSAFE_GRAVITY, MAVIC_FAILSAFE_AIR_DRAG, MAVIC_MAX_FAILSAFE_FALL_SPEED)
        }
    }

    companion object {
        private const val MAVIC_FAILSAFE_GRAVITY = 0.055
        private const val MAVIC_FAILSAFE_AIR_DRAG = 0.985
        private const val MAVIC_MAX_FAILSAFE_FALL_SPEED = 1.25
    }
}
