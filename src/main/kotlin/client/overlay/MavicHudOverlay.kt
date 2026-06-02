package ru.lavafrai.uncomplicatedfpv.client.overlay

import net.minecraft.client.gui.GuiGraphics
import net.minecraftforge.client.gui.overlay.ForgeGui
import net.minecraftforge.client.gui.overlay.IGuiOverlay
import ru.lavafrai.uncomplicatedfpv.entity.MavicDroneNoDropEntity
import ru.lavafrai.uncomplicatedfpv.entity.MavicDroneWithDropEntity

class MavicHudOverlay : IGuiOverlay {
    override fun render(gui: ForgeGui, graphics: GuiGraphics, partialTick: Float, screenWidth: Int, screenHeight: Int) {
        renderContent(graphics, screenWidth, screenHeight)
    }

    fun renderContent(graphics: GuiGraphics, screenWidth: Int, screenHeight: Int) {
        val context = DroneOverlayContext.current() ?: return
        val drone = context.drone
        if (drone !is MavicDroneWithDropEntity && drone !is MavicDroneNoDropEntity) return

        MavicTelemetryHudRenderer.render(graphics, screenWidth, screenHeight, context)
        DroneDigitalNoiseRenderer.render(graphics, screenWidth, screenHeight, context.noiseIntensity, context.signalBlackoutIntensity)
//        DroneCameraFrameRenderer.render(graphics, screenWidth, screenHeight)
    }
}
