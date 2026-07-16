package ru.lavafrai.uncomplicatedfpv.client.overlay

import com.mojang.blaze3d.systems.RenderSystem
import com.atsuishio.superbwarfare.event.ClientEventHandler
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.network.chat.Component
import net.minecraft.util.Mth
import net.minecraft.world.level.ClipContext
import net.minecraft.world.phys.HitResult
import net.minecraft.world.phys.Vec3
import ru.lavafrai.uncomplicatedfpv.UncomplicatedFpv
import ru.lavafrai.uncomplicatedfpv.entity.AddonDroneEntity
import ru.lavafrai.uncomplicatedfpv.entity.DroneSignalRules
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

object MavicTelemetryHudRenderer {
    private const val TEXT_COLOR = 0xFFE8EDF0.toInt()
    private const val DIM_TEXT_COLOR = 0xFF9AA8AE.toInt()
    private const val PANEL_COLOR = 0x9A071116.toInt()
    private const val PANEL_SOFT_COLOR = 0x66071116
    private const val BORDER_COLOR = 0x55263B44
    private const val GREEN = 0xFF00C66A.toInt()
    private const val ORANGE = 0xFFFF8C2A.toInt()
    private const val RED = 0xFFFF5147.toInt()
    private const val STATIC_BATTERY_PERCENT = 67
    private const val DROP_HINT_DURATION_MS = 2200L
    private const val DROP_HINT_PANEL_WIDTH = 118
    private const val DROP_HINT_PANEL_HEIGHT = 156
    private const val DROP_HINT_ICON_SIZE = 48
    private const val DROP_HINT_ICON_TEXTURE_SIZE = 96
    private const val DROP_HINT_FADE_MS = 160L
    private var dropHintUntilMs = 0L
    private var dropHintState = DropHintState.OFF

    fun showDropHint() {
        val now = System.currentTimeMillis()
        dropHintState = dropHintState.next()
        dropHintUntilMs = now + DROP_HINT_DURATION_MS
    }

    fun render(
        graphics: GuiGraphics,
        screenWidth: Int,
        screenHeight: Int,
        context: DroneOverlayContext,
    ) {
        if (screenWidth <= 0 || screenHeight <= 0) {
            return
        }

        RenderSystem.enableBlend()
        RenderSystem.defaultBlendFunc()

        val font = Minecraft.getInstance().font
        val drone = context.drone
        val safe = safeArea(screenWidth, screenHeight)

        drawTopBar(graphics, font, safe, context)
        drawZoomShelf(graphics, font, safe)
        drawDropHint(graphics, font, screenWidth, screenHeight)
        drawBottomTelemetry(graphics, font, safe, drone, context)

        RenderSystem.disableBlend()
    }

    private fun drawTopBar(graphics: GuiGraphics, font: Font, safe: SafeArea, context: DroneOverlayContext) {
        val topHeight = 26
        graphics.fill(safe.left, safe.top, safe.right, safe.top + topHeight, PANEL_COLOR)
        graphics.fill(safe.left, safe.top + topHeight, safe.right, safe.top + topHeight + 1, BORDER_COLOR)

        val flightState = text(
            if (context.drone.onGround()) "hud.uncomplicatedfpv.mavic.state.on_ground" else "hud.uncomplicatedfpv.mavic.state.in_flight",
        )
        val textY = safe.top + (topHeight - font.lineHeight) / 2 + 2
        val modeCellLeft = safe.left + 8
        val modeCellRight = safe.left + 118
        val stateCellLeft = modeCellRight + 1
        val stateCellRight = stateCellLeft + 156

        drawCenteredCellText(graphics, font, text("hud.uncomplicatedfpv.mavic.mode"), modeCellLeft, modeCellRight, textY, TEXT_COLOR)
        graphics.fill(modeCellRight, safe.top + 5, modeCellRight + 1, safe.top + 21, BORDER_COLOR)
        drawCenteredCellText(graphics, font, flightState, stateCellLeft, stateCellRight, textY, TEXT_COLOR)

        val rightY = safe.top + 4
        val dotsX = safe.right - 30
        val statusCenterY = safe.top + topHeight / 2
        drawStatusDots(graphics, dotsX, statusCenterY)

        val signal = signalPercent(context)
        val signalX = dotsX - 44
        drawSignalIcon(graphics, signalX, statusCenterY - 8, signal)
        graphics.drawString(font, text("hud.uncomplicatedfpv.mavic.radio_control"), signalX - 17, textY, DIM_TEXT_COLOR, false)

        val time = LocalTime.now().format(DateTimeFormatter.ofPattern(text("hud.uncomplicatedfpv.mavic.time_format")))
        val timeX = signalX - 20 - font.width(time)
        graphics.drawString(font, time, timeX, textY, TEXT_COLOR, false)

        val batteryX = timeX - 20
        drawBatteryCircle(graphics, font, batteryX, statusCenterY, STATIC_BATTERY_PERCENT)
    }

    private fun drawBottomTelemetry(
        graphics: GuiGraphics,
        font: Font,
        safe: SafeArea,
        drone: AddonDroneEntity,
        context: DroneOverlayContext,
    ) {
        val bottomHeight = 31
        val y = safe.bottom - bottomHeight
        graphics.fill(safe.left, y, safe.right, safe.bottom, PANEL_SOFT_COLOR)
        graphics.fill(safe.left, y - 1, safe.right, y, BORDER_COLOR)

        val speedMs = drone.deltaMovement.length() * 20.0
        val radioAltitude = radioAltitudeMeters(drone)
        val distance = context.distanceFromOperator

        drawMetric(graphics, font, format1(speedMs), text("hud.uncomplicatedfpv.unit.meters_per_second"), safe.left + 18, y + 4)
        drawMetric(graphics, font, text("hud.uncomplicatedfpv.mavic.altitude", format1(radioAltitude)), text("hud.uncomplicatedfpv.unit.meters"), safe.left + 18, y + 17)
        drawMetric(graphics, font, text("hud.uncomplicatedfpv.mavic.distance", distance.roundToInt()), text("hud.uncomplicatedfpv.unit.meters"), safe.left + 94, y + 17)

        val centerText = text("hud.uncomplicatedfpv.mavic.video_mode")
        graphics.drawString(font, centerText, safe.centerX - font.width(centerText) / 2, y + 5, TEXT_COLOR, false)
        val subText = text("hud.uncomplicatedfpv.mavic.camera_exposure")
        graphics.drawString(font, subText, safe.centerX - font.width(subText) / 2, y + 18, DIM_TEXT_COLOR, false)

    }

    private fun drawMetric(graphics: GuiGraphics, font: Font, value: String, unit: String, x: Int, y: Int) {
        graphics.drawString(font, value, x, y, TEXT_COLOR, false)
        graphics.drawString(font, unit, x + font.width(value) + 3, y, DIM_TEXT_COLOR, false)
    }

    private fun drawDropHint(graphics: GuiGraphics, font: Font, screenWidth: Int, screenHeight: Int) {
        val now = System.currentTimeMillis()
        if (now >= dropHintUntilMs) {
            return
        }

        val alpha = dropHintAlpha(now)
        val panelWidth = minOf(DROP_HINT_PANEL_WIDTH, (screenWidth * 0.42f).roundToInt()).coerceAtLeast(92)
        val panelHeight = minOf(DROP_HINT_PANEL_HEIGHT, (screenHeight * 0.42f).roundToInt()).coerceAtLeast(124)
        val left = (screenWidth - panelWidth) / 2
        val top = (screenHeight - panelHeight) / 2
        val right = left + panelWidth
        val bottom = top + panelHeight
        val state = dropHintState

        graphics.fill(left, top, right, bottom, withAlpha(PANEL_COLOR, alpha))
        graphics.fill(left, top, right, top + 1, withAlpha(BORDER_COLOR, alpha))
        graphics.fill(left, bottom - 1, right, bottom, withAlpha(BORDER_COLOR, alpha))
        graphics.fill(left, top, left + 1, bottom, withAlpha(BORDER_COLOR, alpha))
        graphics.fill(right - 1, top, right, bottom, withAlpha(BORDER_COLOR, alpha))

        val iconSize = minOf(DROP_HINT_ICON_SIZE, panelWidth - 30)
        val iconX = left + (panelWidth - iconSize) / 2
        val iconY = top + 18
        graphics.setColor(1.0f, 1.0f, 1.0f, 0.92f * alpha)
        graphics.blit(
            state.icon,
            iconX,
            iconY,
            iconSize,
            iconSize,
            0.0f,
            0.0f,
            DROP_HINT_ICON_TEXTURE_SIZE,
            DROP_HINT_ICON_TEXTURE_SIZE,
            DROP_HINT_ICON_TEXTURE_SIZE,
            DROP_HINT_ICON_TEXTURE_SIZE,
        )
        graphics.setColor(1.0f, 1.0f, 1.0f, 1.0f)

        val titleY = top + 80
        drawCenteredCellText(graphics, font, text("hud.uncomplicatedfpv.mavic.bottom_light.top"), left, right, titleY, withAlpha(DIM_TEXT_COLOR, alpha))
        drawCenteredCellText(graphics, font, text("hud.uncomplicatedfpv.mavic.bottom_light.bottom"), left, right, titleY + 13, withAlpha(TEXT_COLOR, alpha))
        drawCenteredCellText(graphics, font, text(state.translationKey), left, right, bottom - 25, withAlpha(state.color, alpha))
    }

    private fun dropHintAlpha(now: Long): Float {
        val fadeDuration = minOf(DROP_HINT_FADE_MS, DROP_HINT_DURATION_MS / 2)
        val fadeOut = ((dropHintUntilMs - now).toFloat() / fadeDuration.toFloat()).coerceIn(0.0f, 1.0f)
        return fadeOut * fadeOut * (3.0f - 2.0f * fadeOut)
    }

    private fun withAlpha(color: Int, alpha: Float): Int {
        val sourceAlpha = color ushr 24
        val targetAlpha = (sourceAlpha * alpha).roundToInt().coerceIn(0, 255)
        return (color and 0x00FFFFFF) or (targetAlpha shl 24)
    }

    private fun drawZoomShelf(graphics: GuiGraphics, font: Font, safe: SafeArea) {
        val lineX = safe.left + 24
        val topY = (safe.centerY - 72).coerceAtLeast(safe.top + 44)
        val bottomY = (safe.centerY + 72).coerceAtMost(safe.bottom - 52)
        if (bottomY - topY < 58) {
            return
        }

        val zoom = ClientEventHandler.droneFovLerp.coerceIn(1.0, 6.0)
        val progress = ((zoom - 1.0) / 5.0).coerceIn(0.0, 1.0)
        val markerY = (bottomY - (bottomY - topY) * progress).roundToInt()

        graphics.drawString(font, zoomLabel(6.0), lineX - 26, topY - 5, TEXT_COLOR, false)
        graphics.drawString(font, zoomLabel(1.0), lineX - 26, bottomY - 5, TEXT_COLOR, false)

        graphics.fill(lineX - 1, topY, lineX + 1, bottomY + 1, TEXT_COLOR)
        graphics.fill(lineX - 7, topY, lineX + 8, topY + 1, TEXT_COLOR)
        graphics.fill(lineX - 7, bottomY, lineX + 8, bottomY + 1, TEXT_COLOR)
        graphics.fill(lineX - 5, (topY + bottomY) / 2, lineX + 6, (topY + bottomY) / 2 + 1, TEXT_COLOR)

        graphics.fill(lineX + 3, markerY, lineX + 14, markerY + 1, TEXT_COLOR)
        drawLeftChevron(graphics, lineX + 18, markerY)

        val label = zoomLabel(zoom)
        graphics.drawString(font, label, lineX + 25, markerY - 4, TEXT_COLOR, false)
    }

    private fun drawLeftChevron(graphics: GuiGraphics, tipX: Int, centerY: Int) {
        for (i in 0..5) {
            graphics.fill(tipX - i, centerY - i, tipX - i + 1, centerY - i + 1, TEXT_COLOR)
            graphics.fill(tipX - i, centerY + i, tipX - i + 1, centerY + i + 1, TEXT_COLOR)
        }
    }

    private fun drawCenteredCellText(
        graphics: GuiGraphics,
        font: Font,
        text: String,
        cellLeft: Int,
        cellRight: Int,
        y: Int,
        color: Int,
    ) {
        graphics.drawString(font, text, cellLeft + (cellRight - cellLeft - font.width(text)) / 2, y, color, false)
    }

    private fun drawStatusDots(graphics: GuiGraphics, x: Int, y: Int) {
        for (i in 0 until 3) {
            graphics.fill(x + i * 5, y, x + i * 5 + 2, y + 2, DIM_TEXT_COLOR)
        }
    }

    private fun drawSignalIcon(graphics: GuiGraphics, x: Int, y: Int, signal: Int) {
        val filledBars = Mth.clamp((signal + 19) / 20, 0, 5)
        for (bar in 0 until 5) {
            val height = 3 + bar * 2
            val color = if (bar < filledBars) signalColor(signal) else 0x66545E63
            graphics.fill(x + bar * 4, y + 12 - height, x + bar * 4 + 2, y + 12, color)
        }
    }

    private fun drawBatteryCircle(graphics: GuiGraphics, font: Font, centerX: Int, centerY: Int, percent: Int) {
        val clamped = percent.coerceIn(0, 100)
        val segments = 96
        val filled = (segments * clamped / 100.0).roundToInt()
        val ringRadius = 10.0

        for (i in 0 until segments) {
            val angle = Math.toRadians(-90.0 + i * 360.0 / segments)
            val segmentPercent = i * 100 / segments
            val segmentColor = if (i < filled) batteryRingColor(segmentPercent) else 0x66384043
            val x = centerX + (cos(angle) * ringRadius).roundToInt()
            val y = centerY + (sin(angle) * ringRadius).roundToInt()
            graphics.fill(x - 1, y - 1, x + 1, y + 1, segmentColor)
        }

        val text = clamped.toString()
        val pose = graphics.pose()
        val textScale = 0.8f
        pose.pushPose()
        pose.translate(centerX.toDouble(), centerY.toDouble(), 0.0)
        pose.scale(textScale, textScale, 1.0f)
        graphics.drawString(
            font,
            text,
            -font.width(text) / 2,
            -font.lineHeight / 2,
            batteryColor(clamped),
            false,
        )
        pose.popPose()
    }

    private fun batteryRingColor(percent: Int): Int =
        when {
            percent < 10 -> RED
            percent < 20 -> ORANGE
            else -> GREEN
        }

    private fun signalPercent(context: DroneOverlayContext): Int {
        return DroneSignalRules.signalPercent(context.signalQuality)
    }

    private fun batteryColor(percent: Int): Int =
        when {
            percent <= 20 -> RED
            percent <= 50 -> ORANGE
            else -> GREEN
        }

    private fun signalColor(signal: Int): Int =
        when {
            signal <= 20 -> RED
            signal <= 45 -> ORANGE
            else -> TEXT_COLOR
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

    private fun format1(value: Double): String =
        String.format(Locale.US, "%.1f", value)

    private fun zoomLabel(value: Double): String {
        val rounded = value.roundToInt()
        val formatted = if (kotlin.math.abs(value - rounded) < 0.05) {
            rounded.toString()
        } else {
            String.format(Locale.US, "%.1f", value)
        }
        return text("hud.uncomplicatedfpv.mavic.zoom", formatted)
    }

    private fun text(key: String, vararg args: Any): String =
        Component.translatable(key, *args).string

    private fun safeArea(screenWidth: Int, screenHeight: Int): SafeArea {
        val horizontalInset = maxOf(8, (screenWidth * 0.016f).roundToInt())
        val verticalInset = maxOf(4, (screenHeight * 0.012f).roundToInt())
        return SafeArea(
            left = horizontalInset,
            top = verticalInset,
            right = screenWidth - horizontalInset,
            bottom = screenHeight - verticalInset,
            centerX = screenWidth / 2,
            centerY = screenHeight / 2,
        )
    }

    private data class SafeArea(
        val left: Int,
        val top: Int,
        val right: Int,
        val bottom: Int,
        val centerX: Int,
        val centerY: Int,
    )

    private enum class DropHintState(
        private val iconPath: String,
        val translationKey: String,
        val color: Int,
    ) {
        OFF("textures/overlay/light_off.png", "hud.uncomplicatedfpv.mavic.bottom_light.off", 0xFF9AA8AE.toInt()),
        ON("textures/overlay/light_on.png", "hud.uncomplicatedfpv.mavic.bottom_light.on", 0xFF00C66A.toInt());

        val icon get() = UncomplicatedFpv.id(iconPath)

        fun next(): DropHintState =
            when (this) {
                OFF -> ON
                ON -> OFF
            }
    }
}
