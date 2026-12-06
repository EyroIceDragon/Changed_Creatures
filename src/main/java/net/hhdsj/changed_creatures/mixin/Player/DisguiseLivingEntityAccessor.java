package net.hhdsj.changed_creatures.mixin.Player;

import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LivingEntity.class)
public interface DisguiseLivingEntityAccessor {
    @Accessor("fallFlyTicks")
    void changedCreatures$setFallFlyTicks(int ticks);

    @Accessor("swimAmount")
    void changedCreatures$setSwimAmount(float amount);

    @Accessor("swimAmountO")
    void changedCreatures$setSwimAmountOld(float amount);

    @Accessor("useItemRemaining")
    void changedCreatures$setUseItemRemaining(int ticks);
}