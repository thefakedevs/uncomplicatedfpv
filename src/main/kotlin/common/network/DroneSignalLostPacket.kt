package ru.lavafrai.uncomplicatedfpv.common.network

import net.minecraft.network.FriendlyByteBuf
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.fml.DistExecutor
import net.minecraftforge.network.NetworkEvent
import ru.lavafrai.uncomplicatedfpv.client.ClientDroneControlState
import java.util.function.Supplier

class DroneSignalLostPacket {
    constructor()
    constructor(buffer: FriendlyByteBuf)

    fun encode(buffer: FriendlyByteBuf) = Unit

    fun handle(contextSupplier: Supplier<NetworkEvent.Context>) {
        val context = contextSupplier.get()
        context.enqueueWork {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT) {
                Runnable {
                    ClientDroneControlState.handleSignalLost()
                }
            }
        }
        context.packetHandled = true
    }
}
