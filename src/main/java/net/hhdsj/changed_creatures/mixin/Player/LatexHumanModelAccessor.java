package net.hhdsj.changed_creatures.mixin.Player;

import net.ltxprogrammer.changed.client.renderer.model.LatexHumanModel;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = LatexHumanModel.class,remap = false)
public interface LatexHumanModelAccessor {
    @Accessor("Head")
    ModelPart changedCreatures$getHead();

    @Accessor("Torso")
    ModelPart changedCreatures$getTorso();

    @Accessor("LeftArm")
    ModelPart changedCreatures$getLeftArm();

    @Accessor("RightArm")
    ModelPart changedCreatures$getRightArm();

    @Accessor("LeftLeg")
    ModelPart changedCreatures$getLeftLeg();

    @Accessor("RightLeg")
    ModelPart changedCreatures$getRightLeg();

    @Accessor("Hat")
    ModelPart changedCreatures$getHat();
}