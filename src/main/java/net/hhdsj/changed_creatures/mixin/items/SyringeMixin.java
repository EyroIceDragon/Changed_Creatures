package net.hhdsj.changed_creatures.mixin.items;

import net.hhdsj.changed_creatures.block.ColoredBlockEntity;
import net.hhdsj.changed_creatures.block.FilledLatexMugBlock;
import net.ltxprogrammer.changed.init.ChangedBlocks;
import net.ltxprogrammer.changed.init.ChangedItems;
import net.ltxprogrammer.changed.init.ChangedSounds;
import net.ltxprogrammer.changed.item.Syringe;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Syringe.class)
public class SyringeMixin {

    @Inject(method = "useOn", at = @At("HEAD"), cancellable = true)
    public void onUseOnBlock(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
        Player player = context.getPlayer();
        if (player == null) return;

        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);

        if (state.getBlock() instanceof FilledLatexMugBlock && level.getBlockEntity(pos) instanceof ColoredBlockEntity blockEntity) {
            String currentVariant = blockEntity.getTransfurVariant();

            if (currentVariant != null && !currentVariant.isEmpty()) {
                // 把吸干后的杯子变成原版空杯
                if (!level.isClientSide) {
                    level.setBlockAndUpdate(pos, ChangedBlocks.MUG.get().defaultBlockState());

                    ChangedSounds.broadcastSound(player, ChangedSounds.SYRINGE_PRICK, 1.0F, 1.0F);
                    ItemStack stack = context.getItemInHand();
                    ResourceLocation formLoc = ResourceLocation.tryParse(currentVariant);
                    ItemStack fullSyringe = Syringe.setPureVariant(new ItemStack(ChangedItems.LATEX_SYRINGE.get()), formLoc);

                    if (!player.getAbilities().instabuild) {
                        stack.shrink(1);
                        if (stack.isEmpty()) {
                            player.setItemInHand(context.getHand(), fullSyringe);
                        } else if (!player.getInventory().add(fullSyringe)) {
                            player.drop(fullSyringe, false);
                        }
                    } else {
                        if (!player.getInventory().add(fullSyringe)) {
                            player.drop(fullSyringe, false);
                        }
                    }
                }
                cir.setReturnValue(InteractionResult.sidedSuccess(level.isClientSide));
            }
        }
    }
}