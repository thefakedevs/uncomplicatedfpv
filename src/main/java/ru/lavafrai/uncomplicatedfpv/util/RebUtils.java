/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.atsuishio.superbwarfare.tools.EntityFindUtil
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.entity.LevelEntityGetter
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.api.distmarker.OnlyIn
 */
package ru.lavafrai.uncomplicatedfpv.util;

import com.atsuishio.superbwarfare.tools.EntityFindUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.entity.LevelEntityGetter;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import ru.lavafrai.uncomplicatedfpv.config.ServerConfig;
import ru.lavafrai.uncomplicatedfpv.entity.RebEntity;
import ru.lavafrai.uncomplicatedfpv.entity.RebMiniEntity;

@OnlyIn(value=Dist.CLIENT)
public final class RebUtils {
    private RebUtils() {
    }

    public static double getRebFactor(Entity entity) {
        Level level = entity.level();
        if (level == null) {
            return 0.0;
        }
        double rebRadius = (Double)ServerConfig.REB_RADIUS.get();
        double rebMiniRadius = (Double)ServerConfig.REB_MINI_RADIUS.get();
        double maxFactor = 0.0;
        LevelEntityGetter entities = EntityFindUtil.getEntities((Level)level);
        for (Entity e : (Iterable<Entity>)entities.getAll()) {
            RebMiniEntity rebMini;
            double factor;
            double distance;
            RebEntity reb;
            if (e instanceof RebEntity && !(reb = (RebEntity)e).isRemoved() && reb.isEnabled() && (distance = Math.sqrt(entity.distanceToSqr((Entity)reb))) <= rebRadius) {
                factor = RebUtils.calculateFactor(distance, rebRadius);
                maxFactor = Math.max(maxFactor, factor);
            }
            if (!(e instanceof RebMiniEntity) || (rebMini = (RebMiniEntity)e).isRemoved() || !rebMini.isEnabled() || !((distance = Math.sqrt(entity.distanceToSqr((Entity)rebMini))) <= rebMiniRadius)) continue;
            factor = RebUtils.calculateFactor(distance, rebMiniRadius);
            maxFactor = Math.max(maxFactor, factor);
        }
        return Math.min(1.0, maxFactor);
    }

    private static double calculateFactor(double distance, double radius) {
        double normalized = distance / radius;
        double factor = 1.0 - normalized;
        return factor * factor;
    }

    public static boolean isInRebZone(Entity entity) {
        return RebUtils.getRebFactor(entity) > 0.0;
    }

    public static boolean isFullyJammed(Entity entity) {
        return RebUtils.getRebFactor(entity) >= 0.9;
    }
}

