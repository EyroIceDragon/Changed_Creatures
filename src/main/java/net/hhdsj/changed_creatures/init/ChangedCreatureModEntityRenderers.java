
/*
 *    这些为注册类,请将注册写在这里,而不是其它地方!
 */
package net.hhdsj.changed_creatures.init;

import net.hhdsj.changed_creatures.block.CryoSubjectChamberRenderer;
import net.hhdsj.changed_creatures.client.models.ModelAbyssNightmareCrystal;
import net.hhdsj.changed_creatures.client.renderer.AbyssNightmareCrystalRenderer;
import net.hhdsj.changed_creatures.client.renderer.animals.bot.LatexAgmisnBotRenderer;
import net.hhdsj.changed_creatures.client.renderer.block.LatexDeepCrystalDragonDollRenderer;
import net.hhdsj.changed_creatures.client.renderer.cat.LatexBlueveCatRenderer;
import net.hhdsj.changed_creatures.client.renderer.dragon.LatexBlueDragonRenderer;
import net.hhdsj.changed_creatures.client.renderer.dragon.LatexCrystalJellyDragonRenderer;
import net.hhdsj.changed_creatures.client.renderer.dragon.LatexDarkPurpleDragonRenderer;
import net.hhdsj.changed_creatures.client.renderer.dragon.LatexDuskDawnDragonFemaleRenderer;
import net.hhdsj.changed_creatures.client.renderer.dragon.LatexDuskDawnDragonRenderer;
import net.hhdsj.changed_creatures.client.renderer.dragon.LatexEmberscalesMagmaDragonMaleRenderer;
import net.hhdsj.changed_creatures.client.renderer.dragon.LatexEyroEndDragonRenderer;
import net.hhdsj.changed_creatures.client.renderer.dragon.LatexIceDragonRenderer;
import net.hhdsj.changed_creatures.client.renderer.dragon.LatexIqGoldDragonRenderer;
import net.hhdsj.changed_creatures.client.renderer.dragon.LatexRadiaryDragonRenderer;
import net.hhdsj.changed_creatures.client.renderer.dragon.LatexXuanJinDragonRenderer;
import net.hhdsj.changed_creatures.client.renderer.dragon.LatexYunQiIceDragonRenderer;
import net.hhdsj.changed_creatures.client.renderer.dragon.LatexYunXqHotDragonRenderer;
import net.hhdsj.changed_creatures.client.renderer.dragon.LatexYunXqIceDragonRenderer;
import net.hhdsj.changed_creatures.client.renderer.dragon.boss.AbyssNightmareDragonBeastRenderer;
import net.hhdsj.changed_creatures.client.renderer.dragon.boss.AbyssNightmareDragonBeastBossRenderer;
import net.hhdsj.changed_creatures.client.renderer.dragon.boss.NightmareCrystalRenderer;
import net.hhdsj.changed_creatures.client.renderer.dragon.boss.NightmareShadeRenderer;
import net.hhdsj.changed_creatures.client.renderer.fox.LatexDivineSwordKitsuneRenderer;
import net.hhdsj.changed_creatures.client.renderer.fox.LatexEtanKingRenderer;
import net.hhdsj.changed_creatures.client.renderer.fox.LatexFloraFoxRenderer;
import net.hhdsj.changed_creatures.client.renderer.fox.LatexGaoHuiFoxRenderer;
import net.hhdsj.changed_creatures.client.renderer.fox.LatexHyazintheFoxRenderer;
import net.hhdsj.changed_creatures.client.renderer.fox.LatexIngerteFoxRenderer;
import net.hhdsj.changed_creatures.client.renderer.fox.LatexLuoHongEarlySpringFoxDragonRenderer;
import net.hhdsj.changed_creatures.client.renderer.fox.LatexOrangeFoxRenderer;
import net.hhdsj.changed_creatures.client.renderer.fox.LatexRadiationFoxRenderer;
import net.hhdsj.changed_creatures.client.renderer.fox.LatexYueXiFoxFemaleRenderer;
import net.hhdsj.changed_creatures.client.renderer.owl.boss.LatexNightOwlBossRenderer;
import net.hhdsj.changed_creatures.client.renderer.owl.boss.LatexNightOwlRenderer;
import net.hhdsj.changed_creatures.client.renderer.projectile.BlueCrystalProjectileRenderer;
import net.hhdsj.changed_creatures.client.renderer.projectile.CrystalArrowRenderer;
import net.hhdsj.changed_creatures.client.renderer.projectile.LatexArrowRenderer;
import net.hhdsj.changed_creatures.client.renderer.projectile.ThrownCrystalJavelinTridentRenderer;
import net.hhdsj.changed_creatures.client.renderer.protogen.ProtogenNyxarixRenderer;
import net.hhdsj.changed_creatures.client.renderer.pup.BlackPupMaleRenderer;
import net.hhdsj.changed_creatures.client.renderer.pup.InkSugerRenderer;
import net.hhdsj.changed_creatures.client.renderer.pup.WhiteBluePupRenderer;
import net.hhdsj.changed_creatures.client.renderer.shark.LatexEnkangDragonSharkRenderer;
import net.hhdsj.changed_creatures.client.renderer.shark.LatexKcahraSharkRenderer;
import net.hhdsj.changed_creatures.client.renderer.shark.LatexLuoLongDragonSharkRenderer;
import net.hhdsj.changed_creatures.client.renderer.shark.LatexQianGuiSharkRenderer;
import net.hhdsj.changed_creatures.client.renderer.taur.LatexDarkPurpleDragonTaurRenderer;
import net.hhdsj.changed_creatures.client.renderer.taur.LatexFrostScaleDragonTaurRenderer;
import net.hhdsj.changed_creatures.client.renderer.wolf.DarkfuLatexWolfMaleRenderer;
import net.hhdsj.changed_creatures.client.renderer.wolf.LatexChengXiRenderer;
import net.hhdsj.changed_creatures.client.renderer.wolf.LatexDawnWolfRenderer;
import net.hhdsj.changed_creatures.client.renderer.wolf.LatexFruitDragonRenderer;
import net.hhdsj.changed_creatures.client.renderer.wolf.LatexMoChaRenderer;
import net.hhdsj.changed_creatures.client.renderer.wolf.LatexNeondimnessWolfRenderer;
import net.hhdsj.changed_creatures.client.renderer.wolf.LatexPeanutButterWolfRenderer;
import net.hhdsj.changed_creatures.client.renderer.wolf.LatexPurpleCoocWolfRenderer;
import net.hhdsj.changed_creatures.client.renderer.wolf.LatexSteppenWolfRenderer;
import net.hhdsj.changed_creatures.client.renderer.wolf.LatexpurplewswolfRenderer;
import net.hhdsj.changed_creatures.client.renderer.wolf.LatexthreemonthwolfRenderer;
import net.hhdsj.changed_creatures.client.renderer.wolf_dragon.LatexIceFieldWolfDragonRenderer;
import net.hhdsj.changed_creatures.client.renderer.wolf_dragon.LatexXuanJinWolfDragonRenderer;
import net.hhdsj.changed_creatures.client.renderer.wolf_dragon.boss.LatexIceFieldWolfDragonBossRenderer;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ChangedCreatureModEntityRenderers {
	@SubscribeEvent
	public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
		// bot
		event.registerEntityRenderer(ChangedCreatureModEntities.LATEX_AGMISN_BOT.get(), LatexAgmisnBotRenderer::new);

		// cat
		event.registerEntityRenderer(ChangedCreatureModEntities.LATEX_BLUEVE_CAT.get(), LatexBlueveCatRenderer::new);

		// dragon
		event.registerEntityRenderer(ChangedCreatureModEntities.ABYSS_NIGHTMARE_DRAGON_BEAST.get(), AbyssNightmareDragonBeastRenderer::new);
		event.registerEntityRenderer(ChangedCreatureModEntities.ABYSS_NIGHT_MARE_DRAGON_BEAST_BOSS.get(), AbyssNightmareDragonBeastBossRenderer::new);
		event.registerEntityRenderer(ChangedCreatureModEntities.NIGHTMARE_SHADE.get(), NightmareShadeRenderer::new);
		event.registerEntityRenderer(ChangedCreatureModEntities.NIGHTMARE_CRYSTAL.get(), NightmareCrystalRenderer::new);
		event.registerEntityRenderer(ChangedCreatureModEntities.ABYSS_NIGHTMARE_PROJECTILE.get(),
				context -> new ThrownItemRenderer<>(context));
		event.registerEntityRenderer(ChangedCreatureModEntities.LATEX_BLUE_DRAGON.get(), LatexBlueDragonRenderer::new);
		event.registerEntityRenderer(ChangedCreatureModEntities.LATEX_CRYSTAL_JELLY.get(), LatexCrystalJellyDragonRenderer::new);
		event.registerEntityRenderer(ChangedCreatureModEntities.LATEX_DARK_PURPLE_DRAGON.get(), LatexDarkPurpleDragonRenderer::new);
		event.registerEntityRenderer(ChangedCreatureModEntities.LATEX_DUSK_DAWN_DRAGON.get(), LatexDuskDawnDragonRenderer::new);
		event.registerEntityRenderer(ChangedCreatureModEntities.LATEX_DUSK_DAWN_DRAGON_FEMALE.get(), LatexDuskDawnDragonFemaleRenderer::new);
		event.registerEntityRenderer(ChangedCreatureModEntities.LATEX_EMBERSCALES_MAGMA_DRAGON_MALE.get(), LatexEmberscalesMagmaDragonMaleRenderer::new);
		event.registerEntityRenderer(ChangedCreatureModEntities.LATEX_EYRO_END_DRAGON.get(), LatexEyroEndDragonRenderer::new);
		event.registerEntityRenderer(ChangedCreatureModEntities.LATEX_ICE_DRAGON.get(), LatexIceDragonRenderer::new);
		event.registerEntityRenderer(ChangedCreatureModEntities.LATEX_IQ_GOLD_DRAGON.get(), LatexIqGoldDragonRenderer::new);
		event.registerEntityRenderer(ChangedCreatureModEntities.LATEX_RADIARY_DRAGON.get(), LatexRadiaryDragonRenderer::new);
		event.registerEntityRenderer(ChangedCreatureModEntities.LATEX_XUAN_JIN_DRAGON.get(), LatexXuanJinDragonRenderer::new);
		event.registerEntityRenderer(ChangedCreatureModEntities.LATEX_YUN_QI_ICE_DRAGON.get(), LatexYunQiIceDragonRenderer::new);
		event.registerEntityRenderer(ChangedCreatureModEntities.LATEX_YUN_XQ_HOT_DRAGON.get(), LatexYunXqHotDragonRenderer::new);
		event.registerEntityRenderer(ChangedCreatureModEntities.LATEX_YUN_XQ_ICE_DRAGON.get(), LatexYunXqIceDragonRenderer::new);

		// fox
		event.registerEntityRenderer(ChangedCreatureModEntities.LATEX_DIVINE_SWORD_KITSUNE.get(), LatexDivineSwordKitsuneRenderer::new);
		event.registerEntityRenderer(ChangedCreatureModEntities.LATEX_ETAN_KIND.get(), LatexEtanKingRenderer::new);
		event.registerEntityRenderer(ChangedCreatureModEntities.LATEX_FLORA_FOX.get(), LatexFloraFoxRenderer::new);
		event.registerEntityRenderer(ChangedCreatureModEntities.LATEX_GAO_HUI_FOX.get(), LatexGaoHuiFoxRenderer::new);
		event.registerEntityRenderer(ChangedCreatureModEntities.LATEX_HYAZINTHE_FOX.get(), LatexHyazintheFoxRenderer::new);
		event.registerEntityRenderer(ChangedCreatureModEntities.LATEX_INGERTE_FOX.get(), LatexIngerteFoxRenderer::new);
		event.registerEntityRenderer(ChangedCreatureModEntities.LATEX_LUO_HONG_EARLY_SPRING_FOX_DRAGON.get(), LatexLuoHongEarlySpringFoxDragonRenderer::new);
		event.registerEntityRenderer(ChangedCreatureModEntities.LATEX_ORANGE_FOX.get(), LatexOrangeFoxRenderer::new);
		event.registerEntityRenderer(ChangedCreatureModEntities.LATEX_RADIATION_FOX.get(), LatexRadiationFoxRenderer::new);
		event.registerEntityRenderer(ChangedCreatureModEntities.LATEX_YUE_XI_FOX_FEMALE.get(), LatexYueXiFoxFemaleRenderer::new);

		// other
		event.registerEntityRenderer(ChangedCreatureModEntities.ABYSS_NIGHTMARE_CRYSTAL.get(), ctx -> new AbyssNightmareCrystalRenderer(ctx, new ModelAbyssNightmareCrystal<>(ctx.bakeLayer(ModelAbyssNightmareCrystal.LAYER_LOCATION)), 0.5F));

		// owl
		event.registerEntityRenderer(ChangedCreatureModEntities.LATEX_NIGHT_OWL_DRAGON.get(), LatexNightOwlRenderer::new);
		event.registerEntityRenderer(ChangedCreatureModEntities.LATEX_NIGHT_OWL_DRAGON_BOSS.get(), LatexNightOwlBossRenderer::new);

		// projectile
		event.registerEntityRenderer(ChangedCreatureModEntities.BLUECRYSTALPROJECTILE.get(), BlueCrystalProjectileRenderer::new);
		event.registerEntityRenderer(ChangedCreatureModEntities.CRYSTAL_ARROW.get(), CrystalArrowRenderer::new);
		event.registerEntityRenderer(ChangedCreatureModEntities.LATEXTHREEMONTHWOLF_PROJECTILE.get(), LatexArrowRenderer::new);
		event.registerEntityRenderer(ChangedCreatureModEntities.THROWN_CRYSTAL_JAVELIN.get(), ThrownCrystalJavelinTridentRenderer::new);

		// protogen
		event.registerEntityRenderer(ChangedCreatureModEntities.PROTOGEN_NYXARIX.get(), ProtogenNyxarixRenderer::new);

		// pup
		event.registerEntityRenderer(ChangedCreatureModEntities.BLACK_PUP_MALE.get(), BlackPupMaleRenderer::new);
		event.registerEntityRenderer(ChangedCreatureModEntities.INK_SUGER_PUP.get(), InkSugerRenderer::new);
		event.registerEntityRenderer(ChangedCreatureModEntities.WHITE_BLUE_PUP.get(), WhiteBluePupRenderer::new);

		// shark
		event.registerEntityRenderer(ChangedCreatureModEntities.LATEX_ENKANG_DRAGON_SHARK.get(), LatexEnkangDragonSharkRenderer::new);
		event.registerEntityRenderer(ChangedCreatureModEntities.LATEX_KCAHRA_SHARK.get(), LatexKcahraSharkRenderer::new);
		event.registerEntityRenderer(ChangedCreatureModEntities.LATEX_QIAN_GUI_SHARK.get(), LatexQianGuiSharkRenderer::new);
		event.registerEntityRenderer(ChangedCreatureModEntities.LUOLONG_DRAGON_SHARK.get(), LatexLuoLongDragonSharkRenderer::new);

		// taur
		event.registerEntityRenderer(ChangedCreatureModEntities.LATEX_DARK_PURPLE_DRAGON_TAUR.get(), LatexDarkPurpleDragonTaurRenderer::new);
		event.registerEntityRenderer(ChangedCreatureModEntities.LATEX_FROST_SCALE_DRAGON_TAUR.get(), LatexFrostScaleDragonTaurRenderer::new);

		// wolf
		event.registerEntityRenderer(ChangedCreatureModEntities.LATEX_CHENG_XI.get(), LatexChengXiRenderer::new);
		event.registerEntityRenderer(ChangedCreatureModEntities.LATEX_DARKFU_WOLF_MALE.get(), DarkfuLatexWolfMaleRenderer::new);
		event.registerEntityRenderer(ChangedCreatureModEntities.LATEX_DAWN_WOLF.get(), LatexDawnWolfRenderer::new);
		event.registerEntityRenderer(ChangedCreatureModEntities.LATEX_FRUIT_DRAGON_WOLF.get(), LatexFruitDragonRenderer::new);
		event.registerEntityRenderer(ChangedCreatureModEntities.LATEX_MOCHA_WOLF.get(), LatexMoChaRenderer::new);
		event.registerEntityRenderer(ChangedCreatureModEntities.LATEX_NEONDIMNESS_WOLF.get(), LatexNeondimnessWolfRenderer::new);
		event.registerEntityRenderer(ChangedCreatureModEntities.LATEX_PEAUNT_BUTTER_WOLF.get(), LatexPeanutButterWolfRenderer::new);
		event.registerEntityRenderer(ChangedCreatureModEntities.LATEX_PRTPLE_COOC_WOLF.get(), LatexPurpleCoocWolfRenderer::new);
		event.registerEntityRenderer(ChangedCreatureModEntities.LATEX_PURPLE_WS_WOLF.get(), LatexpurplewswolfRenderer::new);
		event.registerEntityRenderer(ChangedCreatureModEntities.LATEX_STEPPEN_WOLF.get(), LatexSteppenWolfRenderer::new);
		event.registerEntityRenderer(ChangedCreatureModEntities.LATEX_THREE_MONTH_WOLF.get(), LatexthreemonthwolfRenderer::new);

		// wolf_dragon
		event.registerEntityRenderer(ChangedCreatureModEntities.LATEX_ICE_FIELD_WOLF_DRAGON.get(), LatexIceFieldWolfDragonRenderer::new);
		event.registerEntityRenderer(ChangedCreatureModEntities.LATEX_ICE_FIELD_WOLF_DRAGON_BOSS.get(), LatexIceFieldWolfDragonBossRenderer::new);
		event.registerEntityRenderer(ChangedCreatureModEntities.LATEX_XUAN_JIN_WOLF_DRAGON.get(), LatexXuanJinWolfDragonRenderer::new);

	}
	@SubscribeEvent
	public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
		event.registerBlockEntityRenderer(ChangedCreatureBlockEntities.CRYO_SUBJECT_CHAMBER_BE.get(), CryoSubjectChamberRenderer::new);
		event.registerBlockEntityRenderer(ChangedCreatureBlockEntities.LATEX_DEEP_CRYSTAL_DRAGON_DOLL_BE.get(), LatexDeepCrystalDragonDollRenderer::new);
	}
}
