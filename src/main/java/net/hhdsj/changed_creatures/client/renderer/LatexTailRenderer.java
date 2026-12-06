package net.hhdsj.changed_creatures.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.hhdsj.changed_creatures.client.animation.WingFlightAnimation;
import net.hhdsj.changed_creatures.client.appearance.AppearancePreview;
import net.hhdsj.changed_creatures.client.models.other.TailModel;
import net.hhdsj.changed_creatures.init.ChangedCreatureModModelLayers;
import net.hhdsj.changed_creatures.network.ChangedCreaturesModVariables;
import net.hhdsj.changed_creatures.util.PlayerDataGetHelper;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Pose;

import java.util.Map;
import java.util.WeakHashMap;

public class LatexTailRenderer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private final EntityModelSet modelSet;
    private final Map<AbstractClientPlayer, TailModel> tailModels = new WeakHashMap<>();

    public LatexTailRenderer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> renderer,
                             EntityModelSet modelSet) {
        super(renderer);
        this.modelSet = modelSet;
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                       AbstractClientPlayer player, float limbSwing, float limbSwingAmount,
                       float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        if (player.isInvisible() || !player.isAlive()) return;

        ChangedCreaturesModVariables.PlayerVariables data = PlayerDataGetHelper.get(player);
        AppearancePreview.Settings appearance = AppearancePreview.get(player);
        boolean transformed = ProcessTransfur.getPlayerTransfurVariant(player) != null;
        boolean disguised = transformed && appearance.humanDisguiseEnabled();
        if ((!data.Player_Is_Infection && !disguised) || (transformed && !disguised)) return;
        if (!appearance.tailVisible()) return;

        TailModel tailModel = tailModels.computeIfAbsent(player, ignored ->
                new TailModel(modelSet.bakeLayer(ChangedCreatureModModelLayers.TAIL_LAYER)));

        float swimAmount = player.getSwimAmount(partialTick);
        float fallFlyingTicks = player.getFallFlyingTicks();
        float fallFlyingAmount = Mth.clamp(fallFlyingTicks * fallFlyingTicks / 100.0F, 0.0F, 1.0F);

        tailModel.setupAnim(limbSwing, limbSwingAmount, ageInTicks);
        if (WingFlightAnimation.isPoweredFlightPose(player)) {
            tailModel.setupPoweredFlightAnim(ageInTicks);
        }
        tailModel.applySmoothRotation(partialTick);
        if (player.isCrouching()) tailModel.setupCrouchAnim();
        if (swimAmount > 0.0F) tailModel.setupSwimAnim(swimAmount);
        if (player.isPassenger()) tailModel.setupRideAnim();
        if (fallFlyingAmount > 0.0F) tailModel.setupFallFlyAnim(fallFlyingTicks);
        if (player.getPose() == Pose.SLEEPING) tailModel.setupSleepAnim();

        poseStack.pushPose();
        this.getParentModel().body.translateAndRotate(poseStack);
        if (player.isPassenger()) {
            float bodyYaw = Mth.rotLerp(partialTick, player.yBodyRotO, player.yBodyRot);
            float headYaw = Mth.lerp(partialTick, player.yHeadRotO, player.yHeadRot);
            float headYawRelative = Mth.clamp(headYaw - bodyYaw, -5.0F, 5.0F);
            poseStack.mulPose(Axis.YP.rotationDegrees(-headYawRelative * 0.5F));
        }
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(tailModel.getTexture()));
        tailModel.renderToBuffer(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY,
                appearance.tailRed() / 255.0F,
                appearance.tailGreen() / 255.0F,
                appearance.tailBlue() / 255.0F,
                1.0F);
        poseStack.popPose();
    }
}