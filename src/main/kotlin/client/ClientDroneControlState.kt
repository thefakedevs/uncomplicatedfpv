package ru.lavafrai.uncomplicatedfpv.client

import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.atsuishio.superbwarfare.init.ModItems
import net.minecraft.client.CameraType
import net.minecraft.client.Minecraft

object ClientDroneControlState {
    fun handleSignalLost() {
        val minecraft = Minecraft.getInstance()
        val player = minecraft.player ?: return
        val stack = player.mainHandItem
        if (stack.`is`(ModItems.MONITOR.get())) {
            stack.orCreateTag.putBoolean("Using", false)
        }
        minecraft.options.cameraType = ClientEventHandler.lastCameraType ?: CameraType.FIRST_PERSON
    }
}
