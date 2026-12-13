package net.hhdsj.changed_creatures.client.renderer.projectile;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.hhdsj.changed_creatures.ChangedCreature;
import net.hhdsj.changed_creatures.client.models.other.ModelAbyssNightmareProjectile;
import net.hhdsj.changed_creatures.entity.projectile.AbyssNightmareProjectile;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class AbyssNightmareProjectileRenderer extends EntityRenderer<AbyssNightmareProjectile> {
    private static final ResourceLocation TEXTURE =
            ChangedCreature.CCRL("textures/entities/abyss_night_projectile.png");
    private final ModelAbyssNightmareProjectile<AbyssNightmareProjectile> model;
    public AbyssNightmareProjectileRenderer(EntityRendererProvider.Context p_174008_) {
        super(p_174008_);
        ModelPart modelPart = p_174008_.bakeLayer(ModelAbyssNightmareProjectile.LAYER_LOCATION);
        this.model = new ModelAbyssNightmareProjectile<>(modelPart);
    }

    @Override
    public void render(AbyssNightmareProjectile entity, float entityYaw, float partialTicks, @NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        VertexConsumer vertexConsumer = buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        this.model.renderToBuffer(poseStack,vertexConsumer,packedLight, OverlayTexture.NO_OVERLAY,1f,1f,1f,1f);
        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(AbyssNightmareProjectile p_114482_) {
        return TEXTURE;
    }
}
