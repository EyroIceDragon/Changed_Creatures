package net.hhdsj.changed_creatures.client.models.protogen;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.hhdsj.changed_creatures.ChangedCreature;
import net.hhdsj.changed_creatures.client.renderer.animate.ProtogenSitUpAnimator;
import net.hhdsj.changed_creatures.entity.protogen.LatexCyanProtogenEntity;
import net.ltxprogrammer.changed.client.renderer.animate.AnimatorPresets;
import net.ltxprogrammer.changed.client.renderer.animate.HumanoidAnimator;
import net.ltxprogrammer.changed.client.renderer.animate.upperbody.HoldEntityAnimator;
import net.ltxprogrammer.changed.client.renderer.model.AdvancedHumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.world.entity.HumanoidArm;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class ModelLatexCyanProtogen extends AdvancedHumanoidModel<LatexCyanProtogenEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            ChangedCreature.ChangedCreatureModelResourceLocation("latex_cyan_protogen");
    public final ModelPart RightLeg;
    public final ModelPart LeftLeg;
    public final ModelPart Head;
    public final ModelPart Torso;
    public final ModelPart RightArm;
    public final ModelPart LeftArm;
    public final ModelPart Tail;
    public final HumanoidAnimator<LatexCyanProtogenEntity, ModelLatexCyanProtogen> animator;

    public ModelLatexCyanProtogen(ModelPart root) {
        super(root);
        this.RightLeg = root.getChild("RightLeg");
        this.LeftLeg = root.getChild("LeftLeg");
        this.Head = root.getChild("Head");
        this.Torso = root.getChild("Torso");
        this.RightArm = root.getChild("RightArm");
        this.LeftArm = root.getChild("LeftArm");
        this.Tail = this.Torso.getChild("Tail");

        var tailPrimary = Tail.getChild("TailPrimary");
        var tailSecondary = tailPrimary.getChild("TailSecondary");
        var tailTertiary = tailSecondary.getChild("TailTertiary");

        var leftLowerLeg = LeftLeg.getChild("LeftLowerLeg");
        var leftFoot = leftLowerLeg.getChild("LeftFoot");
        var rightLowerLeg = RightLeg.getChild("RightLowerLeg");
        var rightFoot = rightLowerLeg.getChild("RightFoot");

        this.animator = HumanoidAnimator.of(this).hipOffset(-1.5f)
                .addPreset(AnimatorPresets.wolfLike(
                        Head, Head.getChild("LeftEar"), Head.getChild("RightEar"),
                        Torso, LeftArm, RightArm,
                        Tail, List.of(tailPrimary),
                        LeftLeg, leftLowerLeg, leftFoot, leftFoot.getChild("LeftPad"),
                        RightLeg, rightLowerLeg,
                        rightFoot,
                        rightFoot.getChild("RightPad")))
                .addAnimator(new HoldEntityAnimator<>(Head, Torso, LeftArm, RightArm))
                .addAnimator(new ProtogenSitUpAnimator<>(
                        Head, Torso, LeftArm, RightArm, LeftLeg, RightLeg,
                        Tail, tailPrimary, tailSecondary, tailTertiary,
                        15));
    }

    @SuppressWarnings("unused")
    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition Head = partdefinition.addOrReplaceChild("Head", CubeListBuilder.create().texOffs(0, 25).addBox(-3.0F, -6.0F, -2.0F, 6.0F, 6.0F, 5.0F, new CubeDeformation(0.0F))
                .texOffs(52, 56).addBox(-3.0F, -6.0F, -3.6F, 6.0F, 6.0F, 2.0F, new CubeDeformation(0.1F)), PartPose.offset(0.0F, -1.0F, 0.0F));

        PartDefinition bone4 = Head.addOrReplaceChild("bone4", CubeListBuilder.create().texOffs(38, 22).addBox(-2.0F, -2.5F, -6.7667F, 4.0F, 5.0F, 6.0F, new CubeDeformation(0.02F)), PartPose.offsetAndRotation(0.0F, -3.0F, -2.9333F, 0.0175F, 0.0F, 0.0F));

        PartDefinition cube_r1 = bone4.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(16, 41).addBox(0.0F, -3.0F, -8.0F, 1.0F, 5.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.725F, 0.5F, 1.3083F, 0.0F, 0.0873F, 0.0F));

        PartDefinition cube_r2 = bone4.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(38, 33).addBox(-1.0F, -3.0F, -8.0F, 1.0F, 5.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.725F, 0.5F, 1.3083F, 0.0F, -0.0873F, 0.0F));

        PartDefinition bone = Head.addOrReplaceChild("bone", CubeListBuilder.create(), PartPose.offset(-2.9F, -2.1F, -1.4F));

        PartDefinition cube_r3 = bone.addOrReplaceChild("cube_r3", CubeListBuilder.create().texOffs(74, 16).addBox(-0.5F, -2.0F, -2.0F, 2.0F, 3.0F, 3.0F, new CubeDeformation(-0.2F))
                .texOffs(54, 73).addBox(4.3F, -2.0F, -2.0F, 2.0F, 3.0F, 3.0F, new CubeDeformation(-0.2F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));

        PartDefinition cube_r4 = bone.addOrReplaceChild("cube_r4", CubeListBuilder.create().texOffs(16, 36).addBox(-0.5F, -1.0F, -1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(-0.2F))
                .texOffs(32, 41).addBox(5.7F, -1.0F, -1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(-0.2F)), PartPose.offsetAndRotation(-0.2F, -0.1F, 0.2F, 0.7854F, 0.0F, 0.0F));

        PartDefinition hair = Head.addOrReplaceChild("hair", CubeListBuilder.create().texOffs(0, 86).addBox(-3.5F, -2.9F, -4.3F, 7.0F, 14.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -3.5F, 2.5F));

        PartDefinition LeftEar = Head.addOrReplaceChild("LeftEar", CubeListBuilder.create(), PartPose.offset(0.0F, 0.5F, 2.0F));

        PartDefinition RightEar = Head.addOrReplaceChild("RightEar", CubeListBuilder.create(), PartPose.offset(0.0F, 0.5F, 2.0F));

        PartDefinition LeftHorns = Head.addOrReplaceChild("LeftHorns", CubeListBuilder.create(), PartPose.offset(1.3F, -5.0F, -2.7F));

        PartDefinition Horn_r1 = LeftHorns.addOrReplaceChild("Horn_r1", CubeListBuilder.create().texOffs(76, 0).addBox(1.0F, -35.3F, 8.2F, 2.0F, 2.0F, 3.0F, new CubeDeformation(-0.25F)), PartPose.offsetAndRotation(-2.0F, 32.5F, 1.1F, 0.2182F, 0.1745F, 0.0F));

        PartDefinition Horn_r2 = LeftHorns.addOrReplaceChild("Horn_r2", CubeListBuilder.create().texOffs(74, 22).addBox(1.0F, -31.4F, 19.0F, 2.0F, 2.0F, 3.0F, new CubeDeformation(-0.3F)), PartPose.offsetAndRotation(-2.0F, 32.5F, 1.1F, 0.48F, 0.1745F, 0.0F));

        PartDefinition Horn_r3 = LeftHorns.addOrReplaceChild("Horn_r3", CubeListBuilder.create().texOffs(78, 41).addBox(1.0F, -30.9F, -19.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(-0.1F)), PartPose.offsetAndRotation(-2.0F, 32.5F, 1.1F, -0.5672F, 0.1745F, 0.0F));

        PartDefinition RightHorns = Head.addOrReplaceChild("RightHorns", CubeListBuilder.create(), PartPose.offset(-1.3F, -5.0F, -2.7F));

        PartDefinition Horn_r4 = RightHorns.addOrReplaceChild("Horn_r4", CubeListBuilder.create().texOffs(76, 76).addBox(-3.0F, -35.3F, 8.2F, 2.0F, 2.0F, 3.0F, new CubeDeformation(-0.25F)), PartPose.offsetAndRotation(2.0F, 32.5F, 1.1F, 0.2182F, -0.1745F, 0.0F));

        PartDefinition Horn_r5 = RightHorns.addOrReplaceChild("Horn_r5", CubeListBuilder.create().texOffs(76, 71).addBox(-3.0F, -31.4F, 19.0F, 2.0F, 2.0F, 3.0F, new CubeDeformation(-0.3F)), PartPose.offsetAndRotation(2.0F, 32.5F, 1.1F, 0.48F, -0.1745F, 0.0F));

        PartDefinition Horn_r6 = RightHorns.addOrReplaceChild("Horn_r6", CubeListBuilder.create().texOffs(0, 79).addBox(-3.0F, -30.9F, -19.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(-0.1F)), PartPose.offsetAndRotation(2.0F, 32.5F, 1.1F, -0.5672F, -0.1745F, 0.0F));

        PartDefinition LeftEar2 = Head.addOrReplaceChild("LeftEar2", CubeListBuilder.create(), PartPose.offset(0.0F, 0.5F, 2.0F));

        PartDefinition cube_r5 = LeftEar2.addOrReplaceChild("cube_r5", CubeListBuilder.create().texOffs(66, 71).addBox(-1.0F, -5.0F, -2.0F, 2.0F, 5.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.8F, -4.1F, -2.1F, -0.4501F, -0.016F, 0.4293F));

        PartDefinition cube_r6 = LeftEar2.addOrReplaceChild("cube_r6", CubeListBuilder.create().texOffs(70, 8).addBox(-1.0F, -5.0F, -2.0F, 2.0F, 5.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.8F, -3.2F, -1.8F, -0.8531F, 0.4303F, 0.7905F));

        PartDefinition RightEar2 = Head.addOrReplaceChild("RightEar2", CubeListBuilder.create(), PartPose.offset(0.0F, 0.5F, 2.0F));

        PartDefinition cube_r7 = RightEar2.addOrReplaceChild("cube_r7", CubeListBuilder.create().texOffs(28, 72).addBox(-1.0F, -5.0F, -2.0F, 2.0F, 5.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.8F, -4.1F, -2.1F, -0.4501F, 0.016F, -0.4293F));

        PartDefinition cube_r8 = RightEar2.addOrReplaceChild("cube_r8", CubeListBuilder.create().texOffs(0, 71).addBox(-1.0F, -5.0F, -2.0F, 2.0F, 5.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.8F, -3.2F, -1.8F, -0.8531F, -0.4303F, -0.7905F));

        PartDefinition Torso = partdefinition.addOrReplaceChild("Torso", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(30, 14).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 4.0F, 4.0F, new CubeDeformation(0.09F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition fur_r1 = Torso.addOrReplaceChild("fur_r1", CubeListBuilder.create().texOffs(0, 16).addBox(-5.0F, -2.5F, -3.0F, 9.0F, 3.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.5F, 0.9F, -0.2F, 0.1047F, 0.0F, 0.0F));

        PartDefinition bone2 = Torso.addOrReplaceChild("bone2", CubeListBuilder.create().texOffs(38, 72).addBox(-3.5F, -24.4F, -1.1F, 2.0F, 7.0F, 2.0F, new CubeDeformation(0.1F))
                .texOffs(46, 73).addBox(0.5F, -24.4F, -1.1F, 2.0F, 7.0F, 2.0F, new CubeDeformation(0.1F))
                .texOffs(58, 29).addBox(-1.5F, -23.4F, -1.5F, 2.0F, 2.0F, 2.0F, new CubeDeformation(-0.2F))
                .texOffs(16, 63).addBox(-4.0F, -24.0F, -2.0F, 7.0F, 6.0F, 1.0F, new CubeDeformation(0.03F)), PartPose.offset(0.5F, 24.0F, 4.0F));

        PartDefinition Plantoids = Torso.addOrReplaceChild("Plantoids", CubeListBuilder.create(), PartPose.offset(0.0F, 0.3F, -2.3F));

        PartDefinition RightPlantoid_r1 = Plantoids.addOrReplaceChild("RightPlantoid_r1", CubeListBuilder.create().texOffs(70, 35).addBox(-4.25F, -1.9F, -0.6F, 4.0F, 4.0F, 2.0F, new CubeDeformation(-0.03F))
                .texOffs(70, 29).addBox(0.25F, -1.9F, -0.6F, 4.0F, 4.0F, 2.0F, new CubeDeformation(-0.03F)), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.2793F, 0.0F, 0.0F));

        PartDefinition Center_r1 = Plantoids.addOrReplaceChild("Center_r1", CubeListBuilder.create().texOffs(64, 51).addBox(-0.5F, -1.5F, -0.1F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.2F)), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.192F, 0.0F, 0.0F));

        PartDefinition bone3 = Torso.addOrReplaceChild("bone3", CubeListBuilder.create().texOffs(78, 47).addBox(-0.5F, -23.4F, -1.5F, 2.0F, 2.0F, 2.0F, new CubeDeformation(-0.2F)), PartPose.offset(-0.5F, 24.0F, 4.0F));

        PartDefinition Tail = Torso.addOrReplaceChild("Tail", CubeListBuilder.create(), PartPose.offset(0.0F, 10.0F, 0.0F));

        PartDefinition TailPrimary = Tail.addOrReplaceChild("TailPrimary", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.1309F, 0.0F, 0.0F));

        PartDefinition Base_r1 = TailPrimary.addOrReplaceChild("Base_r1", CubeListBuilder.create().texOffs(54, 33).addBox(-2.0F, 0.75F, -1.5F, 4.0F, 5.0F, 4.0F, new CubeDeformation(0.05F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.1781F, 0.0F, 0.0F));

        PartDefinition TailSecondary = TailPrimary.addOrReplaceChild("TailSecondary", CubeListBuilder.create(), PartPose.offset(0.0F, 1.25F, 4.5F));

        PartDefinition Base_r2 = TailSecondary.addOrReplaceChild("Base_r2", CubeListBuilder.create().texOffs(24, 0).addBox(-2.5F, -0.45F, -2.0F, 5.0F, 9.0F, 5.0F, new CubeDeformation(0.23F)), PartPose.offsetAndRotation(0.0F, 0.5F, 0.0F, 1.4835F, 0.0F, 0.0F));

        PartDefinition TailTertiary = TailSecondary.addOrReplaceChild("TailTertiary", CubeListBuilder.create(), PartPose.offset(0.0F, 0.75F, 6.5F));

        PartDefinition Base_r3 = TailTertiary.addOrReplaceChild("Base_r3", CubeListBuilder.create().texOffs(0, 63).addBox(-2.0F, 0.1693F, -2.1829F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.15F)), PartPose.offsetAndRotation(0.0F, 0.0F, 1.1F, 1.8326F, 0.0F, 0.0F));

        PartDefinition RightArm = partdefinition.addOrReplaceChild("RightArm", CubeListBuilder.create().texOffs(22, 25).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(58, 21).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.1F)), PartPose.offset(-5.0F, 2.0F, 0.0F));

        PartDefinition cube_r9 = RightArm.addOrReplaceChild("cube_r9", CubeListBuilder.create().texOffs(22, 70).addBox(-1.0F, -6.0F, 0.0F, 0.0F, 11.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.9F, 5.0F, 2.2F, 0.0F, -0.2618F, 0.0F));

        PartDefinition cube_r10 = RightArm.addOrReplaceChild("cube_r10", CubeListBuilder.create().texOffs(32, 56).addBox(-1.0F, -6.0F, 0.0F, 0.0F, 11.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.0F, 5.0F, 1.1F, 0.0F, -0.4189F, 0.0F));

        PartDefinition cube_r11 = RightArm.addOrReplaceChild("cube_r11", CubeListBuilder.create().texOffs(10, 71).addBox(-0.5F, -1.0F, -1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.7F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));

        PartDefinition right_Pat = RightArm.addOrReplaceChild("right_Pat", CubeListBuilder.create().texOffs(30, 22).addBox(-1.0F, 1.05F, -0.6F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(78, 27).addBox(-2.0F, 1.125F, -1.7F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.08F))
                .texOffs(80, 14).addBox(1.0F, 1.125F, -1.7F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.08F))
                .texOffs(82, 5).addBox(-1.0F, 1.125F, -2.3F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.08F))
                .texOffs(8, 82).addBox(0.0F, 1.125F, -2.3F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.08F)), PartPose.offset(-1.0F, 8.225F, 0.4F));

        PartDefinition LeftArm = partdefinition.addOrReplaceChild("LeftArm", CubeListBuilder.create().texOffs(0, 36).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(60, 0).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.1F)), PartPose.offset(5.0F, 2.0F, 0.0F));

        PartDefinition cube_r12 = LeftArm.addOrReplaceChild("cube_r12", CubeListBuilder.create().texOffs(42, 56).addBox(1.0F, -6.0F, 0.0F, 0.0F, 11.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.0F, 5.0F, 1.1F, 0.0F, 0.4189F, 0.0F));

        PartDefinition cube_r13 = LeftArm.addOrReplaceChild("cube_r13", CubeListBuilder.create().texOffs(16, 70).addBox(1.0F, -6.0F, 0.0F, 0.0F, 11.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.9F, 5.0F, 2.2F, 0.0F, 0.2618F, 0.0F));

        PartDefinition cube_r14 = LeftArm.addOrReplaceChild("cube_r14", CubeListBuilder.create().texOffs(10, 75).addBox(-0.5F, -1.0F, -1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.7F, 0.0F, 0.0F, -0.7854F, 0.0F, 0.0F));

        PartDefinition left_Pat = LeftArm.addOrReplaceChild("left_Pat", CubeListBuilder.create().texOffs(44, 11).addBox(-1.0F, 1.05F, -0.6F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(12, 82).addBox(1.0F, 1.125F, -1.7F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.08F))
                .texOffs(82, 27).addBox(-2.0F, 1.125F, -1.7F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.08F))
                .texOffs(82, 29).addBox(0.0F, 1.125F, -2.3F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.08F))
                .texOffs(82, 31).addBox(-1.0F, 1.125F, -2.3F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.08F)), PartPose.offset(1.0F, 8.225F, 0.4F));

        PartDefinition LeftLeg = partdefinition.addOrReplaceChild("LeftLeg", CubeListBuilder.create(), PartPose.offset(2.5F, 10.5F, 0.0F));

        PartDefinition LeftThigh_r1 = LeftLeg.addOrReplaceChild("LeftThigh_r1", CubeListBuilder.create().texOffs(0, 52).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 7.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(44, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 7.0F, 4.0F, new CubeDeformation(0.02F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.2182F, 0.0F, 0.0F));

        PartDefinition LeftLowerLeg = LeftLeg.addOrReplaceChild("LeftLowerLeg", CubeListBuilder.create(), PartPose.offset(0.0F, 6.375F, -3.45F));

        PartDefinition LeftCalf_r1 = LeftLowerLeg.addOrReplaceChild("LeftCalf_r1", CubeListBuilder.create().texOffs(16, 53).addBox(-2.01F, -0.125F, -2.9F, 4.0F, 6.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -2.125F, 1.95F, 0.8727F, 0.0F, 0.0F));

        PartDefinition LeftFoot = LeftLowerLeg.addOrReplaceChild("LeftFoot", CubeListBuilder.create(), PartPose.offset(0.0F, 0.8F, 7.175F));

        PartDefinition LeftArch_r1 = LeftFoot.addOrReplaceChild("LeftArch_r1", CubeListBuilder.create().texOffs(64, 42).addBox(-2.0F, -8.45F, -0.725F, 4.0F, 6.0F, 3.0F, new CubeDeformation(0.005F)), PartPose.offsetAndRotation(0.0F, 7.075F, -4.975F, -0.3491F, 0.0F, 0.0F));

        PartDefinition LeftPad = LeftFoot.addOrReplaceChild("LeftPad", CubeListBuilder.create().texOffs(68, 51).addBox(-2.0F, 0.0F, -1.5F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 4.325F, -4.425F));

        PartDefinition Left = LeftPad.addOrReplaceChild("Left", CubeListBuilder.create(), PartPose.offset(2.0F, 4.6F, 0.875F));

        PartDefinition r1 = Left.addOrReplaceChild("r1", CubeListBuilder.create().texOffs(76, 5).addBox(-0.5F, -0.2248F, -2.0908F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.09F)), PartPose.offsetAndRotation(-0.55F, -3.3002F, -1.5092F, 0.0F, -0.3054F, 0.0F));

        PartDefinition righttoe_r1 = r1.addOrReplaceChild("righttoe_r1", CubeListBuilder.create().texOffs(72, 79).addBox(-0.5F, -1.5F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.1F)), PartPose.offsetAndRotation(0.0F, 0.0752F, -1.2658F, -0.7941F, 0.0F, 0.0F));

        PartDefinition r2 = Left.addOrReplaceChild("r2", CubeListBuilder.create().texOffs(66, 79).addBox(-0.5F, -0.2248F, -2.0908F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.09F)), PartPose.offsetAndRotation(-1.525F, -3.3002F, -1.8092F, 0.0F, -0.0436F, 0.0F));

        PartDefinition righttoe_r2 = r2.addOrReplaceChild("righttoe_r2", CubeListBuilder.create().texOffs(38, 81).addBox(-0.5F, -1.5F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.1F)), PartPose.offsetAndRotation(0.0F, 0.0752F, -1.2658F, -0.7941F, 0.0F, 0.0F));

        PartDefinition r3 = Left.addOrReplaceChild("r3", CubeListBuilder.create().texOffs(80, 8).addBox(-0.5F, -0.2248F, -2.0908F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.09F)), PartPose.offsetAndRotation(-2.525F, -3.3002F, -1.8092F, 0.0F, 0.048F, 0.0F));

        PartDefinition righttoe_r3 = r3.addOrReplaceChild("righttoe_r3", CubeListBuilder.create().texOffs(42, 81).addBox(-0.5F, -1.5F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.1F)), PartPose.offsetAndRotation(0.0F, 0.0752F, -1.2658F, -0.7941F, 0.0F, 0.0F));

        PartDefinition r4 = Left.addOrReplaceChild("r4", CubeListBuilder.create().texOffs(8, 79).addBox(-0.5F, -0.2248F, -1.9908F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.09F)), PartPose.offsetAndRotation(-3.525F, -3.3002F, -1.6092F, 0.0F, 0.2182F, 0.0F));

        PartDefinition righttoe_r4 = r4.addOrReplaceChild("righttoe_r4", CubeListBuilder.create().texOffs(66, 29).addBox(-0.5F, -1.5F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.1F)), PartPose.offsetAndRotation(0.0F, 0.0752F, -1.1658F, -0.7941F, 0.0F, 0.0F));

        PartDefinition LeftPad2 = LeftPad.addOrReplaceChild("LeftPad2", CubeListBuilder.create().texOffs(24, 14).addBox(-1.0F, 1.125F, -2.3F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.08F))
                .texOffs(54, 42).addBox(-1.0F, 1.05F, -0.6F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(82, 33).addBox(-2.0F, 1.125F, -1.7F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.08F))
                .texOffs(70, 19).addBox(0.0F, 1.125F, -2.3F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.08F))
                .texOffs(82, 35).addBox(1.0F, 1.125F, -1.7F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.08F)), PartPose.offset(0.0F, 0.0F, 0.8F));

        PartDefinition RightLeg = partdefinition.addOrReplaceChild("RightLeg", CubeListBuilder.create(), PartPose.offset(-2.5F, 10.5F, 0.0F));

        PartDefinition RightThigh_r1 = RightLeg.addOrReplaceChild("RightThigh_r1", CubeListBuilder.create().texOffs(48, 45).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 7.0F, 4.0F, new CubeDeformation(0.02F))
                .texOffs(32, 45).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 7.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.2182F, 0.0F, 0.0F));

        PartDefinition RightLowerLeg = RightLeg.addOrReplaceChild("RightLowerLeg", CubeListBuilder.create(), PartPose.offset(0.0F, 6.375F, -3.45F));

        PartDefinition RightCalf_r1 = RightLowerLeg.addOrReplaceChild("RightCalf_r1", CubeListBuilder.create().texOffs(54, 11).addBox(-1.99F, -0.125F, -2.9F, 4.0F, 6.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -2.125F, 1.95F, 0.8727F, 0.0F, 0.0F));

        PartDefinition RightFoot = RightLowerLeg.addOrReplaceChild("RightFoot", CubeListBuilder.create(), PartPose.offset(0.0F, 0.8F, 7.175F));

        PartDefinition RightArch_r1 = RightFoot.addOrReplaceChild("RightArch_r1", CubeListBuilder.create().texOffs(52, 64).addBox(-2.0F, -8.45F, -0.725F, 4.0F, 6.0F, 3.0F, new CubeDeformation(0.005F)), PartPose.offsetAndRotation(0.0F, 7.075F, -4.975F, -0.3491F, 0.0F, 0.0F));

        PartDefinition RightPad = RightFoot.addOrReplaceChild("RightPad", CubeListBuilder.create().texOffs(68, 57).addBox(-2.0F, 0.0F, -1.5F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 4.325F, -4.425F));

        PartDefinition RightPad2 = RightPad.addOrReplaceChild("RightPad2", CubeListBuilder.create().texOffs(60, 8).addBox(-1.0F, 1.05F, -0.6F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(82, 37).addBox(-2.0F, 1.125F, -1.7F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.08F))
                .texOffs(82, 39).addBox(1.0F, 1.125F, -1.7F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.08F))
                .texOffs(28, 70).addBox(-1.0F, 1.125F, -2.3F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.08F))
                .texOffs(74, 27).addBox(0.0F, 1.125F, -2.3F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.08F)), PartPose.offset(0.0F, 0.0F, 0.8F));

        PartDefinition Right = RightPad.addOrReplaceChild("Right", CubeListBuilder.create(), PartPose.offset(-2.0F, 4.6F, 0.875F));

        PartDefinition r5 = Right.addOrReplaceChild("r5", CubeListBuilder.create().texOffs(54, 79).addBox(-0.5F, -0.2248F, -2.0908F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.09F)), PartPose.offsetAndRotation(0.55F, -3.3002F, -1.5092F, 0.0F, 0.3054F, 0.0F));

        PartDefinition lefttoe_r1 = r5.addOrReplaceChild("lefttoe_r1", CubeListBuilder.create().texOffs(34, 80).addBox(-0.5F, -1.5F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.1F)), PartPose.offsetAndRotation(0.0F, 0.0752F, -1.2658F, -0.7941F, 0.0F, 0.0F));

        PartDefinition r6 = Right.addOrReplaceChild("r6", CubeListBuilder.create().texOffs(80, 11).addBox(-0.5F, -0.2248F, -2.0908F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.09F)), PartPose.offsetAndRotation(1.525F, -3.3002F, -1.8092F, 0.0F, 0.0436F, 0.0F));

        PartDefinition lefttoe_r2 = r6.addOrReplaceChild("lefttoe_r2", CubeListBuilder.create().texOffs(76, 81).addBox(-0.5F, -1.5F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.1F)), PartPose.offsetAndRotation(0.0F, 0.0752F, -1.2658F, -0.7941F, 0.0F, 0.0F));

        PartDefinition r7 = Right.addOrReplaceChild("r7", CubeListBuilder.create().texOffs(28, 80).addBox(-0.5F, -0.2248F, -2.0908F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.09F)), PartPose.offsetAndRotation(2.525F, -3.3002F, -1.8092F, 0.0F, -0.048F, 0.0F));

        PartDefinition lefttoe_r3 = r7.addOrReplaceChild("lefttoe_r3", CubeListBuilder.create().texOffs(80, 81).addBox(-0.5F, -1.5F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.1F)), PartPose.offsetAndRotation(0.0F, 0.0752F, -1.2658F, -0.7941F, 0.0F, 0.0F));

        PartDefinition r8 = Right.addOrReplaceChild("r8", CubeListBuilder.create().texOffs(60, 79).addBox(-0.5F, -0.2248F, -1.9908F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.09F)), PartPose.offsetAndRotation(3.525F, -3.3002F, -1.6092F, 0.0F, -0.2182F, 0.0F));

        PartDefinition lefttoe_r4 = r8.addOrReplaceChild("lefttoe_r4", CubeListBuilder.create().texOffs(70, 16).addBox(-0.5F, -1.5F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.1F)), PartPose.offsetAndRotation(0.0F, 0.0752F, -1.1658F, -0.7941F, 0.0F, 0.0F));

        return LayerDefinition.create(meshdefinition, 128, 128);
    }

    public void setupHand(LatexCyanProtogenEntity entity) {
        animator.setupHand();
    }


    public ModelPart getArm(HumanoidArm p_102852_) {
        return p_102852_ == HumanoidArm.LEFT ? this.LeftArm : this.RightArm;
    }

    public ModelPart getLeg(HumanoidArm p_102852_) {
        return p_102852_ == HumanoidArm.LEFT ? this.LeftLeg : this.RightLeg;
    }

    public ModelPart getHead() {
        return this.Head;
    }

    public ModelPart getTorso() {
        return Torso;
    }

    @Override
    public HumanoidAnimator<LatexCyanProtogenEntity, ModelLatexCyanProtogen> getAnimator(LatexCyanProtogenEntity entity) {
        return this.animator;
    }

    public void setupAnim(@NotNull LatexCyanProtogenEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.animator.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
    }
    /*
	@Override
	public void setupAnim(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		this.LeftLeg.xRot = Mth.cos(limbSwing * 1.0F) * -1.0F * limbSwingAmount;
		this.RightArm.xRot = Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * limbSwingAmount;
		this.Head.yRot = netHeadYaw / (180F / (float) Math.PI);
		this.Head.xRot = headPitch / (180F / (float) Math.PI);
		this.RightLeg.xRot = Mth.cos(limbSwing * 1.0F) * 1.0F * limbSwingAmount;
		this.LeftArm.xRot = Mth.cos(limbSwing * 0.6662F) * limbSwingAmount;
	}
*/

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        RightLeg.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
        LeftLeg.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
        Head.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
        Torso.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
        RightArm.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
        LeftArm.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
