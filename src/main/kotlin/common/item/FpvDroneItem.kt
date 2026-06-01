package ru.lavafrai.uncomplicatedfpv.common.item

import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.InteractionResult
import net.minecraft.world.item.Item
import net.minecraft.world.item.context.UseOnContext
import net.minecraft.world.phys.Vec3
import ru.lavafrai.uncomplicatedfpv.common.registry.ModEntities

class FpvDroneItem(properties: Properties) : Item(properties) {
    override fun useOn(context: UseOnContext): InteractionResult {
        val level = context.level
        if (level.isClientSide) {
            return InteractionResult.SUCCESS
        }

        val serverLevel = level as ServerLevel
        val player = context.player
        val spawnPos = context.clickedPos.relative(context.clickedFace)
        val drone = ModEntities.FPV_DRONE.get().create(serverLevel) ?: return InteractionResult.FAIL

        drone.setPos(Vec3.atBottomCenterOf(spawnPos).add(0.0, 0.15, 0.0))
        if (player != null) {
            drone.yRot = player.yRot
        }

        serverLevel.addFreshEntity(drone)

        if (player != null) {
            if (!player.abilities.instabuild) {
                context.itemInHand.shrink(1)
            }
            player.displayClientMessage(Component.literal("FPV drone placed"), true)
        }

        return InteractionResult.CONSUME
    }
}
