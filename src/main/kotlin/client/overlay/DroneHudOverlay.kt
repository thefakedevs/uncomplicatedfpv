package ru.lavafrai.uncomplicatedfpv.client.overlay

import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.tools.EntityFindUtil
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.world.item.Item
import net.minecraftforge.client.gui.overlay.ForgeGui
import net.minecraftforge.client.gui.overlay.IGuiOverlay
import ru.lavafrai.uncomplicatedfpv.entity.AddonDroneEntity
import ru.lavafrai.uncomplicatedfpv.entity.FpvDroneEntity

class DroneHudOverlay : IGuiOverlay {
    override fun render(gui: ForgeGui, graphics: GuiGraphics, partialTick: Float, screenWidth: Int, screenHeight: Int) {
        val player = Minecraft.getInstance().player ?: return
        val stack = player.mainHandItem
        if (!stack.`is`(ModItems.MONITOR.get() as Item)) return
        val tag = stack.orCreateTag
        if (!tag.getBoolean("Using") || !tag.getBoolean("Linked")) return
        val drone = EntityFindUtil.findDrone(player.level(), tag.getString("LinkedDrone")) as? AddonDroneEntity ?: return

        graphics.fill(0, 0, screenWidth, 2, 0x88FFFFFF.toInt())
        graphics.fill(0, screenHeight - 2, screenWidth, screenHeight, 0x88FFFFFF.toInt())
        graphics.drawString(
            Minecraft.getInstance().font,
            if (drone is FpvDroneEntity) "FPV" else "DRONE",
            8,
            8,
            0xFF66FF66.toInt(),
            false,
        )
    }
}
