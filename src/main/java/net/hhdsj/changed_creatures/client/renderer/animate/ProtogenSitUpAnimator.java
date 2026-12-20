package net.hhdsj.changed_creatures.client.renderer.animate;

import net.hhdsj.changed_creatures.entity.protogen.LatexCyanProtogenEntity;
import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator.AnimateStage;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.util.EntityUtil;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.WeakHashMap;

public class ProtogenSitUpAnimator<T extends ChangedEntity, M extends AdvancedHumanoidModel<T>>
        extends HumanoidAnimator.Animator<T, M> {

    private static final float SIT_LERP_SPEED = 0.2F;

    private final ModelPart head;
    private final ModelPart torso;
    private final ModelPart leftArm;
    private final ModelPart rightArm;
    private final ModelPart leftLeg;
    private final ModelPart rightLeg;

    private final ModelPart tail;
    private final ModelPart tailPrimary;
    private final ModelPart tailSecondary;
    private final ModelPart tailTertiary;

    /** 全局 Y 轴偏移量，叠加在原有下降基础上（负数下沉，正数上抬） */
    private final float allY;

    private final Map<T, Float> sitAmounts = new WeakHashMap<>();

    public ProtogenSitUpAnimator(ModelPart head, ModelPart torso,
                                 ModelPart leftArm, ModelPart rightArm,
                                 ModelPart leftLeg, ModelPart rightLeg,
                                 ModelPart tail, ModelPart tailPrimary, ModelPart tailSecondary, ModelPart tailTertiary,
                                 float allY) {
        this.head = head;
        this.torso = torso;
        this.leftArm = leftArm;
        this.rightArm = rightArm;
        this.leftLeg = leftLeg;
        this.rightLeg = rightLeg;

        this.tail = tail;
        this.tailPrimary = tailPrimary;
        this.tailSecondary = tailSecondary;
        this.tailTertiary = tailTertiary;

        this.allY = allY;
    }

    @Override
    public AnimateStage preferredStage() {
        return AnimateStage.FINAL;
    }

    @Override
    public void setupAnim(@NotNull T entity,
                          float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {

        // 获取目标坐下状态
        boolean sitting = readSittingFlag(entity);

        // 平滑过渡
        float prev = sitAmounts.getOrDefault(entity, sitting ? 1.0F : 0.0F);
        float sitAmount = Mth.lerp(SIT_LERP_SPEED, prev, sitting ? 1.0F : 0.0F);

        if (sitAmount < 0.001F) sitAmount = 0.0F;
        if (sitAmount > 0.999F) sitAmount = 1.0F;
        sitAmounts.put(entity, sitAmount);

        if (sitAmount <= 0.0F) {
            return;
        }

        // 应用坐下姿态
        // ================= 头部 =================
        float targetHeadXRot = head.getInitialPose().xRot + (float) Math.toRadians(-10.0F) * sitAmount;
        float targetHeadY = head.getInitialPose().y - 4.0F * sitAmount + this.allY;

        head.xRot = Mth.lerp(sitAmount, head.xRot, targetHeadXRot);
        head.y    = Mth.lerp(sitAmount, head.y, targetHeadY);

        // ================= 躯干 =================
        float targetTorsoY = torso.getInitialPose().y - 3.0F * sitAmount + this.allY;
        torso.y = Mth.lerp(sitAmount, torso.y, targetTorsoY);

        // ================= 手臂 =================
        float targetLeftArmY = leftArm.getInitialPose().y - 4.0F * sitAmount + this.allY;
        float targetRightArmY = rightArm.getInitialPose().y - 4.0F * sitAmount + this.allY;
        float targetLeftArmXRot = leftArm.getInitialPose().xRot + (float) Math.toRadians(-10.0F) * sitAmount;
        float targetRightArmXRot = rightArm.getInitialPose().xRot + (float) Math.toRadians(-10.0F) * sitAmount;

        leftArm.y = Mth.lerp(sitAmount, leftArm.y, targetLeftArmY);
        rightArm.y = Mth.lerp(sitAmount, rightArm.y, targetRightArmY);
        leftArm.xRot = Mth.lerp(sitAmount, leftArm.xRot, targetLeftArmXRot);
        rightArm.xRot = Mth.lerp(sitAmount, rightArm.xRot, targetRightArmXRot);

        // ================= 腿部 =================
        float targetLeftLegY = leftLeg.getInitialPose().y - 4.0F * sitAmount + this.allY;
        float targetRightLegY = rightLeg.getInitialPose().y - 4.0F * sitAmount + this.allY;
        float targetLeftLegXRot = leftLeg.getInitialPose().xRot + (float) Math.toRadians(-85.0F) * sitAmount;
        float targetRightLegXRot = rightLeg.getInitialPose().xRot + (float) Math.toRadians(-85.0F) * sitAmount;

        leftLeg.y = Mth.lerp(sitAmount, leftLeg.y, targetLeftLegY);
        rightLeg.y = Mth.lerp(sitAmount, rightLeg.y, targetRightLegY);
        leftLeg.xRot = Mth.lerp(sitAmount, leftLeg.xRot, targetLeftLegXRot);
        rightLeg.xRot = Mth.lerp(sitAmount, rightLeg.xRot, targetRightLegXRot);

        leftLeg.yRot = Mth.lerp(sitAmount, leftLeg.yRot, leftLeg.getInitialPose().yRot);
        rightLeg.yRot = Mth.lerp(sitAmount, rightLeg.yRot, rightLeg.getInitialPose().yRot);
        leftLeg.zRot = Mth.lerp(sitAmount, leftLeg.zRot, leftLeg.getInitialPose().zRot);
        rightLeg.zRot = Mth.lerp(sitAmount, rightLeg.zRot, rightLeg.getInitialPose().zRot);

        float targetTailPrimaryXRot = tailPrimary.getInitialPose().xRot;
        float targetTailSecondaryXRot = tailSecondary.getInitialPose().xRot;
        float targetTailTertiaryXRot = tailTertiary.getInitialPose().xRot;

        tail.xRot = Mth.lerp(sitAmount, tail.xRot, tail.getInitialPose().xRot);
        tailPrimary.xRot = Mth.lerp(sitAmount, tailPrimary.xRot, targetTailPrimaryXRot);
        tailSecondary.xRot = Mth.lerp(sitAmount, tailSecondary.xRot, targetTailSecondaryXRot);
        tailTertiary.xRot = Mth.lerp(sitAmount, tailTertiary.xRot, targetTailTertiaryXRot);
    }

    private boolean readSittingFlag(T entity) {
        if (EntityUtil.maybeGetUnderlying(entity) instanceof Player) {
            return false;
        }

        if (entity instanceof LatexCyanProtogenEntity latexCyanProtogenEntity) {
            return latexCyanProtogenEntity.getSit();
        }
        return false;
    }
}