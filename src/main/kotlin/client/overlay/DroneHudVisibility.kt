package ru.lavafrai.uncomplicatedfpv.client.overlay

import net.minecraft.client.Minecraft
import net.minecraft.resources.ResourceLocation
import net.minecraftforge.client.event.InputEvent
import net.minecraftforge.client.event.RenderGuiOverlayEvent
import net.minecraftforge.client.event.RenderHandEvent
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay
import net.minecraftforge.event.TickEvent
import org.lwjgl.glfw.GLFW
import ru.lavafrai.uncomplicatedfpv.UncomplicatedFpv

object DroneHudVisibility {
    private val DRONE_HUD = UncomplicatedFpv.id("uncomplicatedfpv_drone_hud")
    private val MAVIC_HUD = UncomplicatedFpv.id("uncomplicatedfpv_mavic_hud")
    private val SUPERB_WARFARE_DRONE_HUD = ResourceLocation.fromNamespaceAndPath("superbwarfare", "superbwarfare_drone_hud")
    private val CROSSHAIR = VanillaGuiOverlay.CROSSHAIR.id()
    private var lastHideGuiToggleTick = Long.MIN_VALUE
    private var f1HandledUntilRelease = false

    @JvmStatic
    var droneHudOnly: Boolean = false
        private set

    @JvmStatic
    fun afterHideGuiToggled(mc: Minecraft, _source: String) {
        val toggleTick = mc.level?.gameTime ?: Long.MIN_VALUE
        if (toggleTick == lastHideGuiToggleTick) {
            return
        }
        lastHideGuiToggleTick = toggleTick

        val context = DroneOverlayContext.current(mc)

        if (context == null) {
            droneHudOnly = false
            return
        }

        if (droneHudOnly) {
            droneHudOnly = false
            mc.options.hideGui = false
            return
        }

        if (mc.options.hideGui) {
            droneHudOnly = true
            mc.options.hideGui = false
        }
    }

    @JvmStatic
    fun isControllingAddonDrone(mc: Minecraft = Minecraft.getInstance()): Boolean =
        DroneOverlayContext.current(mc) != null

    @JvmStatic
    fun onKeyInput(event: InputEvent.Key) {
        if (event.key != GLFW.GLFW_KEY_F1) {
            return
        }

        if (event.action == GLFW.GLFW_RELEASE) {
            f1HandledUntilRelease = false
            return
        }

        if (event.action != GLFW.GLFW_PRESS || f1HandledUntilRelease) {
            return
        }

        f1HandledUntilRelease = true
        afterHideGuiToggled(Minecraft.getInstance(), "InputEvent.Key")
    }

    @JvmStatic
    fun onRenderGuiOverlayPre(event: RenderGuiOverlayEvent.Pre) {
        val overlayId = event.overlay.id()
        val controllingDrone = isControllingAddonDrone()
        if (controllingDrone && overlayId == CROSSHAIR) {
            event.isCanceled = true
            return
        }

        if (droneHudOnly && !isDroneOverlay(overlayId)) {
            event.isCanceled = true
        }
    }

    @JvmStatic
    fun onRenderHand(event: RenderHandEvent) {
        if (droneHudOnly && isControllingAddonDrone()) {
            event.isCanceled = true
        }
    }

    @JvmStatic
    fun onClientTick(event: TickEvent.ClientTickEvent) {
        if (event.phase != TickEvent.Phase.END) {
            return
        }

        val mc = Minecraft.getInstance()
        val controllingDrone = isControllingAddonDrone(mc)
        if (!droneHudOnly && controllingDrone && mc.options.hideGui) {
            droneHudOnly = true
            mc.options.hideGui = false
            return
        }

        if (!droneHudOnly) {
            return
        }

        if (controllingDrone) {
            mc.options.hideGui = false
        } else {
            droneHudOnly = false
            mc.options.hideGui = true
        }
    }

    private fun isDroneOverlay(id: ResourceLocation): Boolean =
        id == DRONE_HUD || id == MAVIC_HUD || id == SUPERB_WARFARE_DRONE_HUD
}
