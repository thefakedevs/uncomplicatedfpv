package ru.lavafrai.uncomplicatedfpv.client.overlay

import com.mojang.blaze3d.systems.RenderSystem
import net.minecraft.client.gui.GuiGraphics
import ru.lavafrai.uncomplicatedfpv.UncomplicatedFpv

object DroneCameraFrameRenderer {
    private const val TEXTURE_WIDTH = 1920
    private const val TEXTURE_HEIGHT = 1080
    private val TV_FRAME_TEXTURE = UncomplicatedFpv.id("textures/overlay/tv_frame.png")

    fun render(graphics: GuiGraphics, screenWidth: Int, screenHeight: Int) {
        if (screenWidth <= 0 || screenHeight <= 0) {
            return
        }

        RenderSystem.enableBlend()
        RenderSystem.defaultBlendFunc()
        graphics.setColor(1.0f, 1.0f, 1.0f, 1.0f)

        // Keep the original texture aspect ratio; scale to cover the screen and crop overflow.
        val scaleX = screenWidth.toDouble() / TEXTURE_WIDTH.toDouble()
        val scaleY = screenHeight.toDouble() / TEXTURE_HEIGHT.toDouble()
        val scale = maxOf(scaleX, scaleY)
        val drawWidth = (TEXTURE_WIDTH * scale).toInt()
        val drawHeight = (TEXTURE_HEIGHT * scale).toInt()
        val drawX = (screenWidth - drawWidth) / 2
        val drawY = (screenHeight - drawHeight) / 2

        graphics.blit(
            TV_FRAME_TEXTURE,
            drawX,
            drawY,
            drawWidth,
            drawHeight,
            0.0f,
            0.0f,
            TEXTURE_WIDTH,
            TEXTURE_HEIGHT,
            TEXTURE_WIDTH,
            TEXTURE_HEIGHT,
        )

        RenderSystem.disableBlend()
    }
}
