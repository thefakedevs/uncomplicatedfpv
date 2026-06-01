package ru.lavafrai.uncomplicatedfpv.network

import net.minecraft.network.FriendlyByteBuf
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.fml.DistExecutor
import net.minecraftforge.network.NetworkEvent
import java.util.function.Supplier

class OpenRadioScreenPacket(
    private val shahedEntityId: Int,
    private val targetX: Int,
    private val targetY: Int,
    private val targetZ: Int,
    private val droneX: Int,
    private val droneY: Int,
    private val droneZ: Int,
) {
    constructor(buf: FriendlyByteBuf) : this(
        buf.readInt(),
        buf.readInt(),
        buf.readInt(),
        buf.readInt(),
        buf.readInt(),
        buf.readInt(),
        buf.readInt(),
    )

    fun encode(buf: FriendlyByteBuf) {
        buf.writeInt(shahedEntityId)
        buf.writeInt(targetX)
        buf.writeInt(targetY)
        buf.writeInt(targetZ)
        buf.writeInt(droneX)
        buf.writeInt(droneY)
        buf.writeInt(droneZ)
    }

    fun handle(ctx: Supplier<NetworkEvent.Context>) {
        val context = ctx.get()
        context.enqueueWork {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT) {
                Runnable {
                    ClientPacketHandler.handleOpenRadioScreen(
                        shahedEntityId,
                        targetX,
                        targetY,
                        targetZ,
                        droneX,
                        droneY,
                        droneZ,
                    )
                }
            }
        }
        context.packetHandled = true
    }
}
