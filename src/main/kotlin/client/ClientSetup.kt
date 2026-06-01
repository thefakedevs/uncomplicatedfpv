package ru.lavafrai.uncomplicatedfpv.client

import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.client.event.EntityRenderersEvent
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent
import net.minecraftforge.client.event.RegisterShadersEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod
import ru.lavafrai.uncomplicatedfpv.UncomplicatedFpv
import ru.lavafrai.uncomplicatedfpv.client.overlay.DroneDigitalNoiseRenderer
import ru.lavafrai.uncomplicatedfpv.client.overlay.DroneHudOverlay
import ru.lavafrai.uncomplicatedfpv.client.overlay.MavicHudOverlay
import ru.lavafrai.uncomplicatedfpv.client.renderer.AddonDroneRenderer
import ru.lavafrai.uncomplicatedfpv.client.renderer.RebMiniRenderer
import ru.lavafrai.uncomplicatedfpv.client.renderer.RebRenderer
import ru.lavafrai.uncomplicatedfpv.client.renderer.Shahed136Renderer
import ru.lavafrai.uncomplicatedfpv.registry.ModEntityTypes

@Mod.EventBusSubscriber(modid = UncomplicatedFpv.MODID, value = [Dist.CLIENT], bus = Mod.EventBusSubscriber.Bus.MOD)
object ClientSetup {
    @JvmStatic
    @SubscribeEvent
    fun registerRenderers(event: EntityRenderersEvent.RegisterRenderers) {
        event.registerEntityRenderer(ModEntityTypes.MAVIC_DRONE_WITH_DROP.get()) { AddonDroneRenderer(it) }
        event.registerEntityRenderer(ModEntityTypes.MAVIC_DRONE_NO_DROP.get()) { AddonDroneRenderer(it) }
        event.registerEntityRenderer(ModEntityTypes.FPV_DRONE.get()) { AddonDroneRenderer(it) }
        event.registerEntityRenderer(ModEntityTypes.REB.get(), ::RebRenderer)
        event.registerEntityRenderer(ModEntityTypes.REB_MINI.get(), ::RebMiniRenderer)
        event.registerEntityRenderer(ModEntityTypes.SHAHED136.get(), ::Shahed136Renderer)
    }

    @JvmStatic
    @SubscribeEvent
    fun registerGuiOverlays(event: RegisterGuiOverlaysEvent) {
        event.registerBelowAll("uncomplicatedfpv_drone_hud", DroneHudOverlay())
        event.registerBelowAll("uncomplicatedfpv_mavic_hud", MavicHudOverlay())
    }

    @JvmStatic
    @SubscribeEvent
    fun registerShaders(event: RegisterShadersEvent) {
        DroneDigitalNoiseRenderer.registerShader(event)
    }
}
