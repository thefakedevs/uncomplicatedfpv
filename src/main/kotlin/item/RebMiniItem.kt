package ru.lavafrai.uncomplicatedfpv.item

import net.minecraft.core.Direction
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.InteractionResult
import net.minecraft.world.item.Item
import net.minecraft.world.item.context.UseOnContext
import net.minecraft.world.level.gameevent.GameEvent
import ru.lavafrai.uncomplicatedfpv.entity.RebMiniEntity
import ru.lavafrai.uncomplicatedfpv.registry.ModEntityTypes

class RebMiniItem(properties: Properties) : Item(properties) {
    override fun useOn(context: UseOnContext): InteractionResult {
        val level = context.level
        if (level !is ServerLevel) {
            return InteractionResult.SUCCESS
        }

        val stack = context.itemInHand
        val clickedPos = context.clickedPos
        val face = context.clickedFace
        val state = level.getBlockState(clickedPos)
        val placePos = if (state.getCollisionShape(level, clickedPos).isEmpty) clickedPos else clickedPos.relative(face)
        val entity = ModEntityTypes.REB_MINI.get().spawn(
            level,
            stack,
            context.player,
            placePos,
            net.minecraft.world.entity.MobSpawnType.SPAWN_EGG,
            true,
            clickedPos != placePos && face == Direction.UP,
        ) as? RebMiniEntity

        if (entity != null) {
            context.player?.let { entity.yRot = it.yRot + 180.0f }
            stack.shrink(1)
            level.gameEvent(context.player, GameEvent.ENTITY_PLACE, clickedPos)
        }
        return InteractionResult.CONSUME
    }
}
