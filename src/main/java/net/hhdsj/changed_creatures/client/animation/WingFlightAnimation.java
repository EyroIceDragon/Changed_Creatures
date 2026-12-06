package net.hhdsj.changed_creatures.client.animation;

import net.hhdsj.changed_creatures.util.PlayerDataGetHelper;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.player.Player;
import net.minecraft.util.Mth;

public final class WingFlightAnimation {
    private static final float FLAP_SPEED = 0.2F;
    private static final float VERTICAL_BOB = 0.035F;

    private WingFlightAnimation() {
    }

    public static boolean isPoweredFlightPose(Player player) {
        return PlayerDataGetHelper.IsPlayerFlying(player)
                && !player.isFallFlying()
                && !player.isCrouching()
                && !player.isSwimming()
                && !player.isPassenger();
    }

            public static void applyHumanoidPose(ModelPart head, ModelPart body,
                             ModelPart leftArm, ModelPart rightArm,
                             ModelPart leftLeg, ModelPart rightLeg, ModelPart hat,
                             float amount, float limbSwing, float limbSwingAmount,
                             float ageInTicks) {
            if (amount < 0.001F) return;

            float offset = 0.5F;
            float flapAmount = Mth.cos(ageInTicks * FLAP_SPEED);
            flapAmount = Mth.map(flapAmount * flapAmount, 0.0F, 1.0F, -0.5F, 0.5F);
            head.y = Mth.lerp(amount, head.y, flapAmount - offset);
            body.y = Mth.lerp(amount, body.y, flapAmount - offset);

            leftArm.y = Mth.lerp(amount, leftArm.y, flapAmount + offset);
            leftArm.z += amount;
            rightArm.y = Mth.lerp(amount, rightArm.y, flapAmount + offset);
            rightArm.z += amount;

            body.xRot = Mth.lerp(amount, body.xRot, (float) Math.PI / 4.0F);
            leftArm.xRot += Mth.lerp(amount, 0.0F, (float) Math.PI / 6.0F);
            rightArm.xRot += Mth.lerp(amount, 0.0F, (float) Math.PI / 6.0F);

            leftLeg.y += Mth.lerp(amount, 0.0F, flapAmount - offset - 2.5F);
            rightLeg.y += Mth.lerp(amount, 0.0F, flapAmount - offset - 2.5F);
            leftLeg.z += 7.2F * amount;
            rightLeg.z += 7.2F * amount;

            leftLeg.xRot = Mth.lerp(amount, leftLeg.xRot,
                0.3617994F + Mth.cos(limbSwing * 0.3331F + (float) Math.PI)
                    * 0.35F * limbSwingAmount);
            rightLeg.xRot = Mth.lerp(amount, rightLeg.xRot,
                0.3617994F + Mth.cos(limbSwing * 0.3331F) * 0.35F * limbSwingAmount);
            hat.copyFrom(head);
            }

    public static float getFlapAmount(float ageInTicks) {
        float flap = Mth.sin(ageInTicks * FLAP_SPEED);
        return flap * flap;
    }

    public static float getWingYaw(float ageInTicks) {
        return Mth.map(getFlapAmount(ageInTicks), 0.0F, 1.0F, -0.5606584F, 0.4F)
                - 0.08726646F;
    }

    public static float getVerticalOffset(float ageInTicks) {
        return (getFlapAmount(ageInTicks) - 0.5F) * VERTICAL_BOB;
    }
}