package net.hhdsj.changed_creatures.mixin.Player;

import net.hhdsj.changed_creatures.client.animation.WingFlightAnimation;
import net.hhdsj.changed_creatures.client.appearance.AppearancePreview;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidModel.class)
public abstract class HumanoidModelMixin<T extends LivingEntity> {

    @Final @Shadow
    public ModelPart rightArm;

    @Final @Shadow
    public ModelPart leftArm;
    @Shadow @Final
    public ModelPart rightLeg;

    @Shadow @Final
    public ModelPart leftLeg;

    @Shadow @Final
    public ModelPart body;

    @Shadow @Final
    public ModelPart head;

    @Shadow @Final
    public ModelPart hat;

    @Unique
    private float changedcreatures$flyAmount = 0.0F;

    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void changedcreatures$flyAnim(T entity,
                                          float limbSwing, float limbSwingAmount,
                                          float ageInTicks, float netHeadYaw, float headPitch,
                                          CallbackInfo ci) {

        if (!(entity instanceof Player player)) return;
        if (ProcessTransfur.getPlayerTransfurVariant(player) == null) return;
        AppearancePreview.Settings appearance = AppearancePreview.get((AbstractClientPlayer) player);
        if (!appearance.humanDisguiseEnabled()) return;
        boolean shouldFlyPose = WingFlightAnimation.isPoweredFlightPose(player);

        float target = shouldFlyPose ? 1.0F : 0.0F;
        this.changedcreatures$flyAmount = Mth.lerp(0.15F, this.changedcreatures$flyAmount, target);

        float f = this.changedcreatures$flyAmount;
        WingFlightAnimation.applyHumanoidPose(this.head, this.body, this.leftArm, this.rightArm,
            this.leftLeg, this.rightLeg, this.hat, f, limbSwing, limbSwingAmount, ageInTicks);
    }

    @Unique
    private boolean changed_creatures$isThirdPersonLocalPlayer(T entity) {
        Player localPlayer = Minecraft.getInstance().player;
        if (localPlayer == null) {
            return false;
        }

        if (entity != localPlayer) {
            return false;
        }

        return !Minecraft.getInstance().options.getCameraType().isFirstPerson();
    }
}