package ru.lavafrai.uncomplicatedfpv.client.overlay

import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.math.Axis
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.util.Mth
import net.minecraft.world.level.ClipContext
import net.minecraft.world.phys.HitResult
import net.minecraft.world.phys.Vec3
import ru.lavafrai.uncomplicatedfpv.entity.AddonDroneEntity
import ru.lavafrai.uncomplicatedfpv.entity.DroneSignalRules
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

object FpvTelemetryHudRenderer {
    private const val FRAME_TEXTURE_WIDTH = 1920
    private const val FRAME_TEXTURE_HEIGHT = 1080
    private const val HUD_COLOR = 0xFFE8FFE1.toInt()
    private const val DIM_COLOR = 0xFF9BFF8F.toInt()
    private const val PANEL_COLOR = 0x76000000
    private const val WARNING_COLOR = 0xFFFF3D3D.toInt()
    private const val STATIC_BATTERY = "15.6V"
    private const val STATIC_CAPACITY = "0.04Ah"
    private const val STATIC_CURRENT = "4.6A"
    private val TIME_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss")

    fun render(
        graphics: GuiGraphics,
        screenWidth: Int,
        screenHeight: Int,
        context: DroneOverlayContext,
        partialTick: Float,
    ) {
        if (screenWidth <= 0 || screenHeight <= 0) {
            return
        }

        val drone = context.drone
        val font = Minecraft.getInstance().font

        RenderSystem.enableBlend()
        RenderSystem.defaultBlendFunc()

        val safeArea = safeArea(screenWidth, screenHeight)

        drawTopTelemetry(graphics, font, safeArea, context, drone, partialTick)
        drawCenterReticle(graphics, screenWidth / 2, screenHeight / 2)
        drawHorizon(graphics, screenWidth / 2, screenHeight / 2, drone, partialTick)
        drawSideScales(graphics, font, safeArea, drone, partialTick)
        drawBottomTelemetry(graphics, font, safeArea, drone)

        RenderSystem.disableBlend()
    }

    fun renderSignalLost(graphics: GuiGraphics, screenWidth: Int, screenHeight: Int) {
        RenderSystem.enableBlend()
        RenderSystem.defaultBlendFunc()
        drawSignalLost(graphics, Minecraft.getInstance().font, screenWidth, screenHeight)
        RenderSystem.disableBlend()
    }

    private fun drawTopTelemetry(
        graphics: GuiGraphics,
        font: Font,
        safeArea: SafeArea,
        context: DroneOverlayContext,
        drone: AddonDroneEntity,
        partialTick: Float,
    ) {
        val centerX = safeArea.centerX
        val top = safeArea.top
        val speedKmh = (drone.deltaMovement.length() * 72.0).roundToInt()
        val radioAltitude = radioAltitudeMeters(drone).roundToInt()
        val azimuth = azimuthDegrees(drone.getYaw(partialTick))
        val signal = signalPercent(context)
        val leftLines = listOf(
            "DIST ${context.distanceFromOperator.roundToInt()}m",
            "SPD  ${speedKmh}km/h",
        )
        val centerLines = listOf(
            "ALT  ${radioAltitude}m",
            "HDG  ${azimuth.toString().padStart(3, '0')}",
            "TIME ${LocalTime.now().format(TIME_FORMATTER)}",
        )
        val rightLines = listOf(
            "BAT  $STATIC_BATTERY",
            "USED $STATIC_CAPACITY",
            "AMP  $STATIC_CURRENT",
            signalBars(signal),
        )
        val leftBlockX = (centerX - 245).coerceAtLeast(safeArea.left)
        val centerBlockX = centerX - blockWidth(font, centerLines) / 2
        val rightBlockX = (centerX + 128)
            .coerceAtMost(safeArea.right - blockWidth(font, rightLines) - 4)
            .coerceAtLeast(centerX + 74)

        drawTextBlock(
            graphics,
            font,
            leftLines,
            leftBlockX,
            top,
        )
        drawTextBlock(
            graphics,
            font,
            centerLines,
            centerBlockX,
            top,
        )
        drawTextBlock(
            graphics,
            font,
            rightLines,
            rightBlockX,
            top,
            listOf(HUD_COLOR, HUD_COLOR, HUD_COLOR, signalColor(signal)),
        )
    }

    private fun drawCenterReticle(graphics: GuiGraphics, centerX: Int, centerY: Int) {
        val gap = 7
        val arm = 12
        graphics.fill(centerX - arm, centerY, centerX - gap, centerY + 1, HUD_COLOR)
        graphics.fill(centerX + gap, centerY, centerX + arm, centerY + 1, HUD_COLOR)
        graphics.fill(centerX, centerY - arm, centerX + 1, centerY - gap, HUD_COLOR)
        graphics.fill(centerX, centerY + gap, centerX + 1, centerY + arm, HUD_COLOR)
        graphics.fill(centerX - 1, centerY - 1, centerX + 2, centerY + 2, HUD_COLOR)
    }

    private fun drawHorizon(graphics: GuiGraphics, centerX: Int, centerY: Int, drone: AddonDroneEntity, partialTick: Float) {
        val pose = graphics.pose()
        val roll = drone.getRoll(partialTick)
        val pitchOffset = Mth.clamp(-drone.getBodyPitch(partialTick) * 1.4f, -42.0f, 42.0f).roundToInt()
        val length = 145

        pose.pushPose()
        pose.translate(centerX.toDouble(), (centerY + 30 + pitchOffset).toDouble(), 0.0)
        pose.mulPose(Axis.ZP.rotationDegrees(-roll))
        graphics.fill(-length / 2, -1, length / 2, 1, HUD_COLOR)
        graphics.fill(-length / 2, -5, -length / 2 + 18, -3, HUD_COLOR)
        graphics.fill(length / 2 - 18, -5, length / 2, -3, HUD_COLOR)
        graphics.fill(-22, 8, 22, 10, DIM_COLOR)
        graphics.fill(-58, 5, -24, 7, DIM_COLOR)
        graphics.fill(24, 5, 58, 7, DIM_COLOR)
        pose.popPose()
    }

    private fun drawSideScales(
        graphics: GuiGraphics,
        font: Font,
        safeArea: SafeArea,
        drone: AddonDroneEntity,
        partialTick: Float,
    ) {
        val centerY = safeArea.centerY
        val leftX = (safeArea.centerX - 188).coerceAtLeast(safeArea.left + 42)
        val rightX = (safeArea.centerX + 188).coerceAtMost(safeArea.right - 42)
        val topY = (centerY - 88).coerceAtLeast(safeArea.top + 58)
        val bottomY = (centerY + 88).coerceAtMost(safeArea.bottom - 44)
        val pitch = drone.getBodyPitch(partialTick).roundToInt()
        val roll = drone.getRoll(partialTick).roundToInt()

        drawDottedVertical(graphics, leftX, topY, bottomY)
        drawDottedVertical(graphics, rightX, topY, bottomY)
        graphics.drawString(font, "${pitch}>", leftX - 36, centerY - 4, HUD_COLOR, false)
        graphics.drawString(font, "<${roll}", rightX + 6, centerY - 4, HUD_COLOR, false)
        graphics.drawString(font, "-", leftX + 44, centerY - 7, HUD_COLOR, false)
        graphics.drawString(font, "-", rightX - 46, centerY - 7, HUD_COLOR, false)
    }

    private fun drawBottomTelemetry(
        graphics: GuiGraphics,
        font: Font,
        safeArea: SafeArea,
        drone: AddonDroneEntity,
    ) {
        val text = String.format(Locale.US, "%s   %s", signedCoordinate(drone.x), signedCoordinate(drone.z))
        drawTextBlock(graphics, font, listOf(text), safeArea.centerX - font.width(text) / 2, safeArea.bottom - 14)
    }

    private fun drawSignalLost(graphics: GuiGraphics, font: Font, screenWidth: Int, screenHeight: Int) {
        val text = "SIGNAL LOST"
        val scale = 2.4f
        val pose = graphics.pose()
        pose.pushPose()
        pose.scale(scale, scale, 1.0f)
        val x = ((screenWidth / scale) / 2.0f - font.width(text) / 2.0f).roundToInt()
        val y = ((screenHeight / scale) * 0.36f).roundToInt()
        graphics.fill(
            x - 5,
            y - 4,
            x + font.width(text) + 5,
            y + 13,
            0xA0000000.toInt(),
        )
        graphics.drawString(font, text, x, y, WARNING_COLOR, false)
        pose.popPose()
    }

    private fun drawPanelText(graphics: GuiGraphics, font: Font, text: String, x: Int, y: Int, color: Int = HUD_COLOR) {
        graphics.drawString(font, text, x, y, color, false)
    }

    private fun drawTextBlock(
        graphics: GuiGraphics,
        font: Font,
        lines: List<String>,
        x: Int,
        y: Int,
        colors: List<Int> = emptyList(),
    ) {
        if (lines.isEmpty()) {
            return
        }

        val lineSpacing = 10
        val width = lines.maxOf { font.width(it) }
        val height = (lines.size - 1) * lineSpacing + 10
        graphics.fill(x - 3, y - 2, x + width + 4, y + height + 2, PANEL_COLOR)
        for (index in lines.indices) {
            val color = colors.getOrNull(index) ?: HUD_COLOR
            drawPanelText(graphics, font, lines[index], x, y + index * lineSpacing, color)
        }
    }

    private fun blockWidth(font: Font, lines: List<String>): Int =
        lines.maxOf { font.width(it) }

    private fun drawDottedVertical(graphics: GuiGraphics, x: Int, y1: Int, y2: Int) {
        var y = y1
        while (y <= y2) {
            val color = if ((y / 6) % 4 == 0) DIM_COLOR else HUD_COLOR
            graphics.fill(x, y, x + 2, y + 2, color)
            y += 6
        }
    }

    private fun signalBars(signal: Int): String {
        val filled = Mth.clamp(signal / 14, 0, 7)
        val builder = StringBuilder("RSSI ")
        for (i in 0 until 7) {
            builder.append(if (i < filled) '|' else '.')
        }
        builder.append(' ')
        builder.append(signal)
        builder.append('%')
        return builder.toString()
    }

    private fun signalColor(signal: Int): Int =
        if (signal <= 20) WARNING_COLOR else HUD_COLOR

    private fun signalPercent(context: DroneOverlayContext): Int {
        return DroneSignalRules.signalPercent(context.signalQuality)
    }

    private fun azimuthDegrees(yaw: Float): Int =
        Mth.positiveModulo((yaw + 180.0f).roundToInt(), 360)

    private fun signedCoordinate(value: Double): String {
        val prefix = if (value >= 0.0) "P" else "N"
        return prefix + String.format(Locale.US, "%.4f", kotlin.math.abs(value))
    }

    private fun safeArea(screenWidth: Int, screenHeight: Int): SafeArea {
        val scale = maxOf(
            screenWidth.toDouble() / FRAME_TEXTURE_WIDTH.toDouble(),
            screenHeight.toDouble() / FRAME_TEXTURE_HEIGHT.toDouble(),
        )
        val frameWidth = (FRAME_TEXTURE_WIDTH * scale).roundToInt()
        val frameHeight = (FRAME_TEXTURE_HEIGHT * scale).roundToInt()
        val frameX = (screenWidth - frameWidth) / 2
        val frameY = (screenHeight - frameHeight) / 2
        val frameRight = frameX + frameWidth
        val frameBottom = frameY + frameHeight

        val horizontalInset = maxOf(52, (frameWidth * 0.13f).roundToInt())
        val topInset = maxOf(42, (frameHeight * 0.075f).roundToInt()) + 8
        val bottomInset = maxOf(44, (frameHeight * 0.10f).roundToInt()) + 6
        return SafeArea(
            left = (frameX + horizontalInset).coerceIn(0, screenWidth),
            top = (frameY + topInset).coerceIn(0, screenHeight),
            right = (frameRight - horizontalInset).coerceIn(0, screenWidth),
            bottom = (frameBottom - bottomInset).coerceIn(0, screenHeight),
            centerX = screenWidth / 2,
            centerY = screenHeight / 2,
        )
    }

    private fun radioAltitudeMeters(drone: AddonDroneEntity): Double {
        val level = drone.level()
        val start = drone.position()
        val end = Vec3(start.x, level.minBuildHeight.toDouble(), start.z)
        val hit = level.clip(ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, drone))
        if (hit.type == HitResult.Type.MISS) {
            return (start.y - level.minBuildHeight).coerceAtLeast(0.0)
        }
        return (start.y - hit.location.y).coerceAtLeast(0.0)
    }

    private data class SafeArea(
        val left: Int,
        val top: Int,
        val right: Int,
        val bottom: Int,
        val centerX: Int,
        val centerY: Int,
    )
}
