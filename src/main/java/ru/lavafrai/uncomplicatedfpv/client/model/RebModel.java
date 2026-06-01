/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.resources.ResourceLocation
 *  software.bernie.geckolib.model.GeoModel
 */
package ru.lavafrai.uncomplicatedfpv.client.model;

import net.minecraft.resources.ResourceLocation;
import ru.lavafrai.uncomplicatedfpv.UncomplicatedFpv;
import ru.lavafrai.uncomplicatedfpv.entity.RebEntity;
import software.bernie.geckolib.model.GeoModel;

public class RebModel
extends GeoModel<RebEntity> {
    private static final ResourceLocation MODEL = UncomplicatedFpv.id("geo/reb_max.geo.json");
    private static final ResourceLocation TEXTURE = UncomplicatedFpv.id("textures/entity/reb_max.png");
    private static final ResourceLocation ANIMATION = UncomplicatedFpv.id("animations/on_off.animation.json");

    public ResourceLocation getModelResource(RebEntity animatable) {
        return MODEL;
    }

    public ResourceLocation getTextureResource(RebEntity animatable) {
        return TEXTURE;
    }

    public ResourceLocation getAnimationResource(RebEntity animatable) {
        return ANIMATION;
    }
}

