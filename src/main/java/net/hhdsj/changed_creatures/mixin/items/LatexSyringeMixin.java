package net.hhdsj.changed_creatures.mixin.items;

import net.hhdsj.changed_creatures.ChangedCreature;
import net.hhdsj.changed_creatures.block.ColoredBlockEntity;
import net.hhdsj.changed_creatures.block.FilledLatexMugBlock;
import net.hhdsj.changed_creatures.init.ChangedCreatureModBlocks;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.block.MugBlock;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.init.ChangedBlocks;
import net.ltxprogrammer.changed.init.ChangedItems;
import net.ltxprogrammer.changed.init.ChangedSounds;
import net.ltxprogrammer.changed.item.LatexSyringe;
import net.ltxprogrammer.changed.item.Syringe;
import net.ltxprogrammer.changed.util.UniversalDist;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.RegistryObject;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Predicate;

@Mixin(value = LatexSyringe.class, remap = false)
public class LatexSyringeMixin {

    @Inject(method = "fillItemList", at = {@At(value = "INVOKE", target = "Lnet/ltxprogrammer/changed/entity/variant/TransfurVariant;getPublicTransfurVariants()Ljava/util/stream/Stream;", shift = Shift.AFTER)})
    private void fillItemListHookToAddMyLatex(Predicate<TransfurVariant<?>> predicate, CreativeModeTab.ItemDisplayParameters parameters, CreativeModeTab.Output output, CallbackInfo ci) {
        LatexSyringe self = (LatexSyringe) (Object) this;
        TransfurVariant.getPublicTransfurVariants()
                .filter(variant -> variant.getFormId().getNamespace().equals(ChangedCreature.MODID))
                .forEach(variant -> output.accept(Syringe.setOwner(Syringe.setPureVariant(new ItemStack(self), variant.getFormId()), UniversalDist.getLocalPlayer())));
    }

    @Inject(method = "useOn", at = @At("HEAD"), cancellable = true, remap = true)
    public void onUseOnBlock(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
        Player player = context.getPlayer();
        if (player == null) return;

        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        Block clickedBlock = state.getBlock();
        ItemStack stack = context.getItemInHand();
        TransfurVariant<?> variant = Syringe.getVariant(stack);

        if (variant == null) return;

        String formVariant = variant.getFormId().toString();
        if (variant.getFormId().equals(TransfurVariant.SPECIAL_LATEX)) {
            formVariant = Changed.MODID + ":special/form_" + player.getUUID();
        }

        boolean isMyMug = clickedBlock instanceof FilledLatexMugBlock;
        // 检查是否点击了原版 Changed 的杯子
        boolean isChangedMug = clickedBlock == changed_creatures$getMug().get();

        if (isMyMug || isChangedMug) {
            if (isChangedMug) {
                if (!level.isClientSide) {
                    level.setBlockAndUpdate(pos, ChangedCreatureModBlocks.FILLED_LATEX_MUG_BLOCK.get().defaultBlockState());
                }
            }

            // 获取方块实体并注入数据
            if (level.getBlockEntity(pos) instanceof ColoredBlockEntity blockEntity) {
                String currentVariant = blockEntity.getTransfurVariant();

                // 如果杯子里没有胶液，执行注入
                if (currentVariant == null || currentVariant.isEmpty()) {
                    blockEntity.setTransfurVariant(formVariant);

                    // 强制客户端刷新渲染
                    if (level.isClientSide) {
                        Minecraft.getInstance().levelRenderer.setSectionDirty(
                                pos.getX() >> 4, pos.getY() >> 4, pos.getZ() >> 4
                        );
                    }

                    if (!level.isClientSide) {
                        ChangedSounds.broadcastSound(player, ChangedSounds.SYRINGE_PRICK, 1.0F, 1.0F);
                        player.awardStat(Stats.ITEM_USED.get(stack.getItem()));

                        if (!player.getAbilities().instabuild) {
                            stack.shrink(1);
                            ItemStack emptySyringe = new ItemStack(ChangedItems.SYRINGE.get());
                            if (stack.isEmpty()) {
                                player.setItemInHand(context.getHand(), emptySyringe);
                            } else if (!player.getInventory().add(emptySyringe)) {
                                player.drop(emptySyringe, false);
                            }
                        }
                    }
                    cir.setReturnValue(InteractionResult.sidedSuccess(level.isClientSide));
                }
            }
        }
    }

    @Unique
    private static RegistryObject<MugBlock> changed_creatures$getMug() {
        return ChangedBlocks.MUG;
    }
}