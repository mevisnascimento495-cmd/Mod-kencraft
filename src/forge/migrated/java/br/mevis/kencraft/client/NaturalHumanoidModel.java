package br.mevis.kencraft.client;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

import java.util.Map;
import java.util.WeakHashMap;

/** Shared restrained locomotion and three-beat unarmed combo poses for humanoid NPCs. */
public class NaturalHumanoidModel<T extends LivingEntity> extends HumanoidModel<T> {
    private final Map<T, ComboState> comboStates = new WeakHashMap<>();

    public NaturalHumanoidModel(ModelPart root) {
        super(root);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);

        float motion = Mth.clamp(limbSwingAmount, 0.0F, 1.0F);
        float cycle = limbSwing * 0.6662F;
        float stride = Mth.sin(cycle) * motion;
        boolean sprinting = entity.isSprinting();

        if (sprinting && motion > 0.01F) {
            // Dedicated run gait: replace the vanilla limb cycle with longer,
            // faster strides and a counter-swinging upper body.
            float runCycle = cycle * 1.08F;
            float runWave = Mth.cos(runCycle);
            rightLeg.xRot = runWave * 1.82F * motion;
            leftLeg.xRot = -runWave * 1.82F * motion;
            rightArm.xRot = -runWave * 1.28F * motion - 0.16F * motion;
            leftArm.xRot = runWave * 1.28F * motion - 0.16F * motion;
            rightArm.zRot += Mth.sin(runCycle) * 0.075F * motion;
            leftArm.zRot -= Mth.sin(runCycle) * 0.075F * motion;
            body.xRot += 0.27F * motion;
            body.yRot += Mth.sin(runCycle) * 0.12F * motion;
            body.y += Mth.abs(Mth.sin(runCycle * 2.0F)) * 0.15F * motion;
            head.xRot -= 0.035F * motion;
        } else if (motion > 0.01F) {
            // Walk is also a custom gait, not a small additive adjustment
            // to Minecraft's default arm and leg swing.
            float walkWave = Mth.cos(cycle);
            rightLeg.xRot = walkWave * 0.78F * motion;
            leftLeg.xRot = -walkWave * 0.78F * motion;
            rightArm.xRot = -walkWave * 0.34F * motion;
            leftArm.xRot = walkWave * 0.34F * motion;
            body.yRot += Mth.sin(cycle) * 0.075F * motion;
            body.xRot += 0.035F * motion;
            body.y += Mth.abs(Mth.sin(cycle * 2.0F)) * 0.045F * motion;
            rightArm.zRot += Mth.sin(cycle) * 0.035F * motion;
            leftArm.zRot -= Mth.sin(cycle) * 0.035F * motion;
        }

        head.yRot += Mth.sin(ageInTicks * 0.08F) * 0.012F;

        float attack = Mth.clamp(entity.getAttackAnim(ageInTicks - entity.tickCount), 0.0F, 1.0F);
        ComboState combo = comboStates.computeIfAbsent(entity, ignored -> new ComboState());
        if (attack <= 0.05F) {
            combo.readyForNext = true;
            return;
        }
        if (combo.readyForNext) {
            combo.step = (combo.step + 1) % 3;
            combo.readyForNext = false;
        }

        float impact = Mth.sin(attack * Mth.PI);
        switch (combo.step) {
            case 0 -> {
                rightArm.xRot -= impact * 1.95F;
                rightArm.yRot -= impact * 0.12F;
                leftArm.xRot += impact * 0.18F;
                body.yRot -= impact * 0.08F;
            }
            case 1 -> {
                leftArm.xRot -= impact * 1.95F;
                leftArm.yRot += impact * 0.12F;
                rightArm.xRot += impact * 0.18F;
                body.yRot += impact * 0.08F;
            }
            default -> {
                rightLeg.xRot -= impact * 1.45F;
                leftArm.xRot -= impact * 0.28F;
                rightArm.xRot += impact * 0.16F;
                body.xRot += impact * 0.06F;
            }
        }
    }

    private static final class ComboState {
        private int step = 2;
        private boolean readyForNext = true;
    }
}
