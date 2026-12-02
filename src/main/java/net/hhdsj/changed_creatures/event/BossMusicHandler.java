package net.hhdsj.changed_creatures.event;

import net.hhdsj.changed_creatures.ChangedCreature;
import net.hhdsj.changed_creatures.client.sound.BossMusicSound;
import net.hhdsj.changed_creatures.entity.boss.AbyssNightmareDragonBeastBossEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ChangedCreature.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class BossMusicHandler {
    private static BossMusicSound currentMusic = null;
    private static int currentBossId = -1;

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null) {
            stopMusic();
            return;
        }

        AbyssNightmareDragonBeastBossEntity nearbyBoss = null;

        // 临时把范围放大到 200，防止刚好卡在边缘没触发
        for (AbyssNightmareDragonBeastBossEntity boss : mc.level.getEntitiesOfClass(
                AbyssNightmareDragonBeastBossEntity.class, player.getBoundingBox().inflate(200.0D))) {
            if (boss.isAlive()) {
                double dist = Math.sqrt(player.distanceToSqr(boss));

                // 【调试日志】：按 F3 看自己坐标，看控制台输出
                 System.out.println("发现 Boss! 距离玩家: " + dist + " 格");

                // 如果距离在 96 - 128 格内
                if (dist >= 96.0D && dist <= 128.0D) {
                    nearbyBoss = boss;
                    break;
                }
            }
        }

        if (nearbyBoss != null) {
            if (currentMusic == null || currentBossId != nearbyBoss.getId()) {
                stopMusic();
                currentMusic = new BossMusicSound(nearbyBoss);
                mc.getSoundManager().play(currentMusic);
                currentBossId = nearbyBoss.getId();
                System.out.println(">>> 开始播放深渊梦魇 BGM! 距离: " + Math.sqrt(player.distanceToSqr(nearbyBoss)));
            }
        } else {
            stopMusic();
        }
    }

    private static void stopMusic() {
        if (currentMusic != null) {
            Minecraft.getInstance().getSoundManager().stop(currentMusic);
            currentMusic = null;
            currentBossId = -1;
            System.out.println(">>> 停止播放 BGM");
        }
    }
}