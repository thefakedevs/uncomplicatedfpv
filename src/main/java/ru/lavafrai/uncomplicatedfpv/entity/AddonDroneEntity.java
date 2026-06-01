/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.atsuishio.superbwarfare.entity.vehicle.DroneEntity
 *  com.atsuishio.superbwarfare.init.ModItems
 *  com.atsuishio.superbwarfare.item.Monitor
 *  com.atsuishio.superbwarfare.tools.EntityFindUtil
 *  com.mojang.authlib.GameProfile
 *  net.minecraft.ChatFormatting
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.player.LocalPlayer
 *  net.minecraft.client.resources.sounds.AbstractTickableSoundInstance
 *  net.minecraft.client.resources.sounds.SoundInstance
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.syncher.EntityDataAccessor
 *  net.minecraft.network.syncher.EntityDataSerializer
 *  net.minecraft.network.syncher.EntityDataSerializers
 *  net.minecraft.network.syncher.SynchedEntityData
 *  net.minecraft.resources.ResourceKey
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.util.Mth
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.InteractionResult
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.GameType
 *  net.minecraft.world.level.ItemLike
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.Vec3
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.api.distmarker.OnlyIn
 *  net.minecraftforge.common.MinecraftForge
 *  net.minecraftforge.common.capabilities.ForgeCapabilities
 *  net.minecraftforge.common.util.FakePlayer
 *  net.minecraftforge.common.util.FakePlayerFactory
 *  net.minecraftforge.energy.IEnergyStorage
 *  net.minecraftforge.event.TickEvent$ClientTickEvent
 *  net.minecraftforge.event.TickEvent$Phase
 *  net.minecraftforge.items.ItemHandlerHelper
 *  net.minecraftforge.registries.ForgeRegistries
 *  org.jetbrains.annotations.NotNull
 *  org.jetbrains.annotations.Nullable
 */
package ru.lavafrai.uncomplicatedfpv.entity;

import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.item.Monitor;
import com.atsuishio.superbwarfare.tools.EntityFindUtil;
import com.mojang.authlib.GameProfile;
import java.lang.reflect.Field;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import ru.lavafrai.uncomplicatedfpv.registry.ModEntityTypes;
import ru.lavafrai.uncomplicatedfpv.registry.ModSounds;

public abstract class AddonDroneEntity
extends DroneEntity {
    private static final GameProfile WRB_FAKE_PROFILE = new GameProfile(UUID.nameUUIDFromBytes("WRBDrones-DroneLoader".getBytes()), "[WRB_Drone]");
    private static final EntityDataAccessor<Float> OPERATOR_POS_X = SynchedEntityData.defineId(AddonDroneEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> OPERATOR_POS_Y = SynchedEntityData.defineId(AddonDroneEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> OPERATOR_POS_Z = SynchedEntityData.defineId(AddonDroneEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> OPERATOR_POS_VALID = SynchedEntityData.defineId(AddonDroneEntity.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    @Nullable
    private ControlSession controlSession;
    @Nullable
    private Vec3 operatorPosition;
    private static volatile boolean dataAccessorsInitialized = false;
    private static Field DISPLAY_ENTITY_FIELD = null;
    private static Field DISPLAY_ENTITY_TAG_FIELD = null;
    private static Field DISPLAY_DATA_FIELD = null;
    private static Field MAX_AMMO_FIELD = null;
    private static Field AMMO_FIELD = null;

    public SoundEvent getEngineSound() {
        return (SoundEvent)ModSounds.FPV_DRONE_ENGINE.get();
    }

    public float getEngineSoundVolume() {
        float base = super.getEngineSoundVolume();
        return ClientAudio.adjustExteriorVolume(this, base);
    }

    protected AddonDroneEntity(EntityType<? extends DroneEntity> type, Level level) {
        super((EntityType<DroneEntity>)type, level);
        this.entityData.define(OPERATOR_POS_X, Float.valueOf(0.0f));
        this.entityData.define(OPERATOR_POS_Y, Float.valueOf(0.0f));
        this.entityData.define(OPERATOR_POS_Z, Float.valueOf(0.0f));
        this.entityData.define(OPERATOR_POS_VALID, false);
    }

    public float getMaxHealth() {
        return 2.5f;
    }

    public boolean shouldRenderAtSqrDistance(double distance) {
        return true;
    }

    public abstract ResourceLocation getModelResource();

    public abstract ResourceLocation getTextureResource();

    public ResourceLocation getAnimationResource() {
        return ModEntityTypes.DEFAULT_ANIMATION;
    }

    public void applySpawnLoadout() {
    }

    protected Set<String> getAllowedAttachments() {
        return null;
    }

    protected boolean canAcceptAttachment(ItemStack stack) {
        Set<String> allowed = this.getAllowedAttachments();
        if (allowed == null) {
            return true;
        }
        String itemId = this.getItemId(stack);
        return allowed.contains(itemId);
    }

    protected String getItemId(ItemStack stack) {
        ResourceLocation key = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (key == null) {
            return "";
        }
        return key.toString();
    }

    @NotNull
    public InteractionResult interact(Player player, @NotNull InteractionHand hand) {
        int transferred;
        int needed;
        Optional energyCap;
        ItemStack stack = player.getMainHandItem();
        if (!stack.isEmpty() && this.hasEnergyStorage() && (energyCap = stack.getCapability(ForgeCapabilities.ENERGY).resolve()).isPresent() && (needed = Math.max(0, this.getMaxEnergy() - this.getEnergy())) > 0 && (transferred = ((IEnergyStorage)energyCap.get()).extractEnergy(needed, false)) > 0) {
            if (!this.level().isClientSide()) {
                this.setEnergy(this.getEnergy() + transferred);
                player.displayClientMessage((Component)Component.literal((String)("+" + transferred + " FE")), true);
            }
            return InteractionResult.sidedSuccess((boolean)this.level().isClientSide());
        }
        String itemId = this.getItemId(stack);
        boolean isMonitor = "superbwarfare:monitor".equals(itemId);
        if (isMonitor) {
            if (!player.isCrouching()) {
                InteractionResult result = super.interact(player, hand);
                if (result.consumesAction() && !this.level().isClientSide() && player instanceof ServerPlayer) {
                    ServerPlayer serverPlayer = (ServerPlayer)player;
                    if (((Boolean)this.entityData.get(DroneEntity.LINKED)).booleanValue() && ((String)this.entityData.get(DroneEntity.CONTROLLER)).equals(serverPlayer.getStringUUID())) {
                        this.beginRemoteControl(serverPlayer);
                    }
                }
                return result;
            }
            if (!this.level().isClientSide() && player instanceof ServerPlayer) {
                ServerPlayer serverPlayer = (ServerPlayer)player;
                String controllerId = (String)this.entityData.get(DroneEntity.CONTROLLER);
                if (controllerId != null && controllerId.equals(serverPlayer.getStringUUID())) {
                    this.endRemoteControl(serverPlayer);
                }
            }
            return super.interact(player, hand);
        }
        if (player.isCrouching() && stack.isEmpty()) {
            return this.handleDisassembly(player);
        }
        if (!stack.isEmpty() && !player.isCrouching() && itemId.startsWith("superbwarfare:") && !this.canAcceptAttachment(stack)) {
            player.displayClientMessage((Component)Component.translatable((String)"tips.uncomplicatedfpv.drone.attachment_not_allowed").withStyle(ChatFormatting.RED), true);
            return InteractionResult.sidedSuccess((boolean)this.level().isClientSide());
        }
        return super.interact(player, hand);
    }

    private InteractionResult handleDisassembly(Player player) {
        ItemStack droneItem;
        if (this.level().isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (player instanceof ServerPlayer) {
            ServerPlayer serverPlayer = (ServerPlayer)player;
            String controllerId = (String)this.entityData.get(DroneEntity.CONTROLLER);
            if (controllerId != null && controllerId.equals(serverPlayer.getStringUUID())) {
                this.endRemoteControl(serverPlayer);
            }
        }
        if ((droneItem = this.getDroneItem()).isEmpty()) {
            return super.interact(player, InteractionHand.MAIN_HAND);
        }
        ItemHandlerHelper.giveItemToPlayer((Player)player, (ItemStack)droneItem);
        try {
            player.getInventory().items.stream().filter(stack -> stack.getItem() == ModItems.MONITOR.get()).forEach(itemStack -> {
                if (itemStack.getOrCreateTag().getString("LinkedDrone").equals(this.getStringUUID())) {
                    Monitor.disLink((ItemStack)itemStack, (Player)player);
                }
            });
        }
        catch (Exception exception) {
            // empty catch block
        }
        this.discard();
        return InteractionResult.SUCCESS;
    }

    private ItemStack getDroneItem() {
        EntityType entityType = this.getType();
        ResourceLocation key = ForgeRegistries.ENTITY_TYPES.getKey(entityType);
        if (key == null) {
            return ItemStack.EMPTY;
        }
        String entityId = key.toString();
        if (entityId.equals("uncomplicatedfpv:mavic_drone_with_drop")) {
            return new ItemStack((ItemLike)ru.lavafrai.uncomplicatedfpv.registry.ModItems.MAVIC_DRONE_WITH_DROP.get());
        }
        if (entityId.equals("uncomplicatedfpv:mavic_drone_no_drop")) {
            return new ItemStack((ItemLike)ru.lavafrai.uncomplicatedfpv.registry.ModItems.MAVIC_DRONE_NO_DROP.get());
        }
        if (entityId.equals("uncomplicatedfpv:fpv_drone")) {
            return new ItemStack((ItemLike)ru.lavafrai.uncomplicatedfpv.registry.ModItems.FPV_DRONE.get());
        }
        return ItemStack.EMPTY;
    }

    public void quickLoadAttachment(ItemStack stack) {
        Level level;
        if (stack.isEmpty() || !((level = this.level()) instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel)level;
        FakePlayer fakePlayer = FakePlayerFactory.get((ServerLevel)serverLevel, (GameProfile)WRB_FAKE_PROFILE);
        ItemStack previous = fakePlayer.getMainHandItem();
        fakePlayer.setItemInHand(InteractionHand.MAIN_HAND, stack.copy());
        this.interact((Player)fakePlayer, InteractionHand.MAIN_HAND);
        fakePlayer.setItemInHand(InteractionHand.MAIN_HAND, previous);
    }

    private static synchronized void initDataAccessorFields() {
        if (dataAccessorsInitialized) {
            return;
        }
        try {
            DISPLAY_ENTITY_FIELD = DroneEntity.class.getDeclaredField("DISPLAY_ENTITY");
            DISPLAY_ENTITY_TAG_FIELD = DroneEntity.class.getDeclaredField("DISPLAY_ENTITY_TAG");
            DISPLAY_DATA_FIELD = DroneEntity.class.getDeclaredField("DISPLAY_DATA");
            MAX_AMMO_FIELD = DroneEntity.class.getDeclaredField("MAX_AMMO");
            Class<?> vehicleEntityClass = DroneEntity.class.getSuperclass();
            if (vehicleEntityClass != null) {
                try {
                    AMMO_FIELD = vehicleEntityClass.getDeclaredField("AMMO");
                }
                catch (NoSuchFieldException e) {
                    try {
                        vehicleEntityClass = Class.forName("com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity");
                        AMMO_FIELD = vehicleEntityClass.getDeclaredField("AMMO");
                    }
                    catch (Exception e2) {
                        Field[] fields;
                        for (Field field : fields = vehicleEntityClass.getDeclaredFields()) {
                            if (!field.getName().equals("AMMO") && (!field.getType().getName().contains("EntityDataAccessor") || !field.getName().toUpperCase().contains("AMMO"))) continue;
                            AMMO_FIELD = field;
                            break;
                        }
                    }
                }
            }
            if (AMMO_FIELD == null) {
                throw new NoSuchFieldException("AMMO field not found in VehicleEntity or its subclasses");
            }
            DISPLAY_ENTITY_FIELD.setAccessible(true);
            DISPLAY_ENTITY_TAG_FIELD.setAccessible(true);
            DISPLAY_DATA_FIELD.setAccessible(true);
            MAX_AMMO_FIELD.setAccessible(true);
            AMMO_FIELD.setAccessible(true);
            dataAccessorsInitialized = true;
        }
        catch (Exception e) {
            dataAccessorsInitialized = true;
        }
    }

    public static EntityDataAccessor<String> getDisplayEntityAccessor() {
        AddonDroneEntity.initDataAccessorFields();
        if (DISPLAY_ENTITY_FIELD == null) {
            return null;
        }
        try {
            return (EntityDataAccessor)DISPLAY_ENTITY_FIELD.get(null);
        }
        catch (Exception e) {
            return null;
        }
    }

    public static EntityDataAccessor<CompoundTag> getDisplayEntityTagAccessor() {
        AddonDroneEntity.initDataAccessorFields();
        if (DISPLAY_ENTITY_TAG_FIELD == null) {
            return null;
        }
        try {
            return (EntityDataAccessor)DISPLAY_ENTITY_TAG_FIELD.get(null);
        }
        catch (Exception e) {
            return null;
        }
    }

    public static EntityDataAccessor<List<Float>> getDisplayDataAccessor() {
        AddonDroneEntity.initDataAccessorFields();
        if (DISPLAY_DATA_FIELD == null) {
            return null;
        }
        try {
            return (EntityDataAccessor)DISPLAY_DATA_FIELD.get(null);
        }
        catch (Exception e) {
            return null;
        }
    }

    public static EntityDataAccessor<Integer> getMaxAmmoAccessor() {
        AddonDroneEntity.initDataAccessorFields();
        if (MAX_AMMO_FIELD == null) {
            return null;
        }
        try {
            return (EntityDataAccessor)MAX_AMMO_FIELD.get(null);
        }
        catch (Exception e) {
            return null;
        }
    }

    public static EntityDataAccessor<Integer> getAmmoAccessor() {
        AddonDroneEntity.initDataAccessorFields();
        if (AMMO_FIELD == null) {
            EntityDataAccessor accessor;
            Field ammoField;
            Class<?> vehicleEntityClass2;
            try {
                vehicleEntityClass2 = DroneEntity.class.getSuperclass();
                if (vehicleEntityClass2 != null) {
                    ammoField = vehicleEntityClass2.getDeclaredField("AMMO");
                    ammoField.setAccessible(true);
                    accessor = (EntityDataAccessor)ammoField.get(null);
                    if (accessor != null) {
                        return accessor;
                    }
                }
            }
            catch (Exception ignored) {
                // empty catch block
            }
            try {
                vehicleEntityClass2 = Class.forName("com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity");
                ammoField = vehicleEntityClass2.getDeclaredField("AMMO");
                ammoField.setAccessible(true);
                accessor = (EntityDataAccessor)ammoField.get(null);
                if (accessor != null) {
                    return accessor;
                }
            }
            catch (Exception vehicleEntityClass3) {
                // empty catch block
            }
            return null;
        }
        try {
            return (EntityDataAccessor)AMMO_FIELD.get(null);
        }
        catch (Exception e) {
            return null;
        }
    }

    @Nullable
    public Vec3 getOperatorPosition() {
        if (!this.level().isClientSide()) {
            if (this.controlSession != null) {
                return this.controlSession.originPos;
            }
            return this.operatorPosition;
        }
        if (!((Boolean)this.entityData.get(OPERATOR_POS_VALID)).booleanValue()) {
            return null;
        }
        return new Vec3((double)((Float)this.entityData.get(OPERATOR_POS_X)).floatValue(), (double)((Float)this.entityData.get(OPERATOR_POS_Y)).floatValue(), (double)((Float)this.entityData.get(OPERATOR_POS_Z)).floatValue());
    }

    private void updateOperatorPosition() {
        Vec3 pos = null;
        if (this.controlSession != null) {
            pos = this.controlSession.originPos;
        } else if (this.operatorPosition != null) {
            pos = this.operatorPosition;
        }
        if (pos != null) {
            this.operatorPosition = pos;
            this.entityData.set(OPERATOR_POS_X, Float.valueOf((float)pos.x));
            this.entityData.set(OPERATOR_POS_Y, Float.valueOf((float)pos.y));
            this.entityData.set(OPERATOR_POS_Z, Float.valueOf((float)pos.z));
            this.entityData.set(OPERATOR_POS_VALID, true);
        } else {
            this.operatorPosition = null;
            this.entityData.set(OPERATOR_POS_X, Float.valueOf(0.0f));
            this.entityData.set(OPERATOR_POS_Y, Float.valueOf(0.0f));
            this.entityData.set(OPERATOR_POS_Z, Float.valueOf(0.0f));
            this.entityData.set(OPERATOR_POS_VALID, false);
        }
    }

    public boolean beginRemoteControl(ServerPlayer player) {
        String controllerId = (String)this.entityData.get(DroneEntity.CONTROLLER);
        if (!(controllerId == null || controllerId.equals("undefined") || controllerId.isEmpty() || controllerId.equals(player.getStringUUID()))) {
            return false;
        }
        if (this.controlSession == null) {
            this.controlSession = new ControlSession((ResourceKey<Level>)player.level().dimension(), player.position(), player.getYRot(), player.getXRot(), player.gameMode.getGameModeForPlayer());
            this.updateOperatorPosition();
        }
        return true;
    }

    public void endRemoteControl(ServerPlayer player) {
        if (this.controlSession == null) {
            return;
        }
        String controllerId = (String)this.entityData.get(DroneEntity.CONTROLLER);
        if (!(controllerId == null || controllerId.equals("undefined") || controllerId.isEmpty() || controllerId.equals(player.getStringUUID()))) {
            return;
        }
        this.controlSession = null;
        this.operatorPosition = null;
        this.updateOperatorPosition();
    }

    public void handleSignalLoss(@Nullable ServerPlayer source) {
        if (this.level().isClientSide()) {
            return;
        }
        Level level = this.level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel)level;
        if (this.isRemoved()) {
            return;
        }
        if (source != null) {
            this.endRemoteControl(source);
        } else {
            Player controller;
            String controllerId = (String)this.entityData.get(DroneEntity.CONTROLLER);
            if (controllerId != null && !controllerId.equals("undefined") && !controllerId.isEmpty() && (controller = EntityFindUtil.findPlayer((Level)serverLevel, (String)controllerId)) instanceof ServerPlayer) {
                ServerPlayer serverPlayer = (ServerPlayer)controller;
                this.endRemoteControl(serverPlayer);
            }
        }
        this.unlinkAllLinkedMonitors(serverLevel);
        this.createCustomExplosion().radius(3.5f).damage(8.0f).explode();
        this.discard();
    }

    public void baseTick() {
        Level level;
        super.baseTick();
        if (!this.level().isClientSide() && (level = this.level()) instanceof ServerLevel) {
            Player controller;
            ServerLevel serverLevel = (ServerLevel)level;
            String controllerId = (String)this.entityData.get(DroneEntity.CONTROLLER);
            if (controllerId != null && !controllerId.equals("undefined") && !controllerId.isEmpty() && (controller = EntityFindUtil.findPlayer((Level)serverLevel, (String)controllerId)) instanceof ServerPlayer) {
                CompoundTag tag;
                ServerPlayer serverPlayer = (ServerPlayer)controller;
                boolean isUsingMonitor = false;
                String droneId = this.getStringUUID();
                ItemStack mainHand = serverPlayer.getMainHandItem();
                if (mainHand.is((Item)ModItems.MONITOR.get()) && (tag = mainHand.getOrCreateTag()).getBoolean("Linked") && tag.getBoolean("Using") && tag.getString("LinkedDrone").equals(droneId)) {
                    isUsingMonitor = true;
                }
                if (isUsingMonitor && this.controlSession == null) {
                    this.beginRemoteControl(serverPlayer);
                }
                if (!isUsingMonitor && this.controlSession != null) {
                    this.endRemoteControl(serverPlayer);
                }
            }
            this.updateOperatorPosition();
        }
    }

    public void remove(@NotNull Entity.RemovalReason reason) {
        Level level;
        if (!this.level().isClientSide() && (level = this.level()) instanceof ServerLevel) {
            Player controller;
            ServerLevel serverLevel = (ServerLevel)level;
            String controllerId = (String)this.entityData.get(DroneEntity.CONTROLLER);
            if (controllerId != null && !controllerId.equals("undefined") && !controllerId.isEmpty() && (controller = EntityFindUtil.findPlayer((Level)serverLevel, (String)controllerId)) instanceof ServerPlayer) {
                ServerPlayer serverPlayer = (ServerPlayer)controller;
                if (this.controlSession != null) {
                    this.endRemoteControl(serverPlayer);
                }
            }
        }
        super.remove(reason);
    }

    private void unlinkAllLinkedMonitors(ServerLevel serverLevel) {
        Item monitorItem = (Item)ModItems.MONITOR.get();
        if (monitorItem == null) {
            return;
        }
        String droneId = this.getStringUUID();
        for (ServerPlayer player : serverLevel.players()) {
            this.unlinkMonitorsFromPlayer(player, droneId, monitorItem);
        }
    }

    private void unlinkMonitorsFromPlayer(ServerPlayer player, String droneId, Item monitorItem) {
        this.unlinkMonitorCollection((List<ItemStack>)player.getInventory().items, player, droneId, monitorItem);
        this.unlinkMonitorCollection((List<ItemStack>)player.getInventory().offhand, player, droneId, monitorItem);
    }

    private void unlinkMonitorCollection(List<ItemStack> stacks, ServerPlayer player, String droneId, Item monitorItem) {
        for (ItemStack stack : stacks) {
            CompoundTag tag;
            if (stack.isEmpty() || !stack.is(monitorItem) || (tag = stack.getTag()) == null || !droneId.equals(tag.getString("LinkedDrone"))) continue;
            Monitor.disLink((ItemStack)stack, (Player)player);
        }
    }

    @OnlyIn(value=Dist.CLIENT)
    private static final class ClientAudio {
        private static final Map<AddonDroneEntity, InteriorSound> INTERIOR_SOUNDS = new WeakHashMap<AddonDroneEntity, InteriorSound>();

        private ClientAudio() {
        }

        private static float adjustExteriorVolume(AddonDroneEntity drone, float baseVolume) {
            double maxDistance;
            Minecraft mc = Minecraft.getInstance();
            LocalPlayer listener = mc.player;
            if (listener == null) {
                return baseVolume;
            }
            if (ClientAudio.isControlling(listener, drone)) {
                return 0.0f;
            }
            double distance = Math.sqrt(drone.distanceToSqr((Entity)listener));
            if (distance >= (maxDistance = 48.0)) {
                return 0.0f;
            }
            double factor = 1.0 - distance / maxDistance;
            return (float)((double)baseVolume * factor);
        }

        private static void onClientTick(TickEvent.ClientTickEvent event) {
            InteriorSound sound;
            if (event.phase != TickEvent.Phase.END) {
                return;
            }
            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null) {
                INTERIOR_SOUNDS.clear();
                return;
            }
            AddonDroneEntity controlled = ClientAudio.getControlledDrone(mc);
            if (controlled != null && controlled.isRemoved()) {
                controlled = null;
            }
            if (controlled != null && ((sound = INTERIOR_SOUNDS.get(controlled)) == null || sound.isTerminated())) {
                sound = new InteriorSound(controlled);
                INTERIOR_SOUNDS.put(controlled, sound);
                mc.getSoundManager().play((SoundInstance)sound);
            }
            Iterator<Map.Entry<AddonDroneEntity, InteriorSound>> iterator = INTERIOR_SOUNDS.entrySet().iterator();
            while (iterator.hasNext()) {
                Map.Entry<AddonDroneEntity, InteriorSound> entry = iterator.next();
                AddonDroneEntity drone = entry.getKey();
                InteriorSound sound2 = entry.getValue();
                boolean keep = controlled != null && drone == controlled && !drone.isRemoved();
                if (keep) continue;
                sound2.markForStop();
                iterator.remove();
            }
        }

        private static AddonDroneEntity getControlledDrone(Minecraft mc) {
            AddonDroneEntity addon;
            LocalPlayer player = mc.player;
            if (player == null) {
                return null;
            }
            ItemStack stack = player.getMainHandItem();
            if (!stack.is((Item)ModItems.MONITOR.get())) {
                return null;
            }
            CompoundTag tag = stack.getOrCreateTag();
            if (!tag.getBoolean("Linked")) {
                return null;
            }
            if (!tag.getBoolean("Using")) {
                return null;
            }
            String linkedId = tag.getString("LinkedDrone");
            DroneEntity drone = EntityFindUtil.findDrone((Level)player.level(), (String)linkedId);
            return drone instanceof AddonDroneEntity ? (addon = (AddonDroneEntity)drone) : null;
        }

        private static boolean isControlling(LocalPlayer listener, AddonDroneEntity drone) {
            if (listener == null) {
                return false;
            }
            ItemStack stack = listener.getMainHandItem();
            if (!stack.is((Item)ModItems.MONITOR.get())) {
                return false;
            }
            CompoundTag tag = stack.getOrCreateTag();
            if (!tag.getBoolean("Linked")) {
                return false;
            }
            if (!tag.getBoolean("Using")) {
                return false;
            }
            return drone.getStringUUID().equals(tag.getString("LinkedDrone"));
        }

        static {
            MinecraftForge.EVENT_BUS.addListener(ClientAudio::onClientTick);
        }

        private static final class InteriorSound
        extends AbstractTickableSoundInstance {
            private final AddonDroneEntity drone;
            private boolean shouldStop;
            private boolean terminated;

            private InteriorSound(AddonDroneEntity drone) {
                super((SoundEvent)ModSounds.FPV_DRONE_ENGINE_INT.get(), SoundSource.PLAYERS, drone.level().random);
                this.drone = drone;
                this.looping = true;
                this.delay = 0;
                this.relative = true;
                this.volume = 0.2f;
                this.pitch = 1.0f;
            }

            public void tick() {
                LocalPlayer listener = Minecraft.getInstance().player;
                if (this.shouldStop || this.drone.isRemoved() || !ClientAudio.isControlling(listener, this.drone)) {
                    this.terminated = true;
                    this.volume = 0.0f;
                    return;
                }
                float power = Math.abs(((Float)this.drone.entityData.get(DroneEntity.POWER)).floatValue());
                this.volume = Mth.clamp((float)(0.2f + power * 1.2f), (float)0.2f, (float)1.0f);
                this.pitch = Mth.clamp((float)(0.8f + power * 0.6f), (float)0.8f, (float)1.4f);
            }

            public boolean isStopped() {
                return this.terminated || this.shouldStop || this.drone.isRemoved();
            }

            void markForStop() {
                this.shouldStop = true;
            }

            boolean isTerminated() {
                return this.terminated;
            }
        }
    }

    private static final class ControlSession {
        final ResourceKey<Level> dimension;
        final Vec3 originPos;
        final float originYaw;
        final float originPitch;
        final GameType gameMode;

        ControlSession(ResourceKey<Level> dimension, Vec3 originPos, float originYaw, float originPitch, GameType gameMode) {
            this.dimension = dimension;
            this.originPos = originPos;
            this.originYaw = originYaw;
            this.originPitch = originPitch;
            this.gameMode = gameMode;
        }
    }
}

