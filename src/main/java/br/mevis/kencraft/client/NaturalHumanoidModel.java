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
        float sway = Mth.cos(cycle) * 0.035F * motion;
        float counterSway = Mth.sin(cycle) * 0.025F * motion;
        body.yRot += sway;
        body.xRot += 0.035F * motion;
        rightArm.zRot += counterSway;
        leftArm.zRot -= counterSway;

        if (entity.isSprinting()) {
            body.xRot += 0.045F;
            rightArm.xRot -= 0.08F;
            leftArm.xRot -= 0.08F;
            rightLeg.xRot *= 1.08F;
            leftLeg.xRot *= 1.08F;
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
                rightArm.xRot -= impact * 1.45F;
                rightArm.yRot -= impact * 0.12F;
                leftArm.xRot += impact * 0.18F;
                body.yRot -= impact * 0.08F;
            }
            case 1 -> {
                leftArm.xRot -= impact * 1.45F;
                leftArm.yRot += impact * 0.12F;
                rightArm.xRot += impact * 0.18F;
                body.yRot += impact * 0.08F;
            }
            default -> {
                rightLeg.xRot -= impact * 1.12F;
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
