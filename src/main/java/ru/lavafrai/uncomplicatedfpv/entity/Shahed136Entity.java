/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.atsuishio.superbwarfare.init.ModDamageTypes
 *  com.atsuishio.superbwarfare.tools.CustomExplosion$Builder
 *  com.atsuishio.superbwarfare.tools.ParticleTool
 *  com.atsuishio.superbwarfare.tools.ParticleTool$ParticleType
 *  javax.annotation.Nullable
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.RegistryAccess
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.core.particles.ParticleTypes
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.syncher.EntityDataAccessor
 *  net.minecraft.network.syncher.EntityDataSerializer
 *  net.minecraft.network.syncher.EntityDataSerializers
 *  net.minecraft.network.syncher.SynchedEntityData
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.util.Mth
 *  net.minecraft.util.RandomSource
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.InteractionResult
 *  net.minecraft.world.damagesource.DamageSource
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.Entity$RemovalReason
 *  net.minecraft.world.entity.EntityDimensions
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.MoverType
 *  net.minecraft.world.entity.Pose
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.level.ChunkPos
 *  net.minecraft.world.level.ClipContext
 *  net.minecraft.world.level.ClipContext$Block
 *  net.minecraft.world.level.ClipContext$Fluid
 *  net.minecraft.world.level.ItemLike
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.BlockHitResult
 *  net.minecraft.world.phys.HitResult$Type
 *  net.minecraft.world.phys.Vec3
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

import com.atsuishio.superbwarfare.init.ModDamageTypes;
import com.atsuishio.superbwarfare.tools.CustomExplosion;
import com.atsuishio.superbwarfare.tools.ParticleTool;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.items.ItemHandlerHelper;
import org.jetbrains.annotations.NotNull;
import ru.lavafrai.uncomplicatedfpv.config.ServerConfig;
import ru.lavafrai.uncomplicatedfpv.item.RadioItem;
import ru.lavafrai.uncomplicatedfpv.registry.ModItems;
import ru.lavafrai.uncomplicatedfpv.registry.ModSounds;
import ru.lavafrai.uncomplicatedfpv.util.ChunkLoadManager;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

public class Shahed136Entity
extends Entity
implements GeoEntity {
    private static final EntityDataAccessor<Boolean> LAUNCHED = SynchedEntityData.defineId(Shahed136Entity.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> TARGET_X = SynchedEntityData.defineId(Shahed136Entity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> TARGET_Y = SynchedEntityData.defineId(Shahed136Entity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> TARGET_Z = SynchedEntityData.defineId(Shahed136Entity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> HEALTH = SynchedEntityData.defineId(Shahed136Entity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<String> LINKED_RADIO_UUID = SynchedEntityData.defineId(Shahed136Entity.class, (EntityDataSerializer)EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Float> SET_SPEED = SynchedEntityData.defineId(Shahed136Entity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> SET_ALTITUDE = SynchedEntityData.defineId(Shahed136Entity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> EVASIVE_MODE = SynchedEntityData.defineId(Shahed136Entity.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> ROLL = SynchedEntityData.defineId(Shahed136Entity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache((GeoAnimatable)this);
    private static final float MAX_HEALTH = 20.0f;
    private static final float TURN_SPEED = 1.5f;
    private static final float MAX_BANK_ANGLE = 30.0f;
    private static final float ACCELERATION = 0.05f;
    private static final float ROLL_SMOOTHING = 2.0f;
    public float oRoll;
    private int launchTicks = 0;
    private boolean hasPlayedStartSound = false;
    @Nullable
    private UUID ownerUUID;
    private final Set<ChunkPos> loadedChunks = new HashSet<ChunkPos>();

    public Shahed136Entity(EntityType<? extends Shahed136Entity> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
        this.noCulling = true;
        this.setMaxUpStep(0.0f);
        this.refreshDimensions();
    }

    public EntityDimensions getDimensions(Pose pose) {
        return EntityDimensions.fixed((float)1.5f, (float)0.5f);
    }

    protected void defineSynchedData() {
        this.entityData.define(LAUNCHED, false);
        this.entityData.define(TARGET_X, Float.valueOf(0.0f));
        this.entityData.define(TARGET_Y, Float.valueOf(64.0f));
        this.entityData.define(TARGET_Z, Float.valueOf(0.0f));
        this.entityData.define(HEALTH, Float.valueOf(20.0f));
        this.entityData.define(LINKED_RADIO_UUID, "");
        this.entityData.define(SET_SPEED, Float.valueOf(0.5f));
        this.entityData.define(SET_ALTITUDE, Float.valueOf(100.0f));
        this.entityData.define(EVASIVE_MODE, false);
        this.entityData.define(ROLL, Float.valueOf(0.0f));
    }

    public boolean isLaunched() {
        return (Boolean)this.entityData.get(LAUNCHED);
    }

    public void setLaunched(boolean launched) {
        this.entityData.set(LAUNCHED, launched);
    }

    public Vec3 getTargetPos() {
        return new Vec3((double)((Float)this.entityData.get(TARGET_X)).floatValue(), (double)((Float)this.entityData.get(TARGET_Y)).floatValue(), (double)((Float)this.entityData.get(TARGET_Z)).floatValue());
    }

    public void setTargetPos(double x, double y, double z) {
        this.entityData.set(TARGET_X, Float.valueOf((float)x));
        this.entityData.set(TARGET_Y, Float.valueOf((float)y));
        this.entityData.set(TARGET_Z, Float.valueOf((float)z));
    }

    public void setSetSpeed(float speed) {
        this.entityData.set(SET_SPEED, Float.valueOf(speed));
    }

    public float getSetSpeed() {
        return ((Float)this.entityData.get(SET_SPEED)).floatValue();
    }

    public void setSetAltitude(float altitude) {
        this.entityData.set(SET_ALTITUDE, Float.valueOf(altitude));
    }

    public float getSetAltitude() {
        return ((Float)this.entityData.get(SET_ALTITUDE)).floatValue();
    }

    public void setEvasiveMode(boolean evasive) {
        this.entityData.set(EVASIVE_MODE, evasive);
    }

    public boolean isEvasiveMode() {
        return (Boolean)this.entityData.get(EVASIVE_MODE);
    }

    public float getRoll() {
        return ((Float)this.entityData.get(ROLL)).floatValue();
    }

    public float getRoll(float partialTick) {
        return Mth.lerp((float)partialTick, (float)this.oRoll, (float)this.getRoll());
    }

    public void setRoll(float roll) {
        this.entityData.set(ROLL, Float.valueOf(roll));
    }

    public float getHealth() {
        return ((Float)this.entityData.get(HEALTH)).floatValue();
    }

    public void setHealth(float health) {
        this.entityData.set(HEALTH, Float.valueOf(Mth.clamp((float)health, (float)0.0f, (float)20.0f)));
    }

    public String getLinkedRadioUUID() {
        return (String)this.entityData.get(LINKED_RADIO_UUID);
    }

    public void setLinkedRadioUUID(String uuid) {
        this.entityData.set(LINKED_RADIO_UUID, uuid);
    }

    @Nullable
    public UUID getOwnerUUID() {
        return this.ownerUUID;
    }

    public void setOwnerUUID(@Nullable UUID uuid) {
        this.ownerUUID = uuid;
    }

    public boolean hurt(@NotNull DamageSource source, float amount) {
        if (this.isInvulnerableTo(source)) {
            return false;
        }
        if (!this.level().isClientSide() && this.getHealth() > 0.0f) {
            float newHealth = this.getHealth() - amount;
            this.setHealth(newHealth);
            if (this.getHealth() <= 0.0f) {
                this.explode();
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

    public boolean isControlledByLocalInstance() {
        return false;
    }

    public void tick() {
        this.oRoll = this.getRoll();
        super.tick();
        if (this.isLaunched()) {
            Object object;
            ++this.launchTicks;
            if (!this.hasPlayedStartSound && this.launchTicks == 1) {
                this.playStartSound();
                this.hasPlayedStartSound = true;
            }
            this.spawnSmokeTrail();
            if (!this.level().isClientSide()) {
                this.updateFlight();
            } else {
                Vec3 motion = this.getDeltaMovement();
                if (motion.lengthSqr() > 0.001) {
                    this.move(MoverType.SELF, motion);
                }
            }
            if (!this.level().isClientSide() && (object = this.level()) instanceof ServerLevel) {
                ServerLevel serverLevel = (ServerLevel)object;
                this.spawnEngineParticles(serverLevel);
                this.handleChunkLoading(serverLevel);
            }
            if (!this.level().isClientSide() && this.launchTicks > 20) {
                AABB box = this.getBoundingBox().inflate(0.1);
                for (BlockPos pos : BlockPos.betweenClosed((int)Mth.floor((double)box.minX), (int)Mth.floor((double)box.minY), (int)Mth.floor((double)box.minZ), (int)Mth.floor((double)box.maxX), (int)Mth.floor((double)box.maxY), (int)Mth.floor((double)box.maxZ))) {
                    if (this.level().getBlockState(pos).getCollisionShape((BlockGetter)this.level(), pos).isEmpty()) continue;
                    this.explode();
                    break;
                }
            }
            if (!this.level().isClientSide() && this.launchTicks > 40 && this.getDeltaMovement().lengthSqr() < 0.05) {
                this.explode();
            }
            if (!this.level().isClientSide() && this.launchTicks > 40 && this.position().distanceToSqr(this.xo, this.yo, this.zo) < 0.01) {
                this.explode();
            }
        } else if (!this.onGround()) {
            this.setDeltaMovement(this.getDeltaMovement().add(0.0, -0.04, 0.0));
            this.move(MoverType.SELF, this.getDeltaMovement());
        } else {
            this.setDeltaMovement(Vec3.ZERO);
        }
        if ((this.horizontalCollision || this.verticalCollision || this.onGround() && this.isLaunched()) && !this.level().isClientSide() && this.isLaunched() && this.launchTicks > 20) {
            this.explode();
        }
        if (!this.level().isClientSide() && this.isLaunched() && this.launchTicks > 20 && this.getDeltaMovement().lengthSqr() < 0.1) {
            this.explode();
        }
        if (this.isInWater() && !this.level().isClientSide()) {
            this.explode();
        }
        this.checkMaxDistance();
    }

    @NotNull
    public InteractionResult interact(@NotNull Player player, @NotNull InteractionHand hand) {
        if (this.isLaunched()) {
            return InteractionResult.PASS;
        }
        ItemStack stack = player.getItemInHand(hand);
        if (stack.is((Item)ModItems.RADIO.get())) {
            return RadioItem.onInteractWithShahed(player, this, stack);
        }
        if (player.isShiftKeyDown() && stack.isEmpty()) {
            if (!this.level().isClientSide()) {
                ItemHandlerHelper.giveItemToPlayer((Player)player, (ItemStack)new ItemStack((ItemLike)ModItems.SHAHED136.get()));
                this.discard();
            }
            return InteractionResult.sidedSuccess((boolean)this.level().isClientSide());
        }
        return InteractionResult.PASS;
    }

    private void updateFlight() {
        Vec3 currentPos = this.position();
        Vec3 targetPos = this.getTargetPos();
        double distXZ = Math.sqrt(currentPos.distanceToSqr(targetPos.x, currentPos.y, targetPos.z));
        double desiredY = targetPos.y;
        float currentTurnSpeed = 1.5f;
        float maxPitch = 45.0f;
        if (distXZ < 100.0) {
            currentTurnSpeed = 5.0f;
            maxPitch = 85.0f;
        }
        if (distXZ > 150.0) {
            desiredY = this.getSetAltitude();
        }
        double dx = targetPos.x - currentPos.x;
        double dy = desiredY - currentPos.y;
        double dz = targetPos.z - currentPos.z;
        float desiredYaw = (float)(Mth.atan2((double)dz, (double)dx) * 57.29577951308232) - 90.0f;
        if (this.isEvasiveMode() && distXZ > 100.0) {
            long time = this.level().getGameTime();
            desiredYaw += (float)Math.sin((double)time * 0.05) * 20.0f;
            dy = (desiredY += Math.cos((double)time * 0.03) * 5.0) - currentPos.y;
        }
        float yawDiff = Mth.wrapDegrees((float)(desiredYaw - this.getYRot()));
        float yawChange = Mth.clamp((float)yawDiff, (float)(-currentTurnSpeed), (float)currentTurnSpeed);
        float newYaw = this.getYRot() + yawChange;
        this.setYRot(newYaw);
        float targetRoll = -yawChange * 15.0f;
        targetRoll = Mth.clamp((float)targetRoll, (float)-30.0f, (float)30.0f);
        float currentRoll = this.getRoll();
        float rollDiff = targetRoll - currentRoll;
        float rollChange = Mth.clamp((float)rollDiff, (float)-2.0f, (float)2.0f);
        this.setRoll(currentRoll + rollChange);
        double dist3D = Math.sqrt(distXZ * distXZ + dy * dy);
        float desiredPitch = (float)(-(Mth.atan2((double)dy, (double)distXZ) * 57.29577951308232));
        desiredPitch = distXZ > 20.0 ? Mth.clamp((float)desiredPitch, (float)(-maxPitch), (float)maxPitch) : Mth.clamp((float)desiredPitch, (float)-90.0f, (float)90.0f);
        float pitchDiff = Mth.wrapDegrees((float)(desiredPitch - this.getXRot()));
        float pitchChange = Mth.clamp((float)pitchDiff, (float)(-currentTurnSpeed), (float)currentTurnSpeed);
        this.setXRot(this.getXRot() + pitchChange);
        float targetSpeed = this.getSetSpeed();
        float currentSpeed = (float)this.getDeltaMovement().length();
        float newSpeed = currentSpeed + Mth.clamp((float)(targetSpeed - currentSpeed), (float)-0.05f, (float)0.05f);
        Vec3 motion = Vec3.directionFromRotation((float)this.getXRot(), (float)this.getYRot()).scale((double)newSpeed);
        if (this.launchTicks > 20) {
            Vec3 start = this.position();
            Vec3 end = start.add(motion.scale(1.5));
            BlockHitResult result = this.level().clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (Entity)this));
            if (result.getType() != HitResult.Type.MISS) {
                this.setPos(result.getLocation());
                this.explode();
                return;
            }
        }
        this.setDeltaMovement(motion);
        this.move(MoverType.SELF, motion);
        if (this.launchTicks > 20 && (this.horizontalCollision || this.verticalCollision || this.onGround())) {
            this.explode();
        }
    }

    private void spawnEngineParticles(ServerLevel serverLevel) {
        if (this.launchTicks % 2 == 0) {
            Vec3 backOffset = Vec3.directionFromRotation((float)this.getXRot(), (float)this.getYRot()).scale(-1.5);
            Vec3 particlePos = this.position().add(backOffset);
            ParticleTool.sendParticle((ServerLevel)serverLevel, (ParticleOptions)ParticleTypes.SMOKE, (double)particlePos.x, (double)particlePos.y, (double)particlePos.z, (int)2, (double)0.1, (double)0.1, (double)0.1, (double)0.01, (boolean)true);
            if (this.launchTicks % 4 == 0) {
                ParticleTool.sendParticle((ServerLevel)serverLevel, (ParticleOptions)ParticleTypes.FLAME, (double)particlePos.x, (double)particlePos.y, (double)particlePos.z, (int)1, (double)0.05, (double)0.05, (double)0.05, (double)0.001, (boolean)true);
            }
        }
    }

    private void spawnSmokeTrail() {
        Level level;
        if (!this.level().isClientSide() && (level = this.level()) instanceof ServerLevel) {
            Vec3 particlePos;
            Vec3 backOffset;
            ServerLevel serverLevel = (ServerLevel)level;
            if (this.launchTicks % 3 == 0) {
                backOffset = Vec3.directionFromRotation((float)this.getXRot(), (float)this.getYRot()).scale(-2.0);
                particlePos = this.position().add(backOffset);
                serverLevel.sendParticles((ParticleOptions)ParticleTypes.CAMPFIRE_COSY_SMOKE, particlePos.x, particlePos.y, particlePos.z, 1, 0.1, 0.1, 0.1, 0.001);
            }
            if (this.launchTicks % 5 == 0) {
                backOffset = Vec3.directionFromRotation((float)this.getXRot(), (float)this.getYRot()).scale(-2.5);
                particlePos = this.position().add(backOffset);
                serverLevel.sendParticles((ParticleOptions)ParticleTypes.CLOUD, particlePos.x, particlePos.y, particlePos.z, 1, 0.2, 0.2, 0.2, 0.005);
            }
        }
    }

    private void playStartSound() {
        if (!this.level().isClientSide()) {
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), (SoundEvent)ModSounds.SHAHED136_START.get(), SoundSource.HOSTILE, 2.0f, 1.0f);
        }
    }

    private void handleChunkLoading(ServerLevel serverLevel) {
        if (!this.isLaunched()) {
            return;
        }
        int chunkX = this.blockPosition().getX() >> 4;
        int chunkZ = this.blockPosition().getZ() >> 4;
        Vec3 velocity = this.getDeltaMovement();
        int aheadX = (int)Math.signum(velocity.x);
        int aheadZ = (int)Math.signum(velocity.z);
        HashSet<ChunkPos> neededChunks = new HashSet<ChunkPos>();
        for (int dx = -1; dx <= 1; ++dx) {
            for (int dz = -1; dz <= 1; ++dz) {
                neededChunks.add(new ChunkPos(chunkX + dx, chunkZ + dz));
            }
        }
        for (int i = 1; i <= 2; ++i) {
            neededChunks.add(new ChunkPos(chunkX + aheadX * i, chunkZ + aheadZ * i));
        }
        HashSet<ChunkPos> toRelease = new HashSet<ChunkPos>(this.loadedChunks);
        toRelease.removeAll(neededChunks);
        for (ChunkPos pos : toRelease) {
            ChunkLoadManager.releaseChunk(serverLevel, pos);
            this.loadedChunks.remove(pos);
        }
        for (ChunkPos pos : neededChunks) {
            if (this.loadedChunks.contains(pos)) continue;
            ChunkLoadManager.forceChunk(serverLevel, pos);
            this.loadedChunks.add(pos);
        }
    }

    private void unloadChunks(ServerLevel serverLevel) {
        for (ChunkPos pos : this.loadedChunks) {
            ChunkLoadManager.releaseChunk(serverLevel, pos);
        }
        this.loadedChunks.clear();
    }

    private void checkMaxDistance() {
        if (!this.level().isClientSide() && this.isLaunched()) {
            double maxDistance = (Double)ServerConfig.SHAHED136_MAX_DISTANCE.get();
            Vec3 startPos = new Vec3((double)((Float)this.entityData.get(TARGET_X)).floatValue(), (double)((Float)this.entityData.get(TARGET_Y)).floatValue(), (double)((Float)this.entityData.get(TARGET_Z)).floatValue());
            if (this.position().distanceTo(startPos) > maxDistance * 2.0) {
                this.explode();
            }
        }
    }

    public void explode() {
        if (this.level().isClientSide() || this.isRemoved()) {
            return;
        }
        Level level = this.level();
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)level;
            this.unloadChunks(serverLevel);
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), (SoundEvent)ModSounds.SHAHED136_ENGINE_END.get(), SoundSource.HOSTILE, 2.0f, 1.0f);
            float damage = (float)((Double)ServerConfig.SHAHED136_EXPLOSION_DAMAGE.get()).doubleValue();
            float radius = (float)((Double)ServerConfig.SHAHED136_EXPLOSION_RADIUS.get()).doubleValue();
            new CustomExplosion.Builder((Entity)this).damageSource(ModDamageTypes.causeCustomExplosionDamage((RegistryAccess)this.level().registryAccess(), (Entity)this, null)).damage(damage).radius(radius).damageMultiplier(2.0f).withParticleType(ParticleTool.ParticleType.GIANT).explode();
            this.discard();
        }
    }

    public float getCurrentSpeed() {
        return (float)this.getDeltaMovement().length();
    }

    public void launch() {
        if (!this.isLaunched()) {
            this.setLaunched(true);
            this.launchTicks = 0;
            RandomSource random = this.level().getRandom();
            float spread = 25.0f;
            float dx = (random.nextFloat() * 2.0f - 1.0f) * spread;
            float dz = (random.nextFloat() * 2.0f - 1.0f) * spread;
            this.entityData.set(TARGET_X, Float.valueOf(((Float)this.entityData.get(TARGET_X)).floatValue() + dx));
            this.entityData.set(TARGET_Z, Float.valueOf(((Float)this.entityData.get(TARGET_Z)).floatValue() + dz));
            Vec3 forward = Vec3.directionFromRotation((float)0.0f, (float)this.getYRot());
            this.setDeltaMovement(forward.scale(0.1));
        }
    }

    public void remove(@NotNull Entity.RemovalReason reason) {
        Level level;
        if (!this.level().isClientSide() && (level = this.level()) instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)level;
            this.unloadChunks(serverLevel);
        }
        super.remove(reason);
    }

    protected void readAdditionalSaveData(@NotNull CompoundTag tag) {
        if (tag.contains("Launched")) {
            this.setLaunched(tag.getBoolean("Launched"));
        }
        if (tag.contains("TargetX")) {
            this.entityData.set(TARGET_X, Float.valueOf(tag.getFloat("TargetX")));
        }
        if (tag.contains("TargetY")) {
            this.entityData.set(TARGET_Y, Float.valueOf(tag.getFloat("TargetY")));
        }
        if (tag.contains("TargetZ")) {
            this.entityData.set(TARGET_Z, Float.valueOf(tag.getFloat("TargetZ")));
        }
        if (tag.contains("Health")) {
            this.setHealth(tag.getFloat("Health"));
        }
        if (tag.contains("LinkedRadioUUID")) {
            this.setLinkedRadioUUID(tag.getString("LinkedRadioUUID"));
        }
        if (tag.hasUUID("OwnerUUID")) {
            this.ownerUUID = tag.getUUID("OwnerUUID");
        }
        if (tag.contains("SetSpeed")) {
            this.setSetSpeed(tag.getFloat("SetSpeed"));
        }
        if (tag.contains("SetAltitude")) {
            this.setSetAltitude(tag.getFloat("SetAltitude"));
        }
        if (tag.contains("EvasiveMode")) {
            this.setEvasiveMode(tag.getBoolean("EvasiveMode"));
        }
        this.launchTicks = tag.getInt("LaunchTicks");
        this.hasPlayedStartSound = tag.getBoolean("HasPlayedStartSound");
    }

    protected void addAdditionalSaveData(@NotNull CompoundTag tag) {
        tag.putBoolean("Launched", this.isLaunched());
        tag.putFloat("TargetX", ((Float)this.entityData.get(TARGET_X)).floatValue());
        tag.putFloat("TargetY", ((Float)this.entityData.get(TARGET_Y)).floatValue());
        tag.putFloat("TargetZ", ((Float)this.entityData.get(TARGET_Z)).floatValue());
        tag.putFloat("Health", this.getHealth());
        tag.putString("LinkedRadioUUID", this.getLinkedRadioUUID());
        if (this.ownerUUID != null) {
            tag.putUUID("OwnerUUID", this.ownerUUID);
        }
        tag.putInt("LaunchTicks", this.launchTicks);
        tag.putBoolean("HasPlayedStartSound", this.hasPlayedStartSound);
        tag.putFloat("SetSpeed", this.getSetSpeed());
        tag.putFloat("SetAltitude", this.getSetAltitude());
        tag.putBoolean("EvasiveMode", this.isEvasiveMode());
    }

    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController[]{new AnimationController((GeoAnimatable)this, "propeller_controller", 0, state -> {
            if (this.isLaunched()) {
                return state.setAndContinue(RawAnimation.begin().thenLoop("fly"));
            }
            return state.setAndContinue(RawAnimation.begin().thenLoop("idle"));
        })});
    }

    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}

