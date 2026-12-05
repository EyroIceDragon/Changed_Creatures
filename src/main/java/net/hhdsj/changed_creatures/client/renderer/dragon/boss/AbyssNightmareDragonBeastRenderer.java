package net.hhdsj.changed_creatures.client.renderer.dragon.boss;

import net.hhdsj.changed_creatures.ChangedCreature;
import net.hhdsj.changed_creatures.client.models.dragon.boss.ModelAbyssNightmareDragonBeastBoss;
import net.hhdsj.changed_creatures.entity.dragon.boss.AbyssNightmareDragonBeastEntity;
import net.ltxprogrammer.changed.client.renderer.AdvancedHumanoidRenderer;
import net.ltxprogrammer.changed.client.renderer.layers.*;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorLatexMaleWingedDragonModel;
import net.ltxprogrammer.changed.util.Color3;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

@OnlyIn(Dist.CLIENT)
public class AbyssNightmareDragonBeastRenderer extends AdvancedHumanoidRenderer<
        AbyssNightmareDragonBeastEntity,
        ModelAbyssNightmareDragonBeastBoss<AbyssNightmareDragonBeastEntity>> {
    public AbyssNightmareDragonBeastRenderer(EntityRendererProvider.Context context) {
        super(context,
                new ModelAbyssNightmareDragonBeastBoss<>(
                        context.bakeLayer(ModelAbyssNightmareDragonBeastBoss.LAYER_LOCATION)),
                ArmorLatexMaleWingedDragonModel.MODEL_SET,
                0.5f);
        this.addLayer(new LatexParticlesLayer<>(this, getModel()));
        this.addLayer(TransfurCapeLayer.normalCape(this, context.getModelSet()));
        this.addLayer(new CustomEyesLayer<>(this, context.getModelSet()));
        this.addLayer(new EmissiveBodyLayer<>(this,
                ChangedCreature.CCRL("textures/entities/boss/abyss_night_mare_dragon_beast_light.png")));
        this.addLayer(new CustomEyesLayer<>(this, context.getModelSet(), CustomEyesLayer::scleraColor,
                CustomEyesLayer.fixedColorGlowing(Color3.parseHex("#00ffff")),
                CustomEyesLayer.fixedColorGlowing(Color3.parseHex("#00ffff")),
                CustomEyesLayer::noRender, CustomEyesLayer::noRender));
        this.addLayer(GasMaskLayer.forSnouted(this, context.getModelSet()));
    }

    @Override
    public ResourceLocation getTextureLocation(AbyssNightmareDragonBeastEntity entity) {
        return ChangedCreature.CCRL("textures/entities/boss/abyss_night_mare_dragon_beast.png");
    }

    @Override
    protected boolean isShaking(@NotNull AbyssNightmareDragonBeastEntity entity) {
        return false;
    }
}
