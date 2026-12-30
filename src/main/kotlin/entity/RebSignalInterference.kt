package ru.lavafrai.uncomplicatedfpv.entity

import com.atsuishio.superbwarfare.tools.EntityFindUtil
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import ru.lavafrai.uncomplicatedfpv.config.ServerConfig
import net.minecraftforge.fml.ModList
import net.minecraftforge.registries.ForgeRegistries
import top.theillusivec4.curios.api.CuriosApi
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

data class RebInterferenceSample(
    val factor: Double,
    val lossDb: Double,
)

object RebSignalInterference {
    private const val FALLOFF_WIDTH_RATIO = 0.8
    private const val MAX_FALLOFF_WIDTH_BLOCKS = 20.0
    private const val WARBORN_RENEWED_MOD_ID = "warbornrenewed"
    private const val CURIOS_MOD_ID = "curios"
    private const val CURIOS_BACK_SLOT = "back"
    private const val WARBORN_REB_BACKPACK_PREFIX = "reb-backpack-"
    private const val WARBORN_REB_ENABLED_TAG = "reb_enabled"

    fun evaluate(entity: Entity): RebInterferenceSample {
        val largeRadius = largeHalfSize()
        val miniRadius = miniHalfSize()
        val backpackRadius = backpackHalfSize()
        val largeMaxLossDb = ServerConfig.REB_SIGNAL_LOSS_DB?.get() ?: 60.0
        val miniMaxLossDb = ServerConfig.REB_MINI_SIGNAL_LOSS_DB?.get() ?: 70.0
        val backpackMaxLossDb = ServerConfig.REB_BACKPACK_SIGNAL_LOSS_DB?.get() ?: 120.0
        var strongestFactor = 0.0
        var strongestLossDb = 0.0

        val loadedEntities = EntityFindUtil.getEntities(entity.level())?.all ?: emptyList()
        for (candidate in loadedEntities) {
            when (candidate) {
                is RebEntity -> if (!candidate.isRemoved && candidate.isEnabled()) {
                    val distance = cubeDistance(entity, candidate)
                    val factor = factorAtDistance(distance, largeRadius)
                    strongestFactor = max(strongestFactor, factor)
                    strongestLossDb = max(strongestLossDb, lossDb(factor, largeMaxLossDb))
                }
                is RebMiniEntity -> if (!candidate.isRemoved && candidate.isEnabled()) {
                    val distance = cubeDistance(entity, candidate)
                    val factor = factorAtDistance(distance, miniRadius)
                    strongestFactor = max(strongestFactor, factor)
                    strongestLossDb = max(strongestLossDb, lossDb(factor, miniMaxLossDb))
                }
            }
        }

        for (player in activeWarbornBackpackPlayersNear(entity, backpackRadius)) {
            val distance = cubeDistance(entity, player)
            val factor = factorAtDistance(distance, backpackRadius)
            strongestFactor = max(strongestFactor, factor)
            strongestLossDb = max(strongestLossDb, lossDb(factor, backpackMaxLossDb))
        }

        return RebInterferenceSample(
            factor = min(1.0, strongestFactor),
            lossDb = strongestLossDb,
        )
    }

    fun factorAtDistance(distance: Double, radius: Double): Double {
        if (radius <= 0.0) {
            return 0.0
        }
        if (distance <= radius) {
            return 1.0
        }
        val normalizedFalloff = ((distance - radius) / falloffWidth(radius)).coerceIn(0.0, 1.0)
        val smooth = normalizedFalloff * normalizedFalloff * (3.0 - 2.0 * normalizedFalloff)
        return 1.0 - smooth
    }

    fun lossDb(factor: Double, maxLossDb: Double): Double =
        factor.coerceIn(0.0, 1.0) * maxLossDb.coerceAtLeast(0.0)

    fun largeHalfSize(): Double =
        ((ServerConfig.REB_CUBE_SIZE?.get() ?: 50.0) * 0.5).coerceAtLeast(0.5)

    fun miniHalfSize(): Double =
        ((ServerConfig.REB_MINI_CUBE_SIZE?.get() ?: 20.0) * 0.5).coerceAtLeast(0.5)

    fun backpackHalfSize(): Double =
        ((ServerConfig.REB_BACKPACK_CUBE_SIZE?.get() ?: 15.0) * 0.5).coerceAtLeast(0.5)

    fun maxInfluenceDistance(radius: Double): Double =
        if (radius <= 0.0) 0.0 else radius + falloffWidth(radius)

    private fun falloffWidth(radius: Double): Double =
        min(radius * FALLOFF_WIDTH_RATIO, MAX_FALLOFF_WIDTH_BLOCKS).coerceAtLeast(1.0)

    fun cubeDistance(
        ax: Double,
        ay: Double,
        az: Double,
        bx: Double,
        by: Double,
        bz: Double,
    ): Double =
        max(max(abs(ax - bx), abs(ay - by)), abs(az - bz))

    private fun cubeDistance(entity: Entity, candidate: Entity): Double =
        cubeDistance(entity.x, entity.y, entity.z, candidate.x, candidate.y, candidate.z)

    private fun activeWarbornBackpackPlayersNear(entity: Entity, backpackRadius: Double): List<Player> {
        if (backpackRadius <= 0.0 || !isWarbornBackpackSupportLoaded()) {
            return emptyList()
        }

        val checkDistance = maxInfluenceDistance(backpackRadius)
        return entity.level().getEntitiesOfClass(
            Player::class.java,
            entity.boundingBox.inflate(checkDistance),
        ) { player ->
            !player.isSpectator && hasActiveWarbornRebBackpack(player)
        }
    }

    fun hasActiveWarbornRebBackpack(player: Player): Boolean {
        if (!isWarbornBackpackSupportLoaded()) {
            return false
        }

        return CuriosApi.getCuriosInventory(player)
            .map { handler ->
                val stacksHandler = handler.getStacksHandler(CURIOS_BACK_SLOT)
                if (stacksHandler.isEmpty) {
                    return@map false
                }

                val stacks = stacksHandler.get().stacks
                for (slot in 0 until stacks.slots) {
                    val stack = stacks.getStackInSlot(slot)
                    if (!stack.isEmpty && isActiveWarbornRebBackpack(stack.item, stack.tag)) {
                        return@map true
                    }
                }
                false
            }
            .orElse(false)
    }

    private fun isWarbornBackpackSupportLoaded(): Boolean =
        ModList.get().isLoaded(WARBORN_RENEWED_MOD_ID) && ModList.get().isLoaded(CURIOS_MOD_ID)

    private fun isActiveWarbornRebBackpack(item: net.minecraft.world.item.Item, tag: net.minecraft.nbt.CompoundTag?): Boolean {
        val id = ForgeRegistries.ITEMS.getKey(item) ?: return false
        if (id.namespace != WARBORN_RENEWED_MOD_ID || !id.path.startsWith(WARBORN_REB_BACKPACK_PREFIX)) {
            return false
        }
        return tag == null || !tag.contains(WARBORN_REB_ENABLED_TAG) || tag.getBoolean(WARBORN_REB_ENABLED_TAG)
    }
}
