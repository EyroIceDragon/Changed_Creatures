package net.hhdsj.changed_creatures.event.client;

import net.hhdsj.changed_creatures.ChangedCreature;
import net.hhdsj.changed_creatures.block.ColoredBlockEntity;
import net.hhdsj.changed_creatures.init.ChangedCreatureModBlocks;
import net.hhdsj.changed_creatures.init.ChangedCreatureModItems;
import net.hhdsj.changed_creatures.util.ColorUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ChangedCreature.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ClientSetupHandler {

    @SubscribeEvent
    public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, tintIndex) -> {
            if (tintIndex == 0) {
                return 0xFFFFFFFF;
            }
            if (tintIndex == 1) {
                CompoundTag tag = stack.getTag();
                if (tag != null && tag.contains("form_variant")) {
                    String variantId = tag.getString("form_variant");
                    if (!variantId.isEmpty()) {
                        int color = ColorUtil.getChangedModColor(variantId);
                        if (color != -1) {
                            return color;
                        }
                    }
                }
                return 0xFFFFFFFF;
            }
            return 0xFFFFFFFF;
        }, ChangedCreatureModItems.LATEX_FILLED_ALL_MUG_ITEM.get());
    }

    @SubscribeEvent
    public static void registerBlockColors(RegisterColorHandlersEvent.Block event) {
        event.register((state, level, pos, tintIndex) -> {
            if (tintIndex == 1 && level != null && pos != null) {
                BlockEntity be = level.getBlockEntity(pos);
                if (be instanceof ColoredBlockEntity coloredBe) {
                    String variant = coloredBe.getTransfurVariant();
                    if (variant == null || variant.isEmpty()) {
                        return 0;
                    }

                    return coloredBe.getColor();
                }
            }
            return -1;
        }, ChangedCreatureModBlocks.FILLED_LATEX_MUG_BLOCK.get());
    }
}