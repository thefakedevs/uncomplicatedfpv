package ru.lavafrai.uncomplicatedfpv.client.overlay

import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.tools.EntityFindUtil
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.world.item.Item
import net.minecraftforge.client.gui.overlay.ForgeGui
import net.minecraftforge.client.gui.overlay.IGuiOverlay
import ru.lavafrai.uncomplicatedfpv.entity.MavicDroneNoDropEntity
import ru.lavafrai.uncomplicatedfpv.entity.MavicDroneWithDropEntity

class MavicHudOverlay : IGuiOverlay {
    override fun render(gui: ForgeGui, graphics: GuiGraphics, partialTick: Float, screenWidth: Int, screenHeight: Int) {
        val player = Minecraft.getInstance().player ?: return
        val stack = player.mainHandItem
        if (!stack.`is`(ModItems.MONITOR.get() as Item)) return
        val tag = stack.orCreateTag
        if (!tag.getBoolean("Using") || !tag.getBoolean("Linked")) return
        val drone = EntityFindUtil.findDrone(player.level(), tag.getString("LinkedDrone"))
        if (drone !is MavicDroneWithDropEntity && drone !is MavicDroneNoDropEntity) return

        val cx = screenWidth / 2
        val cy = screenHeight / 2
        graphics.fill(cx - 12, cy, cx + 12, cy + 1, 0xAAFFFFFF.toInt())
        graphics.fill(cx, cy - 12, cx + 1, cy + 12, 0xAAFFFFFF.toInt())
        graphics.drawString(Minecraft.getInstance().font, "MAVIC", 8, screenHeight - 18, 0xFFCCCCCC.toInt(), false)
    }
}
