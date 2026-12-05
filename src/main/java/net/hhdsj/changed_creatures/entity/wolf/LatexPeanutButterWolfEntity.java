package net.hhdsj.changed_creatures.entity.wolf;

import net.ltxprogrammer.changed.entity.TransfurMode;
import net.ltxprogrammer.changed.entity.beast.AbstractLatexWolf;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class LatexPeanutButterWolfEntity extends AbstractLatexWolf {

    public LatexPeanutButterWolfEntity(EntityType<? extends AbstractLatexWolf> p_19870_, Level p_19871_) {
        super(p_19870_, p_19871_);
    }

    @Override
    public TransfurMode getTransfurMode() {
        return TransfurMode.ABSORPTION;
    }
}
