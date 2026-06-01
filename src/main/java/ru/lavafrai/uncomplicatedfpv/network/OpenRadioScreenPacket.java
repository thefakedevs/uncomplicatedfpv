/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.network.FriendlyByteBuf
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.fml.DistExecutor
 *  net.minecraftforge.network.NetworkEvent$Context
 */
package ru.lavafrai.uncomplicatedfpv.network;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import ru.lavafrai.uncomplicatedfpv.network.ClientPacketHandler;

public class OpenRadioScreenPacket {
    private final int shahedEntityId;
    private final int targetX;
    private final int targetY;
    private final int targetZ;
    private final int droneX;
    private final int droneY;
    private final int droneZ;

    public OpenRadioScreenPacket(int shahedEntityId, int targetX, int targetY, int targetZ, int droneX, int droneY, int droneZ) {
        this.shahedEntityId = shahedEntityId;
        this.targetX = targetX;
        this.targetY = targetY;
        this.targetZ = targetZ;
        this.droneX = droneX;
        this.droneY = droneY;
        this.droneZ = droneZ;
    }

    public OpenRadioScreenPacket(FriendlyByteBuf buf) {
        this.shahedEntityId = buf.readInt();
        this.targetX = buf.readInt();
        this.targetY = buf.readInt();
        this.targetZ = buf.readInt();
        this.droneX = buf.readInt();
        this.droneY = buf.readInt();
        this.droneZ = buf.readInt();
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeInt(this.shahedEntityId);
        buf.writeInt(this.targetX);
        buf.writeInt(this.targetY);
        buf.writeInt(this.targetZ);
        buf.writeInt(this.droneX);
        buf.writeInt(this.droneY);
        buf.writeInt(this.droneZ);
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn((Dist)Dist.CLIENT, () -> () -> ClientPacketHandler.handleOpenRadioScreen(this.shahedEntityId, this.targetX, this.targetY, this.targetZ, this.droneX, this.droneY, this.droneZ)));
        ctx.get().setPacketHandled(true);
    }
}

