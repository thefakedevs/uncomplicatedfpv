package ru.lavafrai.uncomplicatedfpv.common.registry

import net.minecraft.world.item.Item
import net.minecraftforge.registries.DeferredRegister
import net.minecraftforge.registries.ForgeRegistries
import net.minecraftforge.registries.RegistryObject
import ru.lavafrai.uncomplicatedfpv.UncomplicatedFpv
import ru.lavafrai.uncomplicatedfpv.common.item.FpvDroneItem

object ModItems {
    val ITEMS: DeferredRegister<Item> = DeferredRegister.create(ForgeRegistries.ITEMS, UncomplicatedFpv.MODID)

    val FPV_DRONE: RegistryObject<Item> = ITEMS.register("fpv_drone") {
        FpvDroneItem(Item.Properties().stacksTo(1))
    }
}
