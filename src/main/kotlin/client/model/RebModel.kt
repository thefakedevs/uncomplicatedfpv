package ru.lavafrai.uncomplicatedfpv.client.model

import net.minecraft.resources.ResourceLocation
import ru.lavafrai.uncomplicatedfpv.UncomplicatedFpv
import ru.lavafrai.uncomplicatedfpv.entity.RebEntity
import software.bernie.geckolib.model.GeoModel

class RebModel : GeoModel<RebEntity>() {
    override fun getModelResource(animatable: RebEntity): ResourceLocation = MODEL
    override fun getTextureResource(animatable: RebEntity): ResourceLocation = TEXTURE
    override fun getAnimationResource(animatable: RebEntity): ResourceLocation = ANIMATION

    companion object {
        private val MODEL = UncomplicatedFpv.id("geo/reb_max.geo.json")
        private val TEXTURE = UncomplicatedFpv.id("textures/entity/reb_max.png")
        private val ANIMATION = UncomplicatedFpv.id("animations/on_off.animation.json")
    }
}
