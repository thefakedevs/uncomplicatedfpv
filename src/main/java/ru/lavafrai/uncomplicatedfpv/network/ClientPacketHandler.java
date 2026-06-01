/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.api.distmarker.OnlyIn
 */
package ru.lavafrai.uncomplicatedfpv.network;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import ru.lavafrai.uncomplicatedfpv.client.screen.RadioScreen;

@OnlyIn(value=Dist.CLIENT)
public class ClientPacketHandler {
    public static void handleOpenRadioScreen(int shahedEntityId, int targetX, int targetY, int targetZ, int droneX, int droneY, int droneZ) {
        Minecraft.getInstance().execute(() -> Minecraft.getInstance().setScreen((Screen)new RadioScreen(shahedEntityId, targetX, targetY, targetZ, droneX, droneY, droneZ)));
    }
}

