package ru.lavafrai.uncomplicatedfpv.entity

import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.EntityType
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import ru.lavafrai.uncomplicatedfpv.UncomplicatedFpv
import kotlin.math.max

class FpvDroneEntity(type: EntityType<out DroneEntity>, level: Level) : AddonDroneEntity(type, level) {
    private var failsafeTicks = 0

    override fun getModelResource(): ResourceLocation = UncomplicatedFpv.id("geo/fpv_drone.geo.json")

    override fun getTextureResource(): ResourceLocation = UncomplicatedFpv.id("textures/entity/fpv_drone.png")

    override fun getAllowedAttachments(): Set<String> = ALLOWED_ATTACHMENTS

    override fun baseTick() {
        if (!level().isClientSide && fire && !canDetonateNow()) {
            fire = false
        }

        if (!level().isClientSide && isSignalLost()) {
            prepareFailsafeTick()
        }

        super.baseTick()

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
        resetControlInputs()
        entityData.set(DroneEntity.POWER, 0.0f)
        isNoGravity = false
    }

    private fun applyFailsafeFall() {
        isNoGravity = false
        val motion = deltaMovement
        val vertical = max(motion.y - FAILSAFE_GRAVITY, -MAX_FAILSAFE_FALL_SPEED)
        setDeltaMovement(motion.x * FAILSAFE_AIR_DRAG, vertical, motion.z * FAILSAFE_AIR_DRAG)
    }

    private fun shouldCrashFromFailsafe(): Boolean =
        failsafeTicks > MIN_FAILSAFE_CRASH_TICKS && (horizontalCollision || verticalCollision || onGround())

    private fun crashFromFailsafe() {
        val hasPayload = hasExplosivePayload()
        handleSignalLoss(null)
        if (hasPayload) {
            createCustomExplosion().radius(4.5f).damage(14.0f).explode()
        } else {
            createCustomExplosion().radius(1.25f).damage(3.0f).explode()
        }
        discard()
    }

    private fun hasExplosivePayload(): Boolean {
        val currentItem = currentAttachedItem()
        if (currentItem != null && !currentItem.isEmpty && getItemId(currentItem) in ALLOWED_ATTACHMENTS) {
            return true
        }
        val display = getDisplayEntityAccessor()?.let { entityData.get(it) }.orEmpty()
        return display in ALLOWED_ATTACHMENTS || ALLOWED_ATTACHMENTS.any { display.contains(it.substringAfter(':')) }
    }

    private fun canDetonateNow(): Boolean {
        val currentItem = currentAttachedItem()
        if (currentItem == null || currentItem.isEmpty || getItemId(currentItem) !in ALLOWED_ATTACHMENTS) {
            return false
        }
        val ammoAccessor = getAmmoAccessor() ?: return false
        return entityData.get(ammoAccessor) > 0
    }

    private fun currentAttachedItem(): ItemStack? =
        try {
            val field = DroneEntity::class.java.getDeclaredField("currentItem")
            field.isAccessible = true
            field.get(this) as? ItemStack
        } catch (_: Exception) {
            null
        }

    companion object {
        private const val FAILSAFE_GRAVITY = 0.08
        private const val FAILSAFE_AIR_DRAG = 0.995
        private const val MAX_FAILSAFE_FALL_SPEED = 1.6
        private const val MIN_FAILSAFE_CRASH_TICKS = 6
        private val ALLOWED_ATTACHMENTS = setOf(
            "superbwarfare:rpg_rocket_standard",
            "superbwarfare:rpg_rocket_tbg",
            "superbwarfare:mortar_shell",
        )
    }
}
