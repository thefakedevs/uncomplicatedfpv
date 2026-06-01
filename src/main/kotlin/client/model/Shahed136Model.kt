package ru.lavafrai.uncomplicatedfpv.client.model

import net.minecraft.resources.ResourceLocation
import ru.lavafrai.uncomplicatedfpv.UncomplicatedFpv
import ru.lavafrai.uncomplicatedfpv.entity.Shahed136Entity
import software.bernie.geckolib.model.GeoModel

class Shahed136Model : GeoModel<Shahed136Entity>() {
    override fun getModelResource(animatable: Shahed136Entity): ResourceLocation = MODEL
    override fun getTextureResource(animatable: Shahed136Entity): ResourceLocation = TEXTURE
    override fun getAnimationResource(animatable: Shahed136Entity): ResourceLocation = ANIMATION

    companion object {
        private val MODEL = UncomplicatedFpv.id("geo/shahed136.geo.json")
        private val TEXTURE = UncomplicatedFpv.id("textures/entity/shahed136.png")
        private val ANIMATION = UncomplicatedFpv.id("animations/shahed136.animation.json")
    }
}
