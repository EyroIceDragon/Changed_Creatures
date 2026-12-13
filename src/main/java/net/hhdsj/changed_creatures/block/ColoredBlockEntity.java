package net.hhdsj.changed_creatures.block;

import net.hhdsj.changed_creatures.init.ChangedCreatureBlockEntities;
import net.hhdsj.changed_creatures.util.ColorUtil;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.List;

public class ColoredBlockEntity extends BlockEntity {
    //这是一个BlockEntity类
    private int time = 0;
    private String transfurVariantId = "";
    private int color = 0xFFFFFF;

    public ColoredBlockEntity(BlockPos pos, BlockState state) {
        super(ChangedCreatureBlockEntities.COLORED_BLOCK_ENTITY.get(), pos, state);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("Color", color);
        tag.putString("TransfurVariantId", transfurVariantId);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("Color")) color = tag.getInt("Color");
        if (tag.contains("TransfurVariantId")) transfurVariantId = tag.getString("TransfurVariantId");
    }

    public void setTransfurVariant(String variantId) {
        this.transfurVariantId = (variantId == null) ? "" : variantId;
        if (!this.transfurVariantId.isEmpty()) {
            this.color = ColorUtil.getChangedModColor(this.transfurVariantId);
        } else {
            this.color = 0xFFFFFF;
        }

        this.setChanged();

        if (this.level != null) {
            if (!this.level.isClientSide) {
                this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), Block.UPDATE_ALL);
            }

            this.level.updateNeighborsAt(this.worldPosition, this.getBlockState().getBlock());

            if (this.level.isClientSide) {
                this.level.setBlocksDirty(this.worldPosition, this.getBlockState(), this.getBlockState());
            }
            System.out.println("刷新Data");
        }
    }

    @Override
    public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket pkt) {
        CompoundTag tag = pkt.getTag();
        if (tag != null) {
            load(tag);
            if (this.level != null && this.level.isClientSide) {
                this.level.setBlocksDirty(this.worldPosition, this.getBlockState(), this.getBlockState());
            }
        }
    }

    public String getTransfurVariant() {
        if (this.transfurVariantId == null || this.transfurVariantId.isEmpty()) {
            return null;
        }
        return this.transfurVariantId;
    }

    public int getColor() {
        return this.color;
    }

    public void setColor(int colors) {
        this.color = colors;
        this.setChanged();
        if (this.level != null && !this.level.isClientSide) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), Block.UPDATE_ALL);
        }
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = super.getUpdateTag();
        saveAdditional(tag);
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, ColoredBlockEntity be) {
        if (level.getGameTime() % 60 != 0) return;

        AABB checkBox = new AABB(
                pos.getX() + 0.1, pos.getY(), pos.getZ() + 0.1,
                pos.getX() + 0.9, pos.getY() + 1.5, pos.getZ() + 0.9
        );

        List<LivingEntity> livingEntityOnTop = level.getEntitiesOfClass(LivingEntity.class, checkBox, livingEntity -> !livingEntity.isSpectator());

        if (livingEntityOnTop.isEmpty()) {
            be.time = 0;
            return;
        }

        boolean foundValidlivingEntity = false;
        for (LivingEntity livingEntity : livingEntityOnTop) {
            System.out.println(livingEntity.getName().getString() + " 正站在方块上");
            if (livingEntity.getY() >= pos.getY() + 0.9) {
                TransfurVariant<?> instance = TransfurVariant.getEntityVariant(livingEntity);
                if (instance != null) {
                    foundValidlivingEntity = true;

                    be.time++;
                    if (be.time >= 3) {
                        String variantId = instance.getFormId().toString();
                        if (!variantId.equals(be.transfurVariantId)) {
                            be.setTransfurVariant(variantId);
                            System.out.println("变体: " + variantId);
                        }
                        be.time = 0;
                    }
                }
            }
        }
        if (!foundValidlivingEntity) {
            be.time = 0;
        }
    }
}