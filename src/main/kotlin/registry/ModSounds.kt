package ru.lavafrai.uncomplicatedfpv.registry

import net.minecraft.sounds.SoundEvent
import net.minecraftforge.eventbus.api.IEventBus
import net.minecraftforge.registries.DeferredRegister
import net.minecraftforge.registries.ForgeRegistries
import net.minecraftforge.registries.RegistryObject
import ru.lavafrai.uncomplicatedfpv.UncomplicatedFpv

object ModSounds {
    @JvmField
    val SOUNDS: DeferredRegister<SoundEvent> = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, UncomplicatedFpv.MODID)

    @JvmField val FPV_DRONE_ENGINE: RegistryObject<SoundEvent> =
        SOUNDS.register("fpv_drone_engine") { SoundEvent.createFixedRangeEvent(UncomplicatedFpv.id("fpv_drone_engine"), 48.0f) }
    @JvmField val FPV_DRONE_ENGINE_INT: RegistryObject<SoundEvent> =
        SOUNDS.register("fpv_drone_engine_int") { SoundEvent.createFixedRangeEvent(UncomplicatedFpv.id("fpv_drone_engine_int"), 8.0f) }
    @JvmField val FPV_SIGNAL_LOST: RegistryObject<SoundEvent> =
        SOUNDS.register("fpv_signal_lost") { SoundEvent.createFixedRangeEvent(UncomplicatedFpv.id("fpv_signal_lost"), 8.0f) }
    @JvmField val FPV_SIGNAL_LOW: RegistryObject<SoundEvent> =
        SOUNDS.register("fpv_signal_low") { SoundEvent.createFixedRangeEvent(UncomplicatedFpv.id("fpv_signal_low"), 8.0f) }
    @JvmField val FPV_SIGNAL_CRITICAL: RegistryObject<SoundEvent> =
        SOUNDS.register("fpv_signal_critical") { SoundEvent.createFixedRangeEvent(UncomplicatedFpv.id("fpv_signal_critical"), 8.0f) }
    @JvmField val MAVIC_SIGNAL_CRITICAL: RegistryObject<SoundEvent> =
        SOUNDS.register("mavic_signal_critical") { SoundEvent.createFixedRangeEvent(UncomplicatedFpv.id("mavic_signal_critical"), 8.0f) }
    @JvmField val REB_PLACEMENT_01: RegistryObject<SoundEvent> =
        SOUNDS.register("reb_placement_01") { SoundEvent.createFixedRangeEvent(UncomplicatedFpv.id("reb_placement_01"), 16.0f) }
    @JvmField val REB_PLACEMENT_02: RegistryObject<SoundEvent> =
        SOUNDS.register("reb_placement_02") { SoundEvent.createFixedRangeEvent(UncomplicatedFpv.id("reb_placement_02"), 16.0f) }
    @JvmField val REB_TOGGLE_ON: RegistryObject<SoundEvent> =
        SOUNDS.register("reb_toggle_on") { SoundEvent.createFixedRangeEvent(UncomplicatedFpv.id("reb_toggle_on"), 16.0f) }
    @JvmField val REB_TOGGLE_OFF: RegistryObject<SoundEvent> =
        SOUNDS.register("reb_toggle_off") { SoundEvent.createFixedRangeEvent(UncomplicatedFpv.id("reb_toggle_off"), 16.0f) }
    @JvmField val SHAHED136_START: RegistryObject<SoundEvent> =
        SOUNDS.register("shahed136_start") { SoundEvent.createFixedRangeEvent(UncomplicatedFpv.id("shahed136_start"), 96.0f) }
    @JvmField val SHAHED136_ENGINE: RegistryObject<SoundEvent> =
        SOUNDS.register("shahed136_engine") { SoundEvent.createVariableRangeEvent(UncomplicatedFpv.id("shahed136_engine")) }
    @JvmField val SHAHED136_DIVE: RegistryObject<SoundEvent> =
        SOUNDS.register("shahed136_dive") { SoundEvent.createVariableRangeEvent(UncomplicatedFpv.id("shahed136_dive")) }
    @JvmField val SHAHED136_ENGINE_END: RegistryObject<SoundEvent> =
        SOUNDS.register("shahed136_engine_end") { SoundEvent.createFixedRangeEvent(UncomplicatedFpv.id("shahed136_engine_end"), 96.0f) }
    @JvmField val SHAHED136_FLYBY: RegistryObject<SoundEvent> =
        SOUNDS.register("shahed136_flyby") { SoundEvent.createVariableRangeEvent(UncomplicatedFpv.id("shahed136_flyby")) }

    @JvmStatic
    fun register(eventBus: IEventBus) {
        SOUNDS.register(eventBus)
    }
}
