package br.mevis.kencraft.mixin;

import br.mevis.kencraft.client.JioPlayerAnimator;
import br.mevis.kencraft.data.JioAnimationData;
import br.mevis.kencraft.data.ModAttachments;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Adds expressive locomotion and unarmed-combat polish on top of vanilla player
 * animation, then applies KenCraft's server-replicated Jio choreography.
 */
@Mixin(PlayerModel.class)
public abstract class PlayerModelMixin<T extends LivingEntity> {

    // Hand-authored cyclic pose tracks: eight samples per stride, in radians.
    // Catmull-Rom interpolation keeps the motion continuous between poses.
    @Unique private static final float KENCRAFT_TWO_PI = (float) (Math.PI * 2.0);
    @Unique private static final float[] KENCRAFT_WALK_GAIT = {
            -0.18F, 0.30F, 0.90F, 1.12F, 0.20F, -0.42F, -0.95F, -0.97F
    };
    @Unique private static final float[] KENCRAFT_SPRINT_GAIT = {
            -0.38F, 0.48F, 1.48F, 1.86F, 0.32F, -0.70F, -1.62F, -1.44F
    };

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
     * A keyframed walk/sprint cycle built around the vanilla hip and shoulder pivots.
     * It never translates individual body parts, so the legs remain anchored to
     * the pelvis and the torso cannot separate from the lower body.
     */
    private static void kencraft$applyLocomotion(PlayerModel<?> model, Player player,
                                                  float limbSwing, float limbSwingAmount) {
        if (player.isPassenger() || player.isFallFlying() || player.isCrouching()
                || player.isSwimming() || !player.onGround()) return;

        float amount = clamp(limbSwingAmount, 0.0F, 1.0F);
        if (amount < 0.01F) return;

        boolean sprinting = player.isSprinting();
        float motion = clamp(amount * (sprinting ? 1.55F : 1.30F), 0.0F, 1.0F);
        float phase = limbSwing * (0.6662F / KENCRAFT_TWO_PI);
        float[] track = sprinting ? KENCRAFT_SPRINT_GAIT : KENCRAFT_WALK_GAIT;

        // Opposite legs are sampled half a cycle apart, with a non-sinusoidal
        // contact/swing profile so the stride has a clear push-off and recovery.
        float rightLegPose = kencraft$sampleGait(track, phase);
        float leftLegPose = kencraft$sampleGait(track, phase + 0.5F);
        float rightLeg = rightLegPose * motion;
        float leftLeg = leftLegPose * motion;

        model.rightLeg.xRot = rightLeg;
        model.leftLeg.xRot = leftLeg;

        // A small hip-axis twist adds life without moving either leg's pivot.
        float hipSweep = (float) Math.sin(phase * KENCRAFT_TWO_PI)
                * (sprinting ? 0.055F : 0.035F) * motion;
        model.rightLeg.yRot = hipSweep;
        model.leftLeg.yRot = -hipSweep;

        // Arms follow the opposite leg, as in a coordinated human gait.
        // Existing item-use and attack poses retain full control of the arms.
        if (player.getMainHandItem().isEmpty() && player.getOffhandItem().isEmpty()
                && !player.swinging) {
            float armFollow = sprinting ? 0.78F : 0.66F;
            float sprintDrive = sprinting ? 0.10F * motion : 0.0F;
            model.rightArm.xRot = leftLeg * armFollow + sprintDrive;
            model.leftArm.xRot = rightLeg * armFollow + sprintDrive;

            float shoulderSweep = (float) Math.sin(phase * KENCRAFT_TWO_PI)
                    * (sprinting ? 0.095F : 0.055F) * motion;
            model.rightArm.yRot = shoulderSweep;
            model.leftArm.yRot = -shoulderSweep;
            model.rightArm.zRot = -shoulderSweep * 0.55F;
            model.leftArm.zRot = shoulderSweep * 0.55F;
        }
    }

    @Unique
    private static float kencraft$sampleGait(float[] track, float phase) {
        float wrapped = phase - (float) Math.floor(phase);
        float position = wrapped * track.length;
        int index = (int) position;
        float t = position - index;

        float p0 = track[(index + track.length - 1) % track.length];
        float p1 = track[index];
        float p2 = track[(index + 1) % track.length];
        float p3 = track[(index + 2) % track.length];

        float t2 = t * t;
        float t3 = t2 * t;
        return 0.5F * ((2.0F * p1)
                + (-p0 + p2) * t
                + (2.0F * p0 - 5.0F * p1 + 4.0F * p2 - p3) * t2
                + (-p0 + 3.0F * p1 - 3.0F * p2 + p3) * t3);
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
