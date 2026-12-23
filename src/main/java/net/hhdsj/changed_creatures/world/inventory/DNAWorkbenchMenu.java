package net.hhdsj.changed_creatures.world.inventory;

import net.hhdsj.changed_creatures.block.DNAWorkBenchEntityBlock;
import net.hhdsj.changed_creatures.init.ChangedCreatureModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.SlotItemHandler;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

public class DNAWorkbenchMenu extends AbstractContainerMenu implements Supplier<Map<Integer, Slot>> {
    public static final int DATA_WORK_TIME = 0;
    public static final int DATA_MAX_WORK_TIME = 1;

    public final static HashMap<String, Object> guistate = new HashMap<>();
    public final Level world;
    public final Player entity;
    public int x, y, z;
    private ContainerLevelAccess access = ContainerLevelAccess.NULL;
    private IItemHandler internal;
    private final Map<Integer, Slot> customSlots = new HashMap<>();
    private final ContainerData data;
    private BlockEntity boundBlockEntity;

    public DNAWorkbenchMenu(int id, Inventory inv, FriendlyByteBuf extraData) {
        this(id, inv, extraData, new SimpleContainerData(2), null);
    }

    public DNAWorkbenchMenu(int id, Inventory inv, FriendlyByteBuf extraData,
                            ContainerData data, @Nullable DNAWorkBenchEntityBlock blockEntity) {
        super(ChangedCreatureModMenus.DNA_WORKBENCH.get(), id);
        this.data = data;
        this.entity = inv.player;
        this.world = inv.player.level();
        this.internal = blockEntity != null ? blockEntity.getItemHandler() : new ItemStackHandler(3);

        BlockPos pos = null;
        if (extraData != null) {
            pos = extraData.readBlockPos();
            this.x = pos.getX();
            this.y = pos.getY();
            this.z = pos.getZ();
            access = ContainerLevelAccess.create(world, pos);
            boundBlockEntity = world.getBlockEntity(pos);
        }

        // 槽位 0/1 可放入，槽位 2 只读（输出）
        this.customSlots.put(0, this.addSlot(new SlotItemHandler(internal, 0, 97, 11)));
        this.customSlots.put(1, this.addSlot(new SlotItemHandler(internal, 1, 97, 46)));
        this.customSlots.put(2, this.addSlot(new SlotItemHandler(internal, 2, 177, 29) {
            @Override public boolean mayPlace(ItemStack stack) { return false; }
        }));

        // 玩家背包
        for (int si = 0; si < 3; ++si)
            for (int sj = 0; sj < 9; ++sj)
                this.addSlot(new Slot(inv, sj + (si + 1) * 9, 89 + 8 + sj * 18, -3 + 84 + si * 18));
        for (int si = 0; si < 9; ++si)
            this.addSlot(new Slot(inv, si, 89 + 8 + si * 18, -3 + 142));

        // 同步进度数据
        this.addDataSlots(data);
    }

    public int getWorkTime() { return data.get(DATA_WORK_TIME); }
    public int getMaxWorkTime() { return Math.max(1, data.get(DATA_MAX_WORK_TIME)); }
    public float getProgress() {
        return Mth.clamp((float) getWorkTime() / (float) getMaxWorkTime(), 0f, 1f);
    }

    @Override
    public boolean stillValid(Player player) {
        if (boundBlockEntity != null) {
            return AbstractContainerMenu.stillValid(access, player, boundBlockEntity.getBlockState().getBlock());
        }
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player playerIn, int index) {
        ItemStack itemstack = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack itemstack1 = slot.getItem();
            itemstack = itemstack1.copy();
            if (index < 3) {
                if (!this.moveItemStackTo(itemstack1, 3, this.slots.size(), true)) return ItemStack.EMPTY;
                slot.onQuickCraft(itemstack1, itemstack);
            } else if (!this.moveItemStackTo(itemstack1, 0, 3, false)) {
                if (index < 3 + 27) {
                    if (!this.moveItemStackTo(itemstack1, 3 + 27, this.slots.size(), true)) return ItemStack.EMPTY;
                } else {
                    if (!this.moveItemStackTo(itemstack1, 3, 3 + 27, false)) return ItemStack.EMPTY;
                }
                return ItemStack.EMPTY;
            }
            if (itemstack1.getCount() == 0) slot.set(ItemStack.EMPTY);
            else slot.setChanged();
            if (itemstack1.getCount() == itemstack.getCount()) return ItemStack.EMPTY;
            slot.onTake(playerIn, itemstack1);
        }
        return itemstack;
    }

    @Override
    public void removed(Player playerIn) {
        super.removed(playerIn);
        if (boundBlockEntity == null && playerIn instanceof ServerPlayer serverPlayer) {
            if (!serverPlayer.isAlive() || serverPlayer.hasDisconnected()) {
                for (int j = 0; j < internal.getSlots(); ++j)
                    playerIn.drop(internal.extractItem(j, internal.getStackInSlot(j).getCount(), false), false);
            } else {
                for (int i = 0; i < internal.getSlots(); ++i)
                    playerIn.getInventory().placeItemBackInInventory(
                            internal.extractItem(i, internal.getStackInSlot(i).getCount(), false));
            }
        }
    }

    @Override
    public Map<Integer, Slot> get() {
        return customSlots;
    }
}