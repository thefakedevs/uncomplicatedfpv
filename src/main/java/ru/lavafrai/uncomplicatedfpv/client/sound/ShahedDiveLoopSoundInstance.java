/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.resources.sounds.AbstractTickableSoundInstance
 *  net.minecraft.client.resources.sounds.SoundInstance$Attenuation
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.util.Mth
 *  net.minecraft.util.RandomSource
 *  net.minecraft.world.phys.Vec3
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.api.distmarker.OnlyIn
 */
package ru.lavafrai.uncomplicatedfpv.client.sound;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(value=Dist.CLIENT)
public final class ShahedDiveLoopSoundInstance
extends AbstractTickableSoundInstance {
    private static final int MAX_FADE_TICKS = 50;
    private static final long TIMEOUT_TICKS = 15L;
    private static final double MIN_ATTEN_DISTANCE = 75.0;
    private static final double MAX_ATTEN_DISTANCE = 350.0;
    private static final double ATTEN_RANGE = 275.0;
    private long lastUpdateTick = -1L;
    private boolean dying = false;
    private int fadeTicks = 0;
    private float targetVolume = 0.0f;
    private float targetPitch = 0.9f;

    public ShahedDiveLoopSoundInstance(SoundEvent sound) {
        super(sound, SoundSource.AMBIENT, RandomSource.create());
        this.looping = true;
        this.delay = 0;
        this.relative = false;
        this.attenuation = SoundInstance.Attenuation.NONE;
        this.volume = 0.0f;
        this.pitch = 0.9f;
    }

    public void update(double x, double y, double z, float diveIntensity, float speedFactor, long gameTick) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.lastUpdateTick = gameTick;
        this.dying = false;
        float dive = Mth.clamp((float)diveIntensity, (float)0.0f, (float)1.6f);
        float speed = Mth.clamp((float)speedFactor, (float)0.0f, (float)1.0f);
        this.targetVolume = Mth.clamp((float)(2.0f + dive * 2.5f + speed * 0.5f), (float)0.0f, (float)8.0f);
        float speedPitchMult = Mth.clamp((float)(speed * 0.3f), (float)0.0f, (float)0.4f);
        this.targetPitch = Mth.clamp((float)(0.9f + dive * 0.5f + speedPitchMult), (float)0.2f, (float)2.0f);
    }

    public void requestFadeOut() {
        this.dying = true;
    }

    public void forceStop() {
        this.stop();
    }

    public boolean canStartSilent() {
        return true;
    }

    /*
     * Enabled aggressive block sorting
     */
    public void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.level == null || mc.isPaused()) {
            this.stop();
            return;
        }
        long now = mc.level.getGameTime();
        if (this.lastUpdateTick >= 0L && now - this.lastUpdateTick > 15L) {
            this.dying = true;
        }
        if (this.dying) {
            if (this.fadeTicks <= 0) {
                this.stop();
                return;
            }
            --this.fadeTicks;
        } else if (this.fadeTicks < 50) {
            ++this.fadeTicks;
        }
        float extraDistanceFactor = 1.0f;
        if (mc.getCameraEntity() != null) {
            double distSqr = mc.getCameraEntity().distanceToSqr(new Vec3(this.x, this.y, this.z));
            double distance = Math.sqrt(distSqr);
            if (distance <= 75.0) {
                extraDistanceFactor = 1.0f;
            } else if (distance >= 350.0) {
                extraDistanceFactor = 0.0f;
            } else {
                double normalizedDist = (distance - 75.0) / 275.0;
                double physFactor = 75.0 / distance;
                double cutOffFactor = 1.0 - normalizedDist;
                extraDistanceFactor = (float)(physFactor * cutOffFactor);
            }
        }
        float fadeMul = (float)this.fadeTicks / 50.0f;
        float desiredVol = this.targetVolume * fadeMul * extraDistanceFactor;
        this.volume = Mth.lerp((float)0.25f, (float)this.volume, (float)desiredVol);
        this.pitch = Mth.lerp((float)0.25f, (float)this.pitch, (float)this.targetPitch);
        if (this.volume <= 5.0E-4f && this.dying) {
            this.stop();
        }
    }
}

