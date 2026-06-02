package ru.lavafrai.uncomplicatedfpv.client.sound

import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity
import net.minecraft.client.Minecraft
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance
import net.minecraft.client.resources.sounds.SoundInstance
import net.minecraft.sounds.SoundSource
import net.minecraft.util.Mth
import net.minecraft.util.RandomSource
import net.minecraft.world.phys.Vec3
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.api.distmarker.OnlyIn
import ru.lavafrai.uncomplicatedfpv.entity.AddonDroneEntity
import ru.lavafrai.uncomplicatedfpv.registry.ModSounds
import kotlin.math.abs
import kotlin.math.sqrt

@OnlyIn(Dist.CLIENT)
class AddonDroneExteriorSoundInstance(private val drone: AddonDroneEntity) :
    AbstractTickableSoundInstance(ModSounds.FPV_DRONE_ENGINE.get(), SoundSource.PLAYERS, RandomSource.create()) {
    private var shouldFadeOut = false
    private var fadeTicks = 0
    private var lastUpdateTick = -1L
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

    fun update(gameTick: Long) {
        x = drone.x
        y = drone.y
        z = drone.z
        lastUpdateTick = gameTick
        shouldFadeOut = false

        val power = abs(drone.entityData.get(DroneEntity.POWER))
        val speed = drone.deltaMovement.length().toFloat()
        val flightMix = Mth.clamp(maxOf(power, speed * 0.8f), 0.0f, 1.0f)

        targetVolume = Mth.clamp(0.08f + flightMix * 0.75f, 0.0f, 0.85f)
        targetPitch = Mth.clamp(0.85f + flightMix * 0.45f, 0.75f, 1.45f)
    }

    fun requestFadeOut() {
        shouldFadeOut = true
    }

    fun forceStop() = stop()

    override fun canStartSilent(): Boolean = true

    override fun tick() {
        val mc = Minecraft.getInstance()
        val level = mc.level
        if (level == null || mc.isPaused || drone.isRemoved || !drone.isAlive) {
            stop()
            return
        }

        val now = level.gameTime
        if (lastUpdateTick >= 0L && now - lastUpdateTick > TIMEOUT_TICKS) {
            shouldFadeOut = true
        }

        if (shouldFadeOut) {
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
                else -> (1.0 - (distance - MIN_ATTEN_DISTANCE) / ATTEN_RANGE).toFloat()
            }
        } ?: 1.0f

        val desiredVolume = targetVolume * (fadeTicks.toFloat() / MAX_FADE_TICKS) * distanceFactor
        volume = Mth.lerp(0.25f, volume, desiredVolume)
        pitch = Mth.lerp(0.25f, pitch, targetPitch)

        if (shouldFadeOut && volume <= 5.0E-4f) {
            stop()
        }
    }

    companion object {
        private const val MAX_FADE_TICKS = 12
        private const val TIMEOUT_TICKS = 10L
        private const val MIN_ATTEN_DISTANCE = 3.0
        private const val MAX_ATTEN_DISTANCE = 48.0
        private const val ATTEN_RANGE = MAX_ATTEN_DISTANCE - MIN_ATTEN_DISTANCE
    }
}
