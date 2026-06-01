package ru.lavafrai.uncomplicatedfpv.client.renderer

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.entity.EntityRendererProvider
import ru.lavafrai.uncomplicatedfpv.client.model.PhysicalDroneModel
import ru.lavafrai.uncomplicatedfpv.common.entity.AddonDroneEntity
import software.bernie.geckolib.renderer.GeoEntityRenderer

class PhysicalDroneRenderer(
    context: EntityRendererProvider.Context,
) : GeoEntityRenderer<AddonDroneEntity>(context, PhysicalDroneModel()) {
    init {
        shadowRadius = 0.3f
    }

    override fun render(
        entity: AddonDroneEntity,
        entityYaw: Float,
        partialTick: Float,
        poseStack: PoseStack,
        bufferSource: MultiBufferSource,
        packedLight: Int,
    ) {
        poseStack.pushPose()
        poseStack.mulPose(Axis.YP.rotationDegrees(-entity.getYaw(partialTick)))
        poseStack.mulPose(Axis.XP.rotationDegrees(entity.getBodyPitch(partialTick)))
        poseStack.mulPose(Axis.ZP.rotationDegrees(entity.getRoll(partialTick)))
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight)
        poseStack.popPose()
    }
}
