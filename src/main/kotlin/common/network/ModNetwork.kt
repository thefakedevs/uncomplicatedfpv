package ru.lavafrai.uncomplicatedfpv.common.network

import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerPlayer
import net.minecraftforge.network.NetworkRegistry
import net.minecraftforge.network.PacketDistributor
import net.minecraftforge.network.simple.SimpleChannel
import ru.lavafrai.uncomplicatedfpv.UncomplicatedFpv

object ModNetwork {
    private const val PROTOCOL_VERSION = "1"
    private var nextPacketId = 0

    val CHANNEL: SimpleChannel = NetworkRegistry.newSimpleChannel(
        ResourceLocation.fromNamespaceAndPath(UncomplicatedFpv.MODID, "main"),
        { PROTOCOL_VERSION },
        { version -> version == PROTOCOL_VERSION },
        { version -> version == PROTOCOL_VERSION },
    )

    fun register() {
        CHANNEL.registerMessage(
            nextPacketId++,
            ExitDroneControlPacket::class.java,
            { packet, buffer -> packet.encode(buffer) },
            { buffer -> ExitDroneControlPacket(buffer) },
            { packet, context -> packet.handle(context) },
        )
        CHANNEL.registerMessage(
            nextPacketId++,
            DroneSignalLostPacket::class.java,
            { packet, buffer -> packet.encode(buffer) },
            { buffer -> DroneSignalLostPacket(buffer) },
            { packet, context -> packet.handle(context) },
        )
    }

    fun sendSignalLost(player: ServerPlayer) {
        CHANNEL.send(PacketDistributor.PLAYER.with { player }, DroneSignalLostPacket())
    }
}
