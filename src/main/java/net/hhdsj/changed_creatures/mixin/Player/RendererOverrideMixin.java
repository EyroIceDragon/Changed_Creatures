package net.hhdsj.changed_creatures.mixin.Player;

import net.hhdsj.changed_creatures.client.appearance.AppearancePreview;
import net.ltxprogrammer.changed.client.RendererOverride;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Mixin(value = RendererOverride.class,remap = false)
public abstract class RendererOverrideMixin {
    @Inject(method = "getRenderer", at = @At("HEAD"), cancellable = true)
    private static <T extends Entity> void getRenderer(T entity, EntityRenderer<? super T> baseRenderer, CallbackInfoReturnable<Optional<EntityRenderer<? super T>>> cir) {
        if (entity instanceof AbstractClientPlayer player) {
            if (ProcessTransfur.getPlayerTransfurVariant(player) == null) return;
            AppearancePreview.Settings appearance = AppearancePreview.get(player);
            if (!appearance.humanDisguiseEnabled()) return;
            cir.setReturnValue(Optional.empty());
        }
    }
}