package ru.lavafrai.uncomplicatedfpv.common.registry

import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.MobCategory
import net.minecraftforge.registries.DeferredRegister
import net.minecraftforge.registries.ForgeRegistries
import net.minecraftforge.registries.RegistryObject
import ru.lavafrai.uncomplicatedfpv.UncomplicatedFpv
import ru.lavafrai.uncomplicatedfpv.common.entity.FpvDroneEntity

object ModEntities {
    val ENTITIES: DeferredRegister<EntityType<*>> =
        DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, UncomplicatedFpv.MODID)

    val FPV_DRONE: RegistryObject<EntityType<FpvDroneEntity>> = ENTITIES.register("fpv_drone") {
        @Suppress("UNCHECKED_CAST")
        EntityType.Builder.of(
            { type, level -> FpvDroneEntity(type as EntityType<DroneEntity>, level) },
            MobCategory.MISC
        )
            .sized(0.8f, 0.35f)
            .clientTrackingRange(512)
            .updateInterval(1)
            .setShouldReceiveVelocityUpdates(true)
            .build("${UncomplicatedFpv.MODID}:fpv_drone")
    }
}
