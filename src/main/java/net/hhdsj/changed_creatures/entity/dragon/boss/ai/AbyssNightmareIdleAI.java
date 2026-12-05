package net.hhdsj.changed_creatures.entity.dragon.boss.ai;

import net.hhdsj.changed_creatures.entity.dragon.boss.AbyssNightmareIdleAction.IdleAction;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

public final class AbyssNightmareIdleAI {
    private static final int MIN_REST_TICKS = 100;
    private static final int MAX_REST_TICKS = 220;
    private static final int MIN_COOLDOWN_TICKS = 160;
    private static final int MAX_COOLDOWN_TICKS = 300;
    private static final int INTERRUPT_COOLDOWN_TICKS = 40;

    private AbyssNightmareIdleAI() {
    }

    public static State tick(Mob mob, IdleAction action, int actionTicks, int cooldown, boolean allowed) {
        Vec3 movement = mob.getDeltaMovement();
        boolean restingConditions = allowed
                && mob.getTarget() == null
                && mob.onGround()
                && mob.getNavigation().isDone()
                && movement.horizontalDistanceSqr() < 0.0025D
                && Math.abs(movement.y) < 0.05D;

        if (!restingConditions) {
            return new State(IdleAction.NONE, 0,
                    Math.max(cooldown, INTERRUPT_COOLDOWN_TICKS));
        }

        if (action != IdleAction.NONE) {
            if (--actionTicks > 0) {
                return new State(action, actionTicks, cooldown);
            }

            return new State(IdleAction.NONE, 0,
                    MIN_COOLDOWN_TICKS
                            + mob.getRandom().nextInt(MAX_COOLDOWN_TICKS - MIN_COOLDOWN_TICKS + 1));
        }

        if (cooldown > 0) {
            return new State(IdleAction.NONE, 0, cooldown - 1);
        }

        IdleAction nextAction = mob.getRandom().nextBoolean() ? IdleAction.SIT : IdleAction.LIE;
        int duration = MIN_REST_TICKS + mob.getRandom().nextInt(MAX_REST_TICKS - MIN_REST_TICKS + 1);
        return new State(nextAction, duration, 0);
    }

    public record State(IdleAction action, int actionTicks, int cooldown) {
    }
}
