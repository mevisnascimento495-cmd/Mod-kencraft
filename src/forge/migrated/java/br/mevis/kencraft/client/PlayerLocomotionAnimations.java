package br.mevis.kencraft.client;

import br.mevis.kencraft.data.JioAnimationData;
import br.mevis.kencraft.data.ModAttachments;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

/** Full-body walk/run keyframes applied after the vanilla player pose. */
public final class PlayerLocomotionAnimations {
    private PlayerLocomotionAnimations() {}

    public static void apply(PlayerModel<?> model, Player player,
                             float limbSwing, float limbSwingAmount, float ageInTicks) {
        if (model == null || player == null || !player.isAlive()
                || !player.onGround() || player.isPassenger() || player.isCrouching()
                || player.isSwimming() || player.isFallFlying() || player.isUsingItem()) {
            return;
        }

        long gameTime = player.level().getGameTime();
        JioAnimationData jio = player.getData(ModAttachments.JIO_ANIMATION);
        if (jio != null && jio.activeAt(gameTime)) return;

        if (player.getData(ModAttachments.KIKAN_ANIMATION).activeAt(gameTime)
                || player.getData(ModAttachments.KIKAKOGOU_STATE).active()) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        if (player == minecraft.player
                && (JioAnimationState.active() || KikanAnimationState.active())) {
            return;
        }
        if (UnarmedCombatAnimations.isPlaying(player)) return;

        boolean sprinting = player.isSprinting();
        float movement = Math.max(0.0F, Math.min(1.0F,
                limbSwingAmount * (sprinting ? 1.45F : 1.35F)));
        if (movement < 0.025F) return;

        // Keep the custom keyframed gait clearly visible even at normal walking
        // speeds, while retaining a smooth blend as movement starts and stops.
        float animationWeight = Math.min(1.0F, 0.55F + movement * 0.65F);
        String clip = sprinting ? "player_run" : "player_walk";
        float phase = limbSwing * 0.6662F;
        boolean animateArms = player.getMainHandItem().isEmpty() && player.getOffhandItem().isEmpty();
        if (!PlayerKeyframeAnimations.applyLoop(model, clip, phase, animationWeight, animateArms)) {
            applyFallback(model, phase, movement, sprinting, animateArms);
        }
    }

    private static void applyFallback(PlayerModel<?> model, float phase, float movement,
                                      boolean sprinting, boolean animateArms) {
        float stride = (float)Math.sin(phase);
        float oppositeStride = (float)Math.sin(phase + Math.PI);
        float legSwing = sprinting ? 1.55F : 0.90F;
        float lean = sprinting ? 0.24F : 0.07F;

        model.body.xRot += lean * movement;
        model.body.yRot += stride * (sprinting ? 0.10F : 0.055F) * movement;
        model.body.y += (float)Math.abs(Math.sin(phase * 2.0F))
                * (sprinting ? 0.16F : 0.07F) * movement;
        model.leftLeg.xRot = model.leftLeg.xRot * (1.0F - movement)
                + stride * legSwing * movement;
        model.rightLeg.xRot = model.rightLeg.xRot * (1.0F - movement)
                + oppositeStride * legSwing * movement;

        if (animateArms) {
            float armSwing = sprinting ? 1.15F : 0.62F;
            model.rightArm.xRot = model.rightArm.xRot * (1.0F - movement)
                    + oppositeStride * armSwing * movement;
            model.leftArm.xRot = model.leftArm.xRot * (1.0F - movement)
                    + stride * armSwing * movement;
        }
    }
}
