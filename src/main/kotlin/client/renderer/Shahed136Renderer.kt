package ru.lavafrai.uncomplicatedfpv.client.renderer

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.util.Mth
import ru.lavafrai.uncomplicatedfpv.client.model.Shahed136Model
import ru.lavafrai.uncomplicatedfpv.entity.Shahed136Entity
import software.bernie.geckolib.renderer.GeoEntityRenderer

class Shahed136Renderer(context: EntityRendererProvider.Context) : GeoEntityRenderer<Shahed136Entity>(context, Shahed136Model()) {
    init {
        shadowRadius = 1.5f
    }

    override fun render(entity: Shahed136Entity, entityYaw: Float, partialTick: Float, poseStack: PoseStack, bufferSource: MultiBufferSource, packedLight: Int) {
        poseStack.pushPose()
        val yaw = Mth.lerp(partialTick, entity.yRotO, entity.yRot)
        val pitch = Mth.lerp(partialTick, entity.xRotO, entity.xRot)
        val roll = entity.getRoll(partialTick)
        poseStack.mulPose(Axis.YP.rotationDegrees(-yaw))
        poseStack.mulPose(Axis.XP.rotationDegrees(pitch))
        poseStack.mulPose(Axis.ZP.rotationDegrees(roll))
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight)
        poseStack.popPose()
    }
}
