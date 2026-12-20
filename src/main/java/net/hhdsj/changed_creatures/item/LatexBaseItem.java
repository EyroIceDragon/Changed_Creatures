package net.hhdsj.changed_creatures.item;

import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class LatexBaseItem extends Item {

    // ======== NBT 键 ========
    private static final String NBT_FORM_VARIANT   = "form_variant";
    private static final String NBT_FORM_DNA_PAIRS = "form_dna_pairs";

    // ======== DNA 14 键常量 ========
    public  static final int    DNA_SLOT_COUNT = 14;
    private static final String DNA_KEY_PREFIX = "pair_";
    public  static final List<String> DNA_PAIRS = List.of("A-T", "T-A", "C-G", "G-C");

    public LatexBaseItem() {
        super(new Properties().rarity(Rarity.RARE));
    }

    @Override
    public int getMaxStackSize(ItemStack stack) {
        return hasVariant(stack) ? 4 : 16;
    }

    // ======== Tooltip ========
    @Override
    public void appendHoverText(@NotNull ItemStack itemstack, @Nullable Level world,
                                @NotNull List<Component> list, @NotNull TooltipFlag flag) {
        super.appendHoverText(itemstack, world, list, flag);
        String variantDescId = getVariantDescIDFromStack(itemstack);
        if (variantDescId != null) {
            list.add(Component.translatable("item.changed_creatures.latex_mug.show4",
                    Component.translatable(variantDescId)));
        } else {
            list.add(Component.translatable("item.changed_creatures.latex_mug.show3"));
        }
    }

    // ======== 形态（variant）读写 ========
    public static void setVariant(ItemStack stack, @Nullable String variantId) {
        CompoundTag tag = stack.getOrCreateTag();
        if (variantId == null || variantId.isEmpty()) {
            tag.remove(NBT_FORM_VARIANT);
            if (tag.isEmpty()) stack.setTag(null);
        } else {
            tag.putString(NBT_FORM_VARIANT, variantId);
        }
    }

    public static String getVariantId(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(NBT_FORM_VARIANT)) return null;
        String v = tag.getString(NBT_FORM_VARIANT);
        return v.isEmpty() ? null : v;
    }

    public static boolean hasVariant(ItemStack stack) {
        return getVariantId(stack) != null;
    }

    private static String getVariantDescIDFromStack(ItemStack stack) {
        String value = getVariantId(stack);
        if (value == null) return null;
        ResourceLocation rl = ResourceLocation.tryParse(value);
        if (rl == null) return value;
        TransfurVariant<?> variant = ChangedRegistry.TRANSFUR_VARIANT.get().getValue(rl);
        return variant != null ? variant.getEntityType().getDescriptionId() : value;
    }
}