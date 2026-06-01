package ru.lavafrai.uncomplicatedfpv.client.overlay

import com.mojang.blaze3d.systems.RenderSystem
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import ru.lavafrai.uncomplicatedfpv.UncomplicatedFpv
import ru.lavafrai.uncomplicatedfpv.config.ServerConfig
import kotlin.math.max

object DroneNoiseRenderer {
    private val NOISE_TEXTURE = UncomplicatedFpv.id("textures/overlay/noise.png")

    fun render(graphics: GuiGraphics, screenWidth: Int, screenHeight: Int, intensity: Float) {
        if (intensity <= 0.0f) {
            return
        }

        val gameTime = Minecraft.getInstance().level?.gameTime ?: 0L
        val tileSize = ServerConfig.FPV_NOISE_TILE_SIZE?.get() ?: 64
        val scale = ServerConfig.FPV_NOISE_SCALE?.get() ?: 1.0
        val changeSpeed = ServerConfig.FPV_NOISE_CHANGE_SPEED?.get() ?: 0.5
        val animationSpeed = ServerConfig.FPV_NOISE_ANIMATION_SPEED?.get() ?: 50.0
        val scaledTile = max(16, (tileSize / scale).toInt())
        val tickOffset = ((gameTime * changeSpeed + animationSpeed).toInt() % tileSize)

        RenderSystem.enableBlend()
        RenderSystem.defaultBlendFunc()
        graphics.setColor(1.0f, 1.0f, 1.0f, (0.15f + intensity * 0.65f).coerceIn(0.0f, 0.9f))

        var y = -scaledTile
        while (y < screenHeight + scaledTile) {
            var x = -scaledTile
            while (x < screenWidth + scaledTile) {
                graphics.blit(
                    NOISE_TEXTURE,
                    x + tickOffset,
                    y - tickOffset,
                    0.0f,
                    0.0f,
                    scaledTile,
                    scaledTile,
                    tileSize,
                    tileSize,
                )
                x += scaledTile
            }
            y += scaledTile
        }

        graphics.setColor(1.0f, 1.0f, 1.0f, 1.0f)
        RenderSystem.disableBlend()
    }
}
