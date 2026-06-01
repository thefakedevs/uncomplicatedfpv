package ru.lavafrai.uncomplicatedfpv.client.overlay

import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.tools.EntityFindUtil
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraftforge.client.gui.overlay.ForgeGui
import net.minecraftforge.client.gui.overlay.IGuiOverlay
import ru.lavafrai.uncomplicatedfpv.common.entity.AddonDroneEntity

object FpvDroneHudOverlay : IGuiOverlay {
    override fun render(gui: ForgeGui, graphics: GuiGraphics, partialTick: Float, width: Int, height: Int) {
        val minecraft = Minecraft.getInstance()
        val player = minecraft.player ?: return
        val stack = player.mainHandItem
        if (!stack.`is`(ModItems.MONITOR.get())) {
            return
        }

        val tag = stack.orCreateTag
        if (!tag.getBoolean("Linked") || !tag.getBoolean("Using")) {
            return
        }

        val drone = EntityFindUtil.findDrone(player.level(), tag.getString("LinkedDrone")) as? AddonDroneEntity
            ?: return

        val font = minecraft.font
        val centerX = width / 2
        val centerY = height / 2
        val distance = player.distanceTo(drone).toInt()
        val signal = (100 - (distance * 100 / AddonDroneEntity.SIGNAL_LOSS_DISTANCE.toInt())).coerceIn(0, 100)

        graphics.fill(centerX - 10, centerY, centerX + 10, centerY + 1, 0x99FFFFFF.toInt())
        graphics.fill(centerX, centerY - 10, centerX + 1, centerY + 10, 0x99FFFFFF.toInt())
        graphics.drawString(font, "FPV", 12, 12, 0x55FFAA, false)
        graphics.drawString(font, "SIGNAL $signal%", 12, 24, if (signal > 20) 0xFFFFFF else 0xFF5555, false)
        graphics.drawString(font, "${distance}m", width - 12 - font.width("${distance}m"), 12, 0xFFFFFF, false)
    }
}
