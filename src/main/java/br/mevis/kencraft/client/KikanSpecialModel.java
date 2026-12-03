package br.mevis.kencraft.client;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.RenderType;

public final class KikanSpecialModel extends HierarchicalModel<AbstractClientPlayer> {
    private final ModelPart root;
    private final ModelPart leftWing;
    private final ModelPart rightWing;
    private final ModelPart leftWingTip;
    private final ModelPart rightWingTip;
    private final ModelPart leftWingLower;
    private final ModelPart rightWingLower;
    private final ModelPart leftHindWing;
    private final ModelPart rightHindWing;
    private final ModelPart leftAntenna;
    private final ModelPart rightAntenna;
    private final ModelPart lizardTail1;
    private final ModelPart lizardTail2;
    private final ModelPart lizardTail3;

    public KikanSpecialModel(ModelPart root) {
        super(RenderType::entityCutoutNoCull);
        this.root = root;
        leftWing = root.getChild("leftWing");
        rightWing = root.getChild("rightWing");
        leftWingTip = leftWing.getChild("leftWingTip");
        rightWingTip = rightWing.getChild("rightWingTip");
        leftWingLower = leftWing.getChild("leftWingLower");
        rightWingLower = rightWing.getChild("rightWingLower");
        leftHindWing = root.getChild("leftHindWing");
        rightHindWing = root.getChild("rightHindWing");
        leftAntenna = root.getChild("leftAntenna");
        rightAntenna = root.getChild("rightAntenna");
        lizardTail1 = root.getChild("lizardTail1");
        lizardTail2 = lizardTail1.getChild("lizardTail2");
        lizardTail3 = lizardTail2.getChild("lizardTail3");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Separate left/right wing anchors leave a visible gap over the player's back.
        PartDefinition left = root.addOrReplaceChild("leftWing",
                CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -5.5F, -0.35F, 6.5F, 9.5F, 0.6F),
                PartPose.offsetAndRotation(-2.0F, -2.0F, 1.8F, 0.0F, 0.0F, 0.10F));
        left.addOrReplaceChild("leftWingTip",
                CubeListBuilder.create().texOffs(32, 0).addBox(-4.2F, -3.0F, -0.25F, 4.2F, 6.0F, 0.5F),
                PartPose.offsetAndRotation(-5.8F, -3.0F, 0.0F, 0.0F, 0.0F, -0.08F));
        left.addOrReplaceChild("leftWingLower",
                CubeListBuilder.create().texOffs(0, 44).addBox(-0.5F, -0.3F, -0.25F, 5.5F, 4.2F, 0.5F),
                PartPose.offsetAndRotation(-4.8F, 3.0F, 0.0F, 0.0F, 0.0F, 0.12F));

        // Independent lower hindwings: four separate wings anchored to the back.
        root.addOrReplaceChild("leftHindWing",
                CubeListBuilder.create().texOffs(0, 44).addBox(-0.5F, -0.3F, -0.25F, 5.5F, 4.2F, 0.5F),
                PartPose.offsetAndRotation(-2.0F, 1.0F, 2.0F, 0.0F, 0.0F, 0.18F));
        root.addOrReplaceChild("rightHindWing",
                CubeListBuilder.create().texOffs(0, 20).addBox(-5.0F, -0.3F, -0.25F, 5.5F, 4.2F, 0.5F),
                PartPose.offsetAndRotation(2.0F, 1.0F, 2.0F, 0.0F, 0.0F, -0.18F));

        // Clubbed butterfly antennae with rounded tips.
        PartDefinition antennaL = root.addOrReplaceChild("leftAntenna",
                CubeListBuilder.create().texOffs(48, 0).addBox(-0.25F, -3.2F, -0.25F, 0.5F, 3.4F, 0.5F),
                PartPose.offsetAndRotation(-1.6F, -5.0F, 0.6F, 0.0F, 0.0F, -0.18F));
        antennaL.addOrReplaceChild("leftAntennaClub",
                CubeListBuilder.create().texOffs(52, 0).addBox(-0.55F, -0.7F, -0.45F, 1.1F, 1.0F, 0.9F),
                PartPose.offsetAndRotation(-0.05F, -3.0F, 0.0F, 0.0F, 0.0F, -0.18F));
        PartDefinition antennaR = root.addOrReplaceChild("rightAntenna",
                CubeListBuilder.create().texOffs(48, 0).addBox(-0.25F, -3.2F, -0.25F, 0.5F, 3.4F, 0.5F),
                PartPose.offsetAndRotation(1.6F, -5.0F, 0.6F, 0.0F, 0.0F, 0.18F));
        antennaR.addOrReplaceChild("rightAntennaClub",
                CubeListBuilder.create().texOffs(52, 0).addBox(-0.55F, -0.7F, -0.45F, 1.1F, 1.0F, 0.9F),
                PartPose.offsetAndRotation(0.05F, -3.0F, 0.0F, 0.0F, 0.0F, 0.18F));

        PartDefinition right = root.addOrReplaceChild("rightWing",
                CubeListBuilder.create().texOffs(0, 0).addBox(-0.5F, -5.5F, -0.35F, 6.5F, 9.5F, 0.6F),
                PartPose.offsetAndRotation(2.0F, -2.0F, 1.8F, 0.0F, 0.0F, -0.10F));
        right.addOrReplaceChild("rightWingTip",
                CubeListBuilder.create().texOffs(32, 0).addBox(0.0F, -3.0F, -0.25F, 4.2F, 6.0F, 0.5F),
                PartPose.offsetAndRotation(5.8F, -3.0F, 0.0F, 0.0F, 0.0F, 0.08F));
        right.addOrReplaceChild("rightWingLower",
                CubeListBuilder.create().texOffs(0, 20).addBox(-5.0F, -0.3F, -0.25F, 5.5F, 4.2F, 0.5F),
                PartPose.offsetAndRotation(4.8F, 3.0F, 0.0F, 0.0F, 0.0F, -0.12F));

        // A visibly tapered lizard tail with a raised segmented dorsal ridge.
        PartDefinition tail1 = root.addOrReplaceChild("lizardTail1",
                CubeListBuilder.create().texOffs(0, 24).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 6.0F),
                PartPose.offset(0.0F, 0.0F, 1.4F));
        tail1.addOrReplaceChild("lizardTailRidge1",
                CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, -2.8F, 1.0F, 2.0F, 1.0F, 2.0F)
                        .texOffs(8, 0).addBox(-0.8F, -2.65F, 3.5F, 1.6F, 0.8F, 1.8F),
                PartPose.ZERO);
        PartDefinition tail2 = tail1.addOrReplaceChild("lizardTail2",
                CubeListBuilder.create().texOffs(20, 24).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 6.0F),
                PartPose.offset(0.0F, 0.0F, 6.0F));
        tail2.addOrReplaceChild("lizardTailRidge2",
                CubeListBuilder.create().texOffs(16, 0).addBox(-0.75F, -2.2F, 1.2F, 1.5F, 0.7F, 2.0F),
                PartPose.ZERO);
        PartDefinition tail3 = tail2.addOrReplaceChild("lizardTail3",
                CubeListBuilder.create().texOffs(40, 24).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 5.0F),
                PartPose.offset(0.0F, 0.0F, 6.0F));
        tail3.addOrReplaceChild("lizardTailRidge3",
                CubeListBuilder.create().texOffs(24, 0).addBox(-0.5F, -1.65F, 1.0F, 1.0F, 0.65F, 1.8F),
                PartPose.ZERO);

        return LayerDefinition.create(mesh, 64, 64);
    }

    public void setType(String type) {
        boolean butterfly = "BUTTERFLY_TENTACLE".equalsIgnoreCase(type);
        boolean lizard = "LIZARD_CROCODILE_TAIL".equalsIgnoreCase(type);
        leftWing.visible = rightWing.visible = leftWingTip.visible = rightWingTip.visible = leftWingLower.visible = rightWingLower.visible = butterfly;
        leftHindWing.visible = rightHindWing.visible = leftAntenna.visible = rightAntenna.visible = butterfly;
        lizardTail1.visible = lizardTail2.visible = lizardTail3.visible = lizard;
    }

    /**
     * Continuous species-specific motion. Locomotion and Kikakogou state
     * change the animation intensity without changing the model geometry.
     */
    public void animate(float ageInTicks, float limbSwing, float limbSwingAmount,
                        boolean kikakogouActive, boolean flying,
                        String attackKey, float attackProgress) {
        root.getAllParts().forEach(ModelPart::resetPose);

        float movement = Math.max(0.0F, Math.min(1.0F, limbSwingAmount));
        float phase = ageInTicks * (flying ? 1.55F : 0.78F + movement * 0.38F);
        float flap = (float) Math.sin(phase);
        float wingPower = kikakogouActive ? 1.05F : (flying ? 0.88F : 0.62F);

        // Butterfly: lift both wings around the shoulder axis; tips follow a fraction later.
        float tipFlap = (float) Math.sin(phase - 0.58F);
        // Z rotation raises/lowers the wings outward from the back; X adds a subtle sweep.
        leftHindWing.zRot = 0.18F - flap * wingPower * 0.72F;
        rightHindWing.zRot = -0.18F + flap * wingPower * 0.72F;
        leftHindWing.xRot = -0.04F + tipFlap * 0.08F;
        rightHindWing.xRot = -0.04F + tipFlap * 0.08F;
        leftAntenna.zRot = -0.18F + (float)Math.sin(ageInTicks * 0.08F) * 0.04F;
        rightAntenna.zRot = 0.18F - (float)Math.sin(ageInTicks * 0.08F) * 0.04F;
        leftWing.zRot = 0.10F - flap * wingPower * 0.92F;
        rightWing.zRot = -0.10F + flap * wingPower * 0.92F;
        leftWing.xRot = -0.08F + flap * 0.10F;
        rightWing.xRot = -0.08F + flap * 0.10F;
        leftWingTip.zRot = -tipFlap * wingPower * 0.42F - 0.08F;
        rightWingTip.zRot = tipFlap * wingPower * 0.42F + 0.08F;
        leftWingTip.xRot = tipFlap * 0.12F;
        rightWingTip.xRot = tipFlap * 0.12F;
        leftWingLower.zRot = -tipFlap * wingPower * 0.22F;
        rightWingLower.zRot = tipFlap * wingPower * 0.22F;

        // Lizard: a smooth, travelling wave with a delayed response at each tail segment.
        float tailAmplitude = 0.10F + movement * 0.26F + (kikakogouActive ? 0.12F : 0.0F);
        float tailPhase = ageInTicks * (0.13F + movement * 0.17F);
        lizardTail1.yRot = (float) Math.sin(tailPhase) * tailAmplitude;
        lizardTail2.yRot = (float) Math.sin(tailPhase - 0.48F) * tailAmplitude * 0.78F;
        lizardTail3.yRot = (float) Math.sin(tailPhase - 0.96F) * tailAmplitude * 0.56F;
        lizardTail1.xRot = (float) Math.sin(tailPhase * 0.72F) * (0.04F + movement * 0.06F);
        lizardTail2.xRot = (float) Math.sin(tailPhase * 0.72F - 0.34F) * (0.045F + movement * 0.04F);
        lizardTail3.xRot = (float) Math.sin(tailPhase * 0.72F - 0.68F) * (0.05F + movement * 0.035F);

        if (attackProgress <= 0.0F || attackKey == null) return;
        float p = Math.max(0.0F, Math.min(1.0F, attackProgress));
        float strike = (float) Math.sin(p * Math.PI);
        boolean heavy = "c".equalsIgnoreCase(attackKey);

        if (leftWing.visible) {
            if (heavy) {
                // Butterfly C: open both wings to their full span, then pulse them rapidly
                // as the pheromone illusion is released.
                float pulse = (float) Math.sin(ageInTicks * 2.8F) * (0.12F + strike * 0.18F);
                float spread = strike * 0.58F;
                leftWing.zRot = 0.10F - spread - pulse;
                rightWing.zRot = -0.10F + spread + pulse;
                leftWingTip.zRot = -spread * 0.55F - pulse * 0.7F;
                rightWingTip.zRot = spread * 0.55F + pulse * 0.7F;
                leftHindWing.zRot = 0.18F - spread * 0.30F - pulse * 0.20F;
                rightHindWing.zRot = -0.18F + spread * 0.30F + pulse * 0.20F;
                leftWingLower.zRot = -spread * 0.30F;
                rightWingLower.zRot = spread * 0.30F;
                leftWing.xRot = -0.10F + strike * 0.62F;
                rightWing.xRot = -0.10F + strike * 0.62F;
                leftWingTip.xRot = -0.04F + strike * 0.48F;
                rightWingTip.xRot = -0.04F + strike * 0.48F;
            } else {
                // Butterfly Z: a sharp inward wing fold followed by a poisonous release.
                float fold = (float) Math.sin(p * Math.PI);
                leftWing.zRot = 0.10F - fold * 0.72F;
                rightWing.zRot = -0.10F + fold * 0.72F;
                leftHindWing.zRot = 0.18F - fold * 0.42F;
                rightHindWing.zRot = -0.18F + fold * 0.42F;
                leftWingLower.zRot = -fold * 0.34F;
                rightWingLower.zRot = fold * 0.34F;
                leftWingTip.zRot = 0.18F - fold * 0.42F;
                rightWingTip.zRot = -0.18F + fold * 0.42F;
                leftWing.xRot = -0.10F + fold * 0.58F;
                rightWing.xRot = -0.10F + fold * 0.58F;
                leftWingTip.xRot = -0.04F + fold * 0.42F;
                rightWingTip.xRot = -0.04F + fold * 0.42F;
            }
        }

        if (lizardTail1.visible) {
            if (heavy) {
                // Lizard C: coil the tail, then snap it upward in a heavy strike.
                float snap = (float) Math.sin(p * Math.PI);
                lizardTail1.xRot = -0.10F - snap * 0.78F;
                lizardTail2.xRot = 0.05F + snap * 1.12F;
                lizardTail3.xRot = -0.04F - snap * 1.42F;
                lizardTail1.yRot = snap * 0.16F;
                lizardTail2.yRot = -snap * 0.24F;
                lizardTail3.yRot = snap * 0.34F;
            } else {
                // Lizard Z: a broad circular tail sweep that accompanies the blast.
                float sweep = (float) Math.sin(p * Math.PI);
                lizardTail1.yRot = 0.20F + sweep * 0.82F;
                lizardTail2.yRot = -0.30F - sweep * 1.08F;
                lizardTail3.yRot = 0.42F + sweep * 1.34F;
                lizardTail1.xRot = -sweep * 0.24F;
                lizardTail2.xRot = sweep * 0.38F;
                lizardTail3.xRot = -sweep * 0.52F;
            }
        }
    }

    @Override
    public void setupAnim(AbstractClientPlayer player, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        // The Kikan overlay has its own animation state. Resetting the model here
        // keeps the layer deterministic before KikanSpecialLayer applies its state.
        root().getAllParts().forEach(ModelPart::resetPose);
    }

    @Override
    public ModelPart root() {
        return root;
    }
}
