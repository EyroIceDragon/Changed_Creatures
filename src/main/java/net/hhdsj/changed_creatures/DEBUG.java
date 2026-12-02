package net.hhdsj.changed_creatures;

import net.hhdsj.changed_creatures.init.ChangedCreatureModBlocks;
import net.hhdsj.changed_creatures.init.ChangedCreatureModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ChangedCreature.MODID)
public class DEBUG {
    private static final boolean DEBUG = true;
    private static final int RADIUS = 6;

    @SubscribeEvent
    public static void onServerChat(ServerChatEvent event) {
        if (!DEBUG) return;

        String raw = event.getRawText();
        if (raw == null) return;

        if ("test".equals(raw.trim())) {
            doSomethingOnce(event.getPlayer());
        }

        if ("test1".equals(raw.trim())) {
            ServerPlayer player = event.getPlayer();
            player.playSound(ChangedCreatureModSounds.ALPHA_BOSS_FIGHT_MUSIC_0.get());
        }
    }

    private static void doSomethingOnce(ServerPlayer player) {
        Level level = player.level();
        BlockPos centerPos = player.blockPosition();
        int centerY = centerPos.getY();
        boolean succeeded = false;

        for (int dx = -RADIUS; dx <= RADIUS; dx++) {
            for (int dz = -RADIUS; dz <= RADIUS; dz++) {
                if (dx * dx + dz * dz > RADIUS * RADIUS) continue;
                if (dx == 0 && dz == 0) continue; // 防止把玩家自己卡住

                BlockPos targetPos = new BlockPos(
                        centerPos.getX() + dx, centerY, centerPos.getZ() + dz);

                if (level.getBlockState(targetPos).isAir()
                        && !level.getBlockState(targetPos.below()).isAir()) {
                    level.setBlock(targetPos,
                            ChangedCreatureModBlocks.LATEX_MOLTEN_CRYSTAL.get().defaultBlockState(),
                            Block.UPDATE_ALL);
                    succeeded = true;
                }
            }
        }

        if (succeeded) {
            ((ServerLevel) level).sendParticles(
                    ParticleTypes.SNOWFLAKE,
                    player.getX(), player.getY() + 0.5, player.getZ(),
                    200, 5, 0.5, 5, 0.1);
        }
    }
}