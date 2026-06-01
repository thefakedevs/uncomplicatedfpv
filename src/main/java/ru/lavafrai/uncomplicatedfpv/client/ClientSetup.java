/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.entity.EntityType
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.client.event.EntityRenderersEvent$RegisterRenderers
 *  net.minecraftforge.client.event.RegisterGuiOverlaysEvent
 *  net.minecraftforge.client.gui.overlay.IGuiOverlay
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber$Bus
 */
package ru.lavafrai.uncomplicatedfpv.client;

import net.minecraft.world.entity.EntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.lavafrai.uncomplicatedfpv.client.overlay.DroneHudOverlay;
import ru.lavafrai.uncomplicatedfpv.client.overlay.MavicHudOverlay;
import ru.lavafrai.uncomplicatedfpv.client.renderer.AddonDroneRenderer;
import ru.lavafrai.uncomplicatedfpv.client.renderer.RebMiniRenderer;
import ru.lavafrai.uncomplicatedfpv.client.renderer.RebRenderer;
import ru.lavafrai.uncomplicatedfpv.client.renderer.Shahed136Renderer;
import ru.lavafrai.uncomplicatedfpv.registry.ModEntityTypes;

@Mod.EventBusSubscriber(modid="uncomplicatedfpv", value={Dist.CLIENT}, bus=Mod.EventBusSubscriber.Bus.MOD)
public final class ClientSetup {
    private ClientSetup() {
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer((EntityType)ModEntityTypes.MAVIC_DRONE_WITH_DROP.get(), context -> new AddonDroneRenderer(context));
        event.registerEntityRenderer((EntityType)ModEntityTypes.MAVIC_DRONE_NO_DROP.get(), context -> new AddonDroneRenderer(context));
        event.registerEntityRenderer((EntityType)ModEntityTypes.FPV_DRONE.get(), context -> new AddonDroneRenderer(context));
        event.registerEntityRenderer((EntityType)ModEntityTypes.REB.get(), RebRenderer::new);
        event.registerEntityRenderer((EntityType)ModEntityTypes.REB_MINI.get(), RebMiniRenderer::new);
        event.registerEntityRenderer((EntityType)ModEntityTypes.SHAHED136.get(), Shahed136Renderer::new);
    }

    @SubscribeEvent
    public static void registerGuiOverlays(RegisterGuiOverlaysEvent event) {
        event.registerBelowAll("uncomplicatedfpv_drone_hud", (IGuiOverlay)new DroneHudOverlay());
        event.registerAboveAll("uncomplicatedfpv_mavic_hud", (IGuiOverlay)new MavicHudOverlay());
    }
}

