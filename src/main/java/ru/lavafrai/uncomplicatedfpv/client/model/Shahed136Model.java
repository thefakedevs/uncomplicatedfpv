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
import ru.lavafrai.uncomplicatedfpv.entity.Shahed136Entity;
import software.bernie.geckolib.model.GeoModel;

public class Shahed136Model
extends GeoModel<Shahed136Entity> {
    private static final ResourceLocation MODEL = UncomplicatedFpv.id("geo/shahed136.geo.json");
    private static final ResourceLocation TEXTURE = UncomplicatedFpv.id("textures/entity/shahed136.png");
    private static final ResourceLocation ANIMATION = UncomplicatedFpv.id("animations/shahed136.animation.json");

    public ResourceLocation getModelResource(Shahed136Entity entity) {
        return MODEL;
    }

    public ResourceLocation getTextureResource(Shahed136Entity entity) {
        return TEXTURE;
    }

    public ResourceLocation getAnimationResource(Shahed136Entity entity) {
        return ANIMATION;
    }
}

