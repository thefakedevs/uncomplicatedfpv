package ru.lavafrai.uncomplicatedfpv.network

import net.minecraft.network.FriendlyByteBuf
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.fml.DistExecutor
import net.minecraftforge.network.NetworkEvent
import java.util.UUID
import java.util.function.Supplier

class StopShahedSoundPacket(private val shahedId: UUID) {
    constructor(buf: FriendlyByteBuf) : this(buf.readUUID())

    fun encode(buf: FriendlyByteBuf) {
        buf.writeUUID(shahedId)
    }

    fun handle(ctx: Supplier<NetworkEvent.Context>) {
        val context = ctx.get()
        context.enqueueWork {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT) {
                Runnable {
                    ClientPacketHandler.handleStopShahedSound(shahedId)
                }
            }
        }
        context.packetHandled = true
    }
}
