/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.atsuishio.superbwarfare.entity.vehicle.DroneEntity
 *  net.minecraft.ChatFormatting
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.chat.MutableComponent
 *  net.minecraft.network.syncher.EntityDataAccessor
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.InteractionResult
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.Level
 *  net.minecraftforge.items.ItemHandlerHelper
 *  org.jetbrains.annotations.NotNull
 */
package ru.lavafrai.uncomplicatedfpv.entity;

import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity;
import java.lang.reflect.Field;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.items.ItemHandlerHelper;
import org.jetbrains.annotations.NotNull;
import ru.lavafrai.uncomplicatedfpv.UncomplicatedFpv;
import ru.lavafrai.uncomplicatedfpv.entity.AddonDroneEntity;

public class MavicDroneWithDropEntity
extends AddonDroneEntity {
    private static final Set<String> ALLOWED_ATTACHMENTS = Set.of("superbwarfare:medical_kit", "superbwarfare:rgo_grenade", "superbwarfare:blu_43_mine");
    private static final int MAX_GRENADES = 2;

    public MavicDroneWithDropEntity(EntityType<? extends DroneEntity> type, Level level) {
        super(type, level);
    }

    @Override
    public ResourceLocation getModelResource() {
        return UncomplicatedFpv.id("geo/mavic_drone_with_drop.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource() {
        return UncomplicatedFpv.id("textures/entity/mavic_drone.png");
    }

    @Override
    protected Set<String> getAllowedAttachments() {
        return ALLOWED_ATTACHMENTS;
    }

    @Override
    @NotNull
    public InteractionResult interact(@NotNull Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        String itemId = this.getItemId(stack);
        if (!stack.isEmpty() && !player.isCrouching() && "superbwarfare:rgo_grenade".equals(itemId) && ALLOWED_ATTACHMENTS.contains(itemId)) {
            EntityDataAccessor<Integer> ammoAccessor;
            int currentAmmo;
            if (!this.level().isClientSide()) {
                ammoAccessor = MavicDroneWithDropEntity.getAmmoAccessor();
                if (ammoAccessor != null && (currentAmmo = ((Integer)this.getEntityData().get(ammoAccessor)).intValue()) >= 2) {
                    @NotNull MutableComponent message = Component.translatable((String)"tips.uncomplicatedfpv.drone.max_grenades_reached").withStyle(ChatFormatting.RED);
                    player.displayClientMessage((Component)message, true);
                    return InteractionResult.sidedSuccess((boolean)false);
                }
            } else {
                ammoAccessor = MavicDroneWithDropEntity.getAmmoAccessor();
                if (ammoAccessor != null && (currentAmmo = ((Integer)this.getEntityData().get(ammoAccessor)).intValue()) >= 2) {
                    return InteractionResult.sidedSuccess((boolean)true);
                }
            }
        }
        InteractionResult result = super.interact(player, hand);
        if (!stack.isEmpty() && "superbwarfare:rgo_grenade".equals(itemId) && !this.level().isClientSide()) {
            EntityDataAccessor<Integer> ammoAccessor = MavicDroneWithDropEntity.getAmmoAccessor();
            EntityDataAccessor<Integer> maxAmmoAccessor = MavicDroneWithDropEntity.getMaxAmmoAccessor();
            if (ammoAccessor != null && maxAmmoAccessor != null) {
                int currentAmmo = (Integer)this.getEntityData().get(ammoAccessor);
                int maxAmmo = (Integer)this.getEntityData().get(maxAmmoAccessor);
                if (currentAmmo > 2) {
                    int excess = currentAmmo - 2;
                    this.getEntityData().set(ammoAccessor, Integer.valueOf(2));
                    for (int i = 0; i < excess; ++i) {
                        if (player.isCreative()) continue;
                        ItemHandlerHelper.giveItemToPlayer((Player)player, (ItemStack)stack.copyWithCount(1));
                    }
                }
                if (maxAmmo != 2) {
                    this.getEntityData().set(maxAmmoAccessor, Integer.valueOf(2));
                }
            }
        }
        return result;
    }

    @Override
    public void baseTick() {
        super.baseTick();
        if (!this.level().isClientSide()) {
            EntityDataAccessor<Integer> ammoAccessor = MavicDroneWithDropEntity.getAmmoAccessor();
            EntityDataAccessor<Integer> maxAmmoAccessor = MavicDroneWithDropEntity.getMaxAmmoAccessor();
            if (ammoAccessor != null && maxAmmoAccessor != null) {
                try {
                    String itemId;
                    Field currentItemField = DroneEntity.class.getDeclaredField("currentItem");
                    currentItemField.setAccessible(true);
                    ItemStack currentItem = (ItemStack)currentItemField.get(this);
                    if (currentItem != null && !currentItem.isEmpty() && "superbwarfare:rgo_grenade".equals(itemId = this.getItemId(currentItem))) {
                        int currentAmmo = (Integer)this.getEntityData().get(ammoAccessor);
                        int maxAmmo = (Integer)this.getEntityData().get(maxAmmoAccessor);
                        if (currentAmmo > 2) {
                            this.getEntityData().set(ammoAccessor, Integer.valueOf(2));
                        }
                        if (maxAmmo != 2) {
                            this.getEntityData().set(maxAmmoAccessor, Integer.valueOf(2));
                        }
                    }
                }
                catch (Exception exception) {
                    // empty catch block
                }
            }
        }
    }
}

