package net.hhdsj.changed_creatures.init;

import net.hhdsj.changed_creatures.ChangedCreature;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageType;

public class ChangedCreatureModDamageTypes {
    public static final ResourceKey<DamageType> ABYSS_SHADOW =
            ResourceKey.create(Registries.DAMAGE_TYPE, ChangedCreature.CCRL("abyss_shadow"));
}
