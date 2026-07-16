package ru.lavafrai.uncomplicatedfpv.client.screen

import net.minecraft.ChatFormatting
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.components.EditBox
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component
import net.minecraft.util.Mth
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.HitResult
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.api.distmarker.OnlyIn
import ru.lavafrai.uncomplicatedfpv.config.ServerConfig
import ru.lavafrai.uncomplicatedfpv.network.LaunchShahedPacket
import ru.lavafrai.uncomplicatedfpv.network.ModNetworking
import java.util.Locale
import kotlin.math.sqrt

@OnlyIn(Dist.CLIENT)
class RadioScreen(
    private val shahedEntityId: Int,
    private val initialX: Int,
    private val initialY: Int,
    private val initialZ: Int,
    private val droneX: Int,
    private val droneY: Int,
    private val droneZ: Int,
) : Screen(Component.translatable("screen.uncomplicatedfpv.radio")) {
    private lateinit var xField: EditBox
    private lateinit var yField: EditBox
    private lateinit var zField: EditBox
    private lateinit var speedField: EditBox
    private lateinit var altitudeField: EditBox
    private lateinit var evasiveButton: Button
    private var evasiveMode = false

    override fun init() {
        super.init()
        val guiLeft = (width - GUI_WIDTH) / 2
        val guiTop = (height - GUI_HEIGHT) / 2
        val centerX = guiLeft + GUI_WIDTH / 2
        val startY = guiTop + 50
        val fieldWidth = 60
        val fieldHeight = 16
        val spacing = 10

        xField = coordinateField(centerX - fieldWidth - spacing - fieldWidth / 2, startY, "screen.uncomplicatedfpv.radio.x", initialX)
        yField = coordinateField(centerX - fieldWidth / 2, startY, "screen.uncomplicatedfpv.radio.y", initialY)
        zField = coordinateField(centerX + fieldWidth / 2 + spacing, startY, "screen.uncomplicatedfpv.radio.z", initialZ)

        val btnY = startY + 22
        val btnWidth = 55
        val btnGap = 8
        val btnStartX = centerX - (btnWidth * 3 + btnGap * 2) / 2
        addRenderableWidget(MinimalButton(btnStartX, btnY, btnWidth, fieldHeight, Component.translatable("screen.uncomplicatedfpv.radio.player")) { useCurrentPosition() })
        addRenderableWidget(MinimalButton(btnStartX + btnWidth + btnGap, btnY, btnWidth, fieldHeight, Component.translatable("screen.uncomplicatedfpv.radio.look")) { useLookPosition() })
        addRenderableWidget(MinimalButton(btnStartX + (btnWidth + btnGap) * 2, btnY, btnWidth, fieldHeight, Component.translatable("screen.uncomplicatedfpv.radio.y_preset", 64)) { yField.value = "64" })

        val paramY = btnY + 32
        val labelW = 80
        val inputW = 40
        val altStartX = guiLeft + 10
        altitudeField = numericField(altStartX + labelW, paramY, inputW, fieldHeight, Component.translatable("screen.uncomplicatedfpv.radio.alt"), defaultAltitude().toString(), ::isValidInt)
        val controlX = altStartX + labelW + inputW + 5
        addRenderableWidget(MinimalButton(controlX, paramY, 18, fieldHeight, Component.translatable("screen.uncomplicatedfpv.radio.adjust.decrease_large")) { adjustAltitude(-50) })
        addRenderableWidget(MinimalButton(controlX + 20, paramY, 18, fieldHeight, Component.translatable("screen.uncomplicatedfpv.radio.adjust.decrease")) { adjustAltitude(-10) })
        addRenderableWidget(MinimalButton(controlX + 40, paramY, 18, fieldHeight, Component.translatable("screen.uncomplicatedfpv.radio.adjust.increase")) { adjustAltitude(10) })
        addRenderableWidget(MinimalButton(controlX + 60, paramY, 18, fieldHeight, Component.translatable("screen.uncomplicatedfpv.radio.adjust.increase_large")) { adjustAltitude(50) })

        val speedY = paramY + 30
        speedField = numericField(altStartX + labelW, speedY, inputW, fieldHeight, Component.translatable("screen.uncomplicatedfpv.radio.spd"), defaultSpeed().toString(), ::isValidFloat)
        addRenderableWidget(MinimalButton(controlX, speedY, 39, fieldHeight, Component.translatable("screen.uncomplicatedfpv.radio.adjust.decrease")) { adjustSpeed(-5) })
        addRenderableWidget(MinimalButton(controlX + 41, speedY, 39, fieldHeight, Component.translatable("screen.uncomplicatedfpv.radio.adjust.increase")) { adjustSpeed(5) })

        val actionY = speedY + 35
        evasiveButton = MinimalButton(guiLeft + 20, actionY, 200, 18, evasiveButtonText()) { toggleEvasive() }
        addRenderableWidget(evasiveButton)
        addRenderableWidget(
            MinimalButton(
                guiLeft + 20,
                guiTop + GUI_HEIGHT - 30,
                200,
                20,
                Component.translatable("screen.uncomplicatedfpv.radio.launch").withStyle(ChatFormatting.BOLD),
            ) { onLaunch() },
        )
    }

    private fun coordinateField(x: Int, y: Int, labelKey: String, value: Int): EditBox =
        numericField(x, y, 60, 16, Component.translatable(labelKey), value.toString(), ::isValidCoordinate)

    private fun numericField(x: Int, y: Int, w: Int, h: Int, label: Component, value: String, filter: (String) -> Boolean): EditBox =
        EditBox(font, x, y, w, h, label).also {
            it.setMaxLength(10)
            it.value = value
            it.setFilter(filter)
            it.setTextColor(COL_TEXT_VALUE)
            it.setBordered(true)
            addRenderableWidget(it)
        }

    private fun adjustAltitude(delta: Int) {
        val current = altitudeField.value.toIntOrNull() ?: defaultAltitude()
        altitudeField.value = Mth.clamp(current + delta, ServerConfig.SHAHED136_MIN_ALTITUDE!!.get().toInt(), ServerConfig.SHAHED136_MAX_ALTITUDE!!.get().toInt()).toString()
    }

    private fun adjustSpeed(delta: Int) {
        val current = speedField.value.toFloatOrNull() ?: defaultSpeed().toFloat()
        speedField.value = Mth.clamp(current + delta, ServerConfig.SHAHED136_MIN_SPEED_KMH!!.get().toFloat(), ServerConfig.SHAHED136_MAX_SPEED_KMH!!.get().toFloat()).toInt().toString()
    }

    private fun useLookPosition() {
        val hit = minecraft?.player?.pick(500.0, 0.0f, false)
        if (hit?.type == HitResult.Type.BLOCK) {
            val pos = (hit as BlockHitResult).blockPos
            xField.value = pos.x.toString()
            yField.value = pos.y.toString()
            zField.value = pos.z.toString()
        }
    }

    private fun useCurrentPosition() {
        minecraft?.player?.let {
            xField.value = it.x.toInt().toString()
            yField.value = it.y.toInt().toString()
            zField.value = it.z.toInt().toString()
        }
    }

    private fun evasiveButtonText(): Component =
        if (evasiveMode) Component.translatable("screen.uncomplicatedfpv.radio.maneuver_on").withStyle(ChatFormatting.GREEN)
        else Component.translatable("screen.uncomplicatedfpv.radio.maneuver_off").withStyle(ChatFormatting.RED)

    private fun toggleEvasive() {
        evasiveMode = !evasiveMode
        evasiveButton.message = evasiveButtonText()
    }

    private fun onLaunch() {
        val x = parseCoordinate(xField.value)
        val y = parseCoordinate(yField.value)
        val z = parseCoordinate(zField.value)
        if (calculateDistance() > ServerConfig.SHAHED136_MAX_DISTANCE!!.get() || isSpeedInvalid() || isAltitudeInvalid()) return
        val speedKmh = Mth.clamp(parseFloat(speedField.value, 180.0f), ServerConfig.SHAHED136_MIN_SPEED_KMH!!.get().toFloat(), ServerConfig.SHAHED136_MAX_SPEED_KMH!!.get().toFloat())
        val altitude = Mth.clamp(parseFloat(altitudeField.value, 80.0f), ServerConfig.SHAHED136_MIN_ALTITUDE!!.get().toFloat(), ServerConfig.SHAHED136_MAX_ALTITUDE!!.get().toFloat())
        ModNetworking.sendToServer(LaunchShahedPacket(shahedEntityId, x, y, z, speedKmh / 72.0f, altitude, evasiveMode))
        onClose()
    }

    override fun render(graphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
        renderBackground(graphics)
        val guiLeft = (width - GUI_WIDTH) / 2
        val guiTop = (height - GUI_HEIGHT) / 2
        graphics.fill(guiLeft, guiTop, guiLeft + GUI_WIDTH, guiTop + GUI_HEIGHT, COL_BACKGROUND)
        graphics.renderOutline(guiLeft, guiTop, GUI_WIDTH, GUI_HEIGHT, COL_BORDER)
        graphics.fill(guiLeft, guiTop, guiLeft + GUI_WIDTH, guiTop + 24, -15395563)
        graphics.fill(guiLeft, guiTop + 24, guiLeft + GUI_WIDTH, guiTop + 25, COL_BORDER)
        graphics.drawCenteredString(font, Component.translatable("screen.uncomplicatedfpv.radio.header"), width / 2, guiTop + 8, COL_TEXT_HEADER)
        drawLabelCentered(graphics, Component.translatable("screen.uncomplicatedfpv.radio.x"), xField.x + xField.width / 2, xField.y - 10)
        drawLabelCentered(graphics, Component.translatable("screen.uncomplicatedfpv.radio.y"), yField.x + yField.width / 2, yField.y - 10)
        drawLabelCentered(graphics, Component.translatable("screen.uncomplicatedfpv.radio.z"), zField.x + zField.width / 2, zField.y - 10)
        val paramY = guiTop + 50 + 22 + 32
        val speedY = paramY + 30
        graphics.drawString(font, Component.translatable("screen.uncomplicatedfpv.radio.alt"), guiLeft + 10, paramY + 4, COL_TEXT_LABEL, false)
        graphics.drawString(font, Component.translatable("screen.uncomplicatedfpv.radio.spd"), guiLeft + 10, speedY + 4, COL_TEXT_LABEL, false)
        drawStatus(graphics, guiTop + GUI_HEIGHT - 60)
        super.render(graphics, mouseX, mouseY, partialTick)
    }

    private fun drawStatus(graphics: GuiGraphics, y: Int) {
        val distance = calculateDistance()
        val maxDistance = ServerConfig.SHAHED136_MAX_DISTANCE!!.get()
        val text: Component = when {
            distance > maxDistance -> Component.translatable("screen.uncomplicatedfpv.radio.warning.too_far", maxDistance.toInt())
            isSpeedInvalid() -> Component.translatable("screen.uncomplicatedfpv.radio.warning.invalid_speed", ServerConfig.SHAHED136_MIN_SPEED_KMH!!.get().toInt(), ServerConfig.SHAHED136_MAX_SPEED_KMH!!.get().toInt())
            isAltitudeInvalid() -> Component.translatable("screen.uncomplicatedfpv.radio.warning.invalid_alt", ServerConfig.SHAHED136_MIN_ALTITUDE!!.get().toInt(), ServerConfig.SHAHED136_MAX_ALTITUDE!!.get().toInt())
            else -> Component.translatable(
                "screen.uncomplicatedfpv.radio.status",
                Component.translatable("screen.uncomplicatedfpv.radio.dist", String.format(Locale.ROOT, "%.1f", distance)),
                Component.translatable("screen.uncomplicatedfpv.radio.eta", String.format(Locale.ROOT, "%.2f", calculateETA())),
            )
        }
        val color = if (distance > maxDistance || isSpeedInvalid() || isAltitudeInvalid()) -43691 else COL_TEXT_LABEL
        graphics.drawCenteredString(font, text, width / 2, y, color)
    }

    private fun calculateDistance(): Double {
        val dx = parseCoordinate(xField.value) - droneX
        val dy = parseCoordinate(yField.value) - droneY
        val dz = parseCoordinate(zField.value) - droneZ
        return sqrt((dx * dx + dy * dy + dz * dz).toDouble())
    }

    private fun calculateETA(): Double {
        val speedBlocksPerSec = parseFloat(speedField.value, 180.0f) / 72.0f * 20.0f
        return if (speedBlocksPerSec <= 0.0f) 0.0 else calculateDistance() / speedBlocksPerSec
    }

    private fun isSpeedInvalid(): Boolean {
        val value = parseFloat(speedField.value, 0.0f)
        return value < ServerConfig.SHAHED136_MIN_SPEED_KMH!!.get() || value > ServerConfig.SHAHED136_MAX_SPEED_KMH!!.get()
    }

    private fun isAltitudeInvalid(): Boolean {
        val value = parseFloat(altitudeField.value, 0.0f)
        return value < ServerConfig.SHAHED136_MIN_ALTITUDE!!.get() || value > ServerConfig.SHAHED136_MAX_ALTITUDE!!.get()
    }

    private fun parseCoordinate(value: String): Int = if (value.isEmpty() || value == "-") 0 else value.toInt()
    private fun parseFloat(value: String, default: Float): Float = value.toFloatOrNull() ?: default
    private fun isValidCoordinate(text: String): Boolean = text.isEmpty() || text == "-" || text.toIntOrNull() != null
    private fun isValidInt(text: String): Boolean = isValidCoordinate(text)
    private fun isValidFloat(text: String): Boolean = text.isEmpty() || text == "." || text.toFloatOrNull() != null
    private fun defaultAltitude(): Int = Mth.clamp(80.0, ServerConfig.SHAHED136_MIN_ALTITUDE!!.get(), ServerConfig.SHAHED136_MAX_ALTITUDE!!.get()).toInt()
    private fun defaultSpeed(): Int = Mth.clamp(180.0, ServerConfig.SHAHED136_MIN_SPEED_KMH!!.get(), ServerConfig.SHAHED136_MAX_SPEED_KMH!!.get()).toInt()
    private fun drawLabelCentered(graphics: GuiGraphics, text: Component, x: Int, y: Int) = graphics.drawCenteredString(font, text, x, y, COL_TEXT_LABEL)
    override fun isPauseScreen(): Boolean = false

    private inner class MinimalButton(x: Int, y: Int, width: Int, height: Int, message: Component, onPress: OnPress) :
        Button(x, y, width, height, message, onPress, DEFAULT_NARRATION) {
        override fun renderWidget(graphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
            val bgColor = if (active) if (isHoveredOrFocused) COL_ACCENT_HOVER else COL_ACCENT else -14671840
            val textColor = if (active) -2039584 else -11184811
            graphics.fill(x, y, x + width, y + height, bgColor)
            graphics.renderOutline(x, y, width, height, COL_BORDER)
            graphics.drawCenteredString(font, message, x + width / 2, y + (height - 8) / 2, textColor)
        }
    }

    companion object {
        private const val GUI_WIDTH = 240
        private const val GUI_HEIGHT = 250
        private const val COL_BACKGROUND = -183496688
        private const val COL_BORDER = -12566464
        private const val COL_TEXT_HEADER = -1
        private const val COL_TEXT_LABEL = -5592406
        private const val COL_TEXT_VALUE = -11141291
        private const val COL_ACCENT = -13421773
        private const val COL_ACCENT_HOVER = -11513776
    }
}
