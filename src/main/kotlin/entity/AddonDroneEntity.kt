package ru.lavafrai.uncomplicatedfpv.entity

import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity
import com.atsuishio.superbwarfare.item.Monitor
import com.atsuishio.superbwarfare.tools.EntityFindUtil
import com.mojang.authlib.GameProfile
import net.minecraft.ChatFormatting
import net.minecraft.client.Minecraft
import net.minecraft.client.player.LocalPlayer
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance
import net.minecraft.client.resources.sounds.SoundInstance
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.util.Mth
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.GameType
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.api.distmarker.OnlyIn
import net.minecraftforge.common.MinecraftForge
import net.minecraftforge.common.capabilities.ForgeCapabilities
import net.minecraftforge.common.util.FakePlayerFactory
import net.minecraftforge.event.TickEvent
import net.minecraftforge.items.ItemHandlerHelper
import net.minecraftforge.registries.ForgeRegistries
import ru.lavafrai.uncomplicatedfpv.config.ServerConfig
import ru.lavafrai.uncomplicatedfpv.registry.ModEntityTypes
import ru.lavafrai.uncomplicatedfpv.registry.ModItems as AddonItems
import ru.lavafrai.uncomplicatedfpv.registry.ModSounds
import java.lang.reflect.Field
import java.nio.charset.StandardCharsets
import java.util.UUID
import java.util.WeakHashMap
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.sqrt
import com.atsuishio.superbwarfare.init.ModItems as SuperbItems

abstract class AddonDroneEntity(
    type: EntityType<out DroneEntity>,
    level: Level,
) : DroneEntity(type as EntityType<DroneEntity>, level) {
    private var controlSession: ControlSession? = null
    private var operatorPosition: Vec3? = null
    private var signalRecalcTicks = 0

    init {
        entityData.define(OPERATOR_POS_X, 0.0f)
        entityData.define(OPERATOR_POS_Y, 0.0f)
        entityData.define(OPERATOR_POS_Z, 0.0f)
        entityData.define(OPERATOR_POS_VALID, false)
        entityData.define(SIGNAL_QUALITY, 1.0f)
        entityData.define(SIGNAL_LOST, false)
    }

    override fun getEngineSound(): SoundEvent = ModSounds.FPV_DRONE_ENGINE.get()

    override fun getEngineSoundVolume(): Float =
        ClientAudio.adjustExteriorVolume(this, super.getEngineSoundVolume())

    override fun getMaxHealth(): Float = 2.5f

    override fun shouldRenderAtSqrDistance(distance: Double): Boolean = true

    override fun canCollideWith(entity: Entity): Boolean =
        !isSpectatorPlayer(entity) && super.canCollideWith(entity)

    override fun push(entity: Entity) {
        if (isSpectatorPlayer(entity)) {
            return
        }
        super.push(entity)
    }

    override fun canAddPassenger(passenger: Entity): Boolean =
        !isSpectatorPlayer(passenger) && super.canAddPassenger(passenger)

    override fun hitEntityCrash(player: Player?, target: Entity) {
        if (isSpectatorPlayer(target)) {
            return
        }
        super.hitEntityCrash(player, target)
    }

    private fun isSpectatorPlayer(entity: Entity): Boolean =
        entity is Player && entity.isSpectator

    abstract fun getModelResource(): ResourceLocation

    abstract fun getTextureResource(): ResourceLocation

    open fun getAnimationResource(): ResourceLocation = ModEntityTypes.DEFAULT_ANIMATION

    open fun applySpawnLoadout() = Unit

    protected open fun getAllowedAttachments(): Set<String>? = null

    protected fun canAcceptAttachment(stack: ItemStack): Boolean =
        getAllowedAttachments()?.contains(getItemId(stack)) ?: true

    protected fun getItemId(stack: ItemStack): String =
        ForgeRegistries.ITEMS.getKey(stack.item)?.toString().orEmpty()

    override fun interact(player: Player, hand: InteractionHand): InteractionResult {
        val stack = player.mainHandItem
        val energyCap = stack.getCapability(ForgeCapabilities.ENERGY).resolve()
        val needed = maxOf(0, getMaxEnergy() - getEnergy())
        if (!stack.isEmpty && hasEnergyStorage() && energyCap.isPresent && needed > 0) {
            val transferred = energyCap.get().extractEnergy(needed, false)
            if (transferred > 0) {
                if (!level().isClientSide) {
                    setEnergy(getEnergy() + transferred)
                    player.displayClientMessage(Component.literal("+$transferred FE"), true)
                }
                return InteractionResult.sidedSuccess(level().isClientSide)
            }
        }

        val itemId = getItemId(stack)
        if (itemId == "superbwarfare:monitor") {
            if (!player.isCrouching) {
                val result = super.interact(player, hand)
                if (result.consumesAction() && !level().isClientSide && player is ServerPlayer) {
                    if (entityData.get(DroneEntity.LINKED) && entityData.get(DroneEntity.CONTROLLER) == player.stringUUID) {
                        beginRemoteControl(player)
                    }
                }
                return result
            }

            if (!level().isClientSide && player is ServerPlayer && entityData.get(DroneEntity.CONTROLLER) == player.stringUUID) {
                endRemoteControl(player)
            }
            return super.interact(player, hand)
        }

        if (player.isCrouching && stack.isEmpty) {
            return handleDisassembly(player)
        }
        if (!stack.isEmpty && !player.isCrouching && itemId.startsWith("superbwarfare:") && !canAcceptAttachment(stack)) {
            player.displayClientMessage(
                Component.translatable("tips.uncomplicatedfpv.drone.attachment_not_allowed").withStyle(ChatFormatting.RED),
                true,
            )
            return InteractionResult.sidedSuccess(level().isClientSide)
        }
        return super.interact(player, hand)
    }

    private fun handleDisassembly(player: Player): InteractionResult {
        if (level().isClientSide) {
            return InteractionResult.SUCCESS
        }
        if (player is ServerPlayer && entityData.get(DroneEntity.CONTROLLER) == player.stringUUID) {
            endRemoteControl(player)
        }

        val droneItem = droneItem
        if (droneItem.isEmpty) {
            return super.interact(player, InteractionHand.MAIN_HAND)
        }

        ItemHandlerHelper.giveItemToPlayer(player, droneItem)
        giveLoadedAttachmentToPlayer(player)
        try {
            player.inventory.items
                .filter { it.item == SuperbItems.MONITOR.get() }
                .forEach { itemStack ->
                    if (itemStack.tag?.getString("LinkedDrone") == stringUUID) {
                        Monitor.disLink(itemStack, player)
                    }
                }
        } catch (_: Exception) {
        }
        discard()
        return InteractionResult.SUCCESS
    }

    private val droneItem: ItemStack
        get() = when (ForgeRegistries.ENTITY_TYPES.getKey(type)?.toString()) {
            "uncomplicatedfpv:mavic_drone_with_drop" -> ItemStack(AddonItems.MAVIC_DRONE_WITH_DROP.get())
            "uncomplicatedfpv:mavic_drone_no_drop" -> ItemStack(AddonItems.MAVIC_DRONE_NO_DROP.get())
            "uncomplicatedfpv:fpv_drone" -> ItemStack(AddonItems.FPV_DRONE.get())
            else -> ItemStack.EMPTY
        }

    private fun giveLoadedAttachmentToPlayer(player: Player) {
        val stack = currentAttachedItem() ?: return
        if (stack.isEmpty) {
            return
        }

        val ammo = getAmmoAccessor()?.let { entityData.get(it) } ?: stack.count
        if (ammo <= 0) {
            return
        }

        ItemHandlerHelper.giveItemToPlayer(player, stack.copyWithCount(ammo))
    }

    protected fun currentAttachedItem(): ItemStack? =
        try {
            val field = DroneEntity::class.java.getDeclaredField("currentItem")
            field.isAccessible = true
            field.get(this) as? ItemStack
        } catch (_: Exception) {
            null
        }

    fun quickLoadAttachment(stack: ItemStack) {
        val serverLevel = level() as? ServerLevel ?: return
        if (stack.isEmpty) {
            return
        }
        val fakePlayer = FakePlayerFactory.get(serverLevel, WRB_FAKE_PROFILE)
        val previous = fakePlayer.mainHandItem
        fakePlayer.setItemInHand(InteractionHand.MAIN_HAND, stack.copy())
        interact(fakePlayer, InteractionHand.MAIN_HAND)
        fakePlayer.setItemInHand(InteractionHand.MAIN_HAND, previous)
    }

    fun getOperatorPosition(): Vec3? {
        if (!level().isClientSide) {
            return controlSession?.originPos ?: operatorPosition
        }
        if (!entityData.get(OPERATOR_POS_VALID)) {
            return null
        }
        return Vec3(
            entityData.get(OPERATOR_POS_X).toDouble(),
            entityData.get(OPERATOR_POS_Y).toDouble(),
            entityData.get(OPERATOR_POS_Z).toDouble(),
        )
    }

    fun getSignalQuality(): Double =
        entityData.get(SIGNAL_QUALITY).toDouble().coerceIn(0.0, 1.0)

    fun isSignalLost(): Boolean =
        entityData.get(SIGNAL_LOST)

    private fun updateOperatorPosition() {
        val pos = controlSession?.originPos ?: operatorPosition
        if (pos != null) {
            operatorPosition = pos
            entityData.set(OPERATOR_POS_X, pos.x.toFloat())
            entityData.set(OPERATOR_POS_Y, pos.y.toFloat())
            entityData.set(OPERATOR_POS_Z, pos.z.toFloat())
            entityData.set(OPERATOR_POS_VALID, true)
        } else {
            operatorPosition = null
            entityData.set(OPERATOR_POS_X, 0.0f)
            entityData.set(OPERATOR_POS_Y, 0.0f)
            entityData.set(OPERATOR_POS_Z, 0.0f)
            entityData.set(OPERATOR_POS_VALID, false)
        }
    }

    private fun updateSignalQuality(force: Boolean = false) {
        if (level().isClientSide) {
            return
        }

        val origin = getOperatorPosition()
        if (origin == null) {
            entityData.set(SIGNAL_QUALITY, 1.0f)
            signalRecalcTicks = 0
            return
        }

        val interval = ServerConfig.SIGNAL_RECALC_INTERVAL_TICKS?.get() ?: 10
        if (!force && signalRecalcTicks > 0) {
            signalRecalcTicks -= 1
            return
        }

        signalRecalcTicks = interval.coerceAtLeast(1) - 1
        val sample = DroneSignalModel.evaluate(level(), this, origin)
        val smoothing = ServerConfig.SIGNAL_QUALITY_SMOOTHING?.get()?.coerceIn(0.0, 1.0) ?: 1.0
        val quality = DroneSignalRules.smoothSignalQuality(getSignalQuality(), sample.quality, smoothing, force)
        entityData.set(SIGNAL_QUALITY, quality.toFloat())
    }

    fun beginRemoteControl(player: ServerPlayer): Boolean {
        val controllerId = entityData.get(DroneEntity.CONTROLLER)
        if (!controllerId.isNullOrEmpty() && controllerId != "undefined" && controllerId != player.stringUUID) {
            return false
        }
        if (controlSession == null) {
            controlSession = ControlSession(
                player.level().dimension(),
                player.getEyePosition(),
                player.yRot,
                player.xRot,
                player.gameMode.gameModeForPlayer,
            )
            updateOperatorPosition()
            updateSignalQuality(force = true)
        }
        return true
    }

    fun endRemoteControl(player: ServerPlayer) {
        if (controlSession == null) {
            return
        }
        val wasSignalLost = isSignalLost()
        val controllerId = entityData.get(DroneEntity.CONTROLLER)
        if (!controllerId.isNullOrEmpty() && controllerId != "undefined" && controllerId != player.stringUUID) {
            return
        }
        controlSession = null
        operatorPosition = null
        updateOperatorPosition()
        if (!wasSignalLost) {
            entityData.set(SIGNAL_LOST, false)
            updateSignalQuality(force = true)
        }
    }

    fun handleSignalLoss(source: ServerPlayer?) {
        val serverLevel = level() as? ServerLevel ?: return
        if (level().isClientSide || isRemoved) {
            return
        }

        val previousControllerId = entityData.get(DroneEntity.CONTROLLER)
        resetControlInputs()
        entityData.set(SIGNAL_LOST, true)
        entityData.set(SIGNAL_QUALITY, 0.0f)
        entityData.set(DroneEntity.LINKED, false)
        entityData.set(DroneEntity.CONTROLLER, "none")

        if (source != null) {
            unlinkMonitorsFromPlayer(source, stringUUID, SuperbItems.MONITOR.get())
        } else {
            val controller = if (!previousControllerId.isNullOrEmpty() && previousControllerId != "undefined" && previousControllerId != "none") {
                EntityFindUtil.findPlayer(serverLevel, previousControllerId)
            } else {
                null
            }
            if (controller is ServerPlayer) {
                unlinkMonitorsFromPlayer(controller, stringUUID, SuperbItems.MONITOR.get())
            }
        }
        controlSession = null
        operatorPosition = null
        updateOperatorPosition()

        unlinkAllLinkedMonitors(serverLevel)
    }

    override fun baseTick() {
        super.baseTick()
        val serverLevel = level() as? ServerLevel ?: return
        val controllerId = entityData.get(DroneEntity.CONTROLLER)
        val controller = if (!controllerId.isNullOrEmpty() && controllerId != "undefined") {
            EntityFindUtil.findPlayer(serverLevel, controllerId)
        } else {
            null
        }

        if (!level().isClientSide && controller is ServerPlayer) {
            val mainHand = controller.mainHandItem
            val tag = mainHand.tag
            val isUsingMonitor = tag != null &&
                mainHand.`is`(SuperbItems.MONITOR.get()) &&
                tag.getBoolean("Linked") &&
                tag.getBoolean("Using") &&
                tag.getString("LinkedDrone") == stringUUID

            if (isUsingMonitor && controlSession == null) {
                beginRemoteControl(controller)
            }
            if (!isUsingMonitor && controlSession != null) {
                endRemoteControl(controller)
            }
            updateSignalQuality()
            if (isUsingMonitor) {
                val signalLostNow = DroneSignalRules.isPastMaxDistance(this, getOperatorPosition())
                if (signalLostNow) {
                    if (!isSignalLost()) {
                        entityData.set(SIGNAL_LOST, true)
                        if (enterSignalLostState(controller)) {
                            return
                        }
                    }
                    tickSignalLostState(controller)
                } else if (isSignalLost()) {
                    entityData.set(SIGNAL_LOST, false)
                    exitSignalLostState(controller)
                }
            }
        }
        if (!level().isClientSide) {
            updateOperatorPosition()
        }
    }

    protected open fun enterSignalLostState(controller: ServerPlayer?): Boolean {
        handleSignalLoss(controller)
        return true
    }

    protected open fun tickSignalLostState(controller: ServerPlayer?) = Unit

    protected open fun exitSignalLostState(controller: ServerPlayer?) = Unit

    protected fun prepareSignalLostFallTick() {
        resetControlInputs()
        entityData.set(DroneEntity.POWER, 0.0f)
        isNoGravity = false
    }

    protected fun applySignalLostFall(gravity: Double, airDrag: Double, maxFallSpeed: Double) {
        isNoGravity = false
        if (onGround()) {
            setDeltaMovement(0.0, 0.0, 0.0)
            return
        }

        val motion = deltaMovement
        val vertical = max(motion.y - gravity, -maxFallSpeed)
        setDeltaMovement(motion.x * airDrag, vertical, motion.z * airDrag)
    }

    override fun remove(reason: RemovalReason) {
        val serverLevel = level() as? ServerLevel
        if (!level().isClientSide && serverLevel != null) {
            val controllerId = entityData.get(DroneEntity.CONTROLLER)
            val controller = if (!controllerId.isNullOrEmpty() && controllerId != "undefined") {
                EntityFindUtil.findPlayer(serverLevel, controllerId)
            } else {
                null
            }
            if (controller is ServerPlayer && controlSession != null) {
                endRemoteControl(controller)
            }
        }
        super.remove(reason)
    }

    private fun unlinkAllLinkedMonitors(serverLevel: ServerLevel) {
        val monitorItem = SuperbItems.MONITOR.get()
        val droneId = stringUUID
        for (player in serverLevel.players()) {
            unlinkMonitorsFromPlayer(player, droneId, monitorItem)
        }
    }

    private fun unlinkMonitorsFromPlayer(player: ServerPlayer, droneId: String, monitorItem: Item) {
        unlinkMonitorCollection(player.inventory.items, player, droneId, monitorItem)
        unlinkMonitorCollection(player.inventory.offhand, player, droneId, monitorItem)
    }

    private fun unlinkMonitorCollection(stacks: List<ItemStack>, player: ServerPlayer, droneId: String, monitorItem: Item) {
        for (stack in stacks) {
            val tag = stack.tag
            if (!stack.isEmpty && stack.`is`(monitorItem) && tag != null && tag.getString("LinkedDrone") == droneId) {
                tag.putBoolean("Using", false)
                Monitor.disLink(stack, player)
            }
        }
    }

    protected fun resetControlInputs() {
        setLeftInputDown(false)
        setRightInputDown(false)
        setForwardInputDown(false)
        setBackInputDown(false)
        setUpInputDown(false)
        setDownInputDown(false)
        fire = false
        persistentData.putBoolean("left", false)
        persistentData.putBoolean("right", false)
        persistentData.putBoolean("forward", false)
        persistentData.putBoolean("backward", false)
        persistentData.putBoolean("up", false)
        persistentData.putBoolean("down", false)
    }

    @OnlyIn(Dist.CLIENT)
    private object ClientAudio {
        private val interiorSounds = WeakHashMap<AddonDroneEntity, InteriorSound>()
        private val alertStates = WeakHashMap<AddonDroneEntity, AlertState>()

        init {
            MinecraftForge.EVENT_BUS.addListener(::onClientTick)
        }

        fun adjustExteriorVolume(drone: AddonDroneEntity, baseVolume: Float): Float {
            val listener = Minecraft.getInstance().player ?: return baseVolume
            if (isControlling(listener, drone)) {
                return 0.0f
            }
            val distance = sqrt(drone.distanceToSqr(listener))
            val maxDistance = 48.0
            if (distance >= maxDistance) {
                return 0.0f
            }
            return (baseVolume * (1.0 - distance / maxDistance)).toFloat()
        }

        private fun onClientTick(event: TickEvent.ClientTickEvent) {
            if (event.phase != TickEvent.Phase.END) {
                return
            }

            val mc = Minecraft.getInstance()
            if (mc.level == null) {
                interiorSounds.clear()
                return
            }

            var controlled = getControlledDrone(mc)
            if (controlled?.isRemoved == true) {
                controlled = null
            }
            if (controlled != null && (interiorSounds[controlled]?.isTerminated() != false)) {
                val sound = InteriorSound(controlled)
                interiorSounds[controlled] = sound
                mc.soundManager.play(sound as SoundInstance)
            }
            if (controlled != null) {
                tickAlerts(mc, controlled)
            }

            val iterator = interiorSounds.entries.iterator()
            while (iterator.hasNext()) {
                val (drone, sound) = iterator.next()
                val keep = controlled != null && drone === controlled && !drone.isRemoved
                if (!keep) {
                    sound.markForStop()
                    iterator.remove()
                }
            }
            alertStates.keys.removeIf { drone -> controlled == null || drone !== controlled || drone.isRemoved }
        }

        private fun getControlledDrone(mc: Minecraft): AddonDroneEntity? {
            val player = mc.player ?: return null
            val stack = player.mainHandItem
            if (!stack.`is`(SuperbItems.MONITOR.get())) {
                return null
            }
            val tag = stack.tag ?: return null
            if (!tag.getBoolean("Linked") || !tag.getBoolean("Using")) {
                return null
            }
            return EntityFindUtil.findDrone(player.level(), tag.getString("LinkedDrone")) as? AddonDroneEntity
        }

        private fun isControlling(listener: LocalPlayer?, drone: AddonDroneEntity): Boolean {
            listener ?: return false
            val stack = listener.mainHandItem
            if (!stack.`is`(SuperbItems.MONITOR.get())) {
                return false
            }
            val tag = stack.tag ?: return false
            return tag.getBoolean("Linked") && tag.getBoolean("Using") && drone.stringUUID == tag.getString("LinkedDrone")
        }

        private fun tickAlerts(mc: Minecraft, drone: AddonDroneEntity) {
            if (drone !is FpvDroneEntity && drone !is MavicDroneWithDropEntity && drone !is MavicDroneNoDropEntity) {
                return
            }

            val state = alertStates.getOrPut(drone) { AlertState() }
            val signalPercent = DroneSignalRules.signalPercent(drone.getSignalQuality())
            val signalLost = drone.isSignalLost()

            if (signalLost) {
                if (!state.wasSignalLost) {
                    playAlert(mc, drone, ModSounds.FPV_SIGNAL_LOST.get(), 1.0f, 1.0f)
                    state.signalCooldown = SIGNAL_LOST_REPEAT_TICKS
                } else if (state.signalCooldown <= 0) {
                    playAlert(mc, drone, ModSounds.FPV_SIGNAL_LOST.get(), 0.8f, 1.0f)
                    state.signalCooldown = SIGNAL_LOST_REPEAT_TICKS
                }
            } else {
                val signalSound = signalAlertSound(drone, signalPercent)
                if (signalSound == null) {
                    state.signalCooldown = 0
                } else if (state.signalCooldown <= 0) {
                    playAlert(mc, drone, signalSound, 0.9f, 1.0f)
                    state.signalCooldown = signalRepeatTicks(drone, signalPercent)
                }
            }

            if (state.signalCooldown > 0) {
                state.signalCooldown -= 1
            }
            state.wasSignalLost = signalLost
        }

        private fun signalAlertSound(drone: AddonDroneEntity, signalPercent: Int): SoundEvent? =
            when (drone) {
                is FpvDroneEntity -> when {
                    signalPercent <= SIGNAL_CRITICAL_PERCENT -> ModSounds.FPV_SIGNAL_CRITICAL.get()
                    signalPercent <= SIGNAL_LOW_PERCENT -> ModSounds.FPV_SIGNAL_LOW.get()
                    else -> null
                }
                is MavicDroneWithDropEntity, is MavicDroneNoDropEntity -> when {
                    signalPercent <= MAVIC_SIGNAL_RED_PERCENT -> ModSounds.MAVIC_SIGNAL_CRITICAL.get()
                    else -> null
                }
                else -> null
            }

        private fun signalRepeatTicks(drone: AddonDroneEntity, signalPercent: Int): Int =
            when (drone) {
                is MavicDroneWithDropEntity, is MavicDroneNoDropEntity -> MAVIC_SIGNAL_CRITICAL_REPEAT_TICKS
                else -> if (signalPercent <= SIGNAL_CRITICAL_PERCENT) SIGNAL_CRITICAL_REPEAT_TICKS else SIGNAL_LOW_REPEAT_TICKS
            }

        private fun playAlert(mc: Minecraft, drone: AddonDroneEntity, sound: SoundEvent, volume: Float, pitch: Float) {
            mc.soundManager.play(InteriorAlertSound(drone, sound, volume, pitch) as SoundInstance)
        }

        private data class AlertState(
            var wasSignalLost: Boolean = false,
            var signalCooldown: Int = 0,
        )

        private class InteriorSound(private val drone: AddonDroneEntity) :
            AbstractTickableSoundInstance(ModSounds.FPV_DRONE_ENGINE_INT.get(), SoundSource.PLAYERS, drone.level().random) {
            private var shouldStop = false
            private var terminated = false

            init {
                looping = true
                delay = 0
                relative = true
                volume = 0.2f
                pitch = 1.0f
            }

            override fun tick() {
                val listener = Minecraft.getInstance().player
                if (shouldStop || drone.isRemoved || !isControlling(listener, drone)) {
                    terminated = true
                    volume = 0.0f
                    return
                }
                val power = abs(drone.entityData.get(DroneEntity.POWER))
                volume = Mth.clamp(0.2f + power * 1.2f, 0.2f, 1.0f)
                pitch = Mth.clamp(0.8f + power * 0.6f, 0.8f, 1.4f)
            }

            override fun isStopped(): Boolean = terminated || shouldStop || drone.isRemoved

            fun markForStop() {
                shouldStop = true
            }

            fun isTerminated(): Boolean = terminated
        }

        private class InteriorAlertSound(
            private val drone: AddonDroneEntity,
            sound: SoundEvent,
            alertVolume: Float,
            alertPitch: Float,
        ) : AbstractTickableSoundInstance(sound, SoundSource.PLAYERS, drone.level().random) {
            private var age = 0
            private var stopped = false

            init {
                looping = false
                delay = 0
                relative = true
                volume = alertVolume
                pitch = alertPitch
            }

            override fun tick() {
                val listener = Minecraft.getInstance().player
                age += 1
                if (drone.isRemoved || !isControlling(listener, drone) || age > ALERT_MAX_TICKS) {
                    stopped = true
                    volume = 0.0f
                }
            }

            override fun isStopped(): Boolean = stopped
        }

        private const val SIGNAL_LOW_PERCENT = 35
        private const val SIGNAL_CRITICAL_PERCENT = 18
        private const val MAVIC_SIGNAL_RED_PERCENT = 20
        private const val SIGNAL_LOW_REPEAT_TICKS = 80
        private const val SIGNAL_CRITICAL_REPEAT_TICKS = 45
        private const val MAVIC_SIGNAL_CRITICAL_REPEAT_TICKS = 180
        private const val SIGNAL_LOST_REPEAT_TICKS = 60
        private const val ALERT_MAX_TICKS = 200
    }

    private data class ControlSession(
        val dimension: ResourceKey<Level>,
        val originPos: Vec3,
        val originYaw: Float,
        val originPitch: Float,
        val gameMode: GameType,
    )

    companion object {
        private val WRB_FAKE_PROFILE = GameProfile(
            UUID.nameUUIDFromBytes("WRBDrones-DroneLoader".toByteArray(StandardCharsets.UTF_8)),
            "[WRB_Drone]",
        )
        private val OPERATOR_POS_X: EntityDataAccessor<Float> =
            SynchedEntityData.defineId(AddonDroneEntity::class.java, EntityDataSerializers.FLOAT)
        private val OPERATOR_POS_Y: EntityDataAccessor<Float> =
            SynchedEntityData.defineId(AddonDroneEntity::class.java, EntityDataSerializers.FLOAT)
        private val OPERATOR_POS_Z: EntityDataAccessor<Float> =
            SynchedEntityData.defineId(AddonDroneEntity::class.java, EntityDataSerializers.FLOAT)
        private val OPERATOR_POS_VALID: EntityDataAccessor<Boolean> =
            SynchedEntityData.defineId(AddonDroneEntity::class.java, EntityDataSerializers.BOOLEAN)
        private val SIGNAL_QUALITY: EntityDataAccessor<Float> =
            SynchedEntityData.defineId(AddonDroneEntity::class.java, EntityDataSerializers.FLOAT)
        private val SIGNAL_LOST: EntityDataAccessor<Boolean> =
            SynchedEntityData.defineId(AddonDroneEntity::class.java, EntityDataSerializers.BOOLEAN)

        @Volatile private var dataAccessorsInitialized = false
        private var displayEntityField: Field? = null
        private var displayEntityTagField: Field? = null
        private var displayDataField: Field? = null
        private var maxAmmoField: Field? = null
        private var ammoField: Field? = null

        @Synchronized
        private fun initDataAccessorFields() {
            if (dataAccessorsInitialized) {
                return
            }
            try {
                displayEntityField = DroneEntity::class.java.getDeclaredField("DISPLAY_ENTITY")
                displayEntityTagField = DroneEntity::class.java.getDeclaredField("DISPLAY_ENTITY_TAG")
                displayDataField = DroneEntity::class.java.getDeclaredField("DISPLAY_DATA")
                maxAmmoField = DroneEntity::class.java.getDeclaredField("MAX_AMMO")
                var vehicleEntityClass: Class<*>? = DroneEntity::class.java.superclass
                if (vehicleEntityClass != null) {
                    ammoField = try {
                        vehicleEntityClass.getDeclaredField("AMMO")
                    } catch (_: NoSuchFieldException) {
                        try {
                            vehicleEntityClass = Class.forName("com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity")
                            vehicleEntityClass.getDeclaredField("AMMO")
                        } catch (_: Exception) {
                            vehicleEntityClass.declaredFields.firstOrNull {
                                it.name == "AMMO" ||
                                    (it.type.name.contains("EntityDataAccessor") && it.name.uppercase().contains("AMMO"))
                            }
                        }
                    }
                }
                listOf(displayEntityField, displayEntityTagField, displayDataField, maxAmmoField, ammoField).forEach {
                    it?.isAccessible = true
                }
            } catch (_: Exception) {
            } finally {
                dataAccessorsInitialized = true
            }
        }

        @JvmStatic
        fun getDisplayEntityAccessor(): EntityDataAccessor<String>? =
            getAccessor(displayEntityField)

        @JvmStatic
        fun getDisplayEntityTagAccessor(): EntityDataAccessor<CompoundTag>? =
            getAccessor(displayEntityTagField)

        @JvmStatic
        fun getDisplayDataAccessor(): EntityDataAccessor<List<Float>>? =
            getAccessor(displayDataField)

        @JvmStatic
        fun getMaxAmmoAccessor(): EntityDataAccessor<Int>? =
            getAccessor(maxAmmoField)

        @JvmStatic
        fun getAmmoAccessor(): EntityDataAccessor<Int>? {
            initDataAccessorFields()
            ammoField?.let { return getAccessor(it) }
            return try {
                val field = DroneEntity::class.java.superclass?.getDeclaredField("AMMO") ?: return null
                field.isAccessible = true
                field.get(null) as? EntityDataAccessor<Int>
            } catch (_: Exception) {
                try {
                    val field = Class.forName("com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity")
                        .getDeclaredField("AMMO")
                    field.isAccessible = true
                    field.get(null) as? EntityDataAccessor<Int>
                } catch (_: Exception) {
                    null
                }
            }
        }

        private fun <T> getAccessor(field: Field?): EntityDataAccessor<T>? {
            initDataAccessorFields()
            return try {
                field?.get(null) as? EntityDataAccessor<T>
            } catch (_: Exception) {
                null
            }
        }
    }
}
