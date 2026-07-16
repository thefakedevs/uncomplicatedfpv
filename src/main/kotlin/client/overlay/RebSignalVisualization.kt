package ru.lavafrai.uncomplicatedfpv.client.overlay

import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.Tesselator
import com.mojang.blaze3d.vertex.VertexFormat
import com.mojang.brigadier.CommandDispatcher
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.GameRenderer
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands
import net.minecraft.network.chat.Component
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraftforge.client.event.RegisterClientCommandsEvent
import net.minecraftforge.client.event.RenderLevelStageEvent
import ru.lavafrai.uncomplicatedfpv.entity.RebEntity
import ru.lavafrai.uncomplicatedfpv.entity.RebMiniEntity
import ru.lavafrai.uncomplicatedfpv.entity.RebSignalInterference
import kotlin.math.roundToInt

object RebSignalVisualization {
    private var enabled = false

    fun registerCommands(event: RegisterClientCommandsEvent) {
        register(event.dispatcher)
    }

    private fun register(dispatcher: CommandDispatcher<CommandSourceStack>) {
        dispatcher.register(
            Commands.literal("rebviz")
                .requires { source -> source.hasPermission(2) }
                .executes {
                    setEnabled(!enabled)
                    1
                }
                .then(
                    Commands.literal("on").executes {
                        setEnabled(true)
                        1
                    },
                )
                .then(
                    Commands.literal("off").executes {
                        setEnabled(false)
                        1
                    },
                ),
        )
    }

    private fun setEnabled(value: Boolean) {
        enabled = value
        Minecraft.getInstance().player?.displayClientMessage(
            Component.translatable(
                "command.uncomplicatedfpv.rebviz.status",
                Component.translatable(
                    if (enabled) "command.uncomplicatedfpv.rebviz.state.on" else "command.uncomplicatedfpv.rebviz.state.off",
                ),
            ),
            false,
        )
    }

    fun onRenderLevelStage(event: RenderLevelStageEvent) {
        if (!enabled || event.stage != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
            return
        }

        val mc = Minecraft.getInstance()
        val level = mc.level ?: return
        val camera = mc.gameRenderer.mainCamera.position
        val pose = event.poseStack

        pose.pushPose()
        pose.translate(-camera.x, -camera.y, -camera.z)
        RenderSystem.setShader(GameRenderer::getPositionColorShader)
        RenderSystem.disableDepthTest()
        RenderSystem.enableBlend()
        RenderSystem.defaultBlendFunc()
        RenderSystem.lineWidth(2.0f)

        val tesselator = Tesselator.getInstance()
        val buffer = tesselator.builder
        buffer.begin(VertexFormat.Mode.DEBUG_LINES, DefaultVertexFormat.POSITION_COLOR)

        for (entity in level.entitiesForRendering()) {
            when (entity) {
                is RebEntity -> if (!entity.isRemoved && entity.isEnabled()) {
                    drawRebVolume(pose, buffer, entity, RebSignalInterference.largeHalfSize())
                }
                is RebMiniEntity -> if (!entity.isRemoved && entity.isEnabled()) {
                    drawRebVolume(pose, buffer, entity, RebSignalInterference.miniHalfSize())
                }
                is Player -> if (!entity.isRemoved && RebSignalInterference.hasActiveWarbornRebBackpack(entity)) {
                    drawRebVolume(pose, buffer, entity, RebSignalInterference.backpackHalfSize())
                }
            }
        }

        tesselator.end()
        RenderSystem.lineWidth(1.0f)
        RenderSystem.disableBlend()
        RenderSystem.enableDepthTest()
        pose.popPose()
    }

    private fun drawRebVolume(
        pose: PoseStack,
        buffer: com.mojang.blaze3d.vertex.BufferBuilder,
        entity: Entity,
        halfSize: Double,
    ) {
        val centerX = entity.x
        val centerY = entity.y
        val centerZ = entity.z
        val maxDistance = RebSignalInterference.maxInfluenceDistance(halfSize)
        val falloffStep = (maxDistance - halfSize) / 3.0
        val shellDistances = listOf(
            halfSize,
            halfSize + falloffStep,
            halfSize + falloffStep * 2.0,
            maxDistance,
        )

        for (distance in shellDistances) {
            val factor = RebSignalInterference.factorAtDistance(distance, halfSize)
            if (factor <= 0.0 && distance > halfSize) {
                continue
            }
            val color = colorForFactor(factor)
            drawCube(
                pose = pose,
                buffer = buffer,
                minX = centerX - distance,
                minY = centerY - distance,
                minZ = centerZ - distance,
                maxX = centerX + distance,
                maxY = centerY + distance,
                maxZ = centerZ + distance,
                red = color.red,
                green = color.green,
                blue = color.blue,
                alpha = color.alpha,
            )
        }
    }

    private fun drawCube(
        pose: PoseStack,
        buffer: com.mojang.blaze3d.vertex.BufferBuilder,
        minX: Double,
        minY: Double,
        minZ: Double,
        maxX: Double,
        maxY: Double,
        maxZ: Double,
        red: Int,
        green: Int,
        blue: Int,
        alpha: Int,
    ) {
        line(pose, buffer, minX, minY, minZ, maxX, minY, minZ, red, green, blue, alpha)
        line(pose, buffer, maxX, minY, minZ, maxX, minY, maxZ, red, green, blue, alpha)
        line(pose, buffer, maxX, minY, maxZ, minX, minY, maxZ, red, green, blue, alpha)
        line(pose, buffer, minX, minY, maxZ, minX, minY, minZ, red, green, blue, alpha)

        line(pose, buffer, minX, maxY, minZ, maxX, maxY, minZ, red, green, blue, alpha)
        line(pose, buffer, maxX, maxY, minZ, maxX, maxY, maxZ, red, green, blue, alpha)
        line(pose, buffer, maxX, maxY, maxZ, minX, maxY, maxZ, red, green, blue, alpha)
        line(pose, buffer, minX, maxY, maxZ, minX, maxY, minZ, red, green, blue, alpha)

        line(pose, buffer, minX, minY, minZ, minX, maxY, minZ, red, green, blue, alpha)
        line(pose, buffer, maxX, minY, minZ, maxX, maxY, minZ, red, green, blue, alpha)
        line(pose, buffer, maxX, minY, maxZ, maxX, maxY, maxZ, red, green, blue, alpha)
        line(pose, buffer, minX, minY, maxZ, minX, maxY, maxZ, red, green, blue, alpha)
    }

    private fun line(
        pose: PoseStack,
        buffer: com.mojang.blaze3d.vertex.BufferBuilder,
        x1: Double,
        y1: Double,
        z1: Double,
        x2: Double,
        y2: Double,
        z2: Double,
        red: Int,
        green: Int,
        blue: Int,
        alpha: Int,
    ) {
        val matrix = pose.last().pose()
        buffer.vertex(matrix, x1.toFloat(), y1.toFloat(), z1.toFloat()).color(red, green, blue, alpha).endVertex()
        buffer.vertex(matrix, x2.toFloat(), y2.toFloat(), z2.toFloat()).color(red, green, blue, alpha).endVertex()
    }

    private fun colorForFactor(factor: Double): Color {
        val clamped = factor.coerceIn(0.0, 1.0)
        val red = (255.0 * clamped + 40.0 * (1.0 - clamped)).roundToInt().coerceIn(0, 255)
        val green = when {
            clamped >= 0.65 -> (220.0 * (1.0 - clamped)).roundToInt().coerceIn(0, 255)
            else -> (255.0 * (0.35 + clamped)).roundToInt().coerceIn(0, 255)
        }
        val blue = (40.0 * (1.0 - clamped)).roundToInt().coerceIn(0, 255)
        val alpha = (90.0 + clamped * 150.0).roundToInt().coerceIn(70, 240)
        return Color(red, green, blue, alpha)
    }

    private data class Color(
        val red: Int,
        val green: Int,
        val blue: Int,
        val alpha: Int,
    )
}
