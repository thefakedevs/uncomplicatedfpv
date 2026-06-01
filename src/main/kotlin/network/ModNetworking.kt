package ru.lavafrai.uncomplicatedfpv.network

import net.minecraft.resources.ResourceKey
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.level.Level
import net.minecraftforge.network.NetworkRegistry
import net.minecraftforge.network.PacketDistributor
import net.minecraftforge.network.simple.SimpleChannel
import ru.lavafrai.uncomplicatedfpv.UncomplicatedFpv

object ModNetworking {
    private const val PROTOCOL_VERSION = "1"
    private var packetId = 0

    private val channel: SimpleChannel = NetworkRegistry.newSimpleChannel(
        UncomplicatedFpv.id("main"),
        { PROTOCOL_VERSION },
        PROTOCOL_VERSION::equals,
        PROTOCOL_VERSION::equals,
    )

    private fun nextId() = packetId++

    @JvmStatic
    fun init() {
        channel.registerMessage(nextId(), ExitDroneControlPacket::class.java, ExitDroneControlPacket::encode, ExitDroneControlPacket::decode, ExitDroneControlPacket::handle)
        channel.registerMessage(nextId(), OpenRadioScreenPacket::class.java, OpenRadioScreenPacket::encode, ::OpenRadioScreenPacket, OpenRadioScreenPacket::handle)
        channel.registerMessage(nextId(), LaunchShahedPacket::class.java, LaunchShahedPacket::encode, ::LaunchShahedPacket, LaunchShahedPacket::handle)
        channel.registerMessage(nextId(), StartShahedSoundPacket::class.java, StartShahedSoundPacket::encode, ::StartShahedSoundPacket, StartShahedSoundPacket::handle)
        channel.registerMessage(nextId(), StopShahedSoundPacket::class.java, StopShahedSoundPacket::encode, ::StopShahedSoundPacket, StopShahedSoundPacket::handle)
    }

    @JvmStatic
    fun requestExitDroneControl() {
        channel.sendToServer(ExitDroneControlPacket())
    }

    @JvmStatic
    fun <T : Any> sendToServer(packet: T) {
        channel.sendToServer(packet)
    }

    @JvmStatic
    fun <T : Any> sendToPlayer(player: ServerPlayer, packet: T) {
        channel.send(PacketDistributor.PLAYER.with { player }, packet)
    }

    @JvmStatic
    fun <T : Any> sendToAllNear(x: Double, y: Double, z: Double, radius: Double, dimension: ResourceKey<Level>, packet: T) {
        channel.send(PacketDistributor.NEAR.with { PacketDistributor.TargetPoint(x, y, z, radius, dimension) }, packet)
    }

    @JvmStatic
    fun <T : Any> sendToDimension(dimension: ResourceKey<Level>, packet: T) {
        channel.send(PacketDistributor.DIMENSION.with { dimension }, packet)
    }

    @JvmStatic
    fun <T : Any> sendToAll(packet: T) {
        channel.send(PacketDistributor.ALL.noArg(), packet)
    }
}
