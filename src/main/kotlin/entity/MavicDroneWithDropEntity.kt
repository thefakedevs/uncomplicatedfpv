package ru.lavafrai.uncomplicatedfpv.entity

import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraftforge.items.ItemHandlerHelper
import ru.lavafrai.uncomplicatedfpv.UncomplicatedFpv

class MavicDroneWithDropEntity(type: EntityType<out DroneEntity>, level: Level) : AddonDroneEntity(type, level) {
    override fun getModelResource(): ResourceLocation = UncomplicatedFpv.id("geo/mavic_drone_with_drop.geo.json")

    override fun getTextureResource(): ResourceLocation = UncomplicatedFpv.id("textures/entity/mavic_drone.png")

    override fun getAllowedAttachments(): Set<String> = ALLOWED_ATTACHMENTS

    override fun interact(player: Player, hand: InteractionHand): InteractionResult {
        val stack = player.getItemInHand(hand)
        val itemId = getItemId(stack)
        if (
            !stack.isEmpty &&
            !player.isCrouching &&
            itemId == "superbwarfare:rgo_grenade" &&
            itemId in ALLOWED_ATTACHMENTS
        ) {
            val ammoAccessor = getAmmoAccessor()
            val currentAmmo = ammoAccessor?.let { entityData.get(it) }
            if (currentAmmo != null && currentAmmo >= MAX_GRENADES) {
                if (!level().isClientSide) {
                    player.displayClientMessage(
                        Component.translatable("tips.uncomplicatedfpv.drone.max_grenades_reached").withStyle(ChatFormatting.RED),
                        true,
                    )
                }
                return InteractionResult.sidedSuccess(level().isClientSide)
            }
        }

        val result = super.interact(player, hand)
        if (!stack.isEmpty && itemId == "superbwarfare:rgo_grenade" && !level().isClientSide) {
            clampGrenadeAmmo(stack, player)
        }
        return result
    }

    override fun baseTick() {
        if (!level().isClientSide && fire && !canDropNow()) {
            fire = false
        }
        if (!level().isClientSide && isSignalLost()) {
            prepareSignalLostFallTick()
        }
        super.baseTick()
        if (!level().isClientSide) {
            val currentItem = currentAttachedItem()
            if (currentItem != null && !currentItem.isEmpty && getItemId(currentItem) == "superbwarfare:rgo_grenade") {
                clampGrenadeAmmo(currentItem, null)
            }
            if (isSignalLost()) {
                applySignalLostFall(MAVIC_FAILSAFE_GRAVITY, MAVIC_FAILSAFE_AIR_DRAG, MAVIC_MAX_FAILSAFE_FALL_SPEED)
            }
        }
    }

    fun hasDropAmmo(): Boolean = canDropNow()

    private fun canDropNow(): Boolean {
        val currentItem = currentAttachedItem()
        if (currentItem == null || currentItem.isEmpty || getItemId(currentItem) != "superbwarfare:rgo_grenade") {
            return false
        }
        val ammoAccessor = getAmmoAccessor() ?: return false
        return entityData.get(ammoAccessor) > 0
    }

    private fun clampGrenadeAmmo(stack: ItemStack, player: Player?) {
        val ammoAccessor = getAmmoAccessor() ?: return
        val maxAmmoAccessor = getMaxAmmoAccessor() ?: return
        val currentAmmo = entityData.get(ammoAccessor)
        val maxAmmo = entityData.get(maxAmmoAccessor)
        if (currentAmmo > MAX_GRENADES) {
            val excess = currentAmmo - MAX_GRENADES
            entityData.set(ammoAccessor, MAX_GRENADES)
            if (player != null && !player.isCreative) {
                repeat(excess) {
                    ItemHandlerHelper.giveItemToPlayer(player, stack.copyWithCount(1))
                }
            }
        }
        if (maxAmmo != MAX_GRENADES) {
            entityData.set(maxAmmoAccessor, MAX_GRENADES)
        }
    }

    companion object {
        private const val MAX_GRENADES = 2
        private const val MAVIC_FAILSAFE_GRAVITY = 0.055
        private const val MAVIC_FAILSAFE_AIR_DRAG = 0.985
        private const val MAVIC_MAX_FAILSAFE_FALL_SPEED = 1.25
        private val ALLOWED_ATTACHMENTS = setOf(
            "superbwarfare:medical_kit",
            "superbwarfare:rgo_grenade",
            "superbwarfare:blu_43_mine",
        )
    }
}
