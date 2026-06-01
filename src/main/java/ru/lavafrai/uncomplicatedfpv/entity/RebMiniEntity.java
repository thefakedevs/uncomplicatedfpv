/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.syncher.EntityDataAccessor
 *  net.minecraft.network.syncher.EntityDataSerializer
 *  net.minecraft.network.syncher.EntityDataSerializers
 *  net.minecraft.network.syncher.SynchedEntityData
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.util.Mth
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.InteractionResult
 *  net.minecraft.world.damagesource.DamageSource
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.MoverType
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.ItemLike
 *  net.minecraft.world.level.Level
 *  net.minecraftforge.items.ItemHandlerHelper
 *  org.jetbrains.annotations.NotNull
 *  software.bernie.geckolib.animatable.GeoEntity
 *  software.bernie.geckolib.core.animatable.GeoAnimatable
 *  software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache
 *  software.bernie.geckolib.core.animation.AnimatableManager$ControllerRegistrar
 *  software.bernie.geckolib.core.animation.AnimationController
 *  software.bernie.geckolib.core.animation.RawAnimation
 *  software.bernie.geckolib.util.GeckoLibUtil
 */
package ru.lavafrai.uncomplicatedfpv.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraftforge.items.ItemHandlerHelper;
import org.jetbrains.annotations.NotNull;
import ru.lavafrai.uncomplicatedfpv.registry.ModItems;
import ru.lavafrai.uncomplicatedfpv.registry.ModSounds;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

public class RebMiniEntity
extends Entity
implements GeoEntity {
    private static final EntityDataAccessor<Boolean> IS_ENABLED = SynchedEntityData.defineId(RebMiniEntity.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> HEALTH = SynchedEntityData.defineId(RebMiniEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final float MAX_HEALTH = 10.0f;
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache((GeoAnimatable)this);
    private boolean wasOnGround = false;
    private boolean hasPlayedPlacementSound = false;

    public RebMiniEntity(EntityType<RebMiniEntity> type, Level level) {
        super(type, level);
        this.setNoGravity(false);
        this.entityData.set(IS_ENABLED, true);
        this.entityData.set(HEALTH, Float.valueOf(10.0f));
    }

    protected void defineSynchedData() {
        this.entityData.define(IS_ENABLED, true);
        this.entityData.define(HEALTH, Float.valueOf(10.0f));
    }

    public boolean isEnabled() {
        return (Boolean)this.entityData.get(IS_ENABLED);
    }

    public void setEnabled(boolean enabled) {
        this.entityData.set(IS_ENABLED, enabled);
    }

    public float getHealth() {
        return ((Float)this.entityData.get(HEALTH)).floatValue();
    }

    public void setHealth(float health) {
        this.entityData.set(HEALTH, Float.valueOf(Mth.clamp((float)health, (float)0.0f, (float)this.getMaxHealth())));
    }

    public float getMaxHealth() {
        return 10.0f;
    }

    public boolean hurt(@NotNull DamageSource source, float amount) {
        if (this.isInvulnerableTo(source)) {
            return false;
        }
        if (!this.level().isClientSide() && this.getHealth() > 0.0f) {
            float newHealth = this.getHealth() - amount;
            this.setHealth(newHealth);
            if (this.getHealth() <= 0.0f) {
                this.discard();
            }
            return true;
        }
        return false;
    }

    public boolean isPickable() {
        return true;
    }

    public boolean canBeCollidedWith() {
        return true;
    }

    public boolean isPushable() {
        return false;
    }

    public boolean shouldRenderAtSqrDistance(double distance) {
        return true;
    }

    @NotNull
    public InteractionResult interact(@NotNull Player player, @NotNull InteractionHand hand) {
        if (player.isShiftKeyDown()) {
            if (!this.level().isClientSide()) {
                if (!player.getAbilities().instabuild) {
                    ItemHandlerHelper.giveItemToPlayer((Player)player, (ItemStack)new ItemStack((ItemLike)ModItems.REB_MINI.get()));
                }
                this.discard();
            }
            return InteractionResult.sidedSuccess((boolean)this.level().isClientSide());
        }
        if (!this.level().isClientSide() && player instanceof ServerPlayer) {
            ServerPlayer serverPlayer = (ServerPlayer)player;
            boolean newState = !this.isEnabled();
            this.setEnabled(newState);
            if (newState) {
                this.level().playSound(null, this.getX(), this.getY(), this.getZ(), (SoundEvent)ModSounds.REB_TOGGLE_ON.get(), SoundSource.BLOCKS, 1.0f, 1.0f);
                serverPlayer.displayClientMessage((Component)Component.translatable((String)"uncomplicatedfpv.reb_mini.enabled"), true);
            } else {
                this.level().playSound(null, this.getX(), this.getY(), this.getZ(), (SoundEvent)ModSounds.REB_TOGGLE_OFF.get(), SoundSource.BLOCKS, 1.0f, 1.0f);
                serverPlayer.displayClientMessage((Component)Component.translatable((String)"uncomplicatedfpv.reb_mini.disabled"), true);
            }
        }
        return InteractionResult.sidedSuccess((boolean)this.level().isClientSide());
    }

    public void tick() {
        super.tick();
        boolean isOnGround = this.onGround();
        if (isOnGround && !this.wasOnGround && !this.hasPlayedPlacementSound && !this.level().isClientSide()) {
            this.playPlacementSound();
            this.hasPlayedPlacementSound = true;
        }
        this.wasOnGround = isOnGround;
        if (!isOnGround) {
            this.setDeltaMovement(this.getDeltaMovement().add(0.0, -0.04, 0.0));
            this.move(MoverType.SELF, this.getDeltaMovement());
        } else {
            this.setDeltaMovement(0.0, 0.0, 0.0);
        }
    }

    private void playPlacementSound() {
        SoundEvent sound = this.random.nextBoolean() ? (SoundEvent)ModSounds.REB_PLACEMENT_01.get() : (SoundEvent)ModSounds.REB_PLACEMENT_02.get();
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), sound, SoundSource.BLOCKS, 1.0f, 1.0f);
    }

    protected void readAdditionalSaveData(@NotNull CompoundTag pCompound) {
        if (pCompound.contains("IsEnabled")) {
            this.setEnabled(pCompound.getBoolean("IsEnabled"));
        }
        if (pCompound.contains("Health")) {
            this.setHealth(pCompound.getFloat("Health"));
        } else {
            this.setHealth(this.getMaxHealth());
        }
        this.hasPlayedPlacementSound = true;
    }

    protected void addAdditionalSaveData(@NotNull CompoundTag pCompound) {
        pCompound.putBoolean("IsEnabled", this.isEnabled());
        pCompound.putFloat("Health", this.getHealth());
    }

    public void registerControllers(AnimatableManager.ControllerRegistrar data) {
        data.add(new AnimationController[]{new AnimationController((GeoAnimatable)this, "on_off_controller", 0, state -> {
            if (this.isEnabled()) {
                return state.setAndContinue(RawAnimation.begin().thenPlay("on"));
            }
            return state.setAndContinue(RawAnimation.begin().thenPlay("off"));
        })});
    }

    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}

