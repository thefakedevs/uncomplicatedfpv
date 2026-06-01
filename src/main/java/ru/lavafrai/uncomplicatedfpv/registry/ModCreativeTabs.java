/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.registries.Registries
 *  net.minecraft.network.chat.Component
 *  net.minecraft.resources.ResourceKey
 *  net.minecraft.world.item.CreativeModeTab
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.ItemLike
 *  net.minecraftforge.eventbus.api.IEventBus
 *  net.minecraftforge.registries.DeferredRegister
 *  net.minecraftforge.registries.RegistryObject
 */
package ru.lavafrai.uncomplicatedfpv.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import ru.lavafrai.uncomplicatedfpv.registry.ModItems;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS = DeferredRegister.create((ResourceKey)Registries.CREATIVE_MODE_TAB, (String)"uncomplicatedfpv");
    public static final RegistryObject<CreativeModeTab> WRB_DRONES = CREATIVE_TABS.register("wrb_drones", () -> CreativeModeTab.builder().title((Component)Component.translatable((String)"itemGroup.uncomplicatedfpv")).icon(() -> new ItemStack((ItemLike)ModItems.MAVIC_DRONE_WITH_DROP.get())).displayItems((parameters, output) -> {
        output.accept((ItemLike)ModItems.MAVIC_DRONE_WITH_DROP.get());
        output.accept((ItemLike)ModItems.MAVIC_DRONE_NO_DROP.get());
        output.accept((ItemLike)ModItems.FPV_DRONE.get());
        output.accept((ItemLike)ModItems.SHAHED136.get());
        output.accept((ItemLike)ModItems.RADIO.get());
        output.accept((ItemLike)ModItems.REB.get());
        output.accept((ItemLike)ModItems.REB_MINI.get());
    }).build());

    private ModCreativeTabs() {
    }

    public static void register(IEventBus eventBus) {
        CREATIVE_TABS.register(eventBus);
    }
}

