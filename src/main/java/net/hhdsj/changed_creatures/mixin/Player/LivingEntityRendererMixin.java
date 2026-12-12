package net.hhdsj.changed_creatures.mixin.Player;

import net.hhdsj.changed_creatures.network.ChangedCreaturesModVariables;
import net.hhdsj.changed_creatures.util.PlayerDataGetHelper;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin<T extends LivingEntity, M extends EntityModel<T>> {
    @Inject(method = "shouldShowName*", at = @At("HEAD"), cancellable = true)
    protected void hideNameIfNeeded(T entity, CallbackInfoReturnable<Boolean> cir) {
        if (changed_creatures$shouldHideNameTag(entity)) {
            cir.setReturnValue(false);
        }
    }

    @Unique
    private static boolean changed_creatures$shouldHideNameTag(LivingEntity entity) {
        Player player = null;
        if (entity instanceof Player p) {
            player = p;
        } else if (entity instanceof ChangedEntity changed) {
            player = changed.getUnderlyingPlayer();
        }
        if (player == null) return false;
        ChangedCreaturesModVariables.PlayerVariables data = PlayerDataGetHelper.get(player);
        return data.Hide_Player_Name;
    }
}