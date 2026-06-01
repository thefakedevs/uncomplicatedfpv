/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Direction
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.stats.Stats
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.InteractionResult
 *  net.minecraft.world.InteractionResultHolder
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.MobSpawnType
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.Item$Properties
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.item.context.UseOnContext
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.level.ClipContext$Fluid
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.LiquidBlock
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.level.gameevent.GameEvent
 *  net.minecraft.world.phys.BlockHitResult
 *  net.minecraft.world.phys.HitResult$Type
 */
package ru.lavafrai.uncomplicatedfpv.item;

import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import ru.lavafrai.uncomplicatedfpv.entity.AddonDroneEntity;

public class AddonDroneItem
extends Item {
    private final Supplier<? extends EntityTypeAccessor> entityTypeSupplier;
    private final Consumer<AddonDroneEntity> loadout;

    public AddonDroneItem(Item.Properties properties, Supplier<? extends EntityTypeAccessor> entityTypeSupplier, Consumer<AddonDroneEntity> loadout) {
        super(properties);
        this.entityTypeSupplier = entityTypeSupplier;
        this.loadout = loadout;
    }

    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (!(level instanceof ServerLevel)) {
            return InteractionResult.SUCCESS;
        }
        ServerLevel serverLevel = (ServerLevel)level;
        ItemStack stack = context.getItemInHand();
        BlockPos clickedPos = context.getClickedPos();
        Direction face = context.getClickedFace();
        BlockState state = level.getBlockState(clickedPos);
        BlockPos placePos = state.getCollisionShape((BlockGetter)level, clickedPos).isEmpty() ? clickedPos : clickedPos.relative(face);
        Entity entity = this.entityTypeSupplier.get().spawn(serverLevel, stack, context.getPlayer(), placePos, MobSpawnType.SPAWN_EGG, true, !Objects.equals(clickedPos, placePos) && face == Direction.UP);
        if (entity != null) {
            stack.shrink(1);
            level.gameEvent((Entity)context.getPlayer(), GameEvent.ENTITY_PLACE, clickedPos);
            this.applyLoadout(entity);
        }
        return InteractionResult.CONSUME;
    }

    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        BlockHitResult hitResult = AddonDroneItem.getPlayerPOVHitResult((Level)level, (Player)player, (ClipContext.Fluid)ClipContext.Fluid.SOURCE_ONLY);
        if (hitResult.getType() != HitResult.Type.BLOCK) {
            return InteractionResultHolder.pass(stack);
        }
        if (!(level instanceof ServerLevel)) {
            return InteractionResultHolder.success(stack);
        }
        ServerLevel serverLevel = (ServerLevel)level;
        BlockPos pos = hitResult.getBlockPos();
        if (!(level.getBlockState(pos).getBlock() instanceof LiquidBlock)) {
            return InteractionResultHolder.pass(stack);
        }
        if (!level.mayInteract(player, pos) || !player.mayUseItemAt(pos, hitResult.getDirection(), stack)) {
            return InteractionResultHolder.fail(stack);
        }
        Entity entity = this.entityTypeSupplier.get().spawn(serverLevel, stack, player, pos, MobSpawnType.SPAWN_EGG, false, false);
        if (entity == null) {
            return InteractionResultHolder.pass(stack);
        }
        this.applyLoadout(entity);
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        player.awardStat(Stats.ITEM_USED.get(this));
        level.gameEvent((Entity)player, GameEvent.ENTITY_PLACE, entity.position());
        return InteractionResultHolder.consume(stack);
    }

    private void applyLoadout(Entity entity) {
        if (entity instanceof AddonDroneEntity) {
            AddonDroneEntity addon = (AddonDroneEntity)entity;
            if (this.loadout != null) {
                this.loadout.accept(addon);
            } else {
                addon.applySpawnLoadout();
            }
        }
    }

    public static EntityTypeAccessor fromType(Supplier<? extends EntityType<? extends AddonDroneEntity>> typeSupplier) {
        return (level, stack, player, pos, spawnType, alignPosition, waterPlace) -> ((EntityType)typeSupplier.get()).spawn(level, stack, player, pos, spawnType, alignPosition, waterPlace);
    }

    @FunctionalInterface
    public static interface EntityTypeAccessor {
        public Entity spawn(ServerLevel var1, ItemStack var2, Player var3, BlockPos var4, MobSpawnType var5, boolean var6, boolean var7);
    }
}

