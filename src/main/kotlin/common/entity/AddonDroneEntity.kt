package ru.lavafrai.uncomplicatedfpv.common.entity

import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity
import com.atsuishio.superbwarfare.init.ModItems
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraftforge.registries.ForgeRegistries
import ru.lavafrai.uncomplicatedfpv.UncomplicatedFpv
import ru.lavafrai.uncomplicatedfpv.common.network.ModNetwork
import ru.lavafrai.uncomplicatedfpv.common.registry.ModItems as FpvItems

open class AddonDroneEntity(
    type: EntityType<DroneEntity>,
    level: Level,
) : DroneEntity(type, level) {
    companion object {
        const val SIGNAL_LOSS_DISTANCE = 512.0
    }

    open fun modelResource(): ResourceLocation {
        return ResourceLocation.fromNamespaceAndPath(UncomplicatedFpv.MODID, "geo/fpv_drone.geo.json")
    }

    open fun textureResource(): ResourceLocation {
        return ResourceLocation.fromNamespaceAndPath(UncomplicatedFpv.MODID, "textures/entity/fpv_drone.png")
    }

    open fun animationResource(): ResourceLocation {
        return ResourceLocation.fromNamespaceAndPath(UncomplicatedFpv.MODID, "animations/fpv_drone.animation.json")
    }

    open fun allowedAttachments(): Set<ResourceLocation> {
        return emptySet()
    }

    override fun baseTick() {
        super.baseTick()
        enforceAllowedAttachment()
        checkSignal()
    }

    override fun interact(player: Player, hand: InteractionHand): InteractionResult {
        val stack: ItemStack = player.getItemInHand(hand)

        if (player.isShiftKeyDown && !stack.`is`(ModItems.MONITOR.get())) {
            if (!level().isClientSide) {
                val drop = ItemStack(FpvItems.FPV_DRONE.get())
                player.addItem(drop)
                discard()
                player.displayClientMessage(Component.literal("FPV drone disassembled"), true)
            }
            return InteractionResult.sidedSuccess(level().isClientSide)
        }

        if (stack.`is`(ModItems.MONITOR.get())) {
            val result = super.interact(player, hand)

            if (!level().isClientSide && result.consumesAction()) {
                UncomplicatedFpv.LOGGER.info(
                    "Addon drone monitor interaction: drone={}, player={}, linked={}, using={}",
                    stringUUID,
                    player.name.string,
                    entityData.get(LINKED),
                    stack.orCreateTag.getBoolean("Using")
                )
                player.displayClientMessage(Component.literal("FPV drone linked via Superb Warfare monitor"), true)
            }

            return result
        }

        return super.interact(player, hand)
    }

    open fun endRemoteControl(player: Player) {
        if (player.vehicle == this || player.rootVehicle == this) {
            player.stopRiding()
        }

        fire = false
        entityData.set(CONTROLLER, "undefined")

        val stack = player.mainHandItem
        if (stack.`is`(ModItems.MONITOR.get())) {
            stack.orCreateTag.putBoolean("Using", false)
        }

        UncomplicatedFpv.LOGGER.debug(
            "Addon drone control ended: drone={}, player={}",
            stringUUID,
            player.name.string,
        )
    }

    private fun enforceAllowedAttachment() {
        val allowed = allowedAttachments()
        if (level().isClientSide || allowed.isEmpty() || currentItem.isEmpty) {
            return
        }

        val itemId = ForgeRegistries.ITEMS.getKey(currentItem.item) ?: return
        if (itemId !in allowed) {
            UncomplicatedFpv.LOGGER.debug(
                "Removed unsupported drone attachment: drone={}, item={}",
                stringUUID,
                itemId,
            )
            currentItem = ItemStack.EMPTY
            entityData.set(DISPLAY_ENTITY, "")
            entityData.set(DISPLAY_ENTITY_TAG, CompoundTag())
        }
    }

    private fun checkSignal() {
        if (level().isClientSide) {
            return
        }

        val controller = getController() as? ServerPlayer ?: return
        if (controller.distanceTo(this) <= SIGNAL_LOSS_DISTANCE) {
            return
        }

        endRemoteControl(controller)
        ModNetwork.sendSignalLost(controller)
        controller.displayClientMessage(Component.literal("FPV drone signal lost"), true)
    }
}
