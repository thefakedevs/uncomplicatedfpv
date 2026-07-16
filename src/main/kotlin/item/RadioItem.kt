package ru.lavafrai.uncomplicatedfpv.item

import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.level.Level
import ru.lavafrai.uncomplicatedfpv.entity.Shahed136Entity
import ru.lavafrai.uncomplicatedfpv.network.ModNetworking
import ru.lavafrai.uncomplicatedfpv.network.OpenRadioScreenPacket
import java.util.UUID
import kotlin.math.sqrt

class RadioItem(properties: Properties) : Item(properties) {
    override fun use(level: Level, player: Player, hand: InteractionHand): InteractionResultHolder<ItemStack> {
        val stack = player.getItemInHand(hand)
        if (!level.isClientSide && player is ServerPlayer) {
            val tag = stack.orCreateTag
            if (tag.getBoolean(TAG_LINKED)) {
                val shahedUuid = tag.getString(TAG_LINKED_SHAHED_UUID)
                if (shahedUuid.isNotEmpty()) {
                    val shahed = findShahed(level, shahedUuid)
                    if (shahed != null && !shahed.isLaunched()) {
                        ModNetworking.sendToPlayer(
                            player,
                            OpenRadioScreenPacket(
                                shahed.id,
                                tag.getFloat(TAG_TARGET_X).toInt(),
                                tag.getFloat(TAG_TARGET_Y).toInt(),
                                tag.getFloat(TAG_TARGET_Z).toInt(),
                                shahed.x.toInt(),
                                shahed.y.toInt(),
                                shahed.z.toInt(),
                            ),
                        )
                        return InteractionResultHolder.success(stack)
                    }

                    if (shahed == null) {
                        tag.putBoolean(TAG_LINKED, false)
                        tag.putString(TAG_LINKED_SHAHED_UUID, "")
                        player.displayClientMessage(Component.translatable("item.uncomplicatedfpv.radio.shahed_not_found").withStyle(ChatFormatting.RED), true)
                    } else {
                        player.displayClientMessage(Component.translatable("item.uncomplicatedfpv.radio.already_launched").withStyle(ChatFormatting.YELLOW), true)
                    }
                }
            } else {
                player.displayClientMessage(Component.translatable("item.uncomplicatedfpv.radio.not_linked").withStyle(ChatFormatting.GRAY), true)
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide)
    }

    override fun interactLivingEntity(
        stack: ItemStack,
        player: Player,
        target: LivingEntity,
        hand: InteractionHand,
    ): InteractionResult = InteractionResult.PASS

    private fun findShahed(level: Level, uuid: String): Shahed136Entity? =
        try {
            (level as? ServerLevel)?.getEntity(UUID.fromString(uuid)) as? Shahed136Entity
        } catch (_: IllegalArgumentException) {
            null
        }

    override fun inventoryTick(stack: ItemStack, level: Level, entity: Entity, slotId: Int, isSelected: Boolean) {
        super.inventoryTick(stack, level, entity, slotId, isSelected)
        val tag = stack.tag
        if (!level.isClientSide && level.gameTime % 10L == 0L && tag != null && tag.getBoolean(TAG_LINKED)) {
            val shahed = findShahed(level, tag.getString(TAG_LINKED_SHAHED_UUID))
            if (shahed != null) {
                tag.putFloat(TAG_DRONE_X, shahed.x.toFloat())
                tag.putFloat(TAG_DRONE_Y, shahed.y.toFloat())
                tag.putFloat(TAG_DRONE_Z, shahed.z.toFloat())
                tag.putBoolean(TAG_DRONE_LAUNCHED, shahed.isLaunched())
                if (shahed.isLaunched()) {
                    val targetPos = shahed.getTargetPos()
                    tag.putFloat(TAG_TARGET_X, targetPos.x.toFloat())
                    tag.putFloat(TAG_TARGET_Y, targetPos.y.toFloat())
                    tag.putFloat(TAG_TARGET_Z, targetPos.z.toFloat())
                }
            } else {
                tag.putBoolean(TAG_LINKED, false)
                tag.putString(TAG_LINKED_SHAHED_UUID, "")
                (entity as? Player)?.displayClientMessage(Component.translatable("item.uncomplicatedfpv.radio.unlinked").withStyle(ChatFormatting.YELLOW), true)
            }
        }
    }

    override fun appendHoverText(stack: ItemStack, level: Level?, tooltip: MutableList<Component>, flag: TooltipFlag) {
        super.appendHoverText(stack, level, tooltip, flag)
        val tag = stack.tag
        if (tag != null && tag.getBoolean(TAG_LINKED)) {
            val launched = tag.getBoolean(TAG_DRONE_LAUNCHED)
            tooltip += if (launched) {
                Component.translatable("item.uncomplicatedfpv.radio.tooltip.status.launched").withStyle(ChatFormatting.GREEN)
            } else {
                Component.translatable("item.uncomplicatedfpv.radio.tooltip.status.waiting").withStyle(ChatFormatting.YELLOW)
            }

            val droneX = tag.getFloat(TAG_DRONE_X)
            val droneY = tag.getFloat(TAG_DRONE_Y)
            val droneZ = tag.getFloat(TAG_DRONE_Z)
            tooltip += Component.translatable(
                "item.uncomplicatedfpv.radio.tooltip.drone",
                Component.translatable(
                    "text.uncomplicatedfpv.coordinates",
                    droneX.toInt(),
                    droneY.toInt(),
                    droneZ.toInt(),
                ).withStyle(ChatFormatting.WHITE),
            ).withStyle(ChatFormatting.GRAY)

            val targetX = tag.getFloat(TAG_TARGET_X)
            val targetY = tag.getFloat(TAG_TARGET_Y)
            val targetZ = tag.getFloat(TAG_TARGET_Z)
            tooltip += Component.translatable(
                "item.uncomplicatedfpv.radio.tooltip.target_position",
                Component.translatable(
                    "text.uncomplicatedfpv.coordinates",
                    targetX.toInt(),
                    targetY.toInt(),
                    targetZ.toInt(),
                ).withStyle(ChatFormatting.RED),
            ).withStyle(ChatFormatting.GRAY)

            if (launched) {
                val dx = targetX - droneX
                val dy = targetY - droneY
                val dz = targetZ - droneZ
                tooltip += Component.translatable(
                    "item.uncomplicatedfpv.radio.tooltip.distance",
                    Component.translatable(
                        "text.uncomplicatedfpv.value",
                        sqrt((dx * dx + dy * dy + dz * dz).toDouble()).toInt(),
                    ).withStyle(ChatFormatting.AQUA),
                ).withStyle(ChatFormatting.GRAY)
            }
        } else {
            tooltip += Component.translatable("item.uncomplicatedfpv.radio.tooltip.not_linked").withStyle(ChatFormatting.DARK_GRAY)
        }

        tooltip += Component.empty()
        tooltip += Component.translatable("item.uncomplicatedfpv.radio.tooltip.link_instruction").withStyle(ChatFormatting.DARK_GRAY)
        tooltip += Component.translatable("item.uncomplicatedfpv.radio.tooltip.unlink_instruction").withStyle(ChatFormatting.DARK_GRAY)
        tooltip += Component.translatable("item.uncomplicatedfpv.radio.tooltip.open_instruction").withStyle(ChatFormatting.DARK_GRAY)
    }

    override fun isFoil(stack: ItemStack): Boolean = stack.tag?.getBoolean(TAG_LINKED) == true

    companion object {
        const val TAG_LINKED = "Linked"
        const val TAG_LINKED_SHAHED_UUID = "LinkedShahedUUID"
        const val TAG_TARGET_X = "TargetX"
        const val TAG_TARGET_Y = "TargetY"
        const val TAG_TARGET_Z = "TargetZ"
        const val TAG_DRONE_X = "DroneX"
        const val TAG_DRONE_Y = "DroneY"
        const val TAG_DRONE_Z = "DroneZ"
        const val TAG_DRONE_LAUNCHED = "DroneLaunched"

        @JvmStatic
        fun onInteractWithShahed(player: Player, shahed: Shahed136Entity, radioStack: ItemStack): InteractionResult {
            if (player.level().isClientSide) {
                return InteractionResult.SUCCESS
            }

            val tag = radioStack.orCreateTag
            if (player.isShiftKeyDown) {
                tag.putBoolean(TAG_LINKED, false)
                tag.putString(TAG_LINKED_SHAHED_UUID, "")
                shahed.setLinkedRadioUUID("")
                player.displayClientMessage(Component.translatable("item.uncomplicatedfpv.radio.unlinked").withStyle(ChatFormatting.YELLOW), true)
            } else {
                tag.putBoolean(TAG_LINKED, true)
                tag.putString(TAG_LINKED_SHAHED_UUID, shahed.stringUUID)
                tag.putFloat(TAG_TARGET_X, player.x.toFloat())
                tag.putFloat(TAG_TARGET_Y, player.y.toFloat())
                tag.putFloat(TAG_TARGET_Z, player.z.toFloat())
                val radioUuid = if (tag.hasUUID("RadioUUID")) tag.getUUID("RadioUUID").toString() else UUID.randomUUID().toString()
                shahed.setLinkedRadioUUID(radioUuid)
                player.displayClientMessage(Component.translatable("item.uncomplicatedfpv.radio.linked").withStyle(ChatFormatting.GREEN), true)
            }
            return InteractionResult.SUCCESS
        }
    }
}
