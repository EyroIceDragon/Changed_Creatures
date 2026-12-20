package net.hhdsj.changed_creatures.entity.protogen;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

public class SitGoal extends Goal {
    private final  LatexCyanProtogenEntity mob;
    private BlockPos sitPos;

    public SitGoal(LatexCyanProtogenEntity mob) {
        this.mob = mob;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        return mob.getSit();
    }

    @Override
    public boolean canContinueToUse() {
        return mob.getSit();
    }

    @Override
    public void start() {
        sitPos = mob.blockPosition();
        mob.getNavigation().stop();
        mob.setDeltaMovement(Vec3.ZERO);
    }

    @Override
    public void tick() {
        mob.getNavigation().stop();
        mob.setDeltaMovement(Vec3.ZERO);

        if (sitPos != null) {
            mob.moveTo(
                    sitPos.getX() + 0.5,
                    sitPos.getY(),
                    sitPos.getZ() + 0.5,
                    mob.getYRot(),
                    mob.getXRot()
            );
        }
    }

    @Override
    public void stop() {
        sitPos = null;
    }
}
