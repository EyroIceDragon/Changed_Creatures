package net.hhdsj.changed_creatures.entity.dragon.boss;

public interface AbyssNightmareIdleAction {
    IdleAction getIdleAction();

    enum IdleAction {
        NONE,
        SIT,
        LIE
    }
}
