package ru.lavafrai.uncomplicatedfpv.entity

import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundSource
import net.minecraft.util.Mth
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.MoverType
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraftforge.items.ItemHandlerHelper
import ru.lavafrai.uncomplicatedfpv.registry.ModSounds
import software.bernie.geckolib.animatable.GeoEntity
import software.bernie.geckolib.core.animatable.GeoAnimatable
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache
import software.bernie.geckolib.core.animation.AnimatableManager
import software.bernie.geckolib.core.animation.AnimationController
import software.bernie.geckolib.core.animation.RawAnimation
import software.bernie.geckolib.util.GeckoLibUtil

abstract class BaseRebEntity<T : BaseRebEntity<T>>(
    type: EntityType<out T>,
    level: Level,
    private val itemProvider: () -> Item,
    private val enabledTranslationKey: String,
    private val disabledTranslationKey: String,
    private val maxHealthValue: Float,
) : Entity(type, level), GeoEntity {
    private val cache: AnimatableInstanceCache = GeckoLibUtil.createInstanceCache(this as GeoAnimatable)
    private var wasOnGround = false
    private var hasPlayedPlacementSound = false

    init {
        setNoGravity(false)
        entityData.set(IS_ENABLED, true)
        entityData.set(HEALTH, maxHealthValue)
    }

    override fun defineSynchedData() {
        entityData.define(IS_ENABLED, true)
        entityData.define(HEALTH, maxHealthValue)
    }

    fun isEnabled(): Boolean = entityData.get(IS_ENABLED)

    fun setEnabled(enabled: Boolean) {
        entityData.set(IS_ENABLED, enabled)
    }

    fun getHealth(): Float = entityData.get(HEALTH)

    fun setHealth(health: Float) {
        entityData.set(HEALTH, Mth.clamp(health, 0.0f, getMaxHealth()))
    }

    fun getMaxHealth(): Float = maxHealthValue

    override fun hurt(source: DamageSource, amount: Float): Boolean {
        if (isInvulnerableTo(source)) {
            return false
        }
        if (!level().isClientSide && getHealth() > 0.0f) {
            setHealth(getHealth() - amount)
            if (getHealth() <= 0.0f) {
                discard()
            }
            return true
        }
        return false
    }

    override fun isPickable(): Boolean = true

    override fun canBeCollidedWith(): Boolean = true

    override fun isPushable(): Boolean = false

    override fun shouldRenderAtSqrDistance(distance: Double): Boolean = true

    override fun interact(player: Player, hand: InteractionHand): InteractionResult {
        if (player.isShiftKeyDown) {
            if (!level().isClientSide) {
                if (!player.abilities.instabuild) {
                    ItemHandlerHelper.giveItemToPlayer(player, ItemStack(itemProvider()))
                }
                discard()
            }
            return InteractionResult.sidedSuccess(level().isClientSide)
        }

        if (!level().isClientSide && player is ServerPlayer) {
            val enabled = !isEnabled()
            setEnabled(enabled)
            val sound = if (enabled) ModSounds.REB_TOGGLE_ON.get() else ModSounds.REB_TOGGLE_OFF.get()
            val message = if (enabled) enabledTranslationKey else disabledTranslationKey
            level().playSound(null, x, y, z, sound, SoundSource.BLOCKS, 1.0f, 1.0f)
            player.displayClientMessage(Component.translatable(message), true)
        }
        return InteractionResult.sidedSuccess(level().isClientSide)
    }

    override fun tick() {
        super.tick()
        val isOnGround = onGround()
        if (isOnGround && !wasOnGround && !hasPlayedPlacementSound && !level().isClientSide) {
            playPlacementSound()
            hasPlayedPlacementSound = true
        }
        wasOnGround = isOnGround

        if (!isOnGround) {
            deltaMovement = deltaMovement.add(0.0, -0.04, 0.0)
            move(MoverType.SELF, deltaMovement)
        } else {
            setDeltaMovement(0.0, 0.0, 0.0)
        }
    }

    private fun playPlacementSound() {
        val sound = if (random.nextBoolean()) ModSounds.REB_PLACEMENT_01.get() else ModSounds.REB_PLACEMENT_02.get()
        level().playSound(null, x, y, z, sound, SoundSource.BLOCKS, 1.0f, 1.0f)
    }

    override fun readAdditionalSaveData(tag: CompoundTag) {
        if (tag.contains("IsEnabled")) {
            setEnabled(tag.getBoolean("IsEnabled"))
        }
        if (tag.contains("Health")) {
            setHealth(tag.getFloat("Health"))
        } else {
            setHealth(getMaxHealth())
        }
        hasPlayedPlacementSound = true
    }

    override fun addAdditionalSaveData(tag: CompoundTag) {
        tag.putBoolean("IsEnabled", isEnabled())
        tag.putFloat("Health", getHealth())
    }

    override fun registerControllers(data: AnimatableManager.ControllerRegistrar) {
        data.add(
            AnimationController(this, "on_off_controller", 0) { state ->
                state.setAndContinue(RawAnimation.begin().thenPlay(if (isEnabled()) "on" else "off"))
            },
        )
    }

    override fun getAnimatableInstanceCache(): AnimatableInstanceCache = cache

    companion object {
        private val IS_ENABLED: EntityDataAccessor<Boolean> =
            SynchedEntityData.defineId(BaseRebEntity::class.java, EntityDataSerializers.BOOLEAN)
        private val HEALTH: EntityDataAccessor<Float> =
            SynchedEntityData.defineId(BaseRebEntity::class.java, EntityDataSerializers.FLOAT)
    }
}
