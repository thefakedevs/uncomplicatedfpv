package ru.lavafrai.uncomplicatedfpv.entity

import com.atsuishio.superbwarfare.init.ModDamageTypes
import com.atsuishio.superbwarfare.tools.CustomExplosion
import com.atsuishio.superbwarfare.tools.ParticleTool
import net.minecraft.core.BlockPos
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.Mth
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityDimensions
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.MoverType
import net.minecraft.world.entity.Pose
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.ChunkPos
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.Level
import net.minecraft.world.phys.HitResult
import net.minecraft.world.phys.Vec3
import net.minecraftforge.items.ItemHandlerHelper
import ru.lavafrai.uncomplicatedfpv.config.ServerConfig
import ru.lavafrai.uncomplicatedfpv.item.RadioItem
import ru.lavafrai.uncomplicatedfpv.network.ModNetworking
import ru.lavafrai.uncomplicatedfpv.network.StartShahedSoundPacket
import ru.lavafrai.uncomplicatedfpv.network.StopShahedSoundPacket
import ru.lavafrai.uncomplicatedfpv.registry.ModItems
import ru.lavafrai.uncomplicatedfpv.util.ChunkLoadManager
import software.bernie.geckolib.animatable.GeoEntity
import software.bernie.geckolib.core.animatable.GeoAnimatable
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache
import software.bernie.geckolib.core.animation.AnimatableManager
import software.bernie.geckolib.core.animation.AnimationController
import software.bernie.geckolib.core.animation.RawAnimation
import software.bernie.geckolib.util.GeckoLibUtil
import java.util.UUID
import kotlin.math.cos
import kotlin.math.sign
import kotlin.math.sin
import kotlin.math.sqrt

class Shahed136Entity(type: EntityType<out Shahed136Entity>, level: Level) : Entity(type, level), GeoEntity {
    private val cache: AnimatableInstanceCache = GeckoLibUtil.createInstanceCache(this as GeoAnimatable)
    var oRoll: Float = 0.0f
    private var launchTicks = 0
    private var ownerUUID: UUID? = null
    private val loadedChunks = mutableSetOf<ChunkPos>()
    private var closestApproachDistanceXZ = Double.MAX_VALUE
    private var missedTargetTicks = 0

    init {
        setNoGravity(true)
        noCulling = true
        setMaxUpStep(0.0f)
        refreshDimensions()
    }

    override fun getDimensions(pose: Pose): EntityDimensions = EntityDimensions.fixed(1.5f, 0.5f)

    override fun defineSynchedData() {
        entityData.define(LAUNCHED, false)
        entityData.define(TARGET_X, 0.0f)
        entityData.define(TARGET_Y, 64.0f)
        entityData.define(TARGET_Z, 0.0f)
        entityData.define(HEALTH, MAX_HEALTH)
        entityData.define(LINKED_RADIO_UUID, "")
        entityData.define(SET_SPEED, 0.5f)
        entityData.define(SET_ALTITUDE, 100.0f)
        entityData.define(EVASIVE_MODE, false)
        entityData.define(ROLL, 0.0f)
    }

    fun isLaunched(): Boolean = entityData.get(LAUNCHED)

    fun setLaunched(launched: Boolean) {
        entityData.set(LAUNCHED, launched)
    }

    fun getTargetPos(): Vec3 = Vec3(
        entityData.get(TARGET_X).toDouble(),
        entityData.get(TARGET_Y).toDouble(),
        entityData.get(TARGET_Z).toDouble(),
    )

    fun setTargetPos(x: Double, y: Double, z: Double) {
        entityData.set(TARGET_X, x.toFloat())
        entityData.set(TARGET_Y, y.toFloat())
        entityData.set(TARGET_Z, z.toFloat())
    }

    fun setSetSpeed(speed: Float) {
        entityData.set(SET_SPEED, speed)
    }

    fun getSetSpeed(): Float = entityData.get(SET_SPEED)

    fun setSetAltitude(altitude: Float) {
        entityData.set(SET_ALTITUDE, altitude)
    }

    fun getSetAltitude(): Float = entityData.get(SET_ALTITUDE)

    fun setEvasiveMode(evasive: Boolean) {
        entityData.set(EVASIVE_MODE, evasive)
    }

    fun isEvasiveMode(): Boolean = entityData.get(EVASIVE_MODE)

    fun getRoll(): Float = entityData.get(ROLL)

    fun getRoll(partialTick: Float): Float = Mth.lerp(partialTick, oRoll, getRoll())

    fun setRoll(roll: Float) {
        entityData.set(ROLL, roll)
    }

    fun getHealth(): Float = entityData.get(HEALTH)

    fun setHealth(health: Float) {
        entityData.set(HEALTH, Mth.clamp(health, 0.0f, MAX_HEALTH))
    }

    fun getLinkedRadioUUID(): String = entityData.get(LINKED_RADIO_UUID)

    fun setLinkedRadioUUID(uuid: String) {
        entityData.set(LINKED_RADIO_UUID, uuid)
    }

    fun setOwnerUUID(uuid: UUID?) {
        ownerUUID = uuid
    }

    override fun hurt(source: DamageSource, amount: Float): Boolean {
        if (isInvulnerableTo(source)) {
            return false
        }
        if (!level().isClientSide && getHealth() > 0.0f) {
            setHealth(getHealth() - amount)
            if (getHealth() <= 0.0f) {
                explode()
            }
            return true
        }
        return false
    }

    override fun isPickable(): Boolean = true

    override fun canBeCollidedWith(): Boolean = true

    override fun isPushable(): Boolean = false

    override fun shouldRenderAtSqrDistance(distance: Double): Boolean = true

    override fun isControlledByLocalInstance(): Boolean = false

    override fun tick() {
        oRoll = getRoll()
        super.tick()

        if (isLaunched()) {
            launchTicks++
            spawnSmokeTrail()

            if (!level().isClientSide) {
                updateFlight()
            } else {
                val motion = deltaMovement
                if (motion.lengthSqr() > 0.001) {
                    move(MoverType.SELF, motion)
                }
            }

            val serverLevel = level() as? ServerLevel
            if (!level().isClientSide && serverLevel != null) {
                spawnEngineParticles(serverLevel)
                handleChunkLoading(serverLevel)
            }

            if (!level().isClientSide && launchTicks > 20) {
                val box = boundingBox.inflate(0.1)
                for (pos in BlockPos.betweenClosed(
                    Mth.floor(box.minX),
                    Mth.floor(box.minY),
                    Mth.floor(box.minZ),
                    Mth.floor(box.maxX),
                    Mth.floor(box.maxY),
                    Mth.floor(box.maxZ),
                )) {
                    if (!level().getBlockState(pos).getCollisionShape(level(), pos).isEmpty) {
                        explode()
                        break
                    }
                }
            }

            if (!level().isClientSide && launchTicks > 40 && deltaMovement.lengthSqr() < 0.05) {
                explode()
            }
            if (!level().isClientSide && launchTicks > 40 && position().distanceToSqr(xo, yo, zo) < 0.01) {
                explode()
            }
        } else if (!onGround()) {
            deltaMovement = deltaMovement.add(0.0, -0.04, 0.0)
            move(MoverType.SELF, deltaMovement)
        } else {
            deltaMovement = Vec3.ZERO
        }

        if ((horizontalCollision || verticalCollision || (onGround() && isLaunched())) && !level().isClientSide && isLaunched() && launchTicks > 20) {
            explode()
        }
        if (!level().isClientSide && isLaunched() && launchTicks > 20 && deltaMovement.lengthSqr() < 0.1) {
            explode()
        }
        if (isInWater && !level().isClientSide) {
            explode()
        }
        checkMaxDistance()
    }

    override fun interact(player: Player, hand: InteractionHand): InteractionResult {
        if (isLaunched()) {
            return InteractionResult.PASS
        }

        val stack = player.getItemInHand(hand)
        if (stack.`is`(ModItems.RADIO.get())) {
            return RadioItem.onInteractWithShahed(player, this, stack)
        }
        if (player.isShiftKeyDown && stack.isEmpty) {
            if (!level().isClientSide) {
                ItemHandlerHelper.giveItemToPlayer(player, ItemStack(ModItems.SHAHED136.get()))
                discard()
            }
            return InteractionResult.sidedSuccess(level().isClientSide)
        }
        return InteractionResult.PASS
    }

    private fun updateFlight() {
        val currentPos = position()
        val targetPos = getTargetPos()
        val distXZ = sqrt(currentPos.distanceToSqr(targetPos.x, currentPos.y, targetPos.z))
        var desiredY = targetPos.y
        var currentTurnSpeed = TURN_SPEED
        var maxPitch = 45.0f
        val dx = targetPos.x - currentPos.x
        val dz = targetPos.z - currentPos.z

        if (missedTargetTicks == 0) {
            if (distXZ < closestApproachDistanceXZ) {
                closestApproachDistanceXZ = distXZ
            } else {
                val horizontalMotionTowardTarget = dx * deltaMovement.x + dz * deltaMovement.z
                if (
                    closestApproachDistanceXZ <= MISS_DETECTION_RADIUS &&
                    distXZ > closestApproachDistanceXZ + MISS_DETECTION_MARGIN &&
                    horizontalMotionTowardTarget < 0.0
                ) {
                    missedTargetTicks = 1
                }
            }
        }

        if (distXZ < 100.0) {
            currentTurnSpeed = 5.0f
            maxPitch = 85.0f
        }
        if (missedTargetTicks > 0) {
            missedTargetTicks++
            desiredY = targetPos.y - missedTargetTicks * MISSED_TARGET_DESCENT_PER_TICK
        } else if (distXZ > 150.0) {
            desiredY = getSetAltitude().toDouble()
        }

        var dy = desiredY - currentPos.y
        var desiredYaw = (Mth.atan2(dz, dx) * RAD_TO_DEG).toFloat() - 90.0f
        if (isEvasiveMode() && distXZ > 100.0) {
            val time = level().gameTime
            desiredYaw += (sin(time * 0.05) * 20.0).toFloat()
            desiredY += cos(time * 0.03) * 5.0
            dy = desiredY - currentPos.y
        }

        val yawDiff = Mth.wrapDegrees(desiredYaw - yRot)
        val yawChange = Mth.clamp(yawDiff, -currentTurnSpeed, currentTurnSpeed)
        yRot += yawChange

        val targetRoll = Mth.clamp(-yawChange * 15.0f, -MAX_BANK_ANGLE, MAX_BANK_ANGLE)
        val rollChange = Mth.clamp(targetRoll - getRoll(), -ROLL_SMOOTHING, ROLL_SMOOTHING)
        setRoll(getRoll() + rollChange)

        val desiredPitch = (-(Mth.atan2(dy, distXZ) * RAD_TO_DEG)).toFloat().let {
            if (distXZ > 20.0) Mth.clamp(it, -maxPitch, maxPitch) else Mth.clamp(it, -90.0f, 90.0f)
        }
        val pitchDiff = Mth.wrapDegrees(desiredPitch - xRot)
        xRot += Mth.clamp(pitchDiff, -currentTurnSpeed, currentTurnSpeed)

        val currentSpeed = deltaMovement.length().toFloat()
        val newSpeed = currentSpeed + Mth.clamp(getSetSpeed() - currentSpeed, -ACCELERATION, ACCELERATION)
        val motion = Vec3.directionFromRotation(xRot, yRot).scale(newSpeed.toDouble())
        if (launchTicks > 20) {
            val start = position()
            val end = start.add(motion.scale(1.5))
            val result = level().clip(ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this))
            if (result.type != HitResult.Type.MISS) {
                setPos(result.location)
                explode()
                return
            }
        }

        deltaMovement = motion
        move(MoverType.SELF, motion)
        if (launchTicks > 20 && (horizontalCollision || verticalCollision || onGround())) {
            explode()
        }
    }

    private fun spawnEngineParticles(serverLevel: ServerLevel) {
        if (launchTicks % 2 == 0) {
            val particlePos = position().add(Vec3.directionFromRotation(xRot, yRot).scale(-1.5))
            ParticleTool.sendParticle(serverLevel, ParticleTypes.SMOKE, particlePos.x, particlePos.y, particlePos.z, 2, 0.1, 0.1, 0.1, 0.01, true)
            if (launchTicks % 4 == 0) {
                ParticleTool.sendParticle(serverLevel, ParticleTypes.FLAME, particlePos.x, particlePos.y, particlePos.z, 1, 0.05, 0.05, 0.05, 0.001, true)
            }
        }
    }

    private fun spawnSmokeTrail() {
        val serverLevel = level() as? ServerLevel ?: return
        if (level().isClientSide) {
            return
        }
        if (launchTicks % 3 == 0) {
            val particlePos = position().add(Vec3.directionFromRotation(xRot, yRot).scale(-2.0))
            serverLevel.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, particlePos.x, particlePos.y, particlePos.z, 1, 0.1, 0.1, 0.1, 0.001)
        }
        if (launchTicks % 5 == 0) {
            val particlePos = position().add(Vec3.directionFromRotation(xRot, yRot).scale(-2.5))
            serverLevel.sendParticles(ParticleTypes.CLOUD, particlePos.x, particlePos.y, particlePos.z, 1, 0.2, 0.2, 0.2, 0.005)
        }
    }

    private fun handleChunkLoading(serverLevel: ServerLevel) {
        if (!isLaunched()) {
            return
        }
        val chunkX = blockPosition().x shr 4
        val chunkZ = blockPosition().z shr 4
        val velocity = deltaMovement
        val aheadX = sign(velocity.x).toInt()
        val aheadZ = sign(velocity.z).toInt()
        val neededChunks = mutableSetOf<ChunkPos>()
        for (dx in -1..1) {
            for (dz in -1..1) {
                neededChunks += ChunkPos(chunkX + dx, chunkZ + dz)
            }
        }
        for (i in 1..2) {
            neededChunks += ChunkPos(chunkX + aheadX * i, chunkZ + aheadZ * i)
        }

        val toRelease = loadedChunks.toMutableSet().apply { removeAll(neededChunks) }
        for (pos in toRelease) {
            ChunkLoadManager.releaseChunk(serverLevel, pos)
            loadedChunks -= pos
        }
        for (pos in neededChunks) {
            if (loadedChunks.add(pos)) {
                ChunkLoadManager.forceChunk(serverLevel, pos)
            }
        }
    }

    private fun unloadChunks(serverLevel: ServerLevel) {
        for (pos in loadedChunks) {
            ChunkLoadManager.releaseChunk(serverLevel, pos)
        }
        loadedChunks.clear()
    }

    private fun checkMaxDistance() {
        if (!level().isClientSide && isLaunched()) {
            val maxDistance = ServerConfig.SHAHED136_MAX_DISTANCE!!.get()
            val startPos = Vec3(entityData.get(TARGET_X).toDouble(), entityData.get(TARGET_Y).toDouble(), entityData.get(TARGET_Z).toDouble())
            if (position().distanceTo(startPos) > maxDistance * 2.0) {
                explode()
            }
        }
    }

    fun explode() {
        val serverLevel = level() as? ServerLevel ?: return
        if (level().isClientSide || isRemoved) {
            return
        }

        unloadChunks(serverLevel)
        ModNetworking.sendToAllNear(x, y, z, 512.0, level().dimension(), StopShahedSoundPacket(uuid))
        val damage = ServerConfig.SHAHED136_EXPLOSION_DAMAGE!!.get().toFloat()
        val radius = ServerConfig.SHAHED136_EXPLOSION_RADIUS!!.get().toFloat()
        CustomExplosion.Builder(this)
            .damageSource(ModDamageTypes.causeCustomExplosionDamage(level().registryAccess(), this, null))
            .damage(damage)
            .radius(radius)
            .damageMultiplier(2.0f)
            .withParticleType(ParticleTool.ParticleType.GIANT)
            .explode()
        discard()
    }

    fun getCurrentSpeed(): Float = deltaMovement.length().toFloat()

    fun launch() {
        if (!isLaunched()) {
            setLaunched(true)
            launchTicks = 0
            closestApproachDistanceXZ = Double.MAX_VALUE
            missedTargetTicks = 0
            if (!level().isClientSide) {
                ModNetworking.sendToAllNear(x, y, z, 512.0, level().dimension(), StartShahedSoundPacket(uuid, id, x, y, z))
            }
            val random = level().random
            val spread = 25.0f
            val dx = (random.nextFloat() * 2.0f - 1.0f) * spread
            val dz = (random.nextFloat() * 2.0f - 1.0f) * spread
            entityData.set(TARGET_X, entityData.get(TARGET_X) + dx)
            entityData.set(TARGET_Z, entityData.get(TARGET_Z) + dz)
            deltaMovement = Vec3.directionFromRotation(0.0f, yRot).scale(0.1)
        }
    }

    override fun remove(reason: RemovalReason) {
        (level() as? ServerLevel)?.let {
            if (!level().isClientSide) {
                unloadChunks(it)
            }
        }
        super.remove(reason)
    }

    override fun readAdditionalSaveData(tag: CompoundTag) {
        if (tag.contains("Launched")) setLaunched(tag.getBoolean("Launched"))
        if (tag.contains("TargetX")) entityData.set(TARGET_X, tag.getFloat("TargetX"))
        if (tag.contains("TargetY")) entityData.set(TARGET_Y, tag.getFloat("TargetY"))
        if (tag.contains("TargetZ")) entityData.set(TARGET_Z, tag.getFloat("TargetZ"))
        if (tag.contains("Health")) setHealth(tag.getFloat("Health"))
        if (tag.contains("LinkedRadioUUID")) setLinkedRadioUUID(tag.getString("LinkedRadioUUID"))
        if (tag.hasUUID("OwnerUUID")) ownerUUID = tag.getUUID("OwnerUUID")
        if (tag.contains("SetSpeed")) setSetSpeed(tag.getFloat("SetSpeed"))
        if (tag.contains("SetAltitude")) setSetAltitude(tag.getFloat("SetAltitude"))
        if (tag.contains("EvasiveMode")) setEvasiveMode(tag.getBoolean("EvasiveMode"))
        launchTicks = tag.getInt("LaunchTicks")
        if (tag.contains("ClosestApproachDistanceXZ")) {
            closestApproachDistanceXZ = tag.getDouble("ClosestApproachDistanceXZ")
        }
        missedTargetTicks = tag.getInt("MissedTargetTicks")
    }

    override fun addAdditionalSaveData(tag: CompoundTag) {
        tag.putBoolean("Launched", isLaunched())
        tag.putFloat("TargetX", entityData.get(TARGET_X))
        tag.putFloat("TargetY", entityData.get(TARGET_Y))
        tag.putFloat("TargetZ", entityData.get(TARGET_Z))
        tag.putFloat("Health", getHealth())
        tag.putString("LinkedRadioUUID", getLinkedRadioUUID())
        ownerUUID?.let { tag.putUUID("OwnerUUID", it) }
        tag.putInt("LaunchTicks", launchTicks)
        tag.putFloat("SetSpeed", getSetSpeed())
        tag.putFloat("SetAltitude", getSetAltitude())
        tag.putBoolean("EvasiveMode", isEvasiveMode())
        tag.putDouble("ClosestApproachDistanceXZ", closestApproachDistanceXZ)
        tag.putInt("MissedTargetTicks", missedTargetTicks)
    }

    override fun registerControllers(controllers: AnimatableManager.ControllerRegistrar) {
        controllers.add(
            AnimationController(this, "propeller_controller", 0) { state ->
                state.setAndContinue(RawAnimation.begin().thenLoop(if (isLaunched()) "fly" else "idle"))
            },
        )
    }

    override fun getAnimatableInstanceCache(): AnimatableInstanceCache = cache

    companion object {
        private const val MAX_HEALTH = 20.0f
        private const val TURN_SPEED = 1.5f
        private const val MAX_BANK_ANGLE = 30.0f
        private const val ACCELERATION = 0.05f
        private const val ROLL_SMOOTHING = 2.0f
        private const val RAD_TO_DEG = 57.29577951308232
        private const val MISS_DETECTION_RADIUS = 100.0
        private const val MISS_DETECTION_MARGIN = 1.0
        private const val MISSED_TARGET_DESCENT_PER_TICK = 0.025

        private val LAUNCHED: EntityDataAccessor<Boolean> =
            SynchedEntityData.defineId(Shahed136Entity::class.java, EntityDataSerializers.BOOLEAN)
        private val TARGET_X: EntityDataAccessor<Float> =
            SynchedEntityData.defineId(Shahed136Entity::class.java, EntityDataSerializers.FLOAT)
        private val TARGET_Y: EntityDataAccessor<Float> =
            SynchedEntityData.defineId(Shahed136Entity::class.java, EntityDataSerializers.FLOAT)
        private val TARGET_Z: EntityDataAccessor<Float> =
            SynchedEntityData.defineId(Shahed136Entity::class.java, EntityDataSerializers.FLOAT)
        private val HEALTH: EntityDataAccessor<Float> =
            SynchedEntityData.defineId(Shahed136Entity::class.java, EntityDataSerializers.FLOAT)
        private val LINKED_RADIO_UUID: EntityDataAccessor<String> =
            SynchedEntityData.defineId(Shahed136Entity::class.java, EntityDataSerializers.STRING)
        private val SET_SPEED: EntityDataAccessor<Float> =
            SynchedEntityData.defineId(Shahed136Entity::class.java, EntityDataSerializers.FLOAT)
        private val SET_ALTITUDE: EntityDataAccessor<Float> =
            SynchedEntityData.defineId(Shahed136Entity::class.java, EntityDataSerializers.FLOAT)
        private val EVASIVE_MODE: EntityDataAccessor<Boolean> =
            SynchedEntityData.defineId(Shahed136Entity::class.java, EntityDataSerializers.BOOLEAN)
        private val ROLL: EntityDataAccessor<Float> =
            SynchedEntityData.defineId(Shahed136Entity::class.java, EntityDataSerializers.FLOAT)
    }
}
