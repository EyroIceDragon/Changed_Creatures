package net.hhdsj.changed_creatures.mixin.Player;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.hhdsj.changed_creatures.util.PlayerDataGetHelper;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LocalPlayer.class)
public class LocalPlayerMixin{

    @WrapOperation(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;canElytraFly(Lnet/minecraft/world/entity/LivingEntity;)Z", remap = false))
    private boolean canElytraFly(ItemStack stack, LivingEntity entity, Operation<Boolean> original) {
        boolean vanillaResult = original.call(stack, entity);
        if (entity instanceof Player player) {
            if (PlayerDataGetHelper.GetPlayerCanFly(player) && PlayerDataGetHelper.GetPlayerCanGliding(player)) {
                return true;
            }
        }
        return vanillaResult;
    }
}
