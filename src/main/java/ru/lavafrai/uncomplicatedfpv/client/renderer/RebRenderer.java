/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.math.Axis
 *  net.minecraft.client.renderer.entity.EntityRendererProvider$Context
 *  net.minecraft.world.entity.Entity
 *  software.bernie.geckolib.model.GeoModel
 *  software.bernie.geckolib.renderer.GeoEntityRenderer
 */
package ru.lavafrai.uncomplicatedfpv.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import ru.lavafrai.uncomplicatedfpv.client.model.RebModel;
import ru.lavafrai.uncomplicatedfpv.entity.RebEntity;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class RebRenderer
extends GeoEntityRenderer<RebEntity> {
    public RebRenderer(EntityRendererProvider.Context context) {
        super(context, (GeoModel)new RebModel());
        this.shadowRadius = 0.5f;
    }

    protected void applyRotations(RebEntity entity, PoseStack poseStack, float ageInTicks, float rotationYaw, float partialTick) {
        super.applyRotations(entity, poseStack, ageInTicks, rotationYaw, partialTick);
        poseStack.mulPose(Axis.YP.rotationDegrees(-entity.getYRot()));
    }
}

