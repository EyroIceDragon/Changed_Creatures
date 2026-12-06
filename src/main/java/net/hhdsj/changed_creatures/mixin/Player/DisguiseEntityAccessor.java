package net.hhdsj.changed_creatures.mixin.Player;

import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Entity.class)
public interface DisguiseEntityAccessor {
    @Invoker("setSharedFlag")
    void changedCreatures$setSharedFlag(int flag, boolean value);
}