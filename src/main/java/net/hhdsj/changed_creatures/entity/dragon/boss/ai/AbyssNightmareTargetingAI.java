package net.hhdsj.changed_creatures.entity.dragon.boss.ai;

import net.hhdsj.changed_creatures.entity.dragon.boss.AbyssNightmareDragonBeastBossEntity;
import net.hhdsj.changed_creatures.init.ChangedCreatureModTransfurVariants;
import net.ltxprogrammer.changed.init.ChangedTags;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ambient.AmbientCreature;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;

public final class AbyssNightmareTargetingAI {
    private AbyssNightmareTargetingAI() {
    }

    public static boolean canTarget(AbyssNightmareDragonBeastBossEntity boss, LivingEntity target) {
        if (target == boss || !target.isAlive()
                || target instanceof AbyssNightmareDragonBeastBossEntity
                || target instanceof ArmorStand
                || target instanceof Animal
                || target instanceof WaterAnimal
                || target instanceof AmbientCreature) {
            return false;
        }

        if (target instanceof Player player) {
            return boss.isMain() && !player.isCreative() && !player.isSpectator();
        }
        return true;
    }

    public static boolean canSetTarget(AbyssNightmareDragonBeastBossEntity boss, LivingEntity target) {
        if (!canTarget(boss, target)) return false;
        if (!(target instanceof Player player)) return true;

        var variant = ProcessTransfur.getPlayerTransfurVariant(player);
        if (variant == null) return true;

        if (variant.getParent() == ChangedCreatureModTransfurVariants.ABYSS_NIGHT_MARE_DRAGON_BEAST.get()) {
            return false;
        }

        return !variant.getParent().getEntityType().is(ChangedTags.EntityTypes.LATEX)
                || boss.getTarget() == player;
    }

    public static boolean isSameVariant(Player player) {
        var variant = ProcessTransfur.getPlayerTransfurVariant(player);
        return variant != null
                && variant.getParent() == ChangedCreatureModTransfurVariants.ABYSS_NIGHT_MARE_DRAGON_BEAST.get();
    }
}
