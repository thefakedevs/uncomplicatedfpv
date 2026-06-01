package ru.lavafrai.uncomplicatedfpv.network

import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.tools.EntityFindUtil
import net.minecraft.network.FriendlyByteBuf
import net.minecraftforge.network.NetworkEvent
import ru.lavafrai.uncomplicatedfpv.entity.AddonDroneEntity
import java.util.function.Supplier

class ExitDroneControlPacket {
    companion object {
        @JvmStatic
        fun encode(packet: ExitDroneControlPacket, buf: FriendlyByteBuf) = Unit

        @JvmStatic
        fun decode(buf: FriendlyByteBuf) = ExitDroneControlPacket()

        @JvmStatic
        fun handle(packet: ExitDroneControlPacket, contextSupplier: Supplier<NetworkEvent.Context>) {
            val context = contextSupplier.get()
            context.enqueueWork { handlePacket(context) }
            context.packetHandled = true
        }

        private fun handlePacket(context: NetworkEvent.Context) {
            val sender = context.sender ?: return
            val stack = sender.mainHandItem
            if (!stack.`is`(ModItems.MONITOR.get())) {
                return
            }

            val tag = stack.orCreateTag
            if (!tag.getBoolean("Linked") || !tag.getBoolean("Using")) {
                return
            }

            val droneId = tag.getString("LinkedDrone")
            if (droneId.isEmpty() || droneId == "none") {
                return
            }

            val drone = EntityFindUtil.findDrone(sender.level(), droneId) as? AddonDroneEntity ?: return
            val controllerId = drone.entityData.get(DroneEntity.CONTROLLER)
            if (controllerId.isNullOrEmpty() || controllerId == "undefined") {
                return
            }
            if (sender.stringUUID != controllerId || sender.vehicle != drone) {
                return
            }

            drone.endRemoteControl(sender)
            tag.putBoolean("Using", false)
        }
    }
}
