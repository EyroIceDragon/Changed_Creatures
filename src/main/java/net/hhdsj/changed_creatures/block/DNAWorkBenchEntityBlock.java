package net.hhdsj.changed_creatures.block;

import io.netty.buffer.Unpooled;
import net.hhdsj.changed_creatures.init.ChangedCreatureBlockEntities;
import net.hhdsj.changed_creatures.init.ChangedCreatureModItems;
import net.hhdsj.changed_creatures.util.DNAUtil;
import net.hhdsj.changed_creatures.world.inventory.DNAWorkbenchMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

public class DNAWorkBenchEntityBlock extends BlockEntity implements MenuProvider {
    private int workTime = 0;
    private int maxWorkTime = 3200;

    public int getWorkTime() { return workTime; }
    public int getMaxWorkTime() { return maxWorkTime; }
    public void setWorkTime(int t) { this.workTime = t; }
    public void setMaxWorkTime(int t) { this.maxWorkTime = t; }

    private final ItemStackHandler itemHandler = new ItemStackHandler(3) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }

        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            if (slot == 2) return false;
            return super.isItemValid(slot, stack);
        }
    };

    private final LazyOptional<ItemStackHandler> handler = LazyOptional.of(() -> itemHandler);

    public DNAWorkBenchEntityBlock(BlockPos pos, BlockState state) {
        super(ChangedCreatureBlockEntities.DNA_WORKBENCH_BLOCK_ENTITY.get(), pos, state);
    }
    public static void tick(Level level, BlockPos pos, BlockState state, DNAWorkBenchEntityBlock be) {
        if (level.isClientSide) return;
        ItemStack input0 = be.getItemHandler().getStackInSlot(0);
        ItemStack input1 = be.getItemHandler().getStackInSlot(1);
        ItemStack output = be.getItemHandler().getStackInSlot(2);
        if (!output.isEmpty()) return;
        if (be.workTime >= be.maxWorkTime) {
            if (!input0.isEmpty() && input0.getItem() == ChangedCreatureModItems.LATEX_BASE_ITEM.get()) {
                if (!input1.isEmpty() && input1.getItem() == ChangedCreatureModItems.LATEX_BASE_ITEM.get()) {
                    if (!Objects.requireNonNull(DNAUtil.getVariantId(input0)).isEmpty() &&
                            Objects.equals(DNAUtil.getVariantId(input0), DNAUtil.getVariantId(input1))) {
                        ItemStack dna_base = new ItemStack(ChangedCreatureModItems.LATEX_BASE_ITEM.get());
                        DNAUtil.inheritDnaPairs(input0, input1, dna_base, level.getRandom());
                        System.out.println(DNAUtil.loadDnaPairs(dna_base));
                        DNAUtil.setVariant(dna_base,DNAUtil.getVariantId(input0));
                        be.getItemHandler().setStackInSlot(2, dna_base);
                        DNAUtil.cleanEmptyDna(input0);
                        DNAUtil.cleanEmptyDna(input1);
                        be.getItemHandler().setStackInSlot(0, input0);
                        be.getItemHandler().setStackInSlot(1, input1);
                    }
                } else {
                    return;
                }
            }
        }
        if (be.workTime < be.maxWorkTime) {
            be.workTime += 200;
            be.setChanged();
        }else{
            be.workTime = 0;
        }
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.changed_creatures.dna_workbench");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        buf.writeBlockPos(this.worldPosition);
        return new DNAWorkbenchMenu(id, inv, buf, new ContainerData() {
            @Override public int get(int i) {
                return i == DNAWorkbenchMenu.DATA_WORK_TIME ? workTime : maxWorkTime;
            }
            @Override public void set(int i, int v) {
                if (i == DNAWorkbenchMenu.DATA_WORK_TIME) workTime = v;
                else maxWorkTime = v;
            }
            @Override public int getCount() { return 2; }
        }, this);
    }

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER) {
            return handler.cast();
        }
        return super.getCapability(cap, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        handler.invalidate();
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("inventory", itemHandler.serializeNBT());
        tag.putInt("workTime", workTime);
        tag.putInt("maxWorkTime", maxWorkTime);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("inventory")) {
            itemHandler.deserializeNBT(tag.getCompound("inventory"));
        }
        workTime = tag.getInt("workTime");
        maxWorkTime = tag.getInt("maxWorkTime");
    }

    public ItemStackHandler getItemHandler() {
        return itemHandler;
    }
}