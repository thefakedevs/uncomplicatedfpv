package ru.lavafrai.uncomplicatedfpv.registry

import net.minecraft.core.registries.Registries
import net.minecraft.network.chat.Component
import net.minecraft.world.item.CreativeModeTab
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.ItemLike
import net.minecraftforge.eventbus.api.IEventBus
import net.minecraftforge.registries.DeferredRegister
import net.minecraftforge.registries.RegistryObject
import ru.lavafrai.uncomplicatedfpv.UncomplicatedFpv

object ModCreativeTabs {
    @JvmField
    val CREATIVE_TABS: DeferredRegister<CreativeModeTab> =
        DeferredRegister.create(Registries.CREATIVE_MODE_TAB, UncomplicatedFpv.MODID)

    @JvmField
    val UNCOMPLICATED_FPV_DRONES: RegistryObject<CreativeModeTab> = CREATIVE_TABS.register("uncomplicatedfpv") {
        CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.uncomplicatedfpv"))
            .icon { ItemStack(ModItems.MAVIC_DRONE_WITH_DROP.get()) }
            .displayItems { _, output ->
                output.accept(ModItems.MAVIC_DRONE_WITH_DROP.get() as ItemLike)
                output.accept(ModItems.MAVIC_DRONE_NO_DROP.get() as ItemLike)
                output.accept(ModItems.FPV_DRONE.get() as ItemLike)
                output.accept(ModItems.SHAHED136.get() as ItemLike)
                output.accept(ModItems.RADIO.get() as ItemLike)
                output.accept(ModItems.REB.get() as ItemLike)
                output.accept(ModItems.REB_MINI.get() as ItemLike)
            }
            .build()
    }

    @JvmStatic
    fun register(eventBus: IEventBus) {
        CREATIVE_TABS.register(eventBus)
    }
}
