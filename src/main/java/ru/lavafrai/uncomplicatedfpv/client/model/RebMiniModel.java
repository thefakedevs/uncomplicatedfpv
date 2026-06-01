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
import ru.lavafrai.uncomplicatedfpv.entity.RebMiniEntity;
import software.bernie.geckolib.model.GeoModel;

public class RebMiniModel
extends GeoModel<RebMiniEntity> {
    private static final ResourceLocation MODEL = UncomplicatedFpv.id("geo/reb_mini.geo.json");
    private static final ResourceLocation TEXTURE = UncomplicatedFpv.id("textures/entity/reb_mini.png");
    private static final ResourceLocation ANIMATION = UncomplicatedFpv.id("animations/on_off.animation.json");

    public ResourceLocation getModelResource(RebMiniEntity animatable) {
        return MODEL;
    }

    public ResourceLocation getTextureResource(RebMiniEntity animatable) {
        return TEXTURE;
    }

    public ResourceLocation getAnimationResource(RebMiniEntity animatable) {
        return ANIMATION;
    }
}

