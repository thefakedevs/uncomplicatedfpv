/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.atsuishio.superbwarfare.entity.vehicle.DroneEntity
 *  com.atsuishio.superbwarfare.event.ClientEventHandler
 *  com.atsuishio.superbwarfare.init.ModItems
 *  com.atsuishio.superbwarfare.tools.EntityFindUtil
 *  com.atsuishio.superbwarfare.tools.ItemNBTTool
 *  net.minecraft.client.CameraType
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.player.LocalPlayer
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.Level
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.client.event.InputEvent$MouseButton$Pre
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber$Bus
 */
package ru.lavafrai.uncomplicatedfpv.client;

import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.tools.EntityFindUtil;
import com.atsuishio.superbwarfare.tools.ItemNBTTool;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.lavafrai.uncomplicatedfpv.entity.AddonDroneEntity;
import ru.lavafrai.uncomplicatedfpv.network.ModNetworking;

@Mod.EventBusSubscriber(modid="uncomplicatedfpv", value={Dist.CLIENT}, bus=Mod.EventBusSubscriber.Bus.FORGE)
public class DroneInputHandler {
    @SubscribeEvent
    public static void onMouseButtonPressed(InputEvent.MouseButton.Pre event) {
        if (event.getAction() != 1) {
            return;
        }
        if (event.getButton() != 1) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.gameMode == null) {
            return;
        }
        LocalPlayer player = mc.player;
        ItemStack stack = player.getMainHandItem();
        if (!stack.is((Item)ModItems.MONITOR.get())) {
            return;
        }
        if (!ItemNBTTool.getBoolean((ItemStack)stack, (String)"Linked", (boolean)false)) {
            return;
        }
        if (!stack.getOrCreateTag().getBoolean("Using")) {
            return;
        }
        String droneId = stack.getOrCreateTag().getString("LinkedDrone");
        if (droneId == null || droneId.isEmpty() || droneId.equals("none")) {
            return;
        }
        DroneEntity drone = EntityFindUtil.findDrone((Level)player.level(), (String)droneId);
        if (!(drone instanceof AddonDroneEntity)) {
            return;
        }
        if (player.getVehicle() != drone) {
            return;
        }
        stack.getOrCreateTag().putBoolean("Using", false);
        if (ClientEventHandler.lastCameraType != null) {
            mc.options.setCameraType(ClientEventHandler.lastCameraType);
        } else {
            mc.options.setCameraType(CameraType.FIRST_PERSON);
        }
        ModNetworking.requestExitDroneControl();
        event.setCanceled(true);
    }
}

