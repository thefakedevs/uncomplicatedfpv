package ru.lavafrai.uncomplicatedfpv.network

import net.minecraft.client.Minecraft
import net.minecraft.sounds.SoundSource
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.api.distmarker.OnlyIn
import ru.lavafrai.uncomplicatedfpv.UncomplicatedFpv
import ru.lavafrai.uncomplicatedfpv.client.sound.ShahedSoundHandler
import ru.lavafrai.uncomplicatedfpv.client.screen.RadioScreen
import java.util.UUID

@OnlyIn(Dist.CLIENT)
object ClientPacketHandler {
    @JvmStatic
    fun handleOpenRadioScreen(
        shahedEntityId: Int,
        targetX: Int,
        targetY: Int,
        targetZ: Int,
        droneX: Int,
        droneY: Int,
        droneZ: Int,
    ) {
        Minecraft.getInstance().execute {
            Minecraft.getInstance().setScreen(
                RadioScreen(shahedEntityId, targetX, targetY, targetZ, droneX, droneY, droneZ)
            )
        }
    }

    @JvmStatic
    fun handleStartShahedSound(shahedId: UUID, entityId: Int, x: Double, y: Double, z: Double) {
        Minecraft.getInstance().execute {
            ShahedSoundHandler.startFor(shahedId, entityId, x, y, z)
        }
    }

    @JvmStatic
    fun handleStopShahedSound(shahedId: UUID) {
        Minecraft.getInstance().execute {
            val mc = Minecraft.getInstance()
            ShahedSoundHandler.stopFor(shahedId)
            mc.soundManager.stop(UncomplicatedFpv.id("shahed136_start"), SoundSource.HOSTILE)
            mc.soundManager.stop(UncomplicatedFpv.id("shahed136_engine_end"), SoundSource.HOSTILE)
            mc.soundManager.stop(UncomplicatedFpv.id("shahed136_flyby"), SoundSource.HOSTILE)
        }
    }
}
