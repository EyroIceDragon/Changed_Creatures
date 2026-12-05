package net.hhdsj.changed_creatures.entity.dragon.boss.ai;

import net.hhdsj.changed_creatures.entity.dragon.boss.AbyssNightmareDragonBeastBossEntity;
import net.minecraft.world.entity.LivingEntity;

public final class AbyssNightmareFlightAI {
    private static final double DIVE_MIN_HEIGHT = 5.0D;
    private static final double DIVE_MAX_HEIGHT = 25.0D;

    private AbyssNightmareFlightAI() {
    }

    public static boolean canDiveOn(AbyssNightmareDragonBeastBossEntity boss, LivingEntity target) {
        if (!boss.isFlightModeActive() || boss.isPendingGroundMode()) return false;
        double heightDifference = boss.getY() - target.getY();
        return heightDifference >= DIVE_MIN_HEIGHT && heightDifference <= DIVE_MAX_HEIGHT * 2;
    }

    public static boolean shouldUseFlight(AbyssNightmareDragonBeastBossEntity boss) {
        LivingEntity target = boss.getTarget();
        if (target == null) return false;
        AbyssNightmarePhaseAI.Phase phase = AbyssNightmarePhaseAI.getPhase(boss);
        if (boss.isMain() && phase == AbyssNightmarePhaseAI.Phase.ABYSS_NIGHTMARE) {
            return false;
        }
        if (boss.isMain() && phase == AbyssNightmarePhaseAI.Phase.NIGHTMARE_DESCENT) {
            return !boss.isPhaseTwoResting();
        }

        if (!boss.level().isEmptyBlock(boss.blockPosition().above(3))) {
            return false;
        }

        if (boss.isMain() && phase == AbyssNightmarePhaseAI.Phase.NIGHTMARE_DESCENT) {
            return true;
        }

        if (boss.distanceTo(target) < 6.0D && boss.getY() - target.getY() < 3.0D) {
            return false;
        }

        if (!target.onGround() || target.isFallFlying() || target.isInWater()
                || target.getY() - boss.getY() > 3.0D) {
            return true;
        }

        if (boss.isMain() && AbyssNightmarePhaseAI.shouldFly(boss)) return true;

        double dx = target.getX() - boss.getX();
        double dz = target.getZ() - boss.getZ();
        return dx * dx + dz * dz > 100.0D;
    }
}
