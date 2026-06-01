package ru.lavafrai.uncomplicatedfpv.registry

import net.minecraft.world.item.Item
import net.minecraftforge.eventbus.api.IEventBus
import net.minecraftforge.registries.DeferredRegister
import net.minecraftforge.registries.ForgeRegistries
import net.minecraftforge.registries.RegistryObject
import ru.lavafrai.uncomplicatedfpv.UncomplicatedFpv
import ru.lavafrai.uncomplicatedfpv.item.AddonDroneItem
import ru.lavafrai.uncomplicatedfpv.item.RadioItem
import ru.lavafrai.uncomplicatedfpv.item.RebItem
import ru.lavafrai.uncomplicatedfpv.item.RebMiniItem
import ru.lavafrai.uncomplicatedfpv.item.Shahed136Item

object ModItems {
    @JvmField
    val ITEMS: DeferredRegister<Item> = DeferredRegister.create(ForgeRegistries.ITEMS, UncomplicatedFpv.MODID)

    @JvmField
    val MAVIC_DRONE_WITH_DROP: RegistryObject<Item> = ITEMS.register("mavic_drone_with_drop") {
        AddonDroneItem(Item.Properties().stacksTo(1), { AddonDroneItem.fromType(ModEntityTypes.MAVIC_DRONE_WITH_DROP) }, null)
    }

    @JvmField
    val MAVIC_DRONE_NO_DROP: RegistryObject<Item> = ITEMS.register("mavic_drone_no_drop") {
        AddonDroneItem(Item.Properties().stacksTo(1), { AddonDroneItem.fromType(ModEntityTypes.MAVIC_DRONE_NO_DROP) }, null)
    }

    @JvmField
    val FPV_DRONE: RegistryObject<Item> = ITEMS.register("fpv_drone") {
        AddonDroneItem(Item.Properties().stacksTo(1), { AddonDroneItem.fromType(ModEntityTypes.FPV_DRONE) }, null)
    }

    @JvmField
    val REB: RegistryObject<Item> = ITEMS.register("reb") { RebItem(Item.Properties().stacksTo(16)) }

    @JvmField
    val REB_MINI: RegistryObject<Item> = ITEMS.register("reb_mini") { RebMiniItem(Item.Properties().stacksTo(16)) }

    @JvmField
    val SHAHED136: RegistryObject<Item> = ITEMS.register("shahed136") { Shahed136Item(Item.Properties().stacksTo(1)) }

    @JvmField
    val RADIO: RegistryObject<Item> = ITEMS.register("radio") { RadioItem(Item.Properties().stacksTo(1)) }

    @JvmStatic
    fun register(eventBus: IEventBus) {
        ITEMS.register(eventBus)
    }
}
