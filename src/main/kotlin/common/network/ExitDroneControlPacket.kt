package ru.lavafrai.uncomplicatedfpv.common.network

import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.tools.EntityFindUtil
import net.minecraft.network.FriendlyByteBuf
import net.minecraftforge.network.NetworkEvent
import ru.lavafrai.uncomplicatedfpv.UncomplicatedFpv
import ru.lavafrai.uncomplicatedfpv.common.entity.AddonDroneEntity
import java.util.function.Supplier

class ExitDroneControlPacket {
    constructor()
    constructor(buffer: FriendlyByteBuf)

    fun encode(buffer: FriendlyByteBuf) = Unit

    fun handle(contextSupplier: Supplier<NetworkEvent.Context>) {
        val context = contextSupplier.get()
        context.enqueueWork {
            val player = context.sender ?: return@enqueueWork
            val stack = player.mainHandItem
            if (!stack.`is`(ModItems.MONITOR.get())) {
                return@enqueueWork
            }

            val tag = stack.orCreateTag
            if (!tag.getBoolean("Linked") || !tag.getBoolean("Using")) {
                tag.putBoolean("Using", false)
                return@enqueueWork
            }

            val drone = EntityFindUtil.findDrone(player.level(), tag.getString("LinkedDrone")) as? AddonDroneEntity
                ?: return@enqueueWork
            if (player.vehicle != drone && player.rootVehicle != drone) {
                return@enqueueWork
            }

            val controller = drone.entityData.get(DroneEntity.CONTROLLER)
            if (controller.isNotBlank() && controller != "undefined" && drone.getController() != player) {
                UncomplicatedFpv.LOGGER.debug(
                    "Rejected drone exit packet: player={}, drone={}, controller={}",
                    player.name.string,
                    drone.stringUUID,
                    controller,
                )
                return@enqueueWork
            }

            drone.endRemoteControl(player)
            tag.putBoolean("Using", false)
        }
        context.packetHandled = true
    }
}
