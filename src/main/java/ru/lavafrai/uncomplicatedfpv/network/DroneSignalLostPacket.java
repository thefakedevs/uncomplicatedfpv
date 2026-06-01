/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.atsuishio.superbwarfare.entity.vehicle.DroneEntity
 *  com.atsuishio.superbwarfare.init.ModItems
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.FriendlyByteBuf
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.ItemStack
 *  net.minecraftforge.network.NetworkEvent$Context
 *  org.jetbrains.annotations.NotNull
 */
package ru.lavafrai.uncomplicatedfpv.network;

import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity;
import com.atsuishio.superbwarfare.init.ModItems;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;
import org.jetbrains.annotations.NotNull;
import ru.lavafrai.uncomplicatedfpv.entity.AddonDroneEntity;

public final class DroneSignalLostPacket {
    private final UUID droneId;

    public DroneSignalLostPacket(@NotNull UUID droneId) {
        this.droneId = Objects.requireNonNull(droneId, "droneId");
    }

    @NotNull
    public UUID getDroneId() {
        return this.droneId;
    }

    public static void encode(@NotNull DroneSignalLostPacket packet, FriendlyByteBuf buf) {
        buf.writeUUID(packet.getDroneId());
    }

    @NotNull
    public static DroneSignalLostPacket decode(FriendlyByteBuf buf) {
        UUID id = Objects.requireNonNull(buf.readUUID(), "droneId");
        return new DroneSignalLostPacket(id);
    }

    public static void handle(DroneSignalLostPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> DroneSignalLostPacket.handlePacket(packet, context));
        context.setPacketHandled(true);
    }

    private static void handlePacket(DroneSignalLostPacket packet, NetworkEvent.Context context) {
        AddonDroneEntity drone;
        UUID droneId;
        ServerPlayer sender = context.getSender();
        if (sender == null) {
            return;
        }
        ServerLevel level = sender.serverLevel();
        Entity entity = level.getEntity(droneId = packet.getDroneId());
        if (!(entity instanceof AddonDroneEntity) || (drone = (AddonDroneEntity)entity).isRemoved()) {
            return;
        }
        if (!DroneSignalLostPacket.isAuthorized(sender, drone)) {
            return;
        }
        drone.handleSignalLoss(sender);
    }

    private static boolean isAuthorized(ServerPlayer player, AddonDroneEntity drone) {
        Item monitorItem;
        String controllerId = (String)drone.getEntityData().get(DroneEntity.CONTROLLER);
        if (controllerId != null) {
            controllerId = controllerId.trim();
        }
        if (controllerId != null && !controllerId.isEmpty() && !controllerId.equalsIgnoreCase("undefined") && !controllerId.equalsIgnoreCase("none") && Objects.equals(player.getStringUUID(), controllerId)) {
            return true;
        }
        ItemStack heldStack = player.getMainHandItem();
        if (!heldStack.is(monitorItem = Objects.requireNonNull((Item)ModItems.MONITOR.get(), "monitor"))) {
            return false;
        }
        CompoundTag tag = heldStack.getOrCreateTag();
        if (!tag.getBoolean("Linked") || !tag.getBoolean("Using")) {
            return false;
        }
        return drone.getStringUUID().equals(tag.getString("LinkedDrone"));
    }
}

