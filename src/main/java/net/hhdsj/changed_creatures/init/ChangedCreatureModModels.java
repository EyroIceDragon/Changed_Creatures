
/*
 *    这些为注册类,请将注册写在这里,而不是其它地方!
 */
package net.hhdsj.changed_creatures.init;

import net.hhdsj.changed_creatures.client.models.ModelAbyssNightmareCrystal;
import net.hhdsj.changed_creatures.client.models.animals.bot.ModelLatexAgmisnBot;
import net.hhdsj.changed_creatures.client.models.armors.changed.ArmorLatexMaleWolfWingedDragonModel;
import net.hhdsj.changed_creatures.client.models.armors.changed.ArmorProtogenNyxarixWaterSquidDogModel;
import net.hhdsj.changed_creatures.client.models.armors.changed.GoodBlockModelMaleWingedDragonArmor;
import net.hhdsj.changed_creatures.client.models.armors.fursuit.ModelFursuitEyroIceDragon;
import net.hhdsj.changed_creatures.client.models.armors.fursuit.ModelFursuitFox;
import net.hhdsj.changed_creatures.client.models.armors.fursuit.ModelFursuitProtogen;
import net.hhdsj.changed_creatures.client.models.cat.ModelLatexBlueveCat;
import net.hhdsj.changed_creatures.client.models.dragon.ModelBlueDragon;
import net.hhdsj.changed_creatures.client.models.dragon.ModelDarkPurpleLatexDragon;
import net.hhdsj.changed_creatures.client.models.dragon.ModelLatexBlueIceDragon;
import net.hhdsj.changed_creatures.client.models.dragon.ModelLatexCrystalJellyDragon;
import net.hhdsj.changed_creatures.client.models.dragon.ModelLatexDuskDawnDragon;
import net.hhdsj.changed_creatures.client.models.dragon.ModelLatexDuskDawnDragonFemale;
import net.hhdsj.changed_creatures.client.models.dragon.ModelLatexEmberscalesMagmaDragonMale;
import net.hhdsj.changed_creatures.client.models.dragon.ModelLatexEyroEndDragon;
import net.hhdsj.changed_creatures.client.models.dragon.ModelLatexIceDragon;
import net.hhdsj.changed_creatures.client.models.dragon.ModelLatexIqGoldDragon;
import net.hhdsj.changed_creatures.client.models.dragon.ModelLatexRadiaryDragon;
import net.hhdsj.changed_creatures.client.models.dragon.ModelLatexXuanJinDragon;
import net.hhdsj.changed_creatures.client.models.dragon.ModelLatexYunQiIceDragon;
import net.hhdsj.changed_creatures.client.models.dragon.ModelLatexYunXqHotDragon;
import net.hhdsj.changed_creatures.client.models.dragon.boss.ModelAbyssNightmareDragonBeastBoss;
import net.hhdsj.changed_creatures.client.models.dragon.boss.NightmareShadeModel;
import net.hhdsj.changed_creatures.client.models.fox.ModelLatexDivineSwordKitsune;
import net.hhdsj.changed_creatures.client.models.fox.ModelLatexEtanKind;
import net.hhdsj.changed_creatures.client.models.fox.ModelLatexFloraFox;
import net.hhdsj.changed_creatures.client.models.fox.ModelLatexGaoHuiFox;
import net.hhdsj.changed_creatures.client.models.fox.ModelLatexHyazintheFox;
import net.hhdsj.changed_creatures.client.models.fox.ModelLatexIngerteFox;
import net.hhdsj.changed_creatures.client.models.fox.ModelLatexOrangeFox;
import net.hhdsj.changed_creatures.client.models.fox.ModelLatexRadiationFox;
import net.hhdsj.changed_creatures.client.models.fox.ModelLatexYueXiFoxFemale;
import net.hhdsj.changed_creatures.client.models.fox.ModelLuoHongEarlySpringFoxDragon;
import net.hhdsj.changed_creatures.client.models.other.CrystalJavelinModel;
import net.hhdsj.changed_creatures.client.models.other.ModelAbyssNightmareProjectile;
import net.hhdsj.changed_creatures.client.models.other.ModelLatexWing;
import net.hhdsj.changed_creatures.client.models.other.TailModel;
import net.hhdsj.changed_creatures.client.models.owl.boss.ModelLatexNightOwl;
import net.hhdsj.changed_creatures.client.models.owl.boss.ModelLatexNightOwlBoss;
import net.hhdsj.changed_creatures.client.models.protogen.ModelLatexCyanProtogen;
import net.hhdsj.changed_creatures.client.models.protogen.ModelProtogenNyxarix;
import net.hhdsj.changed_creatures.client.models.pup.ModelBlackPupMale;
import net.hhdsj.changed_creatures.client.models.pup.ModelInksuger;
import net.hhdsj.changed_creatures.client.models.pup.ModelWhiteBluePup;
import net.hhdsj.changed_creatures.client.models.shark.ModelLatexEnkangDragonShark;
import net.hhdsj.changed_creatures.client.models.shark.ModelLatexKcahraShark;
import net.hhdsj.changed_creatures.client.models.shark.ModelLatexLuoLongDragonShark;
import net.hhdsj.changed_creatures.client.models.shark.ModelLatexQianGuiShark;
import net.hhdsj.changed_creatures.client.models.taur.ModelLatexDarkPurpleDragonTaur;
import net.hhdsj.changed_creatures.client.models.taur.ModelLatexFrostScaleDragonTaur;
import net.hhdsj.changed_creatures.client.models.wolf.ModelDarkfuLatexWolfMale;
import net.hhdsj.changed_creatures.client.models.wolf.ModelLatexChengXi;
import net.hhdsj.changed_creatures.client.models.wolf.ModelLatexDawnWolf;
import net.hhdsj.changed_creatures.client.models.wolf.ModelLatexFruitDragonWolf;
import net.hhdsj.changed_creatures.client.models.wolf.ModelLatexMoChaWolf;
import net.hhdsj.changed_creatures.client.models.wolf.ModelLatexPeanutButterWolf;
import net.hhdsj.changed_creatures.client.models.wolf.ModelLatexPurpleCoocWolf;
import net.hhdsj.changed_creatures.client.models.wolf.ModelLatexPurpleWsWolf;
import net.hhdsj.changed_creatures.client.models.wolf.ModelLatexSteppenWolf;
import net.hhdsj.changed_creatures.client.models.wolf.ModelLatexThreeMonthWolf;
import net.hhdsj.changed_creatures.client.models.wolf.ModelNeondimnessWolf;
import net.hhdsj.changed_creatures.client.models.wolf_dragon.ModelIceFieldWolfDragon;
import net.hhdsj.changed_creatures.client.models.wolf_dragon.ModelLatexXuanJinWolfDragon;
import net.hhdsj.changed_creatures.client.models.wolf_dragon.boss.ModelLatexIceFieldWolfDragonBoss;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = {Dist.CLIENT})
public class ChangedCreatureModModels {
	@SubscribeEvent
	public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
		// bot
		event.registerLayerDefinition(ModelLatexAgmisnBot.LAYER_LOCATION, ModelLatexAgmisnBot::createBodyLayer);

		// cat
		event.registerLayerDefinition(ModelLatexBlueveCat.LAYER_LOCATION, ModelLatexBlueveCat::createBodyLayer);

		// dragon
		event.registerLayerDefinition(ModelAbyssNightmareDragonBeastBoss.LAYER_LOCATION, ModelAbyssNightmareDragonBeastBoss::createBodyLayer);
		event.registerLayerDefinition(NightmareShadeModel.LAYER_LOCATION, NightmareShadeModel::createBodyLayer);
		event.registerLayerDefinition(ModelBlueDragon.LAYER_LOCATION, ModelBlueDragon::createBodyLayer);
		event.registerLayerDefinition(ModelDarkPurpleLatexDragon.LAYER_LOCATION, ModelDarkPurpleLatexDragon::createBodyLayer);
		event.registerLayerDefinition(ModelFursuitEyroIceDragon.LAYER_LOCATION, ModelFursuitEyroIceDragon::createBodyLayer);
		event.registerLayerDefinition(ModelLatexBlueIceDragon.LAYER_LOCATION, ModelLatexBlueIceDragon::createBodyLayer);
		event.registerLayerDefinition(ModelLatexCrystalJellyDragon.LAYER_LOCATION, ModelLatexCrystalJellyDragon::createBodyLayer);
		event.registerLayerDefinition(ModelLatexDuskDawnDragon.LAYER_LOCATION, ModelLatexDuskDawnDragon::createBodyLayer);
		event.registerLayerDefinition(ModelLatexDuskDawnDragonFemale.LAYER_LOCATION, ModelLatexDuskDawnDragonFemale::createBodyLayer);
		event.registerLayerDefinition(ModelLatexEmberscalesMagmaDragonMale.LAYER_LOCATION, ModelLatexEmberscalesMagmaDragonMale::createBodyLayer);
		event.registerLayerDefinition(ModelLatexEyroEndDragon.LAYER_LOCATION, ModelLatexEyroEndDragon::createBodyLayer);
		event.registerLayerDefinition(ModelLatexIceDragon.LAYER_LOCATION, ModelLatexIceDragon::createBodyLayer);
		event.registerLayerDefinition(ModelLatexIqGoldDragon.LAYER_LOCATION, ModelLatexIqGoldDragon::createBodyLayer);
		event.registerLayerDefinition(ModelLatexRadiaryDragon.LAYER_LOCATION, ModelLatexRadiaryDragon::createBodyLayer);
		event.registerLayerDefinition(ModelLatexXuanJinDragon.LAYER_LOCATION, ModelLatexXuanJinDragon::createBodyLayer);
		event.registerLayerDefinition(ModelLatexYunQiIceDragon.LAYER_LOCATION, ModelLatexYunQiIceDragon::createBodyLayer);
		event.registerLayerDefinition(ModelLatexYunXqHotDragon.LAYER_LOCATION, ModelLatexYunXqHotDragon::createBodyLayer);

		// fox
		event.registerLayerDefinition(ModelFursuitFox.LAYER_LOCATION, ModelFursuitFox::createBodyLayer);
		event.registerLayerDefinition(ModelLatexDivineSwordKitsune.LAYER_LOCATION, ModelLatexDivineSwordKitsune::createBodyLayer);
		event.registerLayerDefinition(ModelLatexEtanKind.LAYER_LOCATION, ModelLatexEtanKind::createBodyLayer);
		event.registerLayerDefinition(ModelLatexFloraFox.LAYER_LOCATION, ModelLatexFloraFox::createBodyLayer);
		event.registerLayerDefinition(ModelLatexGaoHuiFox.LAYER_LOCATION, ModelLatexGaoHuiFox::createBodyLayer);
		event.registerLayerDefinition(ModelLatexHyazintheFox.LAYER_LOCATION, ModelLatexHyazintheFox::createBodyLayer);
		event.registerLayerDefinition(ModelLatexIngerteFox.LAYER_LOCATION, ModelLatexIngerteFox::createBodyLayer);
		event.registerLayerDefinition(ModelLatexOrangeFox.LAYER_LOCATION, ModelLatexOrangeFox::createBodyLayer);
		event.registerLayerDefinition(ModelLatexRadiationFox.LAYER_LOCATION, ModelLatexRadiationFox::createBodyLayer);
		event.registerLayerDefinition(ModelLatexYueXiFoxFemale.LAYER_LOCATION, ModelLatexYueXiFoxFemale::createBodyLayer);
		event.registerLayerDefinition(ModelLuoHongEarlySpringFoxDragon.LAYER_LOCATION, ModelLuoHongEarlySpringFoxDragon::createBodyLayer);

		// other
		event.registerLayerDefinition(ChangedCreatureModModelLayers.TAIL_LAYER, TailModel::createBodyLayer);
		event.registerLayerDefinition(CrystalJavelinModel.LAYER_LOCATION, CrystalJavelinModel::createBodyLayer);
		event.registerLayerDefinition(ModelAbyssNightmareProjectile.LAYER_LOCATION, ModelAbyssNightmareProjectile::createBodyLayer);
		event.registerLayerDefinition(GoodBlockModelMaleWingedDragonArmor.LAYER_LOCATION, GoodBlockModelMaleWingedDragonArmor::createBodyLayer);
		event.registerLayerDefinition(ModelAbyssNightmareCrystal.LAYER_LOCATION, ModelAbyssNightmareCrystal::createBodyLayer);
		event.registerLayerDefinition(ModelLatexWing.LAYER_LOCATION, ModelLatexWing::createBodyLayer);

		// owl
		event.registerLayerDefinition(ModelLatexNightOwl.LAYER_LOCATION, ModelLatexNightOwl::createBodyLayer);
		event.registerLayerDefinition(ModelLatexNightOwlBoss.LAYER_LOCATION, ModelLatexNightOwlBoss::createBodyLayer);

		// protogen
		event.registerLayerDefinition(ModelFursuitProtogen.LAYER_LOCATION,ModelFursuitProtogen::createBodyLayer);
		event.registerLayerDefinition(ModelProtogenNyxarix.LAYER_LOCATION, ModelProtogenNyxarix::createBodyLayer);
		event.registerLayerDefinition(ModelLatexCyanProtogen.LAYER_LOCATION, ModelLatexCyanProtogen::createBodyLayer);

		// pup
		event.registerLayerDefinition(ModelBlackPupMale.LAYER_LOCATION, ModelBlackPupMale::createBodyLayer);
		event.registerLayerDefinition(ModelInksuger.LAYER_LOCATION, ModelInksuger::createBodyLayer);
		event.registerLayerDefinition(ModelWhiteBluePup.LAYER_LOCATION, ModelWhiteBluePup::createBodyLayer);

		// shark
		event.registerLayerDefinition(ModelLatexEnkangDragonShark.LAYER_LOCATION, ModelLatexEnkangDragonShark::createBodyLayer);
		event.registerLayerDefinition(ModelLatexKcahraShark.LAYER_LOCATION, ModelLatexKcahraShark::createBodyLayer);
		event.registerLayerDefinition(ModelLatexLuoLongDragonShark.LAYER_LOCATION, ModelLatexLuoLongDragonShark::createBodyLayer);
		event.registerLayerDefinition(ModelLatexQianGuiShark.LAYER_LOCATION, ModelLatexQianGuiShark::createBodyLayer);

		// taur
		event.registerLayerDefinition(ModelLatexDarkPurpleDragonTaur.LAYER_LOCATION, ModelLatexDarkPurpleDragonTaur::createBodyLayer);
		event.registerLayerDefinition(ModelLatexFrostScaleDragonTaur.LAYER_LOCATION, ModelLatexFrostScaleDragonTaur::createBodyLayer);

		// wolf
		event.registerLayerDefinition(ModelDarkfuLatexWolfMale.LAYER_LOCATION, ModelDarkfuLatexWolfMale::createBodyLayer);
		event.registerLayerDefinition(ModelLatexChengXi.LAYER_LOCATION, ModelLatexChengXi::createBodyLayer);
		event.registerLayerDefinition(ModelLatexDawnWolf.LAYER_LOCATION, ModelLatexDawnWolf::createBodyLayer);
		event.registerLayerDefinition(ModelLatexFruitDragonWolf.LAYER_LOCATION, ModelLatexFruitDragonWolf::createBodyLayer);
		event.registerLayerDefinition(ModelLatexMoChaWolf.LAYER_LOCATION, ModelLatexMoChaWolf::createBodyLayer);
		event.registerLayerDefinition(ModelLatexPeanutButterWolf.LAYER_LOCATION, ModelLatexPeanutButterWolf::createBodyLayer);
		event.registerLayerDefinition(ModelLatexPurpleCoocWolf.LAYER_LOCATION, ModelLatexPurpleCoocWolf::createBodyLayer);
		event.registerLayerDefinition(ModelLatexPurpleWsWolf.LAYER_LOCATION, ModelLatexPurpleWsWolf::createBodyLayer);
		event.registerLayerDefinition(ModelLatexSteppenWolf.LAYER_LOCATION, ModelLatexSteppenWolf::createBodyLayer);
		event.registerLayerDefinition(ModelLatexThreeMonthWolf.LAYER_LOCATION, ModelLatexThreeMonthWolf::createBodyLayer);
		event.registerLayerDefinition(ModelNeondimnessWolf.LAYER_LOCATION, ModelNeondimnessWolf::createBodyLayer);

		// wolf_dragon
		event.registerLayerDefinition(ModelIceFieldWolfDragon.LAYER_LOCATION, ModelIceFieldWolfDragon::createBodyLayer);
		event.registerLayerDefinition(ModelLatexIceFieldWolfDragonBoss.LAYER_LOCATION, ModelLatexIceFieldWolfDragonBoss::createBodyLayer);
		event.registerLayerDefinition(ModelLatexXuanJinWolfDragon.LAYER_LOCATION, ModelLatexXuanJinWolfDragon::createBodyLayer);

		ArmorLatexMaleWolfWingedDragonModel.MODEL_SET.registerDefinitions(event::registerLayerDefinition);
		ArmorProtogenNyxarixWaterSquidDogModel.MODEL_SET.registerDefinitions(event::registerLayerDefinition);
	}

}
