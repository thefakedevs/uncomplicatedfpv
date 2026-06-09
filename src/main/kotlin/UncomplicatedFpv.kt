@file:Suppress("DEPRECATION", "removal")

package ru.lavafrai.uncomplicatedfpv

import com.mojang.logging.LogUtils
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.common.MinecraftForge
import net.minecraftforge.fml.DistExecutor
import net.minecraftforge.fml.common.Mod
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent
import net.minecraft.resources.ResourceLocation
import net.minecraftforge.client.event.InputEvent
import ru.lavafrai.uncomplicatedfpv.client.ClientSetup
import ru.lavafrai.uncomplicatedfpv.client.DroneInputHandler
import ru.lavafrai.uncomplicatedfpv.client.overlay.DroneHudVisibility
import ru.lavafrai.uncomplicatedfpv.client.overlay.RebSignalVisualization
import ru.lavafrai.uncomplicatedfpv.client.sound.AddonDroneExteriorSoundHandler
import ru.lavafrai.uncomplicatedfpv.client.sound.ShahedSoundHandler
import ru.lavafrai.uncomplicatedfpv.network.ModNetworking
import ru.lavafrai.uncomplicatedfpv.registry.ModCreativeTabs
import ru.lavafrai.uncomplicatedfpv.registry.ModEntityTypes
import ru.lavafrai.uncomplicatedfpv.registry.ModItems
import ru.lavafrai.uncomplicatedfpv.registry.ModSounds
import net.minecraftforge.eventbus.api.EventPriority
import software.bernie.geckolib.GeckoLib
import thedarkcolour.kotlinforforge.forge.MOD_BUS
import thedarkcolour.kotlinforforge.forge.MOD_CONTEXT


@Mod(UncomplicatedFpv.MODID)
class UncomplicatedFpv {
    companion object {
        const val MODID = "uncomplicatedfpv"
        @JvmStatic
        val LOGGER = LogUtils.getLogger()
        private lateinit var instance: UncomplicatedFpv

        @JvmStatic
        fun id(path: String): ResourceLocation {
            return ResourceLocation.fromNamespaceAndPath(MODID, path)
        }
    }

    init {
        instance = this
        GeckoLib.initialize()
        MOD_BUS.addListener(this::commonSetup)

        val modEventBus = MOD_CONTEXT.getKEventBus()
        ModItems.register(modEventBus)
        ModEntityTypes.register(modEventBus)
        ModCreativeTabs.register(modEventBus)
        ModSounds.register(modEventBus)
        Config.register()

        DistExecutor.unsafeRunWhenOn(Dist.CLIENT) {
            Runnable {
                MOD_BUS.addListener(ClientSetup::registerRenderers)
                MOD_BUS.addListener(ClientSetup::registerGuiOverlays)
                MOD_BUS.addListener(ClientSetup::registerShaders)
                MinecraftForge.EVENT_BUS.addListener(DroneHudVisibility::onKeyInput)
                MinecraftForge.EVENT_BUS.addListener(DroneHudVisibility::onRenderGuiOverlayPre)
                MinecraftForge.EVENT_BUS.addListener(DroneHudVisibility::onRenderHand)
                MinecraftForge.EVENT_BUS.addListener(DroneHudVisibility::onClientTick)
                MinecraftForge.EVENT_BUS.addListener(RebSignalVisualization::registerCommands)
                MinecraftForge.EVENT_BUS.addListener(RebSignalVisualization::onRenderLevelStage)
                MinecraftForge.EVENT_BUS.addListener(AddonDroneExteriorSoundHandler::onClientTick)
                MinecraftForge.EVENT_BUS.addListener(ShahedSoundHandler::onClientTick)
                MinecraftForge.EVENT_BUS.addListener(
                    EventPriority.HIGHEST,
                    true,
                    InputEvent.MouseButton.Pre::class.java,
                    DroneInputHandler::onMouseButtonPressed,
                )
            }
        }
    }

    fun commonSetup(event: FMLCommonSetupEvent) {
        event.enqueueWork {
            ModNetworking.init()
        }
        LOGGER.info("Uncomplicated fpv mod started.")
    }
}
