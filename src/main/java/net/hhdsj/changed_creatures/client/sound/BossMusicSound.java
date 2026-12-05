package net.hhdsj.changed_creatures.client.sound;

import net.hhdsj.changed_creatures.entity.dragon.boss.AbyssNightmareDragonBeastBossEntity;
import net.hhdsj.changed_creatures.init.ChangedCreatureModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;

public class BossMusicSound extends AbstractTickableSoundInstance {
    private final AbyssNightmareDragonBeastBossEntity boss;

    public BossMusicSound(AbyssNightmareDragonBeastBossEntity boss) {
        // 将 RECORDS 改为 MUSIC（受“音乐”音量控制）或 MASTER（受主音量控制）
        super(ChangedCreatureModSounds.ALPHA_BOSS_FIGHT_MUSIC_0.get(), SoundSource.MUSIC, RandomSource.create());
        this.boss = boss;
        this.looping = true;
        this.delay = 0;
        this.volume = 1.0F;
        this.pitch = 1.0F;
        this.attenuation = Attenuation.NONE; // 全图无衰减播放
        this.relative = false;
        this.x = boss.getX();
        this.y = boss.getY();
        this.z = boss.getZ();
    }

    @Override
    public void tick() {
        // 【注意】：绝对不要写 super.tick(); 否则会编译报错！

        LocalPlayer player = Minecraft.getInstance().player;
        // 如果玩家死亡、跨维度、或者 Boss 死了，立刻停止播放
        if (player == null || !boss.isAlive() || !player.level().equals(boss.level())) {
            this.stop();
            return;
        }

        // 实时更新音源坐标
        this.x = (float) boss.getX();
        this.y = (float) boss.getY();
        this.z = (float) boss.getZ();
    }

    public boolean isSameBoss(AbyssNightmareDragonBeastBossEntity other) {
        return this.boss.level() == other.level()
                && this.boss.getUUID().equals(other.getUUID());
    }
}