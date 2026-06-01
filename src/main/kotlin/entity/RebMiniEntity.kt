package ru.lavafrai.uncomplicatedfpv.entity

import net.minecraft.world.entity.EntityType
import net.minecraft.world.level.Level
import ru.lavafrai.uncomplicatedfpv.registry.ModItems

class RebMiniEntity(type: EntityType<RebMiniEntity>, level: Level) : BaseRebEntity<RebMiniEntity>(
    type = type,
    level = level,
    itemProvider = { ModItems.REB_MINI.get() },
    enabledTranslationKey = "uncomplicatedfpv.reb_mini.enabled",
    disabledTranslationKey = "uncomplicatedfpv.reb_mini.disabled",
    maxHealthValue = 10.0f,
)
