package net.hhdsj.changed_creatures.client.renderer.protogen;

import com.mojang.blaze3d.vertex.PoseStack;
import net.hhdsj.changed_creatures.ChangedCreature;
import net.hhdsj.changed_creatures.client.models.protogen.ModelLatexCyanProtogen;
import net.hhdsj.changed_creatures.entity.protogen.LatexCyanProtogenEntity;
import net.ltxprogrammer.changed.client.renderer.AdvancedHumanoidRenderer;
import net.ltxprogrammer.changed.client.renderer.layers.EmissiveBodyLayer;
import net.ltxprogrammer.changed.client.renderer.layers.GasMaskLayer;
import net.ltxprogrammer.changed.client.renderer.layers.LatexParticlesLayer;
import net.ltxprogrammer.changed.client.renderer.layers.TransfurCapeLayer;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorLatexMaleWolfModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class LatexCyanProtogenRenderer extends
        AdvancedHumanoidRenderer<LatexCyanProtogenEntity, ModelLatexCyanProtogen> {
    private LatexCyanProtogenEntity entity = null;
    public static final ResourceLocation DEFAULT_SKIN_LOCATION = ChangedCreature.CCRL("textures/entities/latex/latex_cyan_protogen.png");
    public static final ResourceLocation DEFAULT_LIGHT_SKIN_LOCATION = ChangedCreature.CCRL("textures/entities/latex/latex_cyan_protogen_light.png");

    public LatexCyanProtogenRenderer(EntityRendererProvider.Context context) {
        super(context, new ModelLatexCyanProtogen(context.bakeLayer(ModelLatexCyanProtogen.LAYER_LOCATION)), ArmorLatexMaleWolfModel.MODEL_SET, 0.5f);
        this.addLayer(new LatexParticlesLayer<>(this, this.getModel()));
        this.addLayer(new EmissiveBodyLayer<>(this, DEFAULT_LIGHT_SKIN_LOCATION) {
            @Override
            public void render(PoseStack pose, MultiBufferSource buffer,int packedLight, LatexCyanProtogenEntity entity, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
                boolean show = !entity.getSit() || entity.getUnderlyingPlayer() != null;
                if (!show) return;
                super.render(pose, buffer, packedLight, entity, limbSwing, limbSwingAmount, partialTicks, ageInTicks, netHeadYaw, headPitch);
            }
        });
        this.addLayer(TransfurCapeLayer.normalCape(this, context.getModelSet()));
        this.addLayer(GasMaskLayer.forSnouted(this, context.getModelSet()));
    }

    @Override
    public ResourceLocation getTextureLocation(LatexCyanProtogenEntity entity) {
        this.entity = entity;
        return DEFAULT_SKIN_LOCATION;
    }
}
