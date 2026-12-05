package net.hhdsj.changed_creatures.entity.dragon.boss.ai;

import net.hhdsj.changed_creatures.entity.dragon.boss.AbyssNightmareDragonBeastBossEntity;
import net.ltxprogrammer.changed.util.CameraUtil;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public final class AbyssNightmareAssimilationAI {
    private AbyssNightmareAssimilationAI() {
    }

    public static void applyPressure(AbyssNightmareDragonBeastBossEntity boss, LivingEntity target, double distance) {
        if (!(target instanceof Player player)) return;

        if (boss.tickCount % 20 == 0) {
            boss.applyAssimilationEffects(player);
        }
        if (distance <= 20.0D) {
            CameraUtil.tugEntityLookDirection(player, boss, 0.15D);
        }
    }
}
