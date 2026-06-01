package ru.lavafrai.uncomplicatedfpv.network

import net.minecraft.network.FriendlyByteBuf
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.fml.DistExecutor
import net.minecraftforge.network.NetworkEvent
import java.util.UUID
import java.util.function.Supplier

class StartShahedSoundPacket(
    private val shahedId: UUID,
    private val entityId: Int,
    private val x: Double,
    private val y: Double,
    private val z: Double,
) {
    constructor(buf: FriendlyByteBuf) : this(buf.readUUID(), buf.readVarInt(), buf.readDouble(), buf.readDouble(), buf.readDouble())

    fun encode(buf: FriendlyByteBuf) {
        buf.writeUUID(shahedId)
        buf.writeVarInt(entityId)
        buf.writeDouble(x)
        buf.writeDouble(y)
        buf.writeDouble(z)
    }

    fun handle(ctx: Supplier<NetworkEvent.Context>) {
        val context = ctx.get()
        context.enqueueWork {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT) {
                Runnable {
                    ClientPacketHandler.handleStartShahedSound(shahedId, entityId, x, y, z)
                }
            }
        }
        context.packetHandled = true
    }
}
