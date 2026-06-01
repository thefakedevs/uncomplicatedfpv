/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.EntityType$Builder
 *  net.minecraft.world.entity.MobCategory
 *  net.minecraftforge.eventbus.api.IEventBus
 *  net.minecraftforge.registries.DeferredRegister
 *  net.minecraftforge.registries.ForgeRegistries
 *  net.minecraftforge.registries.IForgeRegistry
 *  net.minecraftforge.registries.RegistryObject
 */
package ru.lavafrai.uncomplicatedfpv.registry;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.RegistryObject;
import ru.lavafrai.uncomplicatedfpv.UncomplicatedFpv;
import ru.lavafrai.uncomplicatedfpv.entity.FpvDroneEntity;
import ru.lavafrai.uncomplicatedfpv.entity.MavicDroneNoDropEntity;
import ru.lavafrai.uncomplicatedfpv.entity.MavicDroneWithDropEntity;
import ru.lavafrai.uncomplicatedfpv.entity.RebEntity;
import ru.lavafrai.uncomplicatedfpv.entity.RebMiniEntity;
import ru.lavafrai.uncomplicatedfpv.entity.Shahed136Entity;

public final class ModEntityTypes {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create((IForgeRegistry)ForgeRegistries.ENTITY_TYPES, (String)"uncomplicatedfpv");
    public static final ResourceLocation DEFAULT_ANIMATION = UncomplicatedFpv.id("animations/drone.animation.json");
    public static final RegistryObject<EntityType<MavicDroneWithDropEntity>> MAVIC_DRONE_WITH_DROP = ENTITY_TYPES.register("mavic_drone_with_drop", () -> EntityType.Builder.of(MavicDroneWithDropEntity::new, (MobCategory)MobCategory.MISC).sized(0.8f, 0.35f).setTrackingRange(512).setShouldReceiveVelocityUpdates(true).setUpdateInterval(1).build(UncomplicatedFpv.id("mavic_drone_with_drop").toString()));
    public static final RegistryObject<EntityType<MavicDroneNoDropEntity>> MAVIC_DRONE_NO_DROP = ENTITY_TYPES.register("mavic_drone_no_drop", () -> EntityType.Builder.of(MavicDroneNoDropEntity::new, (MobCategory)MobCategory.MISC).sized(0.8f, 0.35f).setTrackingRange(512).setShouldReceiveVelocityUpdates(true).setUpdateInterval(1).build(UncomplicatedFpv.id("mavic_drone_no_drop").toString()));
    public static final RegistryObject<EntityType<FpvDroneEntity>> FPV_DRONE = ENTITY_TYPES.register("fpv_drone", () -> EntityType.Builder.of(FpvDroneEntity::new, (MobCategory)MobCategory.MISC).sized(0.65f, 0.32f).setTrackingRange(512).setShouldReceiveVelocityUpdates(true).setUpdateInterval(1).build(UncomplicatedFpv.id("fpv_drone").toString()));
    public static final RegistryObject<EntityType<RebEntity>> REB = ENTITY_TYPES.register("reb", () -> EntityType.Builder.of(RebEntity::new, (MobCategory)MobCategory.MISC).sized(1.0f, 2.0f).setTrackingRange(64).setShouldReceiveVelocityUpdates(true).setUpdateInterval(1).build(UncomplicatedFpv.id("reb").toString()));
    public static final RegistryObject<EntityType<RebMiniEntity>> REB_MINI = ENTITY_TYPES.register("reb_mini", () -> EntityType.Builder.of(RebMiniEntity::new, (MobCategory)MobCategory.MISC).sized(0.6f, 1.0f).setTrackingRange(64).setShouldReceiveVelocityUpdates(true).setUpdateInterval(1).build(UncomplicatedFpv.id("reb_mini").toString()));
    public static final RegistryObject<EntityType<Shahed136Entity>> SHAHED136 = ENTITY_TYPES.register("shahed136", () -> EntityType.Builder.of(Shahed136Entity::new, (MobCategory)MobCategory.MISC).sized(3.0f, 0.8f).setTrackingRange(512).setShouldReceiveVelocityUpdates(true).setUpdateInterval(1).build(UncomplicatedFpv.id("shahed136").toString()));

    private ModEntityTypes() {
    }

    public static void register(IEventBus eventBus) {
        ENTITY_TYPES.register(eventBus);
    }
}

