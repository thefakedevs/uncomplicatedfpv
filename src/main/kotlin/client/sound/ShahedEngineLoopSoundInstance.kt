package ru.lavafrai.uncomplicatedfpv.client.sound

import net.minecraft.client.Minecraft
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance
import net.minecraft.client.resources.sounds.SoundInstance
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.util.Mth
import net.minecraft.util.RandomSource
import net.minecraft.world.phys.Vec3
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.api.distmarker.OnlyIn
import kotlin.math.sqrt

@OnlyIn(Dist.CLIENT)
class ShahedEngineLoopSoundInstance(sound: SoundEvent) :
    AbstractTickableSoundInstance(sound, SoundSource.AMBIENT, RandomSource.create()) {
    private var lastUpdateTick = -1L
    private var dying = false
    private var fadeTicks = 0
    private var targetVolume = 0.0f
    private var targetPitch = 1.0f

    init {
        looping = true
        delay = 0
        relative = false
        attenuation = SoundInstance.Attenuation.NONE
        volume = 0.0f
        pitch = 1.0f
    }

    fun update(x: Double, y: Double, z: Double, engineMix: Float, diveFactor: Float, climbFactor: Float, speedFactor: Float, turnFactor: Float, gameTick: Long) {
        this.x = x
        this.y = y
        this.z = z
        lastUpdateTick = gameTick
        dying = false
        val mix = Mth.clamp(engineMix, 0.0f, 1.0f)
        val flightVolumeMult = 1.0f + diveFactor * 0.9f + speedFactor * 0.35f + turnFactor * 0.25f
        val flightPitchOffset = diveFactor * 0.8f - climbFactor * 0.2f + turnFactor * 0.4f
        val baseVol = 1.5f + 2.5f * mix
        val basePitch = 0.7f + 0.25f * mix
        targetVolume = Mth.clamp(baseVol * flightVolumeMult, 0.0f, 8.0f)
        targetPitch = Mth.clamp(basePitch + flightPitchOffset + Mth.clamp(speedFactor * 0.3f, 0.0f, 0.5f), 0.2f, 2.0f)
    }

    fun requestFadeOut() {
        dying = true
    }

    fun forceStop() = stop()

    override fun canStartSilent(): Boolean = true

    override fun tick() {
        val mc = Minecraft.getInstance()
        if (mc.level == null || mc.isPaused) {
            stop()
            return
        }
        val now = mc.level!!.gameTime
        if (lastUpdateTick >= 0L && now - lastUpdateTick > TIMEOUT_TICKS) {
            dying = true
        }
        if (dying) {
            if (fadeTicks <= 0) {
                stop()
                return
            }
            fadeTicks--
        } else if (fadeTicks < MAX_FADE_TICKS) {
            fadeTicks++
        }

        val distanceFactor = mc.cameraEntity?.let {
            val distance = sqrt(it.distanceToSqr(Vec3(x, y, z)))
            when {
                distance <= MIN_ATTEN_DISTANCE -> 1.0f
                distance >= MAX_ATTEN_DISTANCE -> 0.0f
                else -> ((MIN_ATTEN_DISTANCE / distance) * (1.0 - (distance - MIN_ATTEN_DISTANCE) / ATTEN_RANGE)).toFloat()
            }
        } ?: 1.0f

        val desiredVolume = targetVolume * (fadeTicks.toFloat() / MAX_FADE_TICKS) * distanceFactor
        volume = Mth.lerp(0.25f, volume, desiredVolume)
        pitch = Mth.lerp(0.25f, pitch, targetPitch)
        if (volume <= 5.0E-4f && dying) {
            stop()
        }
    }

    companion object {
        private const val MAX_FADE_TICKS = 60
        private const val TIMEOUT_TICKS = 20L
        private const val MIN_ATTEN_DISTANCE = 75.0
        private const val MAX_ATTEN_DISTANCE = 350.0
        private const val ATTEN_RANGE = 275.0
    }
}
