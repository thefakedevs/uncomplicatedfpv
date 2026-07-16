package ru.lavafrai.uncomplicatedfpv.entity

import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity
import net.minecraft.nbt.CompoundTag
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.EntityType
import net.minecraft.world.level.Level
import ru.lavafrai.uncomplicatedfpv.UncomplicatedFpv
import ru.lavafrai.uncomplicatedfpv.compat.SbwVehicleCompat

class FpvDroneEntity(type: EntityType<out DroneEntity>, level: Level) : AddonDroneEntity(type, level) {
    private var failsafeTicks = 0

    override fun getModelResource(): ResourceLocation = UncomplicatedFpv.id("geo/fpv_drone.geo.json")

    override fun getTextureResource(): ResourceLocation = UncomplicatedFpv.id("textures/entity/fpv_drone.png")

    override fun getMaxHealth(): Float = MAX_HEALTH

    override fun readAdditionalSaveData(compound: CompoundTag) {
        super.readAdditionalSaveData(compound)
        SbwVehicleCompat.clampHealth(this)
    }

    override fun getAllowedAttachments(): Set<String> = ALLOWED_ATTACHMENTS

    override fun baseTick() {
        if (!level().isClientSide && fire && !canDetonateNow()) {
            fire = false
        }

        if (!level().isClientSide && isSignalLost() && !fire) {
            prepareFailsafeTick()
        }

        super.baseTick()
        if (isRemoved) {
            return
        }

        if (!level().isClientSide && isSignalLost()) {
            failsafeTicks += 1
            applyFailsafeFall()
            if (shouldCrashFromFailsafe()) {
                crashFromFailsafe()
            }
        } else {
            failsafeTicks = 0
        }
    }

    override fun enterSignalLostState(controller: ServerPlayer?): Boolean {
        failsafeTicks = 0
        handleSignalLoss(controller)
        prepareFailsafeTick()
        return false
    }

    override fun tickSignalLostState(controller: ServerPlayer?) {
        prepareFailsafeTick()
    }

    override fun exitSignalLostState(controller: ServerPlayer?) {
        failsafeTicks = 0
    }

    private fun prepareFailsafeTick() {
        prepareSignalLostFallTick()
    }

    private fun applyFailsafeFall() {
        applySignalLostFall(FAILSAFE_GRAVITY, FAILSAFE_AIR_DRAG, MAX_FAILSAFE_FALL_SPEED)
    }

    private fun shouldCrashFromFailsafe(): Boolean =
        failsafeTicks > MIN_FAILSAFE_CRASH_TICKS && (horizontalCollision || verticalCollision || onGround())

    private fun crashFromFailsafe() {
        val hasPayload = hasExplosivePayload()
        if (hasPayload) {
            destroy()
        } else {
            handleSignalLoss(null)
            createCustomExplosion().radius(1.25f).damage(3.0f).explode()
            discard()
        }
    }

    private fun hasExplosivePayload(): Boolean {
        val currentItem = currentAttachedItem()
        if (currentItem != null && !currentItem.isEmpty && getItemId(currentItem) in ALLOWED_ATTACHMENTS && hasAmmoLoaded()) {
            return true
        }
        val display = getDisplayEntityAccessor()?.let { entityData.get(it) }.orEmpty()
        return hasAmmoLoaded() && (display in ALLOWED_ATTACHMENTS || ALLOWED_ATTACHMENTS.any { display.contains(it.substringAfter(':')) })
    }

    private fun canDetonateNow(): Boolean {
        val currentItem = currentAttachedItem()
        if (currentItem != null && !currentItem.isEmpty && getItemId(currentItem) in ALLOWED_ATTACHMENTS) {
            return hasAmmoLoaded()
        }
        val display = getDisplayEntityAccessor()?.let { entityData.get(it) }.orEmpty()
        return hasAmmoLoaded() && (display in ALLOWED_ATTACHMENTS || ALLOWED_ATTACHMENTS.any { display.contains(it.substringAfter(':')) })
    }

    private fun hasAmmoLoaded(): Boolean {
        val ammoAccessor = getAmmoAccessor() ?: return false
        return entityData.get(ammoAccessor) > 0
    }

    companion object {
        private const val FAILSAFE_GRAVITY = 0.08
        private const val FAILSAFE_AIR_DRAG = 0.995
        private const val MAX_FAILSAFE_FALL_SPEED = 0.4
        private const val MIN_FAILSAFE_CRASH_TICKS = 6
        private const val MAX_HEALTH = 0.1f
        private val ALLOWED_ATTACHMENTS = setOf(
            "superbwarfare:rpg_rocket_standard",
            "superbwarfare:rpg_rocket_tbg",
            "superbwarfare:mortar_shell",
        )
    }
}
