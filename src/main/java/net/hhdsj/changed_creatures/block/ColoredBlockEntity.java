package net.hhdsj.changed_creatures.block;

import net.hhdsj.changed_creatures.init.ChangedCreatureBlockEntities;
import net.hhdsj.changed_creatures.util.ColorUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class ColoredBlockEntity extends BlockEntity {
    private String transfurVariantId = "";
    private int color = 0xFFFFFF;

    public ColoredBlockEntity(BlockPos pos, BlockState state) {
        super(ChangedCreatureBlockEntities.COLORED_BLOCK_ENTITY.get(), pos, state);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("Color", this.color);
        tag.putString("TransfurVariantId", this.transfurVariantId);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("Color")) this.color = tag.getInt("Color");
        if (tag.contains("TransfurVariantId")) this.transfurVariantId = tag.getString("TransfurVariantId");
    }

    public void setTransfurVariant(String variantId) {
        this.transfurVariantId = (variantId == null) ? "" : variantId;
        if (!this.transfurVariantId.isEmpty()) {
            this.color = ColorUtil.getChangedModColor(this.transfurVariantId);
        } else {
            this.color = 0xFFFFFF;
        }

        this.setChanged();
        if (this.level != null && !this.level.isClientSide) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), Block.UPDATE_ALL);
        }
    }

    public String getTransfurVariant() {
        if (this.transfurVariantId == null || this.transfurVariantId.isEmpty()) {
            return null;
        }
        return this.transfurVariantId;
    }

    public int getColor() {
        return color;
    }

    public void setColor(int color) {
        this.color = color;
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
}