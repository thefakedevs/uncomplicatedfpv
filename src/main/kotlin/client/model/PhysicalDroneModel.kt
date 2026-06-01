package ru.lavafrai.uncomplicatedfpv.client.model

import net.minecraft.resources.ResourceLocation
import ru.lavafrai.uncomplicatedfpv.common.entity.AddonDroneEntity
import software.bernie.geckolib.model.GeoModel

class PhysicalDroneModel : GeoModel<AddonDroneEntity>() {
    override fun getModelResource(animatable: AddonDroneEntity): ResourceLocation =
        animatable.modelResource()

    override fun getTextureResource(animatable: AddonDroneEntity): ResourceLocation =
        animatable.textureResource()

    override fun getAnimationResource(animatable: AddonDroneEntity): ResourceLocation =
        animatable.animationResource()
}
