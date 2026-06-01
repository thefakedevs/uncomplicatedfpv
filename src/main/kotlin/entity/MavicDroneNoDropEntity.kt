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
        super.baseTick()
        if (hadFire) {
            fire = false
        }
    }
}
