
package net.hhdsj.changed_creatures.client.renderer.wolf_dragon;

import net.hhdsj.changed_creatures.ChangedCreature;
import net.hhdsj.changed_creatures.client.models.wolf_dragon.ModelIceFieldWolfDragon;
import net.hhdsj.changed_creatures.entity.wolf_dragon.LatexIceFieldWolfDragonEntity;
import net.ltxprogrammer.changed.client.renderer.AdvancedHumanoidRenderer;
import net.ltxprogrammer.changed.client.renderer.layers.*;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorLatexBigTailDragonModel;
import net.ltxprogrammer.changed.util.Color3;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class LatexIceFieldWolfDragonRenderer extends AdvancedHumanoidRenderer<LatexIceFieldWolfDragonEntity, ModelIceFieldWolfDragon> {
	public LatexIceFieldWolfDragonRenderer(EntityRendererProvider.Context context) {
		super(context, new ModelIceFieldWolfDragon(context.bakeLayer(ModelIceFieldWolfDragon.LAYER_LOCATION)), 
		ArmorLatexBigTailDragonModel.MODEL_SET,
		0.5f);
		this.addLayer(new LatexParticlesLayer<>(this, this.model));
		this.addLayer(TransfurCapeLayer.normalCape(this, context.getModelSet()));
		this.addLayer(new EmissiveBodyLayer<>(this, ChangedCreature.CCRL("textures/entities/latex/latex_kamona_hsguy_dragonwolf_png_light.png")));
		this.addLayer(new CustomEyesLayer<>(this, context.getModelSet(), CustomEyesLayer::scleraColor,
				CustomEyesLayer.fixedColorGlowing(Color3.parseHex("#006400")), CustomEyesLayer.fixedColorGlowing(Color3.parseHex("#006400")),
				CustomEyesLayer::noRender, CustomEyesLayer::noRender));
		this.addLayer(GasMaskLayer.forSnouted(this, context.getModelSet()));
	}

	@Override
	public ResourceLocation getTextureLocation(LatexIceFieldWolfDragonEntity entity) {
		return ChangedCreature.CCRL("textures/entities/latex/latex_kamona_hsguy_dragonwolf_png1.png");
	}
}
