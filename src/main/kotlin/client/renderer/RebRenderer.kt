package ru.lavafrai.uncomplicatedfpv.client.renderer

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import net.minecraft.client.renderer.entity.EntityRendererProvider
import ru.lavafrai.uncomplicatedfpv.client.model.RebModel
import ru.lavafrai.uncomplicatedfpv.entity.RebEntity
import software.bernie.geckolib.renderer.GeoEntityRenderer

class RebRenderer(context: EntityRendererProvider.Context) : GeoEntityRenderer<RebEntity>(context, RebModel()) {
    init {
        shadowRadius = 0.5f
    }

    override fun applyRotations(entity: RebEntity, poseStack: PoseStack, ageInTicks: Float, rotationYaw: Float, partialTick: Float) {
        super.applyRotations(entity, poseStack, ageInTicks, rotationYaw, partialTick)
        poseStack.mulPose(Axis.YP.rotationDegrees(-entity.yRot))
    }
}
