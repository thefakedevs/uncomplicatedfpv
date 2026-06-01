package ru.lavafrai.uncomplicatedfpv.item

import net.minecraft.world.InteractionResult
import net.minecraft.world.item.Item
import net.minecraft.world.item.context.UseOnContext
import net.minecraft.world.phys.Vec3
import ru.lavafrai.uncomplicatedfpv.entity.Shahed136Entity
import ru.lavafrai.uncomplicatedfpv.registry.ModEntityTypes

class Shahed136Item(properties: Properties) : Item(properties) {
    override fun useOn(context: UseOnContext): InteractionResult {
        val level = context.level
        if (!level.isClientSide) {
            val pos = context.clickedPos
            val spawnPos = Vec3(pos.x + 0.5, pos.y + 1.0, pos.z + 0.5)
            val shahed = Shahed136Entity(ModEntityTypes.SHAHED136.get(), level).apply {
                setPos(spawnPos.x, spawnPos.y, spawnPos.z)
                context.player?.let {
                    yRot = it.yRot
                    setOwnerUUID(it.uuid)
                }
            }

            level.addFreshEntity(shahed)
            if (context.player?.abilities?.instabuild == false) {
                context.itemInHand.shrink(1)
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide)
    }
}
