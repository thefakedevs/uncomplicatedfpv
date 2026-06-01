/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.atsuishio.superbwarfare.entity.vehicle.DroneEntity
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.level.Level
 */
package ru.lavafrai.uncomplicatedfpv.entity;

import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import ru.lavafrai.uncomplicatedfpv.UncomplicatedFpv;
import ru.lavafrai.uncomplicatedfpv.entity.AddonDroneEntity;

public class MavicDroneNoDropEntity
extends AddonDroneEntity {
    private static final Set<String> ALLOWED_ATTACHMENTS = Set.of();

    public MavicDroneNoDropEntity(EntityType<? extends DroneEntity> type, Level level) {
        super(type, level);
    }

    @Override
    public ResourceLocation getModelResource() {
        return UncomplicatedFpv.id("geo/mavic_drone_no_drop.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource() {
        return UncomplicatedFpv.id("textures/entity/mavic_drone.png");
    }

    @Override
    protected Set<String> getAllowedAttachments() {
        return ALLOWED_ATTACHMENTS;
    }

    @Override
    public void baseTick() {
        boolean hadFire = this.fire;
        this.fire = false;
        super.baseTick();
        if (hadFire) {
            this.fire = false;
        }
    }
}

