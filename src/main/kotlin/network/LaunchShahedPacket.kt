package ru.lavafrai.uncomplicatedfpv.network

import net.minecraft.network.FriendlyByteBuf
import net.minecraft.server.level.ServerLevel
import net.minecraftforge.network.NetworkEvent
import ru.lavafrai.uncomplicatedfpv.entity.Shahed136Entity
import java.util.function.Supplier

class LaunchShahedPacket(
    private val shahedEntityId: Int,
    private val targetX: Int,
    private val targetY: Int,
    private val targetZ: Int,
    private val speed: Float,
    private val altitude: Float,
    private val evasiveMode: Boolean,
) {
    constructor(buf: FriendlyByteBuf) : this(
        buf.readInt(),
        buf.readInt(),
        buf.readInt(),
        buf.readInt(),
        buf.readFloat(),
        buf.readFloat(),
        buf.readBoolean(),
    )

    fun encode(buf: FriendlyByteBuf) {
        buf.writeInt(shahedEntityId)
        buf.writeInt(targetX)
        buf.writeInt(targetY)
        buf.writeInt(targetZ)
        buf.writeFloat(speed)
        buf.writeFloat(altitude)
        buf.writeBoolean(evasiveMode)
    }

    fun handle(ctx: Supplier<NetworkEvent.Context>) {
        val context = ctx.get()
        context.enqueueWork {
            val player = context.sender ?: return@enqueueWork
            val level = player.level() as? ServerLevel ?: return@enqueueWork
            val shahed = level.getEntity(shahedEntityId) as? Shahed136Entity ?: return@enqueueWork
            if (shahed.isLaunched()) {
                return@enqueueWork
            }

            shahed.setTargetPos(targetX.toDouble(), targetY.toDouble(), targetZ.toDouble())
            shahed.setSetSpeed(speed)
            shahed.setSetAltitude(altitude)
            shahed.setEvasiveMode(evasiveMode)
            shahed.launch()
        }
        context.packetHandled = true
    }
}
