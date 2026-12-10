package net.hhdsj.changed_creatures.event.client;

import net.hhdsj.changed_creatures.ChangedCreature;
import net.hhdsj.changed_creatures.client.sound.BossMusicSound;
import net.hhdsj.changed_creatures.entity.dragon.boss.AbyssNightmareDragonBeastBossEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ChangedCreature.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class BossMusicHandler {
    private static final double MUSIC_RANGE = 128.0D;
    private static BossMusicSound currentMusic = null;

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null) {
            stopMusic();
            return;
        }

        if (currentMusic != null && !mc.getSoundManager().isActive(currentMusic)) {
            currentMusic = null;
        }

        AbyssNightmareDragonBeastBossEntity nearbyBoss = mc.level.getEntitiesOfClass(
                        AbyssNightmareDragonBeastBossEntity.class,
                        player.getBoundingBox().inflate(MUSIC_RANGE),
                        boss -> boss.isAlive() && boss.isMain()
                                && player.distanceToSqr(boss) <= MUSIC_RANGE * MUSIC_RANGE)
                .stream()
                .min((first, second) -> Double.compare(
                        player.distanceToSqr(first), player.distanceToSqr(second)))
                .orElse(null);

        if (nearbyBoss != null) {
            if (currentMusic == null || !currentMusic.isSameBoss(nearbyBoss)) {
                stopMusic();
                currentMusic = new BossMusicSound(nearbyBoss);
                mc.getSoundManager().play(currentMusic);
            }
        } else {
            stopMusic();
        }
    }

    private static void stopMusic() {
        if (currentMusic != null) {
            Minecraft.getInstance().getSoundManager().stop(currentMusic);
            currentMusic = null;
        }
    }
}