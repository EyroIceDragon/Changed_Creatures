package net.hhdsj.changed_creatures.mixin.Player;

import net.hhdsj.changed_creatures.client.animation.WingFlightAnimation;
import net.hhdsj.changed_creatures.util.PlayerDataGetHelper;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public class CameraMixin {

    @Shadow
    private Vec3 position;

    @Inject(method = "setup", at = @At("RETURN"))
    private void changedcreatures$bobCameraY(BlockGetter level, Entity entity, boolean detached,
                                             boolean thirdPerson, float partialTick, CallbackInfo ci) {
        if (!(entity instanceof Player player)) return;

        if (!WingFlightAnimation.isPoweredFlightPose(player)) return;
        if (!PlayerDataGetHelper.GetPlayerWingsVisible(player)) return;
        float ageInTicks = player.tickCount + partialTick;
        double yOffset = WingFlightAnimation.getVerticalOffset(ageInTicks);
        this.position = this.position.add(0.0, yOffset, 0.0);
    }
}