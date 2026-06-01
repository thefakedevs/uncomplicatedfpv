/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.resources.ResourceLocation
 *  software.bernie.geckolib.model.GeoModel
 */
package ru.lavafrai.uncomplicatedfpv.client.model;

import net.minecraft.resources.ResourceLocation;
import ru.lavafrai.uncomplicatedfpv.entity.AddonDroneEntity;
import software.bernie.geckolib.model.GeoModel;

public class AddonDroneModel<T extends AddonDroneEntity>
extends GeoModel<T> {
    public ResourceLocation getModelResource(T animatable) {
        return ((AddonDroneEntity)(animatable)).getModelResource();
    }

    public ResourceLocation getTextureResource(T animatable) {
        return ((AddonDroneEntity)(animatable)).getTextureResource();
    }

    public ResourceLocation getAnimationResource(T animatable) {
        return ((AddonDroneEntity)(animatable)).getAnimationResource();
    }
}

