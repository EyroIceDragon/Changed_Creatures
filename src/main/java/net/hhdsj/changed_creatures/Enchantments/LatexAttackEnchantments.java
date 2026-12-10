package net.hhdsj.changed_creatures.Enchantments;

import net.ltxprogrammer.changed.entity.PlayerDataExtension;
import net.ltxprogrammer.changed.entity.variant.TransfurVariantInstance;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import org.jetbrains.annotations.NotNull;

public class LatexAttackEnchantments extends Enchantment {
    public LatexAttackEnchantments() {
        super(Enchantment.Rarity.RARE, EnchantmentCategory.WEAPON, new EquipmentSlot[]{EquipmentSlot.MAINHAND});
    }

    @Override
    public void doPostAttack(@NotNull LivingEntity attacker, @NotNull Entity target, int level) {
        TransfurVariantInstance<?> transfurVariant = null;
        if (attacker instanceof Player attackerPlayer) {
            transfurVariant = ProcessTransfur.getPlayerTransfurVariant(attackerPlayer);
        }
        if (target instanceof Player player) {
            if (!ProcessTransfur.isPlayerTransfurred(player)) {
                float currentProgress = ProcessTransfur.getPlayerTransfurProgress(player);
                if (currentProgress < 1.0f) {
                    if ((player instanceof PlayerDataExtension ext) && transfurVariant != null) {
                       ext.setTransfurVariant(transfurVariant);
                    }
                    ProcessTransfur.setPlayerTransfurProgress(player, Math.min(1.0f, currentProgress + 0.1f * level));
                }
            }
        }
        super.doPostAttack(attacker, target, level);
    }
}
