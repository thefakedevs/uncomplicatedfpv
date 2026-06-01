package ru.lavafrai.uncomplicatedfpv

import net.minecraftforge.common.ForgeConfigSpec
import net.minecraftforge.fml.ModLoadingContext
import net.minecraftforge.fml.common.Mod
import net.minecraftforge.fml.config.IConfigSpec
import net.minecraftforge.fml.config.ModConfig
import ru.lavafrai.uncomplicatedfpv.config.ServerConfig

@Mod.EventBusSubscriber(modid = UncomplicatedFpv.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
object Config {
    private val commonBuilder = ForgeConfigSpec.Builder()

    @JvmField
    val COMMON_SPEC: ForgeConfigSpec = commonBuilder.also(ServerConfig::init).build()

    @JvmStatic
    fun register() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, COMMON_SPEC as IConfigSpec<*>)
    }
}
