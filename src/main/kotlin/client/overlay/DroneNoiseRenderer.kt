package ru.lavafrai.uncomplicatedfpv.client.overlay

import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.platform.NativeImage
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.renderer.texture.DynamicTexture
import net.minecraft.resources.ResourceLocation
import ru.lavafrai.uncomplicatedfpv.UncomplicatedFpv
import ru.lavafrai.uncomplicatedfpv.config.ServerConfig
import java.util.Random
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.sin
import kotlin.math.roundToInt

object DroneNoiseRenderer {
    private const val TEXTURE_SIZE = 64
    private val NOISE_TEXTURE = UncomplicatedFpv.id("dynamic/analog_noise")
    private val random = Random()
    private val rowOffsets = IntArray(TEXTURE_SIZE)
    private var nativeImage: NativeImage? = null
    private var dynamicTexture: DynamicTexture? = null
    private var textureLocation: ResourceLocation? = null
    private var lastUpdateTick = Long.MIN_VALUE
    private var lastIntensityBucket = -1

    fun render(graphics: GuiGraphics, screenWidth: Int, screenHeight: Int, intensity: Float, blackoutIntensity: Float) {
        if (intensity <= 0.0f && blackoutIntensity <= 0.0f) {
            return
        }

        val gameTime = Minecraft.getInstance().level?.gameTime ?: 0L
        val texture = getTextureLocation()
        updateNoiseTexture(gameTime, intensity, blackoutIntensity)

        val tileSize = ServerConfig.FPV_NOISE_TILE_SIZE?.get() ?: 64
        val scale = ServerConfig.FPV_NOISE_SCALE?.get() ?: 1.0
        val changeSpeed = ServerConfig.FPV_NOISE_CHANGE_SPEED?.get() ?: 0.5
        val animationSpeed = ServerConfig.FPV_NOISE_ANIMATION_SPEED?.get() ?: 50.0
        val scaledTile = max(16, (tileSize / scale).toInt())
        val tickOffset = ((gameTime * changeSpeed + animationSpeed).toInt() % scaledTile)
        val terminalNoise = blackoutIntensity.coerceIn(0.0f, 1.0f)
        val overlayAlpha = (0.12f + intensity * 0.34f + terminalNoise * 0.68f).coerceIn(0.0f, 0.995f)

        RenderSystem.enableBlend()
        RenderSystem.defaultBlendFunc()
        graphics.setColor(1.0f, 1.0f, 1.0f, overlayAlpha)

        var y = -scaledTile
        while (y < screenHeight + scaledTile) {
            var x = -scaledTile
            while (x < screenWidth + scaledTile) {
                graphics.blit(
                    texture,
                    x + tickOffset,
                    y - tickOffset,
                    0.0f,
                    0.0f,
                    scaledTile,
                    scaledTile,
                    TEXTURE_SIZE,
                    TEXTURE_SIZE,
                )
                x += scaledTile
            }
            y += scaledTile
        }

        graphics.setColor(1.0f, 1.0f, 1.0f, 1.0f)
        RenderSystem.disableBlend()
    }

    private fun getTextureLocation(): ResourceLocation {
        val existingLocation = textureLocation
        if (existingLocation != null) {
            return existingLocation
        }

        val image = NativeImage(NativeImage.Format.RGBA, TEXTURE_SIZE, TEXTURE_SIZE, false)
        val texture = DynamicTexture(image)
        nativeImage = image
        dynamicTexture = texture
        textureLocation = Minecraft.getInstance().textureManager.register(NOISE_TEXTURE.path, texture)
        return textureLocation ?: NOISE_TEXTURE
    }

    private fun updateNoiseTexture(gameTime: Long, intensity: Float, blackoutIntensity: Float) {
        val terminalNoise = blackoutIntensity.coerceIn(0.0f, 1.0f)
        val bucket = ((intensity * 24.0f) + (terminalNoise * 32.0f)).roundToInt()
        val updateInterval = if (terminalNoise > 0.0f || intensity > 0.72f) 1L else 2L
        if (gameTime - lastUpdateTick < updateInterval && bucket == lastIntensityBucket) {
            return
        }

        val image = nativeImage ?: return
        val clampedIntensity = intensity.coerceIn(0.0f, 1.0f)
        val severeSignal = clampedIntensity * clampedIntensity
        val rollingBandCenter = ((gameTime * 2L) % TEXTURE_SIZE).toInt()
        val tearChance = 0.04 + severeSignal * 0.22 + terminalNoise * 0.42
        val sparkChance = 0.002 + severeSignal * 0.018 + terminalNoise * 0.055
        val grainBlock = if (terminalNoise > 0.35f || clampedIntensity > 0.82f) 3 else 2

        for (y in 0 until TEXTURE_SIZE) {
            if (random.nextDouble() < tearChance) {
                rowOffsets[y] = randomOffset(severeSignal + terminalNoise)
            } else {
                rowOffsets[y] = (rowOffsets[y] * (0.72f - terminalNoise * 0.22f)).roundToInt()
            }
        }

        var y = 0
        while (y < TEXTURE_SIZE) {
            val rowPhase = y + gameTime * 0.35
            val scanline = 0.62 + random.nextDouble() * 0.33
            val fineScanline = if (y % 2 == 0) 0.9 else 0.64 + clampedIntensity * 0.14
            val bandDistance = abs(y - rollingBandCenter)
            val rollingBand = if (bandDistance < 12) (1.0 - bandDistance / 12.0) * (severeSignal + terminalNoise) else 0.0
            val rowFlash = random.nextDouble() < sparkChance * (3.0 + terminalNoise * 8.0)
            val dropout = random.nextDouble() < terminalNoise * 0.16
            val rowNoise = sin(rowPhase * 0.31).toFloat() * (18.0f + terminalNoise * 42.0f) * clampedIntensity

            var x = 0
            while (x < TEXTURE_SIZE) {
                val sourceX = wrapTextureCoordinate(x + rowOffsets[y])
                val grain = if (dropout) random.nextDouble() * 0.18 else random.nextDouble()
                val coarse = random.nextDouble() * (55.0 + terminalNoise * 95.0) * clampedIntensity
                val salt = if (random.nextDouble() < sparkChance) 205.0 + random.nextDouble() * 50.0 else 0.0
                val streak = if (rowFlash && random.nextDouble() < 0.78) 175.0 + random.nextDouble() * 80.0 else 0.0
                val luma = (
                    24.0 +
                        grain * (145.0 + terminalNoise * 80.0) +
                        coarse +
                        rowNoise +
                        rollingBand * 145.0 +
                        salt +
                        streak
                    ) * scanline * fineScanline
                val alpha = (95.0 + clampedIntensity * 98.0 + terminalNoise * 72.0 + rollingBand * 45.0)
                    .roundToInt()
                    .coerceIn(80, 255)
                val value = luma.roundToInt().coerceIn(0, 255)
                fillGrainBlock(image, sourceX, y, grainBlock, value, alpha)
                x += grainBlock
            }
            y += grainBlock
        }

        dynamicTexture?.upload()
        lastUpdateTick = gameTime
        lastIntensityBucket = bucket
    }

    private fun randomOffset(severity: Float): Int {
        val maxOffset = (3.0f + severity * 26.0f).roundToInt()
        return random.nextInt(maxOffset * 2 + 1) - maxOffset
    }

    private fun fillGrainBlock(image: NativeImage, startX: Int, startY: Int, size: Int, value: Int, alpha: Int) {
        for (dy in 0 until size) {
            val y = startY + dy
            if (y >= TEXTURE_SIZE) {
                return
            }
            for (dx in 0 until size) {
                val x = wrapTextureCoordinate(startX + dx)
                image.setPixelRGBA(x, y, rgba(value, value, value, alpha))
            }
        }
    }

    private fun wrapTextureCoordinate(value: Int): Int =
        ((value % TEXTURE_SIZE) + TEXTURE_SIZE) % TEXTURE_SIZE

    private fun rgba(red: Int, green: Int, blue: Int, alpha: Int): Int =
        alpha shl 24 or (blue shl 16) or (green shl 8) or red
}
