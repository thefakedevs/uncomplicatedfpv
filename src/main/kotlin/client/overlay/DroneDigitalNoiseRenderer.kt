package ru.lavafrai.uncomplicatedfpv.client.overlay

import com.mojang.blaze3d.pipeline.RenderTarget
import com.mojang.blaze3d.pipeline.TextureTarget
import com.mojang.blaze3d.platform.GlStateManager
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.BufferUploader
import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.blaze3d.vertex.Tesselator
import com.mojang.blaze3d.vertex.VertexFormat
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.renderer.ShaderInstance
import net.minecraftforge.client.event.RegisterShadersEvent
import ru.lavafrai.uncomplicatedfpv.UncomplicatedFpv

object DroneDigitalNoiseRenderer {
    private const val GL_FRAMEBUFFER = 36160
    private const val GL_READ_FRAMEBUFFER = 36008
    private const val GL_DRAW_FRAMEBUFFER = 36009
    private const val GL_COLOR_BUFFER_BIT = 16384
    private const val GL_NEAREST = 9728
    private var shader: ShaderInstance? = null
    private var sourceCopy: TextureTarget? = null

    fun registerShader(event: RegisterShadersEvent) {
        event.registerShader(
            ShaderInstance(event.resourceProvider, UncomplicatedFpv.id("mavic_codec_glitch"), DefaultVertexFormat.POSITION_TEX),
        ) { loadedShader ->
            shader = loadedShader
        }
    }

    fun render(graphics: GuiGraphics, screenWidth: Int, screenHeight: Int, intensity: Float, blackoutIntensity: Float) {
        val loadedShader = shader ?: return
        if (intensity <= 0.0f && blackoutIntensity <= 0.0f) {
            return
        }

        val mc = Minecraft.getInstance()
        val mainTarget = mc.mainRenderTarget
        val copyTarget = getSourceCopy(mainTarget)
        copyMainTarget(mainTarget, copyTarget)

        val gameTime = mc.level?.gameTime ?: 0L
        val signalLoss = intensity.coerceIn(0.0f, 1.0f)
        val terminalLoss = blackoutIntensity.coerceIn(0.0f, 1.0f)

        RenderSystem.disableDepthTest()
        RenderSystem.depthMask(false)
        RenderSystem.enableBlend()
        RenderSystem.defaultBlendFunc()
        RenderSystem.setShader { loadedShader }
        RenderSystem.setShaderTexture(0, copyTarget.getColorTextureId())

        loadedShader.setSampler("Sampler0", copyTarget.getColorTextureId())
        loadedShader.getUniform("ScreenSize")?.set(mainTarget.viewWidth.toFloat(), mainTarget.viewHeight.toFloat())
        loadedShader.getUniform("Time")?.set((gameTime % 100000L).toFloat())
        loadedShader.getUniform("Intensity")?.set(signalLoss)
        loadedShader.getUniform("Blackout")?.set(terminalLoss)

        val builder = Tesselator.getInstance().builder
        builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX)
        builder.vertex(0.0, screenHeight.toDouble(), 0.0).uv(0.0f, 0.0f).endVertex()
        builder.vertex(screenWidth.toDouble(), screenHeight.toDouble(), 0.0).uv(1.0f, 0.0f).endVertex()
        builder.vertex(screenWidth.toDouble(), 0.0, 0.0).uv(1.0f, 1.0f).endVertex()
        builder.vertex(0.0, 0.0, 0.0).uv(0.0f, 1.0f).endVertex()
        BufferUploader.drawWithShader(builder.end())

        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f)
        RenderSystem.depthMask(true)
        RenderSystem.disableBlend()
    }

    private fun getSourceCopy(mainTarget: RenderTarget): TextureTarget {
        val current = sourceCopy
        if (current != null && current.width == mainTarget.width && current.height == mainTarget.height) {
            return current
        }

        current?.destroyBuffers()
        val replacement = TextureTarget(mainTarget.width, mainTarget.height, false, Minecraft.ON_OSX)
        replacement.setFilterMode(GL_NEAREST)
        sourceCopy = replacement
        return replacement
    }

    private fun copyMainTarget(mainTarget: RenderTarget, copyTarget: RenderTarget) {
        GlStateManager._glBindFramebuffer(GL_READ_FRAMEBUFFER, mainTarget.frameBufferId)
        GlStateManager._glBindFramebuffer(GL_DRAW_FRAMEBUFFER, copyTarget.frameBufferId)
        GlStateManager._glBlitFrameBuffer(
            0,
            0,
            mainTarget.width,
            mainTarget.height,
            0,
            0,
            copyTarget.width,
            copyTarget.height,
            GL_COLOR_BUFFER_BIT,
            GL_NEAREST,
        )
        GlStateManager._glBindFramebuffer(GL_FRAMEBUFFER, mainTarget.frameBufferId)
    }
}
