package ru.lavafrai.uncomplicatedfpv.entity

import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.EntityType
import net.minecraft.world.level.Level
import ru.lavafrai.uncomplicatedfpv.UncomplicatedFpv

class FpvDroneEntity(type: EntityType<out DroneEntity>, level: Level) : AddonDroneEntity(type, level) {
    override fun getModelResource(): ResourceLocation = UncomplicatedFpv.id("geo/fpv_drone.geo.json")

    override fun getTextureResource(): ResourceLocation = UncomplicatedFpv.id("textures/entity/fpv_drone.png")

    override fun getAllowedAttachments(): Set<String> = ALLOWED_ATTACHMENTS

    companion object {
        private val ALLOWED_ATTACHMENTS = setOf(
            "superbwarfare:rpg_rocket_standard",
            "superbwarfare:rpg_rocket_tbg",
            "superbwarfare:mortar_shell",
        )
    }
}
