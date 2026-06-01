/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraftforge.eventbus.api.IEventBus
 *  net.minecraftforge.registries.DeferredRegister
 *  net.minecraftforge.registries.ForgeRegistries
 *  net.minecraftforge.registries.IForgeRegistry
 *  net.minecraftforge.registries.RegistryObject
 */
package ru.lavafrai.uncomplicatedfpv.registry;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.RegistryObject;
import ru.lavafrai.uncomplicatedfpv.UncomplicatedFpv;

public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create((IForgeRegistry)ForgeRegistries.SOUND_EVENTS, (String)"uncomplicatedfpv");
    public static final RegistryObject<SoundEvent> FPV_DRONE_ENGINE = SOUNDS.register("fpv_drone_engine", () -> SoundEvent.createFixedRangeEvent((ResourceLocation)UncomplicatedFpv.id("fpv_drone_engine"), (float)48.0f));
    public static final RegistryObject<SoundEvent> FPV_DRONE_ENGINE_INT = SOUNDS.register("fpv_drone_engine_int", () -> SoundEvent.createFixedRangeEvent((ResourceLocation)UncomplicatedFpv.id("fpv_drone_engine_int"), (float)8.0f));
    public static final RegistryObject<SoundEvent> REB_PLACEMENT_01 = SOUNDS.register("reb_placement_01", () -> SoundEvent.createFixedRangeEvent((ResourceLocation)UncomplicatedFpv.id("reb_placement_01"), (float)16.0f));
    public static final RegistryObject<SoundEvent> REB_PLACEMENT_02 = SOUNDS.register("reb_placement_02", () -> SoundEvent.createFixedRangeEvent((ResourceLocation)UncomplicatedFpv.id("reb_placement_02"), (float)16.0f));
    public static final RegistryObject<SoundEvent> REB_TOGGLE_ON = SOUNDS.register("reb_toggle_on", () -> SoundEvent.createFixedRangeEvent((ResourceLocation)UncomplicatedFpv.id("reb_toggle_on"), (float)16.0f));
    public static final RegistryObject<SoundEvent> REB_TOGGLE_OFF = SOUNDS.register("reb_toggle_off", () -> SoundEvent.createFixedRangeEvent((ResourceLocation)UncomplicatedFpv.id("reb_toggle_off"), (float)16.0f));
    public static final RegistryObject<SoundEvent> SHAHED136_START = SOUNDS.register("shahed136_start", () -> SoundEvent.createFixedRangeEvent((ResourceLocation)UncomplicatedFpv.id("shahed136_start"), (float)96.0f));
    public static final RegistryObject<SoundEvent> SHAHED136_ENGINE = SOUNDS.register("shahed136_engine", () -> SoundEvent.createVariableRangeEvent((ResourceLocation)UncomplicatedFpv.id("shahed136_engine")));
    public static final RegistryObject<SoundEvent> SHAHED136_DIVE = SOUNDS.register("shahed136_dive", () -> SoundEvent.createVariableRangeEvent((ResourceLocation)UncomplicatedFpv.id("shahed136_dive")));
    public static final RegistryObject<SoundEvent> SHAHED136_ENGINE_END = SOUNDS.register("shahed136_engine_end", () -> SoundEvent.createFixedRangeEvent((ResourceLocation)UncomplicatedFpv.id("shahed136_engine_end"), (float)96.0f));
    public static final RegistryObject<SoundEvent> SHAHED136_FLYBY = SOUNDS.register("shahed136_flyby", () -> SoundEvent.createVariableRangeEvent((ResourceLocation)UncomplicatedFpv.id("shahed136_flyby")));

    private ModSounds() {
    }

    public static void register(IEventBus eventBus) {
        SOUNDS.register(eventBus);
    }
}

