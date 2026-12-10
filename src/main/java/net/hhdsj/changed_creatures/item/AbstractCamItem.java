package net.hhdsj.changed_creatures.item;

import net.hhdsj.changed_creatures.network.ChangedCreaturesModVariables;
import net.hhdsj.changed_creatures.util.PlayerDataGetHelper;
import net.hhdsj.changed_creatures.util.ProgressTransfurExt;
import net.ltxprogrammer.changed.entity.TransfurCause;
import net.ltxprogrammer.changed.entity.variant.TransfurVariantInstance;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.ltxprogrammer.changed.util.CameraUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class AbstractCamItem extends Item {
    private static final double ATTRACT_RADIUS = 16.0D;
    private static final double LOOK_STRENGTH = 0.5D;

    public AbstractCamItem(Properties p_41383_) {
        super(p_41383_);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotIndex, boolean isSelected) {
        super.inventoryTick(stack, level, entity, slotIndex, isSelected);
        if (level.isClientSide) {
            return;
        }

        if (entity instanceof Player player) {
            if (ProcessTransfur.getPlayerTransfurVariant(player) == null) return;
            if (player.isCreative() || player.isSpectator()) return;
            boolean isInMainHand = ItemStack.isSameItemSameTags(player.getMainHandItem(), stack);
            boolean isInOffHand = ItemStack.isSameItemSameTags(player.getOffhandItem(), stack);

            if (isInMainHand || isInOffHand) {
                handleInHandTick(player, stack);
            } else {
                handleInInventoryTick(player, stack);
            }
        }
    }

    @Override
    public boolean onEntityItemUpdate(ItemStack stack, ItemEntity entity) {
        Level level = entity.level();

        if (!level.isClientSide) {
            attractEntitiesToLookAtItem(level, entity);
        }

        return super.onEntityItemUpdate(stack, entity);
    }

    private void handleInHandTick(Player player, ItemStack stack) {
        if (player.tickCount % 5 == 0) {
            ProgressTransfurExt.tf(player, 1.5f, "changed_creatures:form_latex_crystal_jelly_dragon", TransfurCause.FACE_HAZARD);
            player.displayClientMessage(Component.literal("你感到身体变的奇怪了").withStyle((style -> {
                Style returnStyle = style.withColor(ChatFormatting.BLUE);
                returnStyle = returnStyle.withItalic(true);
                return returnStyle;
            })), true);
        }
    }

    private void handleInInventoryTick(Player player, ItemStack stack) {
        ProgressTransfurExt.tf(player, 0.1f, "changed_creatures:form_latex_crystal_jelly_dragon", TransfurCause.FACE_HAZARD);
        ChangedCreaturesModVariables.PlayerVariables data = PlayerDataGetHelper.get(player);
        data.Crystal_Jelly_Infection = true;
    }

    private void attractEntitiesToLookAtItem(Level level, ItemEntity itemEntity) {
        if (itemEntity == null || !itemEntity.isAlive() || level == null) {
            return;
        }
        AABB bounds = AABB.ofSize(itemEntity.position(), ATTRACT_RADIUS, ATTRACT_RADIUS, ATTRACT_RADIUS);

        level.getEntitiesOfClass(Player.class, bounds, player -> player != itemEntity.getOwner() &&
                player.isAlive() &&
                player.distanceToSqr(itemEntity) <= ATTRACT_RADIUS * ATTRACT_RADIUS).forEach(player -> {
            try {
                TransfurVariantInstance<?> variant = ProcessTransfur.getPlayerTransfurVariant(player);
                if (variant != null) {
                    return;
                }
                Vec3 direction = itemEntity.position().subtract(player.position()).normalize();
                CameraUtil.tugEntityLookDirection(player, direction, LOOK_STRENGTH);
            } catch (Exception ignored) {}
        });
    }
}
