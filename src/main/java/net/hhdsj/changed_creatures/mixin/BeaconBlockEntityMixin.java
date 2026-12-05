package net.hhdsj.changed_creatures.mixin;

import net.hhdsj.changed_creatures.event.AbyssBeaconEffectHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BeaconBlockEntity.class)
public abstract class BeaconBlockEntityMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private static void changedCreatures$applyAbyssEffects(
            Level level, BlockPos pos, BlockState state, BeaconBlockEntity beacon, CallbackInfo callbackInfo) {
        if (level instanceof ServerLevel serverLevel && level.getGameTime() % 20L == 0L) {
            AbyssBeaconEffectHandler.applyEffects(serverLevel, pos, state);
        }
    }
}
