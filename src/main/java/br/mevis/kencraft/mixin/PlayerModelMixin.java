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
 * Adds lightweight movement and unarmed-combat polish on top of vanilla player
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

        kencraft$applyLocomotion(model, player, limbSwing, limbSwingAmount);

        JioAnimationData animation = player.getData(ModAttachments.JIO_ANIMATION);
        boolean jioActive = animation != null && animation.activeAt(gameTime);
        if (!jioActive) {
            kencraft$applyUnarmedCombo(model, player, ageInTicks - player.tickCount);
        }

        JioPlayerAnimator.apply(model, player, animation, gameTime);
    }

    /**
     * Vanilla already animates the limbs. These restrained secondary motions
     * add weight to the torso and a small step bounce without replacing its gait.
     */
    private static void kencraft$applyLocomotion(PlayerModel<?> model, Player player,
                                                  float limbSwing, float limbSwingAmount) {
        if (player.isPassenger() || player.isFallFlying() || player.isCrouching()) return;

        float amount = clamp(limbSwingAmount, 0.0F, 1.0F);
        if (amount < 0.01F) return;

        boolean sprinting = player.isSprinting();
        float intensity = amount * (sprinting ? 1.0F : 0.58F);
        float cycle = limbSwing * 0.6662F;
        float step = (float) Math.sin(cycle * 2.0F);
        float bounce = (float) Math.abs(Math.cos(cycle * 2.0F));

        model.body.xRot += sprinting ? -0.085F * intensity : -0.025F * intensity;
        model.body.yRot += step * 0.025F * intensity;
        model.body.y += bounce * (sprinting ? 0.20F : 0.12F) * intensity;

        // A subtle opposing leg follow-through reinforces the existing stride.
        float legFollow = step * (sprinting ? 0.055F : 0.025F) * amount;
        model.rightLeg.xRot += legFollow;
        model.leftLeg.xRot -= legFollow;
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