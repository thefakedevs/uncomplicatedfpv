/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.atsuishio.superbwarfare.entity.vehicle.DroneEntity
 *  com.atsuishio.superbwarfare.init.ModItems
 *  com.atsuishio.superbwarfare.tools.EntityFindUtil
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.FriendlyByteBuf
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.Level
 *  net.minecraftforge.network.NetworkEvent$Context
 */
package ru.lavafrai.uncomplicatedfpv.network;

import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.tools.EntityFindUtil;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkEvent;
import ru.lavafrai.uncomplicatedfpv.entity.AddonDroneEntity;

public final class ExitDroneControlPacket {
    public static void encode(ExitDroneControlPacket packet, FriendlyByteBuf buf) {
    }

    public static ExitDroneControlPacket decode(FriendlyByteBuf buf) {
        return new ExitDroneControlPacket();
    }

    public static void handle(ExitDroneControlPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> ExitDroneControlPacket.handlePacket(packet, context));
        context.setPacketHandled(true);
    }

    private static void handlePacket(ExitDroneControlPacket packet, NetworkEvent.Context context) {
        ServerPlayer sender = context.getSender();
        if (sender == null) {
            return;
        }
        ItemStack stack = sender.getMainHandItem();
        if (!stack.is((Item)ModItems.MONITOR.get())) {
            return;
        }
        CompoundTag tag = stack.getOrCreateTag();
        if (!tag.getBoolean("Linked") || !tag.getBoolean("Using")) {
            return;
        }
        String droneId = tag.getString("LinkedDrone");
        if (droneId == null || droneId.isEmpty() || droneId.equals("none")) {
            return;
        }
        DroneEntity drone = EntityFindUtil.findDrone((Level)sender.level(), (String)droneId);
        if (!(drone instanceof AddonDroneEntity)) {
            return;
        }
        AddonDroneEntity addonDrone = (AddonDroneEntity)drone;
        String controllerId = (String)addonDrone.getEntityData().get(DroneEntity.CONTROLLER);
        if (controllerId == null || controllerId.isEmpty() || controllerId.equals("undefined")) {
            return;
        }
        if (!Objects.equals(sender.getStringUUID(), controllerId)) {
            return;
        }
        if (sender.getVehicle() != addonDrone) {
            return;
        }
        addonDrone.endRemoteControl(sender);
        tag.putBoolean("Using", false);
    }
}

