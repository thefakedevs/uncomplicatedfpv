package ru.lavafrai.uncomplicatedfpv.entity

import net.minecraft.world.entity.EntityType
import net.minecraft.world.level.Level
import ru.lavafrai.uncomplicatedfpv.registry.ModItems

class RebEntity(type: EntityType<RebEntity>, level: Level) : BaseRebEntity<RebEntity>(
    type = type,
    level = level,
    itemProvider = { ModItems.REB.get() },
    enabledTranslationKey = "uncomplicatedfpv.reb.enabled",
    disabledTranslationKey = "uncomplicatedfpv.reb.disabled",
    maxHealthValue = 20.0f,
)
