package net.hhdsj.changed_creatures.client.renderer.dragon.boss;

import net.hhdsj.changed_creatures.ChangedCreature;
import net.hhdsj.changed_creatures.client.models.ModelAbyssNightmareCrystal;
import net.hhdsj.changed_creatures.entity.dragon.boss.NightmareCrystalEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class NightmareCrystalRenderer extends MobRenderer<
        NightmareCrystalEntity, ModelAbyssNightmareCrystal<NightmareCrystalEntity>> {
    private static final ResourceLocation TEXTURE =
            ChangedCreature.CCRL("textures/entities/abyss_nightmare_crystal.png");

    public NightmareCrystalRenderer(EntityRendererProvider.Context context) {
        super(context, new ModelAbyssNightmareCrystal<>(
                context.bakeLayer(ModelAbyssNightmareCrystal.LAYER_LOCATION)), 0.3F);
    }

    @Override
    public ResourceLocation getTextureLocation(NightmareCrystalEntity entity) {
        return TEXTURE;
    }
}
