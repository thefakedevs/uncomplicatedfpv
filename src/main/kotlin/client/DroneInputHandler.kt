package ru.lavafrai.uncomplicatedfpv.client

import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.atsuishio.superbwarfare.init.ModKeyMappings
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.tools.EntityFindUtil
import com.atsuishio.superbwarfare.tools.ItemNBTTool
import net.minecraft.client.CameraType
import net.minecraft.client.Minecraft
import net.minecraft.resources.ResourceLocation
import net.minecraft.sounds.SoundSource
import net.minecraftforge.client.event.InputEvent
import net.minecraftforge.registries.ForgeRegistries
import ru.lavafrai.uncomplicatedfpv.client.overlay.MavicTelemetryHudRenderer
import ru.lavafrai.uncomplicatedfpv.entity.AddonDroneEntity
import ru.lavafrai.uncomplicatedfpv.entity.MavicDroneWithDropEntity
import ru.lavafrai.uncomplicatedfpv.network.ModNetworking

object DroneInputHandler {
    private const val RIGHT_MOUSE_BUTTON = 1
    private val TRIGGER_CLICK_SOUND = ResourceLocation.fromNamespaceAndPath("superbwarfare", "trigger_click")

    fun onMouseButtonPressed(event: InputEvent.MouseButton.Pre) {
        if (event.action != 1 || (!isFireMouseButton(event.button) && event.button != RIGHT_MOUSE_BUTTON)) {
            return
        }

        val mc = Minecraft.getInstance()
        val player = mc.player ?: return
        if (mc.level == null || mc.gameMode == null) {
            return
        }

        val stack = player.mainHandItem
        if (!stack.`is`(ModItems.MONITOR.get()) || !ItemNBTTool.getBoolean(stack, "Linked", false)) {
            return
        }
        val tag = stack.tag ?: return
        if (!tag.getBoolean("Using")) {
            return
        }
        val droneId = tag.getString("LinkedDrone")
        if (droneId.isEmpty() || droneId == "none") {
            return
        }

        val drone = EntityFindUtil.findDrone(player.level(), droneId) as? AddonDroneEntity ?: return

        if (isFireMouseButton(event.button) && drone is MavicDroneWithDropEntity) {
            if (!drone.hasDropAmmo()) {
                playEmptyDropSound(mc)
                return
            }
            MavicTelemetryHudRenderer.showDropHint()
            return
        }

        if (player.vehicle !== drone) {
            return
        }

        tag.putBoolean("Using", false)
        mc.options.setCameraType(ClientEventHandler.lastCameraType ?: CameraType.FIRST_PERSON)
        ModNetworking.requestExitDroneControl()
        event.isCanceled = true
    }

    private fun playEmptyDropSound(mc: Minecraft) {
        val player = mc.player ?: return
        val level = mc.level ?: return
        val sound = ForgeRegistries.SOUND_EVENTS.getValue(TRIGGER_CLICK_SOUND) ?: return
        level.playLocalSound(player.x, player.y, player.z, sound, SoundSource.PLAYERS, 1.0f, 1.0f, false)
    }

    private fun isFireMouseButton(button: Int): Boolean {
        val fireKey = ModKeyMappings.FIRE.key
        return fireKey.type == com.mojang.blaze3d.platform.InputConstants.Type.MOUSE && fireKey.value == button
    }
}
