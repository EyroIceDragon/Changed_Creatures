package net.hhdsj.changed_creatures.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.hhdsj.changed_creatures.ChangedCreature;
import net.hhdsj.changed_creatures.client.appearance.AppearancePreview;
import net.hhdsj.changed_creatures.client.models.other.ModelLatexWing;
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
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.util.NonNullLazy;

public class LatexWindRenderer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {

    private static final ResourceLocation[] WINGS_TEXTURES = {
        ChangedCreature.CCRL("textures/entities/latex_wind.png"),
        ChangedCreature.CCRL("textures/entities/latex_wind0.png")
    };
    private static final ResourceLocation[] WINGS_EMISSIVE_TEXTURES = {
        ChangedCreature.CCRL("textures/entities/latex_wind_light.png"),
        ChangedCreature.CCRL("textures/entities/latex_wind0_light.png")
    };

    private final NonNullLazy<ModelLatexWing> wingsModel;

    public LatexWindRenderer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> renderer,
                             EntityModelSet entityModelSet) {
        super(renderer);
        this.wingsModel = NonNullLazy.of(() ->
                new ModelLatexWing(entityModelSet.bakeLayer(ModelLatexWing.LAYER_LOCATION))
        );
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                       AbstractClientPlayer player, float limbSwing, float limbSwingAmount,
                       float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {

        AppearancePreview.Settings appearance = AppearancePreview.get(player);
        boolean transformed = ProcessTransfur.getPlayerTransfurVariant(player) != null;
        if (player.isInvisible() || !PlayerDataGetHelper.GetPlayerCanFly(player)
            || (transformed && !appearance.humanDisguiseEnabled())) return;
        if (!appearance.wingsVisible()) return;

        poseStack.pushPose();
        if (player.isCrouching()) {
            poseStack.translate(0.0F, 0.25F, 0.0F);
        }else{
            poseStack.translate(0.0F, 0.125F, 0.0F);
        }
        if (PlayerDataGetHelper.IsPlayerFlying(player)) {
            poseStack.translate(0.0F, -0.2F, 0.1F);
        }

        this.getParentModel().copyPropertiesTo(wingsModel.get());
        wingsModel.get().setupAnim(player, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);

        int style = Math.max(0, Math.min(WINGS_TEXTURES.length - 1, appearance.wingsStyle()));
        float red = appearance.wingsRed() / 255.0F;
        float green = appearance.wingsGreen() / 255.0F;
        float blue = appearance.wingsBlue() / 255.0F;

        VertexConsumer vertexConsumer = buffer.getBuffer(RenderType.entityTranslucent(WINGS_TEXTURES[style]));
        wingsModel.get().renderToBuffer(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY,
            red, green, blue, 1.0F);

        VertexConsumer emissiveConsumer = buffer.getBuffer(
            RenderType.entityTranslucentEmissive(WINGS_EMISSIVE_TEXTURES[style]));
        wingsModel.get().renderToBuffer(poseStack, emissiveConsumer, 15728880, OverlayTexture.NO_OVERLAY,
            red, green, blue, 1.0F);

        poseStack.popPose();
    }
}