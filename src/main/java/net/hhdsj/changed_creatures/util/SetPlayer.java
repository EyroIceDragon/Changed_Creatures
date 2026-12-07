package net.hhdsj.changed_creatures.util;

import net.minecraft.world.entity.player.Player;

public class SetPlayer {
    public static void toggleDisguise(Player player, boolean disguise) {
        if (!player.level().isClientSide()) {
            if (disguise) {
                player.addTag("is_disguise");
            } else {
                player.removeTag("is_disguise");
            }
            player.refreshDimensions();
        }
    }
}
