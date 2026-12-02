package net.hhdsj.changed_creatures.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.hhdsj.changed_creatures.ChangedCreature;
import net.hhdsj.changed_creatures.entity.AbyssNightmareCrystal;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.resources.ResourceLocation;

public class AbyssNightmareCrystalRenderer extends LivingEntityRenderer<AbyssNightmareCrystal, EntityModel<AbyssNightmareCrystal>> {

    private static final ResourceLocation TEXTURE =
            ChangedCreature.CCRL("textures/entities/abyss_nightmare_crystal.png");

    public AbyssNightmareCrystalRenderer(EntityRendererProvider.Context context, EntityModel<AbyssNightmareCrystal> model, float shadowRadius) {
        super(context, model, shadowRadius);
    }

    @Override
    public ResourceLocation getTextureLocation(AbyssNightmareCrystal entity) {
        return TEXTURE;
    }

    @Override
    public void render(AbyssNightmareCrystal entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, 0xF000F0);
    }

    @Override
    public boolean shouldRender(AbyssNightmareCrystal entity, Frustum frustum, double x, double y, double z) {
        if(entity.isDeadOrDying()){
            return false;
        }
        return super.shouldRender(entity, frustum, x, y, z);
    }

    @Override
    protected void scale(AbyssNightmareCrystal entity, PoseStack poseStack, float partialTickTime) {
        float scaleFactor = 1.5F;
        poseStack.scale(scaleFactor, scaleFactor, scaleFactor);
        super.scale(entity, poseStack, partialTickTime);
    }
}
