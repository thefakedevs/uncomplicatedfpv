package ru.lavafrai.uncomplicatedfpv.client.overlay

import net.minecraft.client.gui.GuiGraphics
import net.minecraftforge.client.gui.overlay.ForgeGui
import net.minecraftforge.client.gui.overlay.IGuiOverlay
import ru.lavafrai.uncomplicatedfpv.entity.FpvDroneEntity

class DroneHudOverlay : IGuiOverlay {
    override fun render(gui: ForgeGui, graphics: GuiGraphics, partialTick: Float, screenWidth: Int, screenHeight: Int) {
        renderContent(graphics, screenWidth, screenHeight, partialTick)
    }

    fun renderContent(graphics: GuiGraphics, screenWidth: Int, screenHeight: Int, partialTick: Float = 1.0f) {
        val context = DroneOverlayContext.current() ?: return
        if (context.drone !is FpvDroneEntity) return

        FpvTelemetryHudRenderer.render(graphics, screenWidth, screenHeight, context, partialTick)
        DroneNoiseRenderer.render(graphics, screenWidth, screenHeight, context.noiseIntensity, context.signalBlackoutIntensity)
        if (context.signalLost) {
            FpvTelemetryHudRenderer.renderSignalLost(graphics, screenWidth, screenHeight)
        }
        DroneCameraFrameRenderer.render(graphics, screenWidth, screenHeight)
    }
}
