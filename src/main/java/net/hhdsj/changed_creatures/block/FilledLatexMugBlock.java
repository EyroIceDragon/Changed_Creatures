package net.hhdsj.changed_creatures.block;

import net.hhdsj.changed_creatures.init.ChangedCreatureModItems;
import net.hhdsj.changed_creatures.item.LatexFilledAllMugItem; // 引入物品类
import net.ltxprogrammer.changed.block.FilledMugBlock;
import net.ltxprogrammer.changed.init.ChangedBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

import javax.annotation.Nullable;
import java.util.List;

public class FilledLatexMugBlock extends FilledMugBlock implements EntityBlock {

    public FilledLatexMugBlock() {
        super(false);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ColoredBlockEntity(pos, state);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);

        if (!level.isClientSide) {
            if (level.getBlockEntity(pos) instanceof ColoredBlockEntity blockEntity) {
                if (stack.hasTag() && stack.getTag() != null){
                    if (stack.getTag().contains("form_variant")){
                        String variant = stack.getTag().getString("form_variant");
                        System.out.println("成功放置物品A: 已克隆tag到方块");
                        blockEntity.setTransfurVariant(variant);
                    }
                }
            }
        }
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        ItemStack drop = new ItemStack(ChangedBlocks.MUG.get().asItem());

        BlockEntity be = params.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        if (be instanceof ColoredBlockEntity coloredBe) {
            String variant = coloredBe.getTransfurVariant();

            if (variant != null && !variant.isEmpty()) {
                drop = new ItemStack(ChangedCreatureModItems.LATEX_FILLED_ALL_MUG_ITEM.get());
                CompoundTag tag = drop.getOrCreateTag();

                tag.putString(LatexFilledAllMugItem.NBT_FORM_VARIANT, variant);
                CompoundTag beTag = tag.getCompound("BlockEntityTag");
                beTag.putString("TransfurVariantId", variant);
                tag.put("BlockEntityTag", beTag);

                System.out.println("已成功破坏方块,完成tag克隆 :" + tag);
            }
        }

        return List.of(drop);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : (lvl, pos, st, be) -> {
            if (be instanceof ColoredBlockEntity coloredBe) {
                ColoredBlockEntity.tick(lvl, pos, st, coloredBe);
            }
        };
    }
}