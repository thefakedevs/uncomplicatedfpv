/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.ChatFormatting
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.chat.Component
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.InteractionResult
 *  net.minecraft.world.InteractionResultHolder
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.Item$Properties
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.item.TooltipFlag
 *  net.minecraft.world.level.Level
 *  org.jetbrains.annotations.NotNull
 *  org.jetbrains.annotations.Nullable
 */
package ru.lavafrai.uncomplicatedfpv.item;

import java.util.List;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import ru.lavafrai.uncomplicatedfpv.entity.Shahed136Entity;
import ru.lavafrai.uncomplicatedfpv.network.ModNetworking;
import ru.lavafrai.uncomplicatedfpv.network.OpenRadioScreenPacket;

public class RadioItem
extends Item {
    public static final String TAG_LINKED = "Linked";
    public static final String TAG_LINKED_SHAHED_UUID = "LinkedShahedUUID";
    public static final String TAG_TARGET_X = "TargetX";
    public static final String TAG_TARGET_Y = "TargetY";
    public static final String TAG_TARGET_Z = "TargetZ";
    public static final String TAG_DRONE_X = "DroneX";
    public static final String TAG_DRONE_Y = "DroneY";
    public static final String TAG_DRONE_Z = "DroneZ";
    public static final String TAG_DRONE_LAUNCHED = "DroneLaunched";

    public RadioItem(Item.Properties properties) {
        super(properties);
    }

    @NotNull
    public InteractionResultHolder<ItemStack> use(@NotNull Level level, @NotNull Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide() && player instanceof ServerPlayer) {
            ServerPlayer serverPlayer = (ServerPlayer)player;
            CompoundTag tag = stack.getOrCreateTag();
            if (tag.getBoolean(TAG_LINKED)) {
                String shahedUuidStr = tag.getString(TAG_LINKED_SHAHED_UUID);
                if (!shahedUuidStr.isEmpty()) {
                    Shahed136Entity shahed = this.findShahed(level, shahedUuidStr);
                    if (shahed != null && !shahed.isLaunched()) {
                        ModNetworking.sendToPlayer(serverPlayer, new OpenRadioScreenPacket(shahed.getId(), (int)tag.getFloat(TAG_TARGET_X), (int)tag.getFloat(TAG_TARGET_Y), (int)tag.getFloat(TAG_TARGET_Z), (int)shahed.getX(), (int)shahed.getY(), (int)shahed.getZ()));
                        return InteractionResultHolder.success(stack);
                    }
                    if (shahed == null) {
                        tag.putBoolean(TAG_LINKED, false);
                        tag.putString(TAG_LINKED_SHAHED_UUID, "");
                        player.displayClientMessage((Component)Component.translatable((String)"item.uncomplicatedfpv.radio.shahed_not_found").withStyle(ChatFormatting.RED), true);
                    } else {
                        player.displayClientMessage((Component)Component.translatable((String)"item.uncomplicatedfpv.radio.already_launched").withStyle(ChatFormatting.YELLOW), true);
                    }
                }
            } else {
                player.displayClientMessage((Component)Component.translatable((String)"item.uncomplicatedfpv.radio.not_linked").withStyle(ChatFormatting.GRAY), true);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, (boolean)level.isClientSide());
    }

    @NotNull
    public InteractionResult interactLivingEntity(@NotNull ItemStack stack, @NotNull Player player, @NotNull LivingEntity target, @NotNull InteractionHand hand) {
        return InteractionResult.PASS;
    }

    public static InteractionResult onInteractWithShahed(Player player, Shahed136Entity shahed, ItemStack radioStack) {
        if (player.level().isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        CompoundTag tag = radioStack.getOrCreateTag();
        if (player.isShiftKeyDown()) {
            tag.putBoolean(TAG_LINKED, false);
            tag.putString(TAG_LINKED_SHAHED_UUID, "");
            shahed.setLinkedRadioUUID("");
            player.displayClientMessage((Component)Component.translatable((String)"item.uncomplicatedfpv.radio.unlinked").withStyle(ChatFormatting.YELLOW), true);
        } else {
            String shahedUuid = shahed.getStringUUID();
            tag.putBoolean(TAG_LINKED, true);
            tag.putString(TAG_LINKED_SHAHED_UUID, shahedUuid);
            tag.putFloat(TAG_TARGET_X, (float)player.getX());
            tag.putFloat(TAG_TARGET_Y, (float)player.getY());
            tag.putFloat(TAG_TARGET_Z, (float)player.getZ());
            shahed.setLinkedRadioUUID(radioStack.getOrCreateTag().hasUUID("RadioUUID") ? radioStack.getOrCreateTag().getUUID("RadioUUID").toString() : UUID.randomUUID().toString());
            player.displayClientMessage((Component)Component.translatable((String)"item.uncomplicatedfpv.radio.linked").withStyle(ChatFormatting.GREEN), true);
        }
        return InteractionResult.SUCCESS;
    }

    @Nullable
    private Shahed136Entity findShahed(Level level, String uuidStr) {
        try {
            ServerLevel serverLevel;
            Entity entity;
            UUID uuid = UUID.fromString(uuidStr);
            if (level instanceof ServerLevel && (entity = (serverLevel = (ServerLevel)level).getEntity(uuid)) instanceof Shahed136Entity) {
                Shahed136Entity shahed = (Shahed136Entity)entity;
                return shahed;
            }
        }
        catch (IllegalArgumentException illegalArgumentException) {
            // empty catch block
        }
        return null;
    }

    public void inventoryTick(@NotNull ItemStack stack, @NotNull Level level, @NotNull Entity entity, int slotId, boolean isSelected) {
        CompoundTag tag;
        super.inventoryTick(stack, level, entity, slotId, isSelected);
        if (!level.isClientSide() && level.getGameTime() % 10L == 0L && (tag = stack.getTag()) != null && tag.getBoolean(TAG_LINKED)) {
            String uuidStr = tag.getString(TAG_LINKED_SHAHED_UUID);
            Shahed136Entity shahed = this.findShahed(level, uuidStr);
            if (shahed != null) {
                tag.putFloat(TAG_DRONE_X, (float)shahed.getX());
                tag.putFloat(TAG_DRONE_Y, (float)shahed.getY());
                tag.putFloat(TAG_DRONE_Z, (float)shahed.getZ());
                tag.putBoolean(TAG_DRONE_LAUNCHED, shahed.isLaunched());
                if (shahed.isLaunched()) {
                    tag.putFloat(TAG_TARGET_X, (float)shahed.getTargetPos().x);
                    tag.putFloat(TAG_TARGET_Y, (float)shahed.getTargetPos().y);
                    tag.putFloat(TAG_TARGET_Z, (float)shahed.getTargetPos().z);
                }
            } else {
                tag.putBoolean(TAG_LINKED, false);
                tag.putString(TAG_LINKED_SHAHED_UUID, "");
                if (entity instanceof Player) {
                    Player player = (Player)entity;
                    player.displayClientMessage((Component)Component.translatable((String)"item.uncomplicatedfpv.radio.unlinked").withStyle(ChatFormatting.YELLOW), true);
                }
            }
        }
    }

    public void appendHoverText(@NotNull ItemStack stack, @Nullable Level level, @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        CompoundTag tag = stack.getTag();
        if (tag != null && tag.getBoolean(TAG_LINKED)) {
            boolean launched = tag.getBoolean(TAG_DRONE_LAUNCHED);
            if (launched) {
                tooltip.add((Component)Component.literal((String)"\u00a7a\u25cf \u0417\u0410\u041f\u0423\u0429\u0415\u041d").withStyle(ChatFormatting.GREEN));
            } else {
                tooltip.add((Component)Component.literal((String)"\u00a7e\u25cf \u041e\u0416\u0418\u0414\u0410\u041d\u0418\u0415").withStyle(ChatFormatting.YELLOW));
            }
            float droneX = tag.getFloat(TAG_DRONE_X);
            float droneY = tag.getFloat(TAG_DRONE_Y);
            float droneZ = tag.getFloat(TAG_DRONE_Z);
            tooltip.add((Component)Component.literal((String)("\u00a77\u0414\u0440\u043e\u043d: \u00a7f" + (int)droneX + " " + (int)droneY + " " + (int)droneZ)));
            float targetX = tag.getFloat(TAG_TARGET_X);
            float targetY = tag.getFloat(TAG_TARGET_Y);
            float targetZ = tag.getFloat(TAG_TARGET_Z);
            tooltip.add((Component)Component.literal((String)("\u00a77\u0426\u0435\u043b\u044c: \u00a7c" + (int)targetX + " " + (int)targetY + " " + (int)targetZ)));
            if (launched) {
                double dx = targetX - droneX;
                double dy = targetY - droneY;
                double dz = targetZ - droneZ;
                double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
                tooltip.add((Component)Component.literal((String)("\u00a77\u0414\u043e \u0446\u0435\u043b\u0438: \u00a7b" + (int)dist + " \u043c")));
            }
        } else {
            tooltip.add((Component)Component.literal((String)"\u00a78\u041d\u0435 \u043f\u0440\u0438\u0432\u044f\u0437\u0430\u043d"));
        }
        tooltip.add((Component)Component.literal((String)""));
        tooltip.add((Component)Component.literal((String)"\u00a78\u041f\u041a\u041c \u043f\u043e Shahed - \u043f\u0440\u0438\u0432\u044f\u0437\u0430\u0442\u044c"));
        tooltip.add((Component)Component.literal((String)"\u00a78Shift+\u041f\u041a\u041c - \u043e\u0442\u0432\u044f\u0437\u0430\u0442\u044c"));
        tooltip.add((Component)Component.literal((String)"\u00a78\u041f\u041a\u041c \u0432 \u0432\u043e\u0437\u0434\u0443\u0445 - \u043e\u0442\u043a\u0440\u044b\u0442\u044c \u043c\u0435\u043d\u044e"));
    }

    public boolean isFoil(@NotNull ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null && tag.getBoolean(TAG_LINKED);
    }
}

