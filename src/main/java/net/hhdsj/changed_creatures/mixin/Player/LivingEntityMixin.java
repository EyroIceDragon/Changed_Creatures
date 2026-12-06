package net.hhdsj.changed_creatures.mixin.Player;

import net.hhdsj.changed_creatures.util.PlayerDataGetHelper;
import net.ltxprogrammer.changed.entity.LivingEntityDataExtension;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin extends Entity implements LivingEntityDataExtension {
    public LivingEntityMixin(EntityType<?> p_19870_, Level p_19871_) {
        super(p_19870_, p_19871_);
    }

    @Inject(
            method = {"updateFallFlying"},
            at = {@At("HEAD")},
            cancellable = true
    )
    private void updateFallFlying(CallbackInfo callback) {

        if (!this.level().isClientSide) {
            LivingEntity livingEntity = (LivingEntity) (Object) this;
            if (livingEntity instanceof Player player) {
                if (PlayerDataGetHelper.GetPlayerCanFly(player) && PlayerDataGetHelper.GetPlayerCanGliding(player)) {
                    this.setSharedFlag(7, player.isFallFlying() && !player.onGround() && !player.isPassenger() && !player.hasEffect(MobEffects.LEVITATION));
                    callback.cancel();
                }
            }
        }
    }

}
