package net.hhdsj.changed_creatures.event;

import net.hhdsj.changed_creatures.init.ChangedCreatureModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public final class AbyssBeaconEffectHandler {
    private AbyssBeaconEffectHandler() {
    }

    /** 原版信标最大金字塔层数 */
    private static final int MAX_LEVELS = 4;

    public static void applyEffects(ServerLevel level, BlockPos pos, BlockState state) {
        if (!hasAbyssCrystalBase(level, pos, MAX_LEVELS)) {
            return;
        }
        int levels = calculateAbyssBeaconLevel(level, pos);
        if (levels <= 0) {
            levels = 1;
        }

        int radius = levels * 10 + 10;
        double centerX = pos.getX() + 0.5D;
        double centerY = pos.getY() + 0.5D;
        double centerZ = pos.getZ() + 0.5D;
        double radiusSq = (double) radius * radius;

        AABB area = new AABB(pos).inflate(radius, radius, radius);
        for (Player player : level.getEntitiesOfClass(Player.class, area,
                candidate -> candidate.isAlive()
                        && !candidate.isSpectator()
                        && candidate.distanceToSqr(centerX, centerY, centerZ) <= radiusSq)) {
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 220, 0, true, false));
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 220, 0, true, false));
        }
    }

    private static boolean hasAbyssCrystalBase(ServerLevel level, BlockPos beaconPos, int maxLevels) {
        for (int layer = 1; layer <= maxLevels; layer++) {
            int radius = layer;
            for (int x = -radius; x <= radius; x++) {
                for (int z = -radius; z <= radius; z++) {
                    if (level.getBlockState(beaconPos.offset(x, -layer, z))
                            .is(ChangedCreatureModBlocks.ABYSS_CRYSTAL_BLOCK.get())) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static int calculateAbyssBeaconLevel(ServerLevel level, BlockPos beaconPos) {
        for (int layer = 1; layer <= MAX_LEVELS; layer++) {
            int radius = layer;
            for (int x = -radius; x <= radius; x++) {
                for (int z = -radius; z <= radius; z++) {
                    if (!level.getBlockState(beaconPos.offset(x, -layer, z))
                            .is(ChangedCreatureModBlocks.ABYSS_CRYSTAL_BLOCK.get())) {
                        return layer - 1;
                    }
                }
            }
        }
        return MAX_LEVELS;
    }
}