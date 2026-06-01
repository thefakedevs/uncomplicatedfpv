package ru.lavafrai.uncomplicatedfpv.network

import net.minecraft.client.Minecraft
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.api.distmarker.OnlyIn
import ru.lavafrai.uncomplicatedfpv.client.screen.RadioScreen

@OnlyIn(Dist.CLIENT)
object ClientPacketHandler {
    @JvmStatic
    fun handleOpenRadioScreen(
        shahedEntityId: Int,
        targetX: Int,
        targetY: Int,
        targetZ: Int,
        droneX: Int,
        droneY: Int,
        droneZ: Int,
    ) {
        Minecraft.getInstance().execute {
            Minecraft.getInstance().setScreen(
                RadioScreen(shahedEntityId, targetX, targetY, targetZ, droneX, droneY, droneZ)
            )
        }
    }
}
