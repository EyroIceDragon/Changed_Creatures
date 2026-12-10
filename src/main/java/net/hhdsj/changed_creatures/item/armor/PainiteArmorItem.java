package net.hhdsj.changed_creatures.item.armor;

import net.hhdsj.changed_creatures.ChangedCreature;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;

public abstract class PainiteArmorItem extends ArmorItem {

    private static final ArmorMaterial PAINITE_MATERIAL = new ArmorMaterial() {
        @Override public int getDurabilityForType(ArmorItem.@NotNull Type type) {
            return switch (type) {
                case HELMET -> 13 * 45;
                case CHESTPLATE -> 16 * 45;
                case LEGGINGS -> 15 * 45;
                case BOOTS -> 11 * 45;
                default -> 0;
            };
        }
        @Override public int getDefenseForType(ArmorItem.@NotNull Type type) {
            return switch (type) {
                case HELMET -> 4;
                case CHESTPLATE -> 8;
                case LEGGINGS -> 6;
                case BOOTS -> 3;
                default -> 0;
            };
        }
        @Override public int getEnchantmentValue() { return 50; }
        @Override public @NotNull SoundEvent getEquipSound() {
            SoundEvent sound = ForgeRegistries.SOUND_EVENTS.getValue(ChangedCreature.CCRL("item.armor.equip_netherite"));
            return sound != null ? sound : SoundEvents.ARMOR_EQUIP_NETHERITE;
        }
        @Override public @NotNull Ingredient getRepairIngredient() { return Ingredient.of(Items.NETHERITE_INGOT); }
        @Override public @NotNull String getName() { return "painite_armor"; }
        @Override public float getToughness() { return 3f; }
        @Override public float getKnockbackResistance() { return 0.1f; }
    };

    public PainiteArmorItem(ArmorItem.Type type, Item.Properties properties) {
        super(PAINITE_MATERIAL, type, properties);
    }

    @Override public @NotNull EquipmentSlot getEquipmentSlot() { return this.type.getSlot(); }

    public static class Helmet extends PainiteArmorItem {
        public Helmet() {
            super(ArmorItem.Type.HELMET, new Item.Properties());
        }

        @Override
        public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
            return "changed_creatures:textures/models/armor/painite_layer_1.png";
        }
    }

    public static class Chestplate extends PainiteArmorItem {
        public Chestplate() {
            super(ArmorItem.Type.CHESTPLATE, new Item.Properties());
        }

        @Override
        public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
            return "changed_creatures:textures/models/armor/painite_layer_1.png";
        }
    }

    public static class Leggings extends PainiteArmorItem {
        public Leggings() {
            super(ArmorItem.Type.LEGGINGS, new Item.Properties());
        }

        @Override
        public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
            return "changed_creatures:textures/models/armor/painite_layer_2.png";
        }
    }

    public static class Boots extends PainiteArmorItem {
        public Boots() {
            super(ArmorItem.Type.BOOTS, new Item.Properties());
        }

        @Override
        public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
            return "changed_creatures:textures/models/armor/painite_layer_2.png";
        }
    }
}