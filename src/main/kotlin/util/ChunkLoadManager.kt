package ru.lavafrai.uncomplicatedfpv.util

import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.ChunkPos

object ChunkLoadManager {
    private val chunkRefCounts = mutableMapOf<ServerLevel, MutableMap<ChunkPos, Int>>()
    private val forcedChunks = mutableMapOf<ServerLevel, MutableSet<ChunkPos>>()

    @JvmStatic
    fun forceChunk(level: ServerLevel, pos: ChunkPos) {
        val counts = chunkRefCounts.getOrPut(level) { mutableMapOf() }
        val chunks = forcedChunks.getOrPut(level) { mutableSetOf() }
        val count = counts.getOrDefault(pos, 0)
        counts[pos] = count + 1
        if (count == 0) {
            level.setChunkForced(pos.x, pos.z, true)
            chunks += pos
        }
    }

    @JvmStatic
    fun releaseChunk(level: ServerLevel, pos: ChunkPos) {
        val counts = chunkRefCounts[level] ?: return
        val count = (counts[pos] ?: return) - 1
        if (count <= 0) {
            level.setChunkForced(pos.x, pos.z, false)
            counts -= pos
            forcedChunks[level]?.remove(pos)
        } else {
            counts[pos] = count
        }
    }
}
