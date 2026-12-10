/*
 *    这些为注册类,请将注册写在这里,而不是其它地方!
 *                  变体能力
 */
package net.hhdsj.changed_creatures.init;

import net.hhdsj.changed_creatures.ChangedCreature;
import net.hhdsj.changed_creatures.abilities.*;
import net.ltxprogrammer.changed.ability.AbstractAbility;
import net.ltxprogrammer.changed.ability.active.SimpleCreateItemAbility;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ChangedCreatureModAbilities {
    public static final DeferredRegister<AbstractAbility<?>> REGISTRY = ChangedRegistry.ABILITY.createDeferred(ChangedCreature.MODID);
    public static RegistryObject<TurnFeraLatexDarkPurpleAbility> TURN_FERA_LATEX_DARK_PURPLE;
    public static RegistryObject<SimpleCreateItemAbility> CREATE_DRAGON_FRUIT;
    public static RegistryObject<BetterHypnosisAbility> BERRER_HYPNOSIE;
    public static RegistryObject<CreateBlueCrystalEntityAbility> CREATEBLUECRYSTALENTITYABILITY;
    public static RegistryObject<ShootCrystalArrowAbility> SHOOT_CRYSTAL_ARROW;
    public static RegistryObject<DuskDawnChangedAbility> DUSK_DAWN_CHANGED_ABILITY;
    public static RegistryObject<LatexConfusedAbility> LATEX_CONFUSED_ABILITY;
    public static RegistryObject<LatexFrostSpikeAblilty> LATEX_FROST_SPIKE_ABLILTY;


    static {
        LATEX_FROST_SPIKE_ABLILTY = REGISTRY.register("latex_frost_spike_ablilty", LatexFrostSpikeAblilty::new);
        LATEX_CONFUSED_ABILITY = REGISTRY.register("latex_confused_ability", LatexConfusedAbility::new);
        DUSK_DAWN_CHANGED_ABILITY = REGISTRY.register("dusk_dawn_changed_ability", DuskDawnChangedAbility::new);
        CREATEBLUECRYSTALENTITYABILITY = REGISTRY.register("create_blue_crystal_ability", CreateBlueCrystalEntityAbility::new);
        //更好的眩晕
        BERRER_HYPNOSIE = REGISTRY.register("better_hypnosie_ability", BetterHypnosisAbility::new);
        //变体切换
        TURN_FERA_LATEX_DARK_PURPLE = REGISTRY.register("turn_fera_latex_dark_purple_ability", TurnFeraLatexDarkPurpleAbility::new);
        //创作火龙果
        CREATE_DRAGON_FRUIT = REGISTRY.register("create_dragon_fruit_ability", () -> new SimpleCreateItemAbility(() -> new ItemStack(ChangedCreatureModItems.DRAGONFRUIT.get()), 1.0f, 1.0f));
        //水晶箭
        SHOOT_CRYSTAL_ARROW = REGISTRY.register("shoot_crystal_arrow_ability", ShootCrystalArrowAbility::new);
    }

    public static AbstractAbility<?> getAbility(ResourceLocation location) {
        return ChangedRegistry.ABILITY.get().getValue(location);
    }
}