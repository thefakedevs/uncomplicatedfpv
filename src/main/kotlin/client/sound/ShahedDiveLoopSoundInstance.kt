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
class ShahedDiveLoopSoundInstance(sound: SoundEvent) :
    AbstractTickableSoundInstance(sound, SoundSource.HOSTILE, RandomSource.create()) {
    private var lastUpdateTick = -1L
    private var dying = false
    private var fadeTicks = 0
    private var targetVolume = 0.0f
    private var targetPitch = 0.9f

    init {
        looping = true
        delay = 0
        relative = false
        attenuation = SoundInstance.Attenuation.NONE
        volume = 0.0f
        pitch = 0.9f
    }

    fun update(x: Double, y: Double, z: Double, diveIntensity: Float, speedFactor: Float, gameTick: Long) {
        this.x = x
        this.y = y
        this.z = z
        lastUpdateTick = gameTick
        dying = false
        val dive = Mth.clamp(diveIntensity, 0.0f, 1.6f)
        val speed = Mth.clamp(speedFactor, 0.0f, 1.0f)
        targetVolume = Mth.clamp(2.0f + dive * 2.5f + speed * 0.5f, 0.0f, 8.0f)
        targetPitch = Mth.clamp(0.9f + dive * 0.5f + Mth.clamp(speed * 0.3f, 0.0f, 0.4f), 0.2f, 2.0f)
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
        private const val MAX_FADE_TICKS = 50
        private const val TIMEOUT_TICKS = 15L
        private const val MIN_ATTEN_DISTANCE = 75.0
        private const val MAX_ATTEN_DISTANCE = 350.0
        private const val ATTEN_RANGE = 275.0
    }
}
