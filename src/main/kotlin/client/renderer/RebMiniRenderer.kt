package ru.lavafrai.uncomplicatedfpv.client.renderer

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import net.minecraft.client.renderer.entity.EntityRendererProvider
import ru.lavafrai.uncomplicatedfpv.client.model.RebMiniModel
import ru.lavafrai.uncomplicatedfpv.entity.RebMiniEntity
import software.bernie.geckolib.renderer.GeoEntityRenderer

class RebMiniRenderer(context: EntityRendererProvider.Context) : GeoEntityRenderer<RebMiniEntity>(context, RebMiniModel()) {
    init {
        shadowRadius = 0.3f
    }

    override fun applyRotations(entity: RebMiniEntity, poseStack: PoseStack, ageInTicks: Float, rotationYaw: Float, partialTick: Float) {
        super.applyRotations(entity, poseStack, ageInTicks, rotationYaw, partialTick)
        poseStack.mulPose(Axis.YP.rotationDegrees(-entity.yRot))
    }
}
