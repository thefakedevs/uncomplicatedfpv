package ru.lavafrai.uncomplicatedfpv.client

import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.tools.EntityFindUtil
import com.atsuishio.superbwarfare.tools.ItemNBTTool
import net.minecraft.client.CameraType
import net.minecraft.client.Minecraft
import net.minecraft.world.item.Item
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.client.event.InputEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod
import ru.lavafrai.uncomplicatedfpv.UncomplicatedFpv
import ru.lavafrai.uncomplicatedfpv.entity.AddonDroneEntity
import ru.lavafrai.uncomplicatedfpv.network.ModNetworking

@Mod.EventBusSubscriber(modid = UncomplicatedFpv.MODID, value = [Dist.CLIENT], bus = Mod.EventBusSubscriber.Bus.FORGE)
object DroneInputHandler {
    @JvmStatic
    @SubscribeEvent
    fun onMouseButtonPressed(event: InputEvent.MouseButton.Pre) {
        if (event.action != 1 || event.button != 1) {
            return
        }

        val mc = Minecraft.getInstance()
        val player = mc.player ?: return
        if (mc.level == null || mc.gameMode == null) {
            return
        }

        val stack = player.mainHandItem
        if (!stack.`is`(ModItems.MONITOR.get() as Item) || !ItemNBTTool.getBoolean(stack, "Linked", false)) {
            return
        }
        val tag = stack.orCreateTag
        if (!tag.getBoolean("Using")) {
            return
        }
        val droneId = tag.getString("LinkedDrone")
        if (droneId.isEmpty() || droneId == "none") {
            return
        }

        val drone = EntityFindUtil.findDrone(player.level(), droneId) as? AddonDroneEntity ?: return
        if (player.vehicle !== drone) {
            return
        }

        tag.putBoolean("Using", false)
        mc.options.setCameraType(ClientEventHandler.lastCameraType ?: CameraType.FIRST_PERSON)
        ModNetworking.requestExitDroneControl()
        event.isCanceled = true
    }
}
