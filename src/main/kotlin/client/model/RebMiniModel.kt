package ru.lavafrai.uncomplicatedfpv.client.model

import net.minecraft.resources.ResourceLocation
import ru.lavafrai.uncomplicatedfpv.UncomplicatedFpv
import ru.lavafrai.uncomplicatedfpv.entity.RebMiniEntity
import software.bernie.geckolib.model.GeoModel

class RebMiniModel : GeoModel<RebMiniEntity>() {
    override fun getModelResource(animatable: RebMiniEntity): ResourceLocation = MODEL
    override fun getTextureResource(animatable: RebMiniEntity): ResourceLocation = TEXTURE
    override fun getAnimationResource(animatable: RebMiniEntity): ResourceLocation = ANIMATION

    companion object {
        private val MODEL = UncomplicatedFpv.id("geo/reb_mini.geo.json")
        private val TEXTURE = UncomplicatedFpv.id("textures/entity/reb_mini.png")
        private val ANIMATION = UncomplicatedFpv.id("animations/on_off.animation.json")
    }
}
