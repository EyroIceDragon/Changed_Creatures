package net.hhdsj.changed_creatures;

import net.hhdsj.changed_creatures.init.ChangedCreatureModBlocks;
import net.hhdsj.changed_creatures.util.PlayerDataGetHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientChatEvent;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ChangedCreature.MODID, value = Dist.CLIENT)
public class DEBUG {
    public static float wingY = 0;
    public static float wingZ = 0;
    private static final boolean DEBUG = true;
    private static final int RADIUS = 6;

    // ============ 客户端：玩家发送聊天时触发 ============
    @SubscribeEvent
    public static void onClientChat(ClientChatEvent event) {
        if (!DEBUG) return;
        String raw = event.getMessage();
        if (raw == null) return;
        handleClientSide(raw.trim());
    }

    @SubscribeEvent
    public static void onClientChatReceived(ClientChatReceivedEvent event) {
        if (!DEBUG) return;
        String raw = event.getMessage().getString();
        if (raw == null) return;
        // 只对玩家自己发送的消息做处理（避免系统消息误触）
        var player = net.minecraft.client.Minecraft.getInstance().player;
        if (player != null) {
            String name = player.getGameProfile().getName();
            if (!raw.startsWith("<" + name + ">") && !raw.equals(name)) {
                // 收到的不是自己发的（格式取决于聊天类型），跳过
                // 若你的聊天格式被其他 mod 改过，这里可能匹配不到，
                // 那就干脆删掉这段，只留 ClientChatEvent。
            }
        }
        // handleClientSide(raw.trim());  // 默认注释，需要时打开
    }

    /** 纯客户端的测试命令：只改渲染参数 */
    private static void handleClientSide(String msg) {
        if ("test2-0".equals(msg)) wingY += 0.1f;
        if ("test2-1".equals(msg)) wingY -= 0.1f;
        if ("test3-0".equals(msg)) wingZ += 0.1f;
        if ("test3-1".equals(msg)) wingZ -= 0.1f;

        if (msg.startsWith("test2") || msg.startsWith("test3")) {
            System.out.println("[Client] wingY=" + wingY + ", wingZ=" + wingZ);
        }
    }

    // ============ 服务端（单人游戏=集成服务器）：改方块/玩家数据 ============
    @SubscribeEvent
    public static void onServerChat(ServerChatEvent event) {
        if (!DEBUG) return;
        String raw = event.getRawText();
        if (raw == null) return;
        String msg = raw.trim();

        if ("test".equals(msg)) {
            doSomethingOnce(event.getPlayer());
        }

        if ("test1".equals(msg)) {
            ServerPlayer player = event.getPlayer();
            PlayerDataGetHelper.SetPlayerCanFly(player, !PlayerDataGetHelper.GetPlayerCanFly(player));
            System.out.println("[Server] CanFly = " + PlayerDataGetHelper.GetPlayerCanFly(player));
        }

        if ("test1-1".equals(msg)) {
            ServerPlayer player = event.getPlayer();
            PlayerDataGetHelper.SetPlayerCanGliding(player, !PlayerDataGetHelper.GetPlayerCanGliding(player));
            System.out.println("[Server] CanGliding = " + PlayerDataGetHelper.GetPlayerCanGliding(player));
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