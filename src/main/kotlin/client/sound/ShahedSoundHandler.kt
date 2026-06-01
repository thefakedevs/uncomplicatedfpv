package ru.lavafrai.uncomplicatedfpv.client.sound

import net.minecraft.client.Minecraft
import net.minecraft.util.Mth
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.api.distmarker.OnlyIn
import net.minecraftforge.event.TickEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod
import ru.lavafrai.uncomplicatedfpv.UncomplicatedFpv
import ru.lavafrai.uncomplicatedfpv.entity.Shahed136Entity
import ru.lavafrai.uncomplicatedfpv.registry.ModSounds
import java.util.UUID
import kotlin.math.abs

@OnlyIn(Dist.CLIENT)
@Mod.EventBusSubscriber(modid = UncomplicatedFpv.MODID, value = [Dist.CLIENT])
object ShahedSoundHandler {
    private val controllers = mutableMapOf<UUID, Controller>()

    @JvmStatic
    @SubscribeEvent
    fun onClientTick(event: TickEvent.ClientTickEvent) {
        if (event.phase != TickEvent.Phase.END) return

        val mc = Minecraft.getInstance()
        if (mc.level == null || mc.isPaused) {
            controllers.values.forEach(Controller::stopHard)
            controllers.clear()
            return
        }

        val now = mc.level!!.gameTime
        controllers.values.forEach { it.seenThisTick = false }
        for (entity in mc.level!!.entitiesForRendering()) {
            if (entity is Shahed136Entity) {
                controllers.getOrPut(entity.uuid) { Controller() }.updateFromEntity(entity, now)
            }
        }
        controllers.entries.removeIf { it.value.shouldRemove(now) }
    }

    private class Controller {
        var seenThisTick = false
        private var engine: ShahedEngineLoopSoundInstance? = null
        private var dive: ShahedDiveLoopSoundInstance? = null
        private var lastSeenTick = -1L

        private fun ensureEngine(mc: Minecraft) {
            if (engine?.isStopped == false) return
            engine = ShahedEngineLoopSoundInstance(ModSounds.SHAHED136_ENGINE.get()).also(mc.soundManager::play)
        }

        private fun ensureDive(mc: Minecraft) {
            if (dive?.isStopped == false) return
            dive = ShahedDiveLoopSoundInstance(ModSounds.SHAHED136_DIVE.get()).also(mc.soundManager::play)
        }

        fun updateFromEntity(shahed: Shahed136Entity, nowTick: Long) {
            val mc = Minecraft.getInstance()
            if (mc.level == null) return

            seenThisTick = true
            lastSeenTick = nowTick
            if (!shahed.isLaunched()) {
                engine?.requestFadeOut()
                dive?.requestFadeOut()
                return
            }

            val motion = shahed.deltaMovement
            val speed = motion.length()
            val diveFactor = Mth.clamp(-motion.y / 2.0, 0.0, 0.8).toFloat()
            val climbFactor = Mth.clamp(motion.y / 1.8, 0.0, 1.0).toFloat()
            val speedFactor = Mth.clamp(speed / 3.0, 0.0, 1.0).toFloat()
            val turnFactor = Mth.clamp(abs(Mth.wrapDegrees(shahed.yRot - shahed.yRotO)) / 8.0f, 0.0f, 1.0f)
            val engineMix = Mth.clamp(shahed.getCurrentSpeed() / 2.5f, 0.0f, 1.0f)

            ensureEngine(mc)
            engine?.update(shahed.x, shahed.y, shahed.z, engineMix, diveFactor, climbFactor, speedFactor, turnFactor, nowTick)

            if (motion.y < -0.5) {
                ensureDive(mc)
                val diveIntensity = Mth.clamp(-motion.y / 2.0, 0.0, 1.0).toFloat()
                dive?.update(shahed.x, shahed.y, shahed.z, diveIntensity, speedFactor, nowTick)
            } else {
                dive?.requestFadeOut()
            }
        }

        fun shouldRemove(nowTick: Long): Boolean {
            val engineStopped = engine?.isStopped != false
            val diveStopped = dive?.isStopped != false
            if (engineStopped && diveStopped) return true
            if (!seenThisTick && lastSeenTick >= 0L && nowTick - lastSeenTick > HARD_REMOVE_TICKS) {
                stopHard()
                return true
            }
            if (!seenThisTick) {
                stopHard()
                return true
            }
            return false
        }

        fun stopHard() {
            engine?.forceStop()
            engine = null
            dive?.forceStop()
            dive = null
        }

        companion object {
            private const val HARD_REMOVE_TICKS = 200L
        }
    }
}
