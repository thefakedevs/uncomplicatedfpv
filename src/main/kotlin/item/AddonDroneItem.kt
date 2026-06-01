package ru.lavafrai.uncomplicatedfpv.item

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.server.level.ServerLevel
import net.minecraft.stats.Stats
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.MobSpawnType
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.context.UseOnContext
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.LiquidBlock
import net.minecraft.world.level.gameevent.GameEvent
import net.minecraft.world.phys.HitResult
import ru.lavafrai.uncomplicatedfpv.entity.AddonDroneEntity
import java.util.function.Consumer
import java.util.function.Supplier

class AddonDroneItem(
    properties: Properties,
    private val entityTypeSupplier: Supplier<out EntityTypeAccessor>,
    private val loadout: Consumer<AddonDroneEntity>?,
) : Item(properties) {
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
        val entity = entityTypeSupplier.get().spawn(
            level,
            stack,
            context.player,
            placePos,
            MobSpawnType.SPAWN_EGG,
            true,
            clickedPos != placePos && face == Direction.UP,
        )

        if (entity != null) {
            stack.shrink(1)
            level.gameEvent(context.player, GameEvent.ENTITY_PLACE, clickedPos)
            applyLoadout(entity)
        }

        return InteractionResult.CONSUME
    }

    override fun use(level: Level, player: Player, hand: InteractionHand): InteractionResultHolder<ItemStack> {
        val stack = player.getItemInHand(hand)
        val hitResult = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY)
        if (hitResult.type != HitResult.Type.BLOCK) {
            return InteractionResultHolder.pass(stack)
        }
        if (level !is ServerLevel) {
            return InteractionResultHolder.success(stack)
        }

        val pos = hitResult.blockPos
        if (level.getBlockState(pos).block !is LiquidBlock) {
            return InteractionResultHolder.pass(stack)
        }
        if (!level.mayInteract(player, pos) || !player.mayUseItemAt(pos, hitResult.direction, stack)) {
            return InteractionResultHolder.fail(stack)
        }

        val entity = entityTypeSupplier.get().spawn(level, stack, player, pos, MobSpawnType.SPAWN_EGG, false, false)
            ?: return InteractionResultHolder.pass(stack)
        applyLoadout(entity)
        if (!player.abilities.instabuild) {
            stack.shrink(1)
        }
        player.awardStat(Stats.ITEM_USED.get(this))
        level.gameEvent(player, GameEvent.ENTITY_PLACE, entity.position())
        return InteractionResultHolder.consume(stack)
    }

    private fun applyLoadout(entity: Entity) {
        if (entity is AddonDroneEntity) {
            loadout?.accept(entity) ?: entity.applySpawnLoadout()
        }
    }

    fun interface EntityTypeAccessor {
        fun spawn(
            level: ServerLevel,
            stack: ItemStack,
            player: Player?,
            pos: BlockPos,
            spawnType: MobSpawnType,
            alignPosition: Boolean,
            waterPlace: Boolean,
        ): Entity?
    }

    companion object {
        @JvmStatic
        fun fromType(typeSupplier: Supplier<out EntityType<out AddonDroneEntity>>): EntityTypeAccessor =
            EntityTypeAccessor { level, stack, player, pos, spawnType, alignPosition, waterPlace ->
                typeSupplier.get().spawn(level, stack, player, pos, spawnType, alignPosition, waterPlace)
            }
    }
}
