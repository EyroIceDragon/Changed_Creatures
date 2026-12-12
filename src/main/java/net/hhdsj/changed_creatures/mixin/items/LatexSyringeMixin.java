package net.hhdsj.changed_creatures.mixin.items;

import net.hhdsj.changed_creatures.ChangedCreature;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.item.LatexSyringe;
import net.ltxprogrammer.changed.item.Syringe;
import net.ltxprogrammer.changed.util.UniversalDist;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Predicate;

@Mixin(value = LatexSyringe.class, remap = false)
public class LatexSyringeMixin {
    public LatexSyringeMixin() {}

    @Inject(method = {"fillItemList"}, at = {@At(value = "INVOKE", target = "Lnet/ltxprogrammer/changed/entity/variant/TransfurVariant;getPublicTransfurVariants()Ljava/util/stream/Stream;", shift = Shift.AFTER)})
    private void fillItemListHookToAddMyLatex(Predicate<TransfurVariant<?>> predicate, CreativeModeTab.ItemDisplayParameters parameters, CreativeModeTab.Output output, CallbackInfo ci) {
        LatexSyringe self = (LatexSyringe) (Object) this;
        TransfurVariant.getPublicTransfurVariants()
                .filter((transfurVariant) ->
                        transfurVariant.getFormId().getNamespace().equals(ChangedCreature.MODID))
                .forEach((variant) ->
                        output.accept(Syringe.setOwner(Syringe.setPureVariant(new ItemStack(self),
                                variant.getFormId()), UniversalDist.getLocalPlayer())));
    }
}
