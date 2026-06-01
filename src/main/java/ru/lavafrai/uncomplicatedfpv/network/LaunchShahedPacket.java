/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.network.FriendlyByteBuf
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.level.Level
 *  net.minecraftforge.network.NetworkEvent$Context
 */
package ru.lavafrai.uncomplicatedfpv.network;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkEvent;
import ru.lavafrai.uncomplicatedfpv.entity.Shahed136Entity;

public class LaunchShahedPacket {
    private final int shahedEntityId;
    private final int targetX;
    private final int targetY;
    private final int targetZ;
    private final float speed;
    private final float altitude;
    private final boolean evasiveMode;

    public LaunchShahedPacket(int shahedEntityId, int targetX, int targetY, int targetZ, float speed, float altitude, boolean evasiveMode) {
        this.shahedEntityId = shahedEntityId;
        this.targetX = targetX;
        this.targetY = targetY;
        this.targetZ = targetZ;
        this.speed = speed;
        this.altitude = altitude;
        this.evasiveMode = evasiveMode;
    }

    public LaunchShahedPacket(FriendlyByteBuf buf) {
        this.shahedEntityId = buf.readInt();
        this.targetX = buf.readInt();
        this.targetY = buf.readInt();
        this.targetZ = buf.readInt();
        this.speed = buf.readFloat();
        this.altitude = buf.readFloat();
        this.evasiveMode = buf.readBoolean();
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeInt(this.shahedEntityId);
        buf.writeInt(this.targetX);
        buf.writeInt(this.targetY);
        buf.writeInt(this.targetZ);
        buf.writeFloat(this.speed);
        buf.writeFloat(this.altitude);
        buf.writeBoolean(this.evasiveMode);
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            Shahed136Entity shahed;
            ServerLevel serverLevel;
            Entity entity;
            Level patt1885$temp;
            ServerPlayer player = ((NetworkEvent.Context)ctx.get()).getSender();
            if (player != null && (patt1885$temp = player.level()) instanceof ServerLevel && (entity = (serverLevel = (ServerLevel)patt1885$temp).getEntity(this.shahedEntityId)) instanceof Shahed136Entity && !(shahed = (Shahed136Entity)entity).isLaunched()) {
                shahed.setTargetPos(this.targetX, this.targetY, this.targetZ);
                shahed.setSetSpeed(this.speed);
                shahed.setSetAltitude(this.altitude);
                shahed.setEvasiveMode(this.evasiveMode);
                shahed.launch();
            }
        });
        ctx.get().setPacketHandled(true);
    }
}

