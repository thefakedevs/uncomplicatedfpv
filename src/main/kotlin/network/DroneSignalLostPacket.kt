package ru.lavafrai.uncomplicatedfpv.network

import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity
import com.atsuishio.superbwarfare.init.ModItems
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.server.level.ServerPlayer
import net.minecraftforge.network.NetworkEvent
import ru.lavafrai.uncomplicatedfpv.entity.AddonDroneEntity
import java.util.UUID
import java.util.function.Supplier

class DroneSignalLostPacket(val droneId: UUID) {
    companion object {
        @JvmStatic
        fun encode(packet: DroneSignalLostPacket, buf: FriendlyByteBuf) {
            buf.writeUUID(packet.droneId)
        }

        @JvmStatic
        fun decode(buf: FriendlyByteBuf) = DroneSignalLostPacket(buf.readUUID())

        @JvmStatic
        fun handle(packet: DroneSignalLostPacket, contextSupplier: Supplier<NetworkEvent.Context>) {
            val context = contextSupplier.get()
            context.enqueueWork { handlePacket(packet, context) }
            context.packetHandled = true
        }

        private fun handlePacket(packet: DroneSignalLostPacket, context: NetworkEvent.Context) {
            val sender = context.sender ?: return
            val drone = sender.serverLevel().getEntity(packet.droneId) as? AddonDroneEntity ?: return
            if (drone.isRemoved || !isAuthorized(sender, drone)) {
                return
            }

            drone.handleSignalLoss(sender)
        }

        private fun isAuthorized(player: ServerPlayer, drone: AddonDroneEntity): Boolean {
            val controllerId = drone.entityData.get(DroneEntity.CONTROLLER)?.trim()
            if (!controllerId.isNullOrEmpty() &&
                !controllerId.equals("undefined", ignoreCase = true) &&
                !controllerId.equals("none", ignoreCase = true) &&
                player.stringUUID == controllerId
            ) {
                return true
            }

            val heldStack = player.mainHandItem
            if (!heldStack.`is`(ModItems.MONITOR.get())) {
                return false
            }

            val tag = heldStack.orCreateTag
            return tag.getBoolean("Linked") &&
                tag.getBoolean("Using") &&
                drone.stringUUID == tag.getString("LinkedDrone")
        }
    }
}
