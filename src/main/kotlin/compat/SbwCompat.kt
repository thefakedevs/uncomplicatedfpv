package ru.lavafrai.uncomplicatedfpv.compat

import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import java.lang.reflect.Method

object SbwCompat {
    private val monitorDisLinkMethod: Method? by lazy {
        sequenceOf(
            "com.atsuishio.superbwarfare.item.misc.MonitorItem",
            "com.atsuishio.superbwarfare.item.Monitor",
        ).mapNotNull { className ->
            try {
                Class.forName(className).getMethod("disLink", ItemStack::class.java, Player::class.java)
            } catch (_: ReflectiveOperationException) {
                null
            }
        }.firstOrNull()
    }

    fun disLinkMonitor(stack: ItemStack, player: Player) {
        try {
            val method = monitorDisLinkMethod
            if (method != null) {
                method.invoke(null, stack, player)
                return
            }
        } catch (_: ReflectiveOperationException) {
        }

        stack.tag?.apply {
            putBoolean("Linked", false)
            putBoolean("Using", false)
            putString("LinkedDrone", "none")
        }
    }
}
