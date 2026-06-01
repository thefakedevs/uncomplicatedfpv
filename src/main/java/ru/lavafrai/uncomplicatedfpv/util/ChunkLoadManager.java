/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.world.level.ChunkPos
 */
package ru.lavafrai.uncomplicatedfpv.util;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;

public class ChunkLoadManager {
    private static final Map<ServerLevel, Map<ChunkPos, Integer>> chunkRefCounts = new HashMap<ServerLevel, Map<ChunkPos, Integer>>();
    private static final Map<ServerLevel, Set<ChunkPos>> forcedChunks = new HashMap<ServerLevel, Set<ChunkPos>>();

    public static void forceChunk(ServerLevel level, ChunkPos pos) {
        chunkRefCounts.computeIfAbsent(level, k -> new HashMap());
        forcedChunks.computeIfAbsent(level, k -> new HashSet());
        int count = chunkRefCounts.get(level).getOrDefault(pos, 0);
        chunkRefCounts.get(level).put(pos, count + 1);
        if (count == 0) {
            level.setChunkForced(pos.x, pos.z, true);
            forcedChunks.get(level).add(pos);
        }
    }

    public static void releaseChunk(ServerLevel level, ChunkPos pos) {
        if (!chunkRefCounts.containsKey(level)) {
            return;
        }
        Map<ChunkPos, Integer> dimCounts = chunkRefCounts.get(level);
        if (!dimCounts.containsKey(pos)) {
            return;
        }
        int count = dimCounts.get(pos) - 1;
        if (count <= 0) {
            level.setChunkForced(pos.x, pos.z, false);
            dimCounts.remove(pos);
            forcedChunks.get(level).remove(pos);
        } else {
            dimCounts.put(pos, count);
        }
    }
}

