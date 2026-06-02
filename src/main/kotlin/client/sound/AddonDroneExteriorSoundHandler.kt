package ru.lavafrai.uncomplicatedfpv.client.sound

import com.atsuishio.superbwarfare.init.ModItems as SuperbItems
import net.minecraft.client.Minecraft
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.api.distmarker.OnlyIn
import net.minecraftforge.event.TickEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import ru.lavafrai.uncomplicatedfpv.entity.AddonDroneEntity
import java.util.UUID

@OnlyIn(Dist.CLIENT)
object AddonDroneExteriorSoundHandler {
    private val sounds = mutableMapOf<UUID, AddonDroneExteriorSoundInstance>()

    @JvmStatic
    @SubscribeEvent
    fun onClientTick(event: TickEvent.ClientTickEvent) {
        if (event.phase != TickEvent.Phase.END) return

        val mc = Minecraft.getInstance()
        val level = mc.level
        if (level == null || mc.isPaused) {
            sounds.values.forEach(AddonDroneExteriorSoundInstance::forceStop)
            sounds.clear()
            return
        }

        val seen = mutableSetOf<UUID>()
        val now = level.gameTime
        for (entity in level.entitiesForRendering()) {
            val drone = entity as? AddonDroneEntity ?: continue
            if (!shouldPlayFor(mc, drone)) {
                sounds.remove(drone.uuid)?.requestFadeOut()
                continue
            }

            seen += drone.uuid
            val sound = sounds.getOrPut(drone.uuid) {
                AddonDroneExteriorSoundInstance(drone).also(mc.soundManager::play)
            }
            sound.update(now)
        }

        val iterator = sounds.entries.iterator()
        while (iterator.hasNext()) {
            val (droneId, sound) = iterator.next()
            if (droneId !in seen || sound.isStopped) {
                sound.requestFadeOut()
                if (sound.isStopped) {
                    iterator.remove()
                }
            }
        }
    }

    private fun shouldPlayFor(mc: Minecraft, drone: AddonDroneEntity): Boolean {
        if (drone.isRemoved || !drone.isAlive || drone.onGround()) {
            return false
        }
        val player = mc.player ?: return true
        val stack = player.mainHandItem
        if (!stack.`is`(SuperbItems.MONITOR.get())) {
            return true
        }
        val tag = stack.tag ?: return true
        return !tag.getBoolean("Linked") || !tag.getBoolean("Using") || tag.getString("LinkedDrone") != drone.stringUUID
    }
}
