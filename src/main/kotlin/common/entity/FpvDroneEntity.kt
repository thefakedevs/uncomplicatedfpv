package ru.lavafrai.uncomplicatedfpv.common.entity

import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.EntityType
import net.minecraft.world.level.Level

class FpvDroneEntity(
    type: EntityType<DroneEntity>,
    level: Level,
) : AddonDroneEntity(type, level) {
    override fun allowedAttachments(): Set<ResourceLocation> {
        return ALLOWED_ATTACHMENTS
    }

    private companion object {
        private val ALLOWED_ATTACHMENTS = setOf(
            ResourceLocation.fromNamespaceAndPath("superbwarfare", "rpg_rocket_standard"),
            ResourceLocation.fromNamespaceAndPath("superbwarfare", "rpg_rocket_tbg"),
            ResourceLocation.fromNamespaceAndPath("superbwarfare", "mortar_shell"),
        )
    }
}
