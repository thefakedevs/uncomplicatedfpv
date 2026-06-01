package ru.lavafrai.uncomplicatedfpv.client.renderer

import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity
import com.atsuishio.superbwarfare.init.ModItems
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import com.mojang.math.Axis
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.Mth
import net.minecraft.world.item.ItemStack
import net.minecraftforge.registries.ForgeRegistries
import ru.lavafrai.uncomplicatedfpv.client.model.AddonDroneModel
import ru.lavafrai.uncomplicatedfpv.entity.AddonDroneEntity
import ru.lavafrai.uncomplicatedfpv.entity.FpvDroneEntity
import ru.lavafrai.uncomplicatedfpv.entity.MavicDroneWithDropEntity
import software.bernie.geckolib.cache.`object`.GeoBone
import software.bernie.geckolib.renderer.GeoEntityRenderer
import java.lang.reflect.Field

class AddonDroneRenderer<T : AddonDroneEntity>(context: EntityRendererProvider.Context) :
    GeoEntityRenderer<T>(context, AddonDroneModel<T>()) {
    init {
        shadowRadius = 0.25f
    }

    override fun getRenderType(animatable: T, texture: ResourceLocation, bufferSource: MultiBufferSource?, partialTick: Float): RenderType =
        RenderType.entityTranslucent(getTextureLocation(animatable))

    override fun render(entity: T, entityYaw: Float, partialTicks: Float, poseStack: PoseStack, buffer: MultiBufferSource, packedLight: Int) {
        poseStack.pushPose()
        poseStack.mulPose(Axis.YP.rotationDegrees(-entity.getYaw(partialTicks)))
        poseStack.mulPose(Axis.XP.rotationDegrees(entity.getBodyPitch(partialTicks)))
        poseStack.mulPose(Axis.ZP.rotationDegrees(entity.getRoll(partialTicks)))
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight)
        poseStack.popPose()
    }

    override fun renderRecursively(
        poseStack: PoseStack,
        animatable: T,
        bone: GeoBone,
        renderType: RenderType,
        bufferSource: MultiBufferSource,
        buffer: VertexConsumer,
        isReRender: Boolean,
        partialTick: Float,
        packedLight: Int,
        packedOverlay: Int,
        red: Float,
        green: Float,
        blue: Float,
        alpha: Float,
    ) {
        val name = bone.name
        if (animatable is FpvDroneEntity && name.startsWith("snarad_")) {
            val ammoType = getCurrentAmmoType(animatable)
            val shouldShow = when (name) {
                "snarad_mortar" -> ammoType == "superbwarfare:mortar_shell"
                "snarad_rpg-7tbg" -> ammoType == "superbwarfare:rpg_rocket_tbg"
                "snarad_rpg-7vm" -> ammoType == "superbwarfare:rpg_rocket_standard"
                else -> false
            }
            bone.setHidden(!hasAmmo(animatable) || !shouldShow)
        } else if (name == "snarad") {
            bone.setHidden(!hasAmmo(animatable))
        }

        if (name == "granade1" || name == "granade2") {
            bone.setHidden(if (animatable is MavicDroneWithDropEntity && isGrenadeAttached(animatable)) {
                val ammo = getAmmoCount(animatable)
                if (name == "granade1") ammo < 1 else ammo < 2
            } else {
                true
            })
        }

        if (!animatable.onGround() && isRotorBone(name)) {
            bone.setRotY((System.currentTimeMillis() % 36_000_000L) / 12.0f)
        }
        if (name == "camera") {
            bone.setRotX(Math.toRadians(-Mth.clamp(getControllerPitch(animatable, partialTick), -90.0f, 90.0f).toDouble()).toFloat())
        }
        super.renderRecursively(poseStack, animatable, bone, renderType, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha)
    }

    private fun getAmmoCount(entity: T): Int =
        try {
            AddonDroneEntity.getAmmoAccessor()?.let { return entity.entityData.get(it) }
            val field = findVehicleAmmoField() ?: return 0
            val accessor = field.get(null) as? EntityDataAccessor<Int> ?: return 0
            entity.entityData.get(accessor)
        } catch (_: Exception) {
            0
        }

    private fun isGrenadeAttached(entity: T): Boolean =
        try {
            val display = AddonDroneEntity.getDisplayEntityAccessor()?.let { entity.entityData.get(it) }
            if (!display.isNullOrEmpty() && (display.contains("rgo_grenade") || display == "superbwarfare:rgo_grenade")) {
                true
            } else {
                val currentItem = getCurrentItem(entity)
                ForgeRegistries.ITEMS.getKey(currentItem.item)?.toString() == "superbwarfare:rgo_grenade"
            }
        } catch (_: Exception) {
            false
        }

    private fun getCurrentAmmoType(entity: T): String {
        try {
            getCurrentItem(entity).takeIf { !it.isEmpty }?.let {
                return ForgeRegistries.ITEMS.getKey(it.item)?.toString().orEmpty()
            }
            val display = AddonDroneEntity.getDisplayEntityAccessor()?.let { entity.entityData.get(it) }
            if (!display.isNullOrEmpty() && display.startsWith("superbwarfare:")) {
                return display
            }
        } catch (_: Exception) {
        }
        return ""
    }

    private fun hasAmmo(entity: T): Boolean =
        try {
            val displayAccessor = displayEntityField()?.get(null) as? EntityDataAccessor<String>
            val displayEntity = displayAccessor?.let { entity.entityData.get(it) }
            !displayEntity.isNullOrEmpty() || !getCurrentItem(entity).isEmpty
        } catch (_: Exception) {
            false
        }

    private fun getCurrentItem(entity: T): ItemStack =
        (currentItemField()?.get(entity) as? ItemStack) ?: ItemStack.EMPTY

    private fun getControllerPitch(animatable: T, partialTick: Float): Float {
        val player = Minecraft.getInstance().player ?: return 0.0f
        if (isLinkedMonitor(player.mainHandItem, animatable)) {
            return Mth.lerp(partialTick, player.xRotO, player.xRot)
        }

        for (slot in 0 until player.inventory.containerSize) {
            if (isLinkedMonitor(player.inventory.getItem(slot), animatable)) {
                return Mth.lerp(partialTick, player.xRotO, player.xRot)
            }
        }
        return 0.0f
    }

    private fun isLinkedMonitor(stack: ItemStack, animatable: T): Boolean {
        if (stack.item != ModItems.MONITOR.get()) return false
        val tag = stack.tag ?: return false
        return tag.getBoolean("Using") && tag.getBoolean("Linked") && tag.getString("LinkedDrone") == animatable.stringUUID
    }

    companion object {
        private var currentItemField: Field? = null
        private var currentItemFieldInitialized = false
        private var displayEntityField: Field? = null
        private var displayEntityFieldInitialized = false

        @Synchronized
        private fun currentItemField(): Field? {
            if (!currentItemFieldInitialized) {
                currentItemField = runCatching { DroneEntity::class.java.getDeclaredField("currentItem").also { it.isAccessible = true } }.getOrNull()
                currentItemFieldInitialized = true
            }
            return currentItemField
        }

        @Synchronized
        private fun displayEntityField(): Field? {
            if (!displayEntityFieldInitialized) {
                displayEntityField = runCatching { DroneEntity::class.java.getDeclaredField("DISPLAY_ENTITY").also { it.isAccessible = true } }.getOrNull()
                displayEntityFieldInitialized = true
            }
            return displayEntityField
        }

        private fun findVehicleAmmoField(): Field? =
            runCatching { DroneEntity::class.java.superclass?.getDeclaredField("AMMO")?.also { it.isAccessible = true } }.getOrNull()
                ?: runCatching {
                    Class.forName("com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity")
                        .getDeclaredField("AMMO")
                        .also { it.isAccessible = true }
                }.getOrNull()

        private fun isRotorBone(name: String): Boolean =
            name in setOf("wingFL", "wingFR", "wingBL", "wingBR", "rotor_fl", "rotor_fr", "rotor_bl", "rotor_br", "rotor_left", "rotor_right")
    }
}
