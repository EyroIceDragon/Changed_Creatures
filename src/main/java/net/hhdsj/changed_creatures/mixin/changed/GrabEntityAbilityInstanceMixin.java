package net.hhdsj.changed_creatures.mixin.changed;


import net.ltxprogrammer.changed.ability.active.GrabEntityAbilityInstance;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

@Mixin(value = GrabEntityAbilityInstance.class, remap = false)
public abstract class GrabEntityAbilityInstanceMixin {

    // 直接访问 public 的 grabbedEntity 字段
    @Shadow public LivingEntity grabbedEntity;

    @Inject(method = "readData", at = @At("RETURN"))
    private void afterReadData(CompoundTag tag, CallbackInfo ci) {
        if (!tag.contains("GrabbedEntity")) {
            return;
        }

        // 1. 从 NBT 中读取被抓玩家的 UUID
        UUID targetUuid = tag.getUUID("GrabbedEntity");

        // 2. 在客户端世界中直接按 UUID 查找玩家，完全无视距离限制
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;

        Player target = mc.level.getPlayerByUUID(targetUuid);
        if (target != null && target.isAlive()) {
            // 3. 强制覆盖 grabbedEntity，确保客户端动画系统拿到正确数据
            this.grabbedEntity = target;
        }
    }
}