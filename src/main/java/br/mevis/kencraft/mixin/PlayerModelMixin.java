package br.mevis.kencraft.mixin;

import br.mevis.kencraft.client.JioPlayerAnimator;
import br.mevis.kencraft.data.JioAnimationData;
import br.mevis.kencraft.data.ModAttachments;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Adds expressive locomotion and unarmed-combat polish on top of vanilla player
 * animation, then applies KenCraft's server-replicated Jio choreography.
 */
@Mixin(PlayerModel.class)
public abstract class PlayerModelMixin<T extends LivingEntity> {

    @Inject(method = "setupAnim", at = @At("TAIL"))
    private void kencraft$applyPlayerAnimations(T entity, float limbSwing, float limbSwingAmount,
                                                 float ageInTicks, float netHeadYaw, float headPitch,
                                                 CallbackInfo ci) {
        if (!(entity instanceof Player player) || !player.isAlive()) return;

        PlayerModel<?> model = (PlayerModel<?>) (Object) this;
        long gameTime = player.level().getGameTime();
        JioAnimationData animation = player.getData(ModAttachments.JIO_ANIMATION);
        boolean jioActive = animation != null && animation.activeAt(gameTime);

        // Jio choreography owns the full-body pose while a technique is active.
        if (!jioActive) {
            kencraft$applyLocomotion(model, player, limbSwing, limbSwingAmount);
            kencraft$applyUnarmedCombo(model, player, ageInTicks - player.tickCount);
        }

        JioPlayerAnimator.apply(model, player, animation, gameTime);
    }

    /**
     * Builds on the vanilla gait instead of replacing it: the stride remains
     * familiar, while torso rotation, head counter-motion, arm follow-through
     * and a restrained vertical bounce give walking and sprinting more weight.
     */
    private static void kencraft$applyLocomotion(PlayerModel<?> model, Player player,
                                                  float limbSwing, float limbSwingAmount) {
        if (player.isPassenger() || player.isFallFlying() || player.isCrouching()
                || player.isSwimming()) return;

        float amount = clamp(limbSwingAmount, 0.0F, 1.0F);
        if (amount < 0.01F) return;

        boolean sprinting = player.isSprinting();
        float intensity = amount * (sprinting ? 1.0F : 0.72F);
        float cycle = limbSwing * 0.6662F;
        float stride = (float) Math.sin(cycle);
        float counterStride = (float) Math.cos(cycle);
        float bounce = (float) Math.abs(Math.sin(cycle * 2.0F));

        // Forward lean and alternating torso rotation make each step readable.
        model.body.xRot += (sprinting ? -0.145F : -0.045F) * intensity;
        model.body.yRot += stride * (sprinting ? 0.085F : 0.045F) * intensity;
        model.body.zRot += counterStride * (sprinting ? 0.035F : 0.018F) * intensity;
        model.body.y += bounce * (sprinting ? 0.24F : 0.10F) * intensity;

        // The arms follow through more clearly without replacing vanilla timing.
        float armSwing = counterStride * (sprinting ? 0.20F : 0.12F) * amount;
        model.rightArm.xRot += armSwing;
        model.leftArm.xRot -= armSwing;
        model.rightArm.zRot += (sprinting ? 0.045F : 0.025F) * amount;
        model.leftArm.zRot -= (sprinting ? 0.045F : 0.025F) * amount;

        // A small opposite leg correction adds weight while preserving the gait.
        float legFollow = stride * (sprinting ? 0.10F : 0.055F) * amount;
        model.rightLeg.xRot += legFollow;
        model.leftLeg.xRot -= legFollow;

        // The head subtly compensates for torso movement, keeping the gaze stable.
        model.head.yRot -= stride * (sprinting ? 0.035F : 0.020F) * intensity;
        model.head.zRot -= model.body.zRot * 0.22F;
    }

    /**
     * Extends the existing vanilla bare-hand swing into a compact punch-and-kick
     * combination. Held-item attacks are left untouched.
     */
    private static void kencraft$applyUnarmedCombo(PlayerModel<?> model, Player player,
                                                    float partialTick) {
        if (!player.getMainHandItem().isEmpty() || !player.getOffhandItem().isEmpty()) return;

        float progress = player.getAttackAnim(partialTick);
        if (progress <= 0.001F) return;

        float punch = (float) Math.sin(progress * Math.PI);
        float kickProgress = clamp((progress - 0.20F) / 0.62F, 0.0F, 1.0F);
        float kick = (float) Math.sin(kickProgress * Math.PI);
        if (kick <= 0.001F) return;

        boolean rightHanded = player.getMainArm() == HumanoidArm.RIGHT;
        float side = rightHanded ? 1.0F : -1.0F;

        model.body.yRot += -side * 0.12F * punch;
        model.body.xRot -= 0.035F * punch;

        // The leg opposite the punching arm performs the forward follow-up.
        if (rightHanded) {
            model.leftLeg.xRot -= 0.72F * kick;
            model.leftLeg.yRot += 0.07F * kick;
        } else {
            model.rightLeg.xRot -= 0.72F * kick;
            model.rightLeg.yRot -= 0.07F * kick;
        }
        model.body.yRot += side * 0.08F * kick;
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }
}
