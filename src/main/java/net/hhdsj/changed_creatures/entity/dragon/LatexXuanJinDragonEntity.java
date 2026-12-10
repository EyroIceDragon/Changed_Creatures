package net.hhdsj.changed_creatures.entity.dragon;

import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.TransfurCause;
import net.ltxprogrammer.changed.entity.TransfurMode;
import net.ltxprogrammer.changed.entity.beast.AbstractFlyingCapableEntity;
import net.ltxprogrammer.changed.entity.beast.WingedEntity;
import net.ltxprogrammer.changed.util.Color3;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class LatexXuanJinDragonEntity extends AbstractFlyingCapableEntity implements WingedEntity {

    public LatexXuanJinDragonEntity(EntityType<? extends ChangedEntity> type, Level level) {
        super(type, level);
    }

    @Override
    public TransfurMode getTransfurMode() {
        return TransfurMode.NONE;
    }

    @Override
    public Color3 getTransfurColor(TransfurCause cause) {
        return Color3.getColor("#1c2126");
    }

    @Override
    public WingedEntity.WingDesign getWingDesign() {
        return WingDesign.WEBBED_GOLDEN;
    }
}
