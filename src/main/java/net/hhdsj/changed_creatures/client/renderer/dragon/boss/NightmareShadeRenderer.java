package net.hhdsj.changed_creatures.client.renderer.dragon.boss;

import net.hhdsj.changed_creatures.ChangedCreature;
import net.hhdsj.changed_creatures.client.models.dragon.boss.NightmareShadeModel;
import net.hhdsj.changed_creatures.entity.dragon.boss.NightmareShadeEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class NightmareShadeRenderer extends MobRenderer<NightmareShadeEntity, NightmareShadeModel> {
    private static final ResourceLocation TEXTURE =
            ChangedCreature.CCRL("textures/entities/boss/abyss_night_mare_dragon_beast.png");

    public NightmareShadeRenderer(EntityRendererProvider.Context context) {
        super(context, new NightmareShadeModel(
                context.bakeLayer(NightmareShadeModel.LAYER_LOCATION)), 0.15F);
    }

    @Override
    public ResourceLocation getTextureLocation(NightmareShadeEntity entity) {
        return TEXTURE;
    }
}
