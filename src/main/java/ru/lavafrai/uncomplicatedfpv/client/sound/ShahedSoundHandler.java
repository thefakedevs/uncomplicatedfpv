/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.resources.sounds.SoundInstance
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.phys.Vec3
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.api.distmarker.OnlyIn
 *  net.minecraftforge.event.TickEvent$ClientTickEvent
 *  net.minecraftforge.event.TickEvent$Phase
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 */
package ru.lavafrai.uncomplicatedfpv.client.sound;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.lavafrai.uncomplicatedfpv.client.sound.ShahedDiveLoopSoundInstance;
import ru.lavafrai.uncomplicatedfpv.client.sound.ShahedEngineLoopSoundInstance;
import ru.lavafrai.uncomplicatedfpv.entity.Shahed136Entity;
import ru.lavafrai.uncomplicatedfpv.registry.ModSounds;

@OnlyIn(value=Dist.CLIENT)
@Mod.EventBusSubscriber(modid="uncomplicatedfpv", value={Dist.CLIENT})
public final class ShahedSoundHandler {
    private static final Map<UUID, Controller> CONTROLLERS = new HashMap<UUID, Controller>();

    private ShahedSoundHandler() {
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.level == null || mc.isPaused()) {
            CONTROLLERS.values().forEach(Controller::stopHard);
            CONTROLLERS.clear();
            return;
        }
        long now = mc.level.getGameTime();
        CONTROLLERS.values().forEach(c -> {
            c.seenThisTick = false;
        });
        for (Entity entity : mc.level.entitiesForRendering()) {
            if (!(entity instanceof Shahed136Entity)) continue;
            Shahed136Entity shahed = (Shahed136Entity)entity;
            CONTROLLERS.computeIfAbsent(shahed.getUUID(), id -> new Controller()).updateFromEntity(shahed, now);
        }
        CONTROLLERS.entrySet().removeIf(e -> ((Controller)e.getValue()).shouldRemove(now));
    }

    private static final class Controller {
        private static final long HARD_REMOVE_TICKS = 200L;
        private ShahedEngineLoopSoundInstance engine;
        private ShahedDiveLoopSoundInstance dive;
        private long lastSeenTick = -1L;
        private boolean seenThisTick;

        private Controller() {
        }

        private void ensureEngine(Minecraft mc) {
            if (this.engine != null && !this.engine.isStopped()) {
                return;
            }
            SoundEvent sound = (SoundEvent)ModSounds.SHAHED136_ENGINE.get();
            this.engine = new ShahedEngineLoopSoundInstance(sound);
            mc.getSoundManager().play((SoundInstance)this.engine);
        }

        private void ensureDive(Minecraft mc) {
            if (this.dive != null && !this.dive.isStopped()) {
                return;
            }
            SoundEvent sound = (SoundEvent)ModSounds.SHAHED136_DIVE.get();
            this.dive = new ShahedDiveLoopSoundInstance(sound);
            mc.getSoundManager().play((SoundInstance)this.dive);
        }

        private void updateFromEntity(Shahed136Entity shahed, long nowTick) {
            boolean isDiving;
            Minecraft mc = Minecraft.getInstance();
            if (mc == null || mc.level == null) {
                return;
            }
            this.seenThisTick = true;
            this.lastSeenTick = nowTick;
            if (!shahed.isLaunched()) {
                if (this.engine != null) {
                    this.engine.requestFadeOut();
                }
                if (this.dive != null) {
                    this.dive.requestFadeOut();
                }
                return;
            }
            Vec3 motion = shahed.getDeltaMovement();
            double speed = motion.length();
            float diveFactor = (float)Mth.clamp((double)(-motion.y / 2.0), (double)0.0, (double)0.8);
            float climbFactor = (float)Mth.clamp((double)(motion.y / 1.8), (double)0.0, (double)1.0);
            float speedFactor = (float)Mth.clamp((double)(speed / 3.0), (double)0.0, (double)1.0);
            float turnFactor = (float)Mth.clamp((double)(Math.abs(Mth.wrapDegrees((float)(shahed.getYRot() - shahed.yRotO))) / 8.0f), (double)0.0, (double)1.0);
            float engineMix = Mth.clamp((float)(shahed.getCurrentSpeed() / 2.5f), (float)0.0f, (float)1.0f);
            this.ensureEngine(mc);
            if (this.engine != null) {
                this.engine.update(shahed.getX(), shahed.getY(), shahed.getZ(), engineMix, diveFactor, climbFactor, speedFactor, turnFactor, nowTick);
            }
            boolean bl = isDiving = motion.y < -0.5;
            if (isDiving) {
                this.ensureDive(mc);
                float diveIntensity = (float)Mth.clamp((double)(-motion.y / 2.0), (double)0.0, (double)1.0);
                if (this.dive != null) {
                    this.dive.update(shahed.getX(), shahed.getY(), shahed.getZ(), diveIntensity, speedFactor, nowTick);
                }
            } else if (this.dive != null) {
                this.dive.requestFadeOut();
            }
        }

        private boolean shouldRemove(long nowTick) {
            boolean diveStopped;
            boolean engineStopped = this.engine == null || this.engine.isStopped();
            boolean bl = diveStopped = this.dive == null || this.dive.isStopped();
            if (engineStopped && diveStopped) {
                return true;
            }
            if (!this.seenThisTick && this.lastSeenTick >= 0L && nowTick - this.lastSeenTick > 200L) {
                this.stopHard();
                return true;
            }
            if (!this.seenThisTick) {
                this.stopHard();
                return true;
            }
            return false;
        }

        private void stopHard() {
            if (this.engine != null) {
                this.engine.forceStop();
                this.engine = null;
            }
            if (this.dive != null) {
                this.dive.forceStop();
                this.dive = null;
            }
        }
    }
}

