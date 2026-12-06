package net.hhdsj.changed_creatures.mixin.Player;

import net.hhdsj.changed_creatures.client.animation.WingFlightAnimation;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.beast.LatexHuman;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AdvancedHumanoidModel.class)
public abstract class DisguisedLatexHumanModelMixin<T extends ChangedEntity> {
    @Unique
    private float changedcreatures$disguiseFlyAmount;

    @Inject(method = "setupAnim(Lnet/ltxprogrammer/changed/entity/ChangedEntity;FFFFF)V", at = @At("TAIL"),remap = false)
    private void changedcreatures$applyDisguiseFlyPose(T entity, float limbSwing,
                                                        float limbSwingAmount, float ageInTicks,
                                                        float netHeadYaw, float headPitch,
                                                        CallbackInfo ci) {
        if (!(entity instanceof LatexHuman human)) return;
        Player player = human.getUnderlyingPlayer();
        if (player == null) return;

        boolean shouldFlyPose = WingFlightAnimation.isPoweredFlightPose(player);
        float target = shouldFlyPose ? 1.0F : 0.0F;
        this.changedcreatures$disguiseFlyAmount = Mth.lerp(
                0.05F, this.changedcreatures$disguiseFlyAmount, target);

        AdvancedHumanoidModel model_i = (AdvancedHumanoidModel) (Object) this;
        if (model_i instanceof LatexHumanModelAccessor model) {
            WingFlightAnimation.applyHumanoidPose(
                    model.changedCreatures$getHead(), model.changedCreatures$getTorso(),
                    model.changedCreatures$getLeftArm(), model.changedCreatures$getRightArm(),
                    model.changedCreatures$getLeftLeg(), model.changedCreatures$getRightLeg(),
                    model.changedCreatures$getHat(), this.changedcreatures$disguiseFlyAmount,
                    limbSwing, limbSwingAmount, ageInTicks);
        }
        if (model_i instanceof LatexArmorHumanModelAccessor model) {
            WingFlightAnimation.applyHumanoidPose(
                    model.changedCreatures$getHead(), model.changedCreatures$getTorso(),
                    model.changedCreatures$getLeftArm(), model.changedCreatures$getRightArm(),
                    model.changedCreatures$getLeftLeg(), model.changedCreatures$getRightLeg(),
                    model.changedCreatures$getHat(), this.changedcreatures$disguiseFlyAmount,
                    limbSwing, limbSwingAmount, ageInTicks);
        }

    }
}