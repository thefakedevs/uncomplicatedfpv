package ru.lavafrai.uncomplicatedfpv.client.model

import net.minecraft.resources.ResourceLocation
import ru.lavafrai.uncomplicatedfpv.entity.AddonDroneEntity
import software.bernie.geckolib.model.GeoModel

class AddonDroneModel<T : AddonDroneEntity> : GeoModel<T>() {
    override fun getModelResource(animatable: T): ResourceLocation = animatable.getModelResource()
    override fun getTextureResource(animatable: T): ResourceLocation = animatable.getTextureResource()
    override fun getAnimationResource(animatable: T): ResourceLocation = animatable.getAnimationResource()
}
