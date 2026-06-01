package ru.lavafrai.uncomplicatedfpv.registry

import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.MobCategory
import net.minecraftforge.eventbus.api.IEventBus
import net.minecraftforge.registries.DeferredRegister
import net.minecraftforge.registries.ForgeRegistries
import net.minecraftforge.registries.RegistryObject
import ru.lavafrai.uncomplicatedfpv.UncomplicatedFpv
import ru.lavafrai.uncomplicatedfpv.entity.FpvDroneEntity
import ru.lavafrai.uncomplicatedfpv.entity.MavicDroneNoDropEntity
import ru.lavafrai.uncomplicatedfpv.entity.MavicDroneWithDropEntity
import ru.lavafrai.uncomplicatedfpv.entity.RebEntity
import ru.lavafrai.uncomplicatedfpv.entity.RebMiniEntity
import ru.lavafrai.uncomplicatedfpv.entity.Shahed136Entity

object ModEntityTypes {
    @JvmField
    val ENTITY_TYPES: DeferredRegister<EntityType<*>> =
        DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, UncomplicatedFpv.MODID)

    @JvmField
    val DEFAULT_ANIMATION: ResourceLocation = UncomplicatedFpv.id("animations/drone.animation.json")

    @JvmField
    val MAVIC_DRONE_WITH_DROP: RegistryObject<EntityType<MavicDroneWithDropEntity>> =
        ENTITY_TYPES.register("mavic_drone_with_drop") {
            EntityType.Builder.of(::MavicDroneWithDropEntity, MobCategory.MISC)
                .sized(0.8f, 0.35f)
                .setTrackingRange(512)
                .setShouldReceiveVelocityUpdates(true)
                .setUpdateInterval(1)
                .build(UncomplicatedFpv.id("mavic_drone_with_drop").toString())
        }

    @JvmField
    val MAVIC_DRONE_NO_DROP: RegistryObject<EntityType<MavicDroneNoDropEntity>> =
        ENTITY_TYPES.register("mavic_drone_no_drop") {
            EntityType.Builder.of(::MavicDroneNoDropEntity, MobCategory.MISC)
                .sized(0.8f, 0.35f)
                .setTrackingRange(512)
                .setShouldReceiveVelocityUpdates(true)
                .setUpdateInterval(1)
                .build(UncomplicatedFpv.id("mavic_drone_no_drop").toString())
        }

    @JvmField
    val FPV_DRONE: RegistryObject<EntityType<FpvDroneEntity>> =
        ENTITY_TYPES.register("fpv_drone") {
            EntityType.Builder.of(::FpvDroneEntity, MobCategory.MISC)
                .sized(0.65f, 0.32f)
                .setTrackingRange(512)
                .setShouldReceiveVelocityUpdates(true)
                .setUpdateInterval(1)
                .build(UncomplicatedFpv.id("fpv_drone").toString())
        }

    @JvmField
    val REB: RegistryObject<EntityType<RebEntity>> =
        ENTITY_TYPES.register("reb") {
            EntityType.Builder.of(::RebEntity, MobCategory.MISC)
                .sized(1.0f, 2.0f)
                .setTrackingRange(64)
                .setShouldReceiveVelocityUpdates(true)
                .setUpdateInterval(1)
                .build(UncomplicatedFpv.id("reb").toString())
        }

    @JvmField
    val REB_MINI: RegistryObject<EntityType<RebMiniEntity>> =
        ENTITY_TYPES.register("reb_mini") {
            EntityType.Builder.of(::RebMiniEntity, MobCategory.MISC)
                .sized(0.6f, 1.0f)
                .setTrackingRange(64)
                .setShouldReceiveVelocityUpdates(true)
                .setUpdateInterval(1)
                .build(UncomplicatedFpv.id("reb_mini").toString())
        }

    @JvmField
    val SHAHED136: RegistryObject<EntityType<Shahed136Entity>> =
        ENTITY_TYPES.register("shahed136") {
            EntityType.Builder.of(::Shahed136Entity, MobCategory.MISC)
                .sized(3.0f, 0.8f)
                .setTrackingRange(512)
                .setShouldReceiveVelocityUpdates(true)
                .setUpdateInterval(1)
                .build(UncomplicatedFpv.id("shahed136").toString())
        }

    @JvmStatic
    fun register(eventBus: IEventBus) {
        ENTITY_TYPES.register(eventBus)
    }
}
