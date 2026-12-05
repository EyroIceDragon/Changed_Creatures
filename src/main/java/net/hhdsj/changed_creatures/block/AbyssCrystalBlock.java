package net.hhdsj.changed_creatures.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class AbyssCrystalBlock extends Block {
    public AbyssCrystalBlock() {
        super(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK)
                .strength(5.0F, 12.0F)
                .lightLevel(state -> 9));
    }
}
