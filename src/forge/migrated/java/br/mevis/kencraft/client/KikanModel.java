package br.mevis.kencraft.client;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.RenderType;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

public final class KikanModel extends HierarchicalModel<AbstractClientPlayer> {
    private final ModelPart root;
    private final ModelPart crocodile1, crocodile2, crocodile3, crocodile4, crocodile5;
    private final ModelPart tentacle1, tentacle2, tentacle3, tentacle4;
    private final ModelPart tentacle5, tentacle6, tentacle7, tentacle8;
    private final ModelPart tentacle9, tentacle10, tentacle11, tentacle12;
    private final ModelPart tentacle13, tentacle14, tentacle15, tentacle16;
    private final ModelPart scorpion1, scorpion2, scorpion3, scorpion4, scorpion5, scorpionStinger;
    private final ModelPart scorpionArmLeftUpper, scorpionArmLeftLower;
    private final ModelPart scorpionArmRightUpper, scorpionArmRightLower;
    private boolean kikakogouActive;

    public KikanModel(ModelPart root) {
        super(RenderType::entityCutoutNoCull);
        this.root = root;
        crocodile1 = root.getChild("crocodile1");
        crocodile2 = crocodile1.getChild("crocodile2");
        crocodile3 = crocodile2.getChild("crocodile3");
        crocodile4 = crocodile3.getChild("crocodile4");
        crocodile5 = crocodile4.getChild("crocodile5");
        tentacle1 = root.getChild("tentacle1");
        tentacle2 = tentacle1.getChild("tentacle2");
        tentacle3 = tentacle2.getChild("tentacle3");
        tentacle4 = tentacle3.getChild("tentacle4");
        tentacle5 = root.getChild("tentacle5");
        tentacle6 = tentacle5.getChild("tentacle6");
        tentacle7 = tentacle6.getChild("tentacle7");
        tentacle8 = tentacle7.getChild("tentacle8");
        tentacle9 = root.getChild("tentacle9");
        tentacle10 = tentacle9.getChild("tentacle10");
        tentacle11 = tentacle10.getChild("tentacle11");
        tentacle12 = tentacle11.getChild("tentacle12");
        tentacle13 = root.getChild("tentacle13");
        tentacle14 = tentacle13.getChild("tentacle14");
        tentacle15 = tentacle14.getChild("tentacle15");
        tentacle16 = tentacle15.getChild("tentacle16");
        scorpion1 = root.getChild("scorpion1");
        scorpion2 = scorpion1.getChild("scorpion2");
        scorpion3 = scorpion2.getChild("scorpion3");
        scorpion4 = scorpion3.getChild("scorpion4");
        scorpion5 = scorpion4.getChild("scorpion5");
        scorpionStinger = scorpion5.getChild("scorpionStinger");
        scorpionArmLeftUpper = root.getChild("scorpionArmLeftUpper");
        scorpionArmLeftLower = scorpionArmLeftUpper.getChild("scorpionArmLeftLower");
        scorpionArmRightUpper = root.getChild("scorpionArmRightUpper");
        scorpionArmRightLower = scorpionArmRightUpper.getChild("scorpionArmRightLower");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Crocodile Kikan: a broad armored tail with five independently articulated segments.
        PartDefinition c1 = root.addOrReplaceChild("crocodile1",
                CubeListBuilder.create().texOffs(0, 0).addBox(-2.3F, -2.0F, 0F, 4.6F, 4.0F, 4.0F),
                PartPose.offset(0F, 0F, 1.5F));
        c1.addOrReplaceChild("crocodileArmor1",
                CubeListBuilder.create().texOffs(24, 0).addBox(-0.8F, -2.7F, 1.0F, 1.6F, 0.8F, 1.8F),
                PartPose.ZERO);
        PartDefinition c2 = c1.addOrReplaceChild("crocodile2",
                CubeListBuilder.create().texOffs(0, 8).addBox(-2.0F, -1.8F, 0F, 4.0F, 3.6F, 4.5F),
                PartPose.offset(0F, 0F, 4F));
        c2.addOrReplaceChild("crocodileArmor2",
                CubeListBuilder.create().texOffs(24, 4).addBox(-0.7F, -2.4F, 1.0F, 1.4F, 0.7F, 1.6F),
                PartPose.ZERO);
        PartDefinition c3 = c2.addOrReplaceChild("crocodile3",
                CubeListBuilder.create().texOffs(0, 16).addBox(-1.6F, -1.45F, 0F, 3.2F, 2.9F, 4.5F),
                PartPose.offset(0F, 0F, 4.5F));
        c3.addOrReplaceChild("crocodileArmor3",
                CubeListBuilder.create().texOffs(24, 8).addBox(-0.6F, -2.0F, 0.9F, 1.2F, 0.6F, 1.5F),
                PartPose.ZERO);
        PartDefinition c4 = c3.addOrReplaceChild("crocodile4",
                CubeListBuilder.create().texOffs(0, 24).addBox(-1.2F, -1.1F, 0F, 2.4F, 2.2F, 4.2F),
                PartPose.offset(0F, 0F, 4.5F));
        c4.addOrReplaceChild("crocodileArmor4",
                CubeListBuilder.create().texOffs(24, 12).addBox(-0.45F, -1.6F, 0.9F, 0.9F, 0.5F, 1.4F),
                PartPose.ZERO);
        PartDefinition c5 = c4.addOrReplaceChild("crocodile5",
                CubeListBuilder.create().texOffs(16, 24).addBox(-0.75F, -0.7F, 0F, 1.5F, 1.4F, 3.8F),
                PartPose.offset(0F, 0F, 4.2F));

        addTentacleChain(root, "tentacle1", "tentacle2", "tentacle3", "tentacle4", 0, 0);
        addTentacleChain(root, "tentacle5", "tentacle6", "tentacle7", "tentacle8", 32, 0);
        addTentacleChain(root, "tentacle9", "tentacle10", "tentacle11", "tentacle12", 64, 0);
        addTentacleChain(root, "tentacle13", "tentacle14", "tentacle15", "tentacle16", 96, 0);

        // Scorpion tail: broader armored base, progressively slimmer joints, and a distinct hooked tip.
        // Anatomical scorpion metasoma: five distinct armored links curve upward into a bulb and hooked telson.
        PartDefinition s1 = root.addOrReplaceChild("scorpion1",
                CubeListBuilder.create().texOffs(0, 96).addBox(-2.1F, -1.9F, 0F, 4.2F, 3.8F, 4.6F),
                PartPose.offset(0F, 1.0F, 1.5F));
        s1.addOrReplaceChild("scorpionPlate1",
                CubeListBuilder.create().texOffs(40, 96).addBox(-1.65F, -2.25F, 0.35F, 3.3F, 0.55F, 2.8F),
                PartPose.ZERO);
        PartDefinition s2 = s1.addOrReplaceChild("scorpion2",
                CubeListBuilder.create().texOffs(12, 96).addBox(-1.75F, -1.6F, 0F, 3.5F, 3.2F, 4.2F),
                PartPose.offset(0F, -0.55F, 3.8F));
        s2.addOrReplaceChild("scorpionPlate2",
                CubeListBuilder.create().texOffs(40, 100).addBox(-1.35F, -1.95F, 0.35F, 2.7F, 0.5F, 2.5F),
                PartPose.ZERO);
        PartDefinition s3 = s2.addOrReplaceChild("scorpion3",
                CubeListBuilder.create().texOffs(24, 96).addBox(-1.4F, -1.3F, 0F, 2.8F, 2.6F, 4.0F),
                PartPose.offset(0F, -0.75F, 3.5F));
        s3.addOrReplaceChild("scorpionPlate3",
                CubeListBuilder.create().texOffs(40, 104).addBox(-1.05F, -1.65F, 0.35F, 2.1F, 0.45F, 2.3F),
                PartPose.ZERO);
        PartDefinition s4 = s3.addOrReplaceChild("scorpion4",
                CubeListBuilder.create().texOffs(36, 96).addBox(-1.05F, -1.0F, 0F, 2.1F, 2.0F, 3.8F),
                PartPose.offset(0F, -0.8F, 3.3F));
        s4.addOrReplaceChild("scorpionPlate4",
                CubeListBuilder.create().texOffs(40, 108).addBox(-0.72F, -1.32F, 0.35F, 1.44F, 0.4F, 2.1F),
                PartPose.ZERO);
        PartDefinition s5 = s4.addOrReplaceChild("scorpion5",
                CubeListBuilder.create().texOffs(48, 96).addBox(-0.78F, -0.75F, 0F, 1.56F, 1.5F, 3.4F),
                PartPose.offset(0F, -0.65F, 3.0F));
        PartDefinition telson = s5.addOrReplaceChild("scorpionStinger",
                CubeListBuilder.create().texOffs(68, 96).addBox(-0.92F, -0.82F, 0F, 1.84F, 1.64F, 2.6F),
                PartPose.offset(0F, -0.55F, 2.8F));
        telson.addOrReplaceChild("scorpionStingerTip",
                CubeListBuilder.create().texOffs(84, 96).addBox(-0.38F, -0.38F, 0F, 0.76F, 0.76F, 3.0F),
                PartPose.offset(0F, -0.2F, 2.3F));

        PartDefinition leftUpper = root.addOrReplaceChild("scorpionArmLeftUpper",
                CubeListBuilder.create().texOffs(0, 112).addBox(-1.5F, -1.5F, -0.5F, 3F, 4.5F, 3F),
                PartPose.offset(-2.7F, -1.5F, 0F));
        leftUpper.addOrReplaceChild("scorpionArmLeftLower",
                CubeListBuilder.create().texOffs(16, 112).addBox(-1.35F, -1.35F, 0F, 2.7F, 4F, 2.7F),
                PartPose.offset(0F, 4F, 0.2F));
        PartDefinition rightUpper = root.addOrReplaceChild("scorpionArmRightUpper",
                CubeListBuilder.create().texOffs(0, 28).addBox(-1.5F, -1.5F, -0.5F, 3F, 4.5F, 3F),
                PartPose.offset(2.7F, -1.5F, 0F));
        rightUpper.addOrReplaceChild("scorpionArmRightLower",
                CubeListBuilder.create().texOffs(12, 28).addBox(-1.35F, -1.35F, 0F, 2.7F, 4F, 2.7F),
                PartPose.offset(0F, 4F, 0.2F));

        return LayerDefinition.create(mesh, 128, 128);
    }

    private static void addTentacleChain(PartDefinition root, String a, String b, String c, String d, int tx, int ty) {
        // Four tapered, overlapping mantle links. Each link has a visible ventral sucker row.
        PartDefinition p1 = root.addOrReplaceChild(a,
                CubeListBuilder.create().texOffs(tx, ty).addBox(-1.35F, -1.25F, 0F, 2.7F, 2.5F, 4.2F),
                PartPose.offset(0F, 0F, 1.0F));
        addSuckerPair(p1, 0.55F, 2.35F);
        PartDefinition p2 = p1.addOrReplaceChild(b,
                CubeListBuilder.create().texOffs(tx, ty + 24).addBox(-1.08F, -1.0F, 0F, 2.16F, 2.0F, 4.0F),
                PartPose.offset(0F, 0F, 3.2F));
        addSuckerPair(p2, 0.55F, 2.25F);
        PartDefinition p3 = p2.addOrReplaceChild(c,
                CubeListBuilder.create().texOffs(tx, ty + 48).addBox(-0.78F, -0.72F, 0F, 1.56F, 1.44F, 3.8F),
                PartPose.offset(0F, 0F, 3.0F));
        addSuckerPair(p3, 0.45F, 2.05F);
        PartDefinition p4 = p3.addOrReplaceChild(d,
                CubeListBuilder.create().texOffs(tx, ty + 72).addBox(-0.5F, -0.48F, 0F, 1.0F, 0.96F, 3.4F),
                PartPose.offset(0F, 0F, 2.8F));
        addSuckerPair(p4, 0.4F, 1.8F);
        p4.addOrReplaceChild(d + "Tip",
                CubeListBuilder.create().texOffs(112, 44).addBox(-0.38F, -0.34F, 0F, 0.76F, 0.68F, 1.0F),
                PartPose.offset(0F, 0F, 2.9F));
    }

    private static void addSuckerPair(PartDefinition segment, float firstZ, float secondZ) {
        // Paired, flattened cup rims; the dark center makes each sucker read clearly at game scale.
        for (int row = 0; row < 2; row++) {
            float z = row == 0 ? firstZ : secondZ;
            segment.addOrReplaceChild("suckerL" + row,
                    CubeListBuilder.create().texOffs(112, 0).addBox(-0.86F, 1.12F, z, 0.62F, 0.18F, 0.62F),
                    PartPose.ZERO);
            segment.addOrReplaceChild("suckerR" + row,
                    CubeListBuilder.create().texOffs(112, 0).addBox(0.24F, 1.12F, z, 0.62F, 0.18F, 0.62F),
                    PartPose.ZERO);
        }
    }

    public void setType(String type) {
        boolean crocodile = "CROCODILE_TAIL".equalsIgnoreCase(type)
                || "LIZARD_CROCODILE_TAIL".equalsIgnoreCase(type);
        boolean tentacle = "TENTACLE".equalsIgnoreCase(type);
        boolean scorpion = "SCORPION_TAIL".equalsIgnoreCase(type) || "SCORPION".equalsIgnoreCase(type);

        crocodile1.visible = crocodile;
        tentacle1.visible = tentacle;
        scorpion1.visible = scorpion;

        boolean extraTentacles = kikakogouActive && tentacle;
        tentacle5.visible = tentacle6.visible = tentacle7.visible = tentacle8.visible = extraTentacles;
        tentacle9.visible = tentacle10.visible = tentacle11.visible = tentacle12.visible = extraTentacles;
        tentacle13.visible = tentacle14.visible = tentacle15.visible = tentacle16.visible = extraTentacles;

        boolean extraScorpionArms = kikakogouActive && scorpion;
        scorpionArmLeftUpper.visible = scorpionArmLeftLower.visible = extraScorpionArms;
        scorpionArmRightUpper.visible = scorpionArmRightLower.visible = extraScorpionArms;

        if (tentacle) {
            if (kikakogouActive) {
                positionTentacleRoot(tentacle1, -2.25F, 0F, 0.9F);
                positionTentacleRoot(tentacle5, -0.75F, 0F, 0.9F);
                positionTentacleRoot(tentacle9, 0.75F, 0F, 0.9F);
                positionTentacleRoot(tentacle13, 2.25F, 0F, 0.9F);
            } else {
                positionTentacleRoot(tentacle1, 0F, 0F, 1.5F);
            }
        }
    }

    private static void positionTentacleRoot(ModelPart part, float x, float y, float z) {
        part.x = x;
        part.y = y;
        part.z = z;
    }

    public void setKikakogouActive(boolean active) {
        kikakogouActive = active;
    }

    // Backward-compatible overload for entity render layers that do not provide player movement data.
    public void animate(float progress, boolean heavy, String attackKey) {
        animate(progress, heavy, attackKey, 0F, 0F);
    }

    public void animate(float progress, boolean heavy, String attackKey, float ageInTicks, float movementAmount) {
        resetPose();

        // Idle pose: tentacles keep a soft S-curve; the scorpion tail stays raised above the back.
        float idle = ageInTicks * 0.075F;
        float sway = (float)Math.sin(idle);
        float move = Math.max(0F, Math.min(1F, movementAmount));
        poseTentacleIdle(tentacle1, tentacle2, tentacle3, tentacle4, idle, -0.18F, 1.0F + move * 0.35F);
        if (kikakogouActive) {
            poseTentacleIdle(tentacle5, tentacle6, tentacle7, tentacle8, idle + 0.8F, -0.24F, 0.85F);
            poseTentacleIdle(tentacle9, tentacle10, tentacle11, tentacle12, idle + 1.6F, 0.24F, 0.85F);
            poseTentacleIdle(tentacle13, tentacle14, tentacle15, tentacle16, idle + 2.4F, 0.18F, 0.85F);
        }
        // Default silhouette forms the characteristic lifted scorpion arch, with a curled venom tip.
        scorpion1.xRot = 0.20F + sway * 0.025F;
        scorpion2.xRot = 0.32F + (float)Math.sin(idle - 0.35F) * 0.035F;
        scorpion3.xRot = 0.48F + (float)Math.sin(idle - 0.7F) * 0.045F;
        scorpion4.xRot = 0.62F + (float)Math.sin(idle - 1.0F) * 0.055F;
        scorpion5.xRot = 0.72F + (float)Math.sin(idle - 1.15F) * 0.05F;
        scorpionStinger.xRot = 0.78F + (float)Math.sin(idle - 1.3F) * 0.06F;
        scorpionStinger.yRot = 0.08F + sway * 0.06F;

        float p = Math.max(0F, Math.min(1F, progress));
        float contactCenter = heavy ? 0.54F : 0.50F;
        float contactWidth = heavy ? 0.24F : 0.26F;
        float contact = Math.max(0.0F, 1.0F - Math.abs(p - contactCenter) / contactWidth);
        float power = heavy ? 1F : 0.82F;
        String key = attackKey == null ? "z" : attackKey.toLowerCase();

        if (crocodile1.visible) {
            if ("z".equals(key)) {
                // Barrage: a quick sequence of lateral tail strikes, each segment following the previous one.
                float burst = (float)Math.sin(p * Math.PI * 5.0F) * (0.35F + 0.65F * contact);
                float sweep = (float)Math.sin(p * Math.PI * 2.0F);
                crocodile1.yRot = 0.34F * sweep * power;
                crocodile2.yRot = -0.72F * sweep * power - 0.18F * burst;
                crocodile3.yRot = 1.02F * sweep * power + 0.36F * burst + 0.42F * contact;
                crocodile4.yRot = -1.12F * sweep * power - 0.42F * burst;
                crocodile5.yRot = 1.18F * sweep * power + 0.48F * burst;
                crocodile1.xRot = -0.12F * Math.abs(sweep);
                crocodile2.xRot = 0.20F * burst;
                crocodile3.xRot = -0.26F * contact;
                crocodile4.xRot = 0.18F * contact;
                crocodile5.xRot = -0.12F * contact;
            } else {
                // Jump slam: coil the tail during take-off, hold it overhead, then snap it down at landing.
                float coil = easeOut(segment(p, 0.00F, 0.30F));
                float hold = segment(p, 0.30F, 0.62F);
                float slam = easeInOut(segment(p, 0.62F, 0.82F));
                float recover = easeOut(segment(p, 0.82F, 1.00F));
                float raised = coil * (1.0F - hold) + hold;
                crocodile1.xRot = -0.48F * raised + 0.16F * recover;
                crocodile2.xRot = 0.82F * raised - 0.32F * slam + 0.12F * recover;
                crocodile3.xRot = -1.12F * raised + 1.42F * slam + 0.24F * recover;
                crocodile4.xRot = 0.86F * raised - 1.12F * slam + 0.18F * recover;
                crocodile5.xRot = -0.62F * raised + 0.92F * slam + 0.12F * recover;
                crocodile1.yRot = 0.18F * raised;
                crocodile2.yRot = -0.32F * raised;
                crocodile3.yRot = 0.48F * slam + 0.12F * contact;
                crocodile4.yRot = -0.36F * slam;
                crocodile5.yRot = 0.28F * slam;
            }
            return;
        }

        if (tentacle1.visible) {
            if ("z".equals(key)) {
                // Whip: the main tentacle winds back, then sends a travelling wave through each segment.
                animateTentacleWhip(tentacle1, tentacle2, tentacle3, tentacle4, p, contact, 1.0F, -0.28F);
                if (kikakogouActive) {
                    animateTentacleWhip(tentacle5, tentacle6, tentacle7, tentacle8, p, contact, 0.96F, -0.10F);
                    animateTentacleWhip(tentacle9, tentacle10, tentacle11, tentacle12, p, contact, 1.04F, 0.10F);
                    animateTentacleWhip(tentacle13, tentacle14, tentacle15, tentacle16, p, contact, 0.92F, 0.28F);
                }
            } else {
                // Grab: spread the tendrils, curl their tips inward, then hold the captured target.
                animateTentacleGrab(tentacle1, tentacle2, tentacle3, tentacle4, p, contact, 1.0F, -0.28F);
                if (kikakogouActive) {
                    animateTentacleGrab(tentacle5, tentacle6, tentacle7, tentacle8, p, contact, 0.96F, -0.10F);
                    animateTentacleGrab(tentacle9, tentacle10, tentacle11, tentacle12, p, contact, 1.04F, 0.10F);
                    animateTentacleGrab(tentacle13, tentacle14, tentacle15, tentacle16, p, contact, 0.92F, 0.28F);
                }
            }
            return;
        }

        if (scorpion1.visible) {
            if ("z".equals(key)) {
                // Sting: lift the segmented tail, drive the stinger forward, then recoil.
                float lift = easeOut(segment(p, 0.00F, 0.34F));
                float thrust = easeInOut(segment(p, 0.34F, 0.60F));
                float recoil = easeOut(segment(p, 0.70F, 1.00F));
                scorpion1.xRot = -0.48F * lift + 0.16F * recoil;
                scorpion2.xRot = 0.72F * lift - 0.22F * thrust + 0.12F * recoil;
                scorpion3.xRot = -0.98F * lift + 0.38F * thrust;
                scorpion4.xRot = 1.18F * lift - 0.62F * thrust;
                scorpion5.xRot = 0.92F * lift - 0.48F * thrust;
                scorpionStinger.xRot = -1.42F * lift + 1.08F * thrust + 0.30F * recoil;
                scorpion1.yRot = 0.12F * lift;
                scorpion2.yRot = -0.20F * lift;
                scorpion3.yRot = 0.30F * thrust;
                scorpion4.yRot = -0.42F * thrust;
            } else {
                // Hallucination: open the claws, raise the stinger, and sustain a controlled tremor.
                float spread = easeOut(segment(p, 0.00F, 0.30F));
                float hold = 1.0F - easeIn(segment(p, 0.84F, 1.00F));
                float pose = spread * hold;
                float tremor = (float)Math.sin(p * Math.PI * 12.0F) * 0.12F * pose;
                scorpion1.xRot = -0.18F * pose;
                scorpion2.xRot = 0.38F * pose;
                scorpion3.xRot = -0.62F * pose;
                scorpion4.xRot = 0.86F * pose;
                scorpion5.xRot = 0.94F * pose;
                scorpionStinger.xRot = -1.18F * pose - tremor;
                scorpionStinger.yRot = 0.24F * pose + tremor;
            }
            if (kikakogouActive) {
                float arm = easeOut(segment(p, 0.04F, 0.34F)) * (1.0F - easeIn(segment(p, 0.84F, 1.00F)));
                float pulse = (float)Math.sin(p * Math.PI * 8.0F) * 0.10F * arm;
                scorpionArmLeftUpper.xRot = -0.52F * arm - pulse;
                scorpionArmLeftLower.xRot = 0.82F * arm + pulse;
                scorpionArmRightUpper.xRot = -0.52F * arm + pulse;
                scorpionArmRightLower.xRot = 0.82F * arm - pulse;
                if ("c".equals(key)) {
                    scorpionArmLeftUpper.yRot = 0.72F * arm;
                    scorpionArmRightUpper.yRot = -0.72F * arm;
                } else {
                    scorpionArmLeftUpper.yRot = -0.32F * arm;
                    scorpionArmRightUpper.yRot = 0.32F * arm;
                }
            }
        }
    }

    private static void poseTentacleIdle(ModelPart a, ModelPart b, ModelPart c, ModelPart d,
                                             float phase, float splay, float scale) {
        float wave = (float)Math.sin(phase) * 0.12F * scale;
        a.yRot = splay + wave * 0.45F;
        b.yRot = -splay * 0.75F + (float)Math.sin(phase - 0.45F) * 0.18F * scale;
        c.yRot = splay * 0.55F + (float)Math.sin(phase - 0.9F) * 0.24F * scale;
        d.yRot = -splay * 0.35F + (float)Math.sin(phase - 1.35F) * 0.30F * scale;
        a.xRot = -0.10F + wave * 0.3F;
        b.xRot = 0.16F + (float)Math.sin(phase - 0.5F) * 0.07F;
        c.xRot = -0.20F + (float)Math.sin(phase - 1.0F) * 0.09F;
        d.xRot = 0.24F + (float)Math.sin(phase - 1.5F) * 0.12F;
    }

    private static void animateTentacleWhip(ModelPart a, ModelPart b, ModelPart c, ModelPart d,
                                               float p, float contact, float multiplier, float splay) {
        float windup = 1.0F - easeIn(segment(p, 0.00F, 0.28F));
        float snap = easeOut(segment(p, 0.28F, 0.62F));
        float recover = easeOut(segment(p, 0.74F, 1.00F));
        a.yRot = splay - 0.42F * windup + 0.22F * snap + 0.10F * recover;
        b.yRot = 0.68F * windup - 0.72F * snap;
        c.yRot = -0.92F * windup + 1.08F * snap;
        d.yRot = 1.12F * windup - 1.42F * snap;
        a.xRot = -0.12F * snap;
        b.xRot = 0.18F * snap;
        c.xRot = -0.24F * snap;
        d.xRot = 0.34F * snap + 0.18F * contact;
        float recoil = 0.12F * recover * multiplier;
        d.yRot += recoil;
    }

    private static void animateTentacleGrab(ModelPart a, ModelPart b, ModelPart c, ModelPart d,
                                               float p, float contact, float multiplier, float splay) {
        float spread = easeOut(segment(p, 0.00F, 0.30F));
        float curl = easeInOut(segment(p, 0.28F, 0.62F));
        float hold = 1.0F - easeIn(segment(p, 0.82F, 1.00F));
        float pose = spread * hold * multiplier;
        a.yRot = splay + 0.34F * spread - 0.12F * curl;
        b.yRot = -0.42F * spread - 0.42F * curl;
        c.yRot = 0.58F * spread + 0.62F * curl;
        d.yRot = -0.72F * spread - 0.88F * curl;
        a.xRot = -0.08F * pose;
        b.xRot = 0.16F * pose;
        c.xRot = -0.24F * pose;
        d.xRot = 0.34F * pose + 0.10F * contact;
    }


    private static float segment(float value, float start, float end) {
        if (end <= start) return value >= end ? 1.0F : 0.0F;
        return Math.max(0.0F, Math.min(1.0F, (value - start) / (end - start)));
    }

    private static float easeIn(float value) {
        float t = Math.max(0.0F, Math.min(1.0F, value));
        return t * t;
    }

    private static float easeOut(float value) {
        float t = Math.max(0.0F, Math.min(1.0F, value));
        return 1.0F - (1.0F - t) * (1.0F - t);
    }

    private static float easeInOut(float value) {
        float t = Math.max(0.0F, Math.min(1.0F, value));
        return t * t * (3.0F - 2.0F * t);
    }

    public void resetPose() {
        reset(crocodile1); reset(crocodile2); reset(crocodile3); reset(crocodile4); reset(crocodile5);
        reset(tentacle1); reset(tentacle2); reset(tentacle3); reset(tentacle4);
        reset(tentacle5); reset(tentacle6); reset(tentacle7); reset(tentacle8);
        reset(tentacle9); reset(tentacle10); reset(tentacle11); reset(tentacle12);
        reset(tentacle13); reset(tentacle14); reset(tentacle15); reset(tentacle16);
        reset(scorpion1); reset(scorpion2); reset(scorpion3); reset(scorpion4); reset(scorpion5); reset(scorpionStinger);
        reset(scorpionArmLeftUpper); reset(scorpionArmLeftLower);
        reset(scorpionArmRightUpper); reset(scorpionArmRightLower);
    }

    private static void reset(ModelPart part) {
        part.xRot = 0F;
        part.yRot = 0F;
        part.zRot = 0F;
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
        root.render(poseStack, buffer, packedLight, packedOverlay, color);
    }

    @Override
    public void setupAnim(AbstractClientPlayer entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
    }
}
