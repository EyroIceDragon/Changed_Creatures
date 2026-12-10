package net.hhdsj.changed_creatures.client.models.armors.changed;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.hhdsj.changed_creatures.ChangedCreature;
import net.ltxprogrammer.changed.client.renderer.animate.AnimatorPresets;
import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.model.DoubleArmedModel;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorLatexMaleSquidDogModel;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorModel;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorModelSet;
import net.ltxprogrammer.changed.client.renderer.model.armor.LatexHumanoidArmorModel;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class ArmorProtogenNyxarixWaterSquidDogModel<T extends ChangedEntity> extends LatexHumanoidArmorModel<T, ArmorProtogenNyxarixWaterSquidDogModel<T>> implements DoubleArmedModel<T> {
    public static final ArmorModelSet<ChangedEntity, ArmorProtogenNyxarixWaterSquidDogModel<ChangedEntity>> MODEL_SET =
            ArmorModelSet.of(ChangedCreature.CCRL("armor_protogen_nyxarix_water_squid_dog_unified"), ArmorProtogenNyxarixWaterSquidDogModel::createArmorLayer, ArmorProtogenNyxarixWaterSquidDogModel::new);

    private final ModelPart Head;
    private final ModelPart Torso;
    private final ModelPart LeftLeg;
    private final ModelPart RightLeg;
    private final ModelPart LeftArm;
    private final ModelPart RightArm;
    private final ModelPart LeftArm2;
    private final ModelPart RightArm2;
    private final HumanoidAnimator<T, ArmorProtogenNyxarixWaterSquidDogModel<T>> animator;

    public ArmorProtogenNyxarixWaterSquidDogModel(ModelPart modelPart, ArmorModel model) {
        super(modelPart, model);
        this.Head = modelPart.getChild("Head");
        this.Torso = modelPart.getChild("Torso");
        this.LeftLeg = modelPart.getChild("LeftLeg");
        this.RightLeg = modelPart.getChild("RightLeg");
        this.LeftArm = modelPart.getChild("LeftArm");
        this.RightArm = modelPart.getChild("RightArm");
        this.LeftArm2 = modelPart.getChild("LeftArm2");
        this.RightArm2 = modelPart.getChild("RightArm2");

        var leftLowerLeg = LeftLeg.getChild("LeftLowerLeg");
        var leftFoot = leftLowerLeg.getChild("LeftFoot");
        var rightLowerLeg = RightLeg.getChild("RightLowerLeg");
        var rightFoot = rightLowerLeg.getChild("RightFoot");

        var upperRightTentacle = List.of(Torso.getChild("RightUpperTentacle"));
        var upperLeftTentacle = List.of(Torso.getChild("LeftUpperTentacle"));
        var lowerRightTentacle = List.of(Torso.getChild("RightLowerTentacle"));
        var lowerLeftTentacle = List.of(Torso.getChild("LeftLowerTentacle"));

        animator = HumanoidAnimator.of(this).hipOffset(-1.5f).legLength(13.0f)
                .addPreset(AnimatorPresets.squidDogLikeArmor(
                        Head,
                        Torso, LeftArm2, RightArm2, LeftArm, RightArm,
                        upperLeftTentacle, upperRightTentacle, lowerLeftTentacle, lowerRightTentacle,
                        LeftLeg, leftLowerLeg, leftFoot, leftFoot.getChild("LeftPad"), RightLeg, rightLowerLeg, rightFoot, rightFoot.getChild("RightPad")));
        animator.torsoWidth = 5.2f;
    }

    public static LayerDefinition createArmorLayer(ArmorModel layer) {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        ArmorLatexMaleSquidDogModel.addUnifiedSquogLegs(partdefinition, layer);
        partdefinition.addOrReplaceChild("Head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, layer.dualDeformation), PartPose.offset(0.0F, -2.2F, 0.0F));
        PartDefinition Torso = partdefinition.addOrReplaceChild("Torso", CubeListBuilder.create().texOffs(16, 16).addBox(-4.0F, 0.1F, -2.2F, 8.0F, 12.0F, 4.0F, layer.dualDeformation.extend(0.1F)), PartPose.offset(0.0F, -2.2F, 0.0F));
        addBreastplate(Torso, layer, 0.5F, -0.2F, 0.2F);
        PartDefinition RightUpperTentacle = Torso.addOrReplaceChild("RightUpperTentacle", CubeListBuilder.create(), PartPose.offset(-2.5F, 2.7F, 1.0F));
        RightUpperTentacle.addOrReplaceChild("TentaclePart_r1", CubeListBuilder.create().texOffs(20, 23).mirror().addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 4.0F, layer.deformation.extend(-0.5F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.192F, -0.4363F, -0.0524F));
        PartDefinition RightLowerTentacle = Torso.addOrReplaceChild("RightLowerTentacle", CubeListBuilder.create(), PartPose.offset(-2.5F, 6.7F, 1.0F));
        RightLowerTentacle.addOrReplaceChild("TentaclePart_r2", CubeListBuilder.create().texOffs(20, 23).mirror().addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 4.0F, layer.deformation.extend(-0.5F)).mirror(false), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.192F, -0.4276F, 0.0524F));
        PartDefinition LeftUpperTentacle = Torso.addOrReplaceChild("LeftUpperTentacle", CubeListBuilder.create(), PartPose.offset(2.5F, 2.7F, 1.0F));
        LeftUpperTentacle.addOrReplaceChild("TentaclePart_r3", CubeListBuilder.create().texOffs(20, 23).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 4.0F, layer.deformation.extend(-0.5F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.192F, 0.4363F, 0.0524F));
        PartDefinition LeftLowerTentacle = Torso.addOrReplaceChild("LeftLowerTentacle", CubeListBuilder.create(), PartPose.offset(2.5F, 6.7F, 1.0F));
        LeftLowerTentacle.addOrReplaceChild("TentaclePart_r4", CubeListBuilder.create().texOffs(20, 23).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 4.0F, layer.deformation.extend(-0.5F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.192F, 0.4276F, -0.0524F));
        partdefinition.addOrReplaceChild("RightArm", CubeListBuilder.create().texOffs(40, 16).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, layer.dualDeformation.extend(0.1F)), PartPose.offset(-5.2F, 3.9F, -0.2F));
        partdefinition.addOrReplaceChild("RightArm2", CubeListBuilder.create().texOffs(40, 16).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, layer.dualDeformation.extend(0.1F)), PartPose.offset(-5.2F, -0.1F, -0.2F));
        partdefinition.addOrReplaceChild("LeftArm", CubeListBuilder.create().texOffs(40, 16).mirror().addBox(-0.8F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, layer.dualDeformation.extend(0.1F)).mirror(false), PartPose.offset(5.0F, 3.9F, -0.2F));
        partdefinition.addOrReplaceChild("LeftArm2", CubeListBuilder.create().texOffs(40, 16).mirror().addBox(-0.8F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, layer.dualDeformation.extend(0.1F)).mirror(false), PartPose.offset(5.0F, -0.1F, -0.2F));
        return LayerDefinition.create(meshdefinition, 64, 32);
    }

    @Override
    public void prepareVisibility(EquipmentSlot armorSlot, ItemStack item) {
        super.prepareVisibility(armorSlot, item);
        if (armorSlot == EquipmentSlot.LEGS) {
            prepareUnifiedLegsForArmor(item, LeftLeg, RightLeg);
        }
    }

    @Override
    public void renderForSlot(T entity, RenderLayerParent<? super T, ?> parent, ItemStack stack, EquipmentSlot slot, PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        poseStack.pushPose();
        this.scaleForSlot(parent, slot, poseStack);

        switch (slot) {
            case HEAD -> Head.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
            case CHEST -> {
                Torso.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
                LeftArm.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
                RightArm.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
                LeftArm2.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
                RightArm2.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
            }
            case LEGS -> {
                Torso.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
                LeftLeg.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
                RightLeg.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
            }
            case FEET -> {
                LeftLeg.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
                RightLeg.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
            }
        }

        poseStack.popPose();
    }

    @Override
    public HumanoidAnimator<T, ArmorProtogenNyxarixWaterSquidDogModel<T>> getAnimator(T entity) {
        return animator;
    }

    public ModelPart getArm(HumanoidArm arm) {
        return arm == HumanoidArm.LEFT ? this.LeftArm2 : this.RightArm2;
    }

    public ModelPart getLeg(HumanoidArm leg) {
        return leg == HumanoidArm.LEFT ? this.LeftLeg : this.RightLeg;
    }

    public ModelPart getHead() {
        return this.Head;
    }

    public ModelPart getTorso() {
        return Torso;
    }

    @Override
    public void translateToUpperHand(ChangedEntity entity, HumanoidArm arm, PoseStack poseStack) {

    }

    @Override
    public void translateToLowerHand(ChangedEntity entity, HumanoidArm arm, PoseStack poseStack) {

    }

    @Override
    public ModelPart getOtherArm(HumanoidArm arm) {
        return arm == HumanoidArm.LEFT ? this.LeftArm : this.RightArm;
    }
}
