package net.hhdsj.changed_creatures.mixin.Player;

import com.mojang.blaze3d.vertex.PoseStack;
import net.hhdsj.changed_creatures.client.appearance.PlayerDisguiseClientHandler;
import net.ltxprogrammer.changed.client.FormRenderHandler;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@OnlyIn(Dist.CLIENT)
@Mixin(FormRenderHandler.class)
public abstract class DisguiseHandMixin {
    @Inject(method = "maybeRenderHand(Lnet/minecraft/client/renderer/entity/player/PlayerRenderer;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/client/player/AbstractClientPlayer;Lnet/minecraft/client/model/geom/ModelPart;Lnet/minecraft/client/model/geom/ModelPart;)Z", at = @At("HEAD"), cancellable = true, remap = false)
    private static void changedCreatures$renderDisguisedHand(
            PlayerRenderer playerRenderer, PoseStack stack, MultiBufferSource buffer, int light,
            AbstractClientPlayer player, ModelPart arm, ModelPart sleeve,
            CallbackInfoReturnable<Boolean> callback) {
        if (PlayerDisguiseClientHandler.renderDisguisedHand(
                playerRenderer, stack, buffer, light, player, arm)) {
            callback.setReturnValue(true);
        }
    }
}