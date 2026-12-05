package net.hhdsj.changed_creatures.entity.dragon.boss.ai;

import net.hhdsj.changed_creatures.entity.dragon.boss.AbyssNightmareDragonBeastBossEntity;
import net.hhdsj.changed_creatures.init.ChangedCreatureModItems;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.UUID;

public final class AbyssNightmarePhaseAI {
    private static final UUID ABYSS_SPEED_MODIFIER_ID =
            UUID.fromString("4877140e-5418-4ed1-87bd-33adfc53998e");
    private static final AttributeModifier ABYSS_SPEED_MODIFIER =
            new AttributeModifier(ABYSS_SPEED_MODIFIER_ID, "Abyss Nightmare enrage", 0.3D,
                    AttributeModifier.Operation.MULTIPLY_TOTAL);

    public enum Phase {
        DRAGON_BEAST,
        NIGHTMARE_DESCENT,
        ABYSS_NIGHTMARE
    }

    private AbyssNightmarePhaseAI() {
    }

    public static Phase getPhase(AbyssNightmareDragonBeastBossEntity boss) {
        float healthRatio = boss.getHealth() / boss.getMaxHealth();
        if (healthRatio > 0.66F) return Phase.DRAGON_BEAST;
        if (healthRatio > 0.33F) return Phase.NIGHTMARE_DESCENT;
        return Phase.ABYSS_NIGHTMARE;
    }

    public static boolean shouldAssimilate(LivingEntity target) {
        return target instanceof Player player
                && player.getHealth() / player.getMaxHealth() < 0.5F;
    }

    public static boolean shouldEnrage(AbyssNightmareDragonBeastBossEntity boss) {
        return getPhase(boss) == Phase.ABYSS_NIGHTMARE;
    }

    public static boolean shouldFly(AbyssNightmareDragonBeastBossEntity boss) {
        return getPhase(boss) != Phase.DRAGON_BEAST;
    }

    public static int getDecisionInterval(AbyssNightmareDragonBeastBossEntity boss, int normalInterval) {
        return shouldEnrage(boss) ? Math.max(1, normalInterval / 2) : normalInterval;
    }

    public static void tickPhaseEffects(AbyssNightmareDragonBeastBossEntity boss) {
        AttributeInstance movementSpeed = boss.getAttribute(Attributes.MOVEMENT_SPEED);
        if (movementSpeed != null) {
            if (shouldEnrage(boss)) {
                if (movementSpeed.getModifier(ABYSS_SPEED_MODIFIER_ID) == null) {
                    movementSpeed.addTransientModifier(ABYSS_SPEED_MODIFIER);
                }
            } else if (movementSpeed.getModifier(ABYSS_SPEED_MODIFIER_ID) != null) {
                movementSpeed.removeModifier(ABYSS_SPEED_MODIFIER_ID);
            }
        }

        if (boss.level().isClientSide() || boss.tickCount % 20 != 0
                || getPhase(boss) != Phase.NIGHTMARE_DESCENT) {
            return;
        }

        for (Player player : boss.level().getEntitiesOfClass(
                Player.class, boss.getBoundingBox().inflate(64.0D),
                candidate -> !candidate.isSpectator() && !candidate.isCreative()
                        && !candidate.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD)
                        .is(ChangedCreatureModItems.NIGHTMARE_HORN_HELMET.get())
                        && candidate.distanceToSqr(boss) <= 64.0D * 64.0D)) {
            player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 40, 0, true, false, true));
        }
    }
}
