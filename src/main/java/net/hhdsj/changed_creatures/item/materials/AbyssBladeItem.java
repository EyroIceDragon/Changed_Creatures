package net.hhdsj.changed_creatures.item.materials;

import net.hhdsj.changed_creatures.init.ChangedCreatureModItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;

public class AbyssBladeItem extends SwordItem {
    private static final Tier ABYSS_TIER = new Tier() {
        @Override public int getUses() { return 2400; }
        @Override public float getSpeed() { return 8.0F; }
        @Override public float getAttackDamageBonus() { return 9.0F; }
        @Override public int getLevel() { return 4; }
        @Override public int getEnchantmentValue() { return 18; }
        @Override public Ingredient getRepairIngredient() {
            return Ingredient.of(ChangedCreatureModItems.ABYSS_ALLOY_INGOT.get());
        }
    };

    public AbyssBladeItem() {
        super(ABYSS_TIER, 4, -2.4F, new Item.Properties().fireResistant());
    }
}
