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

        float movement = Math.max(0.0F, Math.min(1.0F, limbSwingAmount));
        if (movement < 0.025F) return;

        String clip = player.isSprinting() ? "player_run" : "player_walk";
        float phase = limbSwing * 0.6662F;
        if (!PlayerKeyframeAnimations.applyLoop(model, clip, phase, movement)) {
            applyFallback(model, phase, movement, player.isSprinting());
        }
    }

    private static void applyFallback(PlayerModel<?> model, float phase, float movement, boolean sprinting) {
        float stride = (float)Math.sin(phase);
        float counterStride = (float)Math.sin(phase + Math.PI);
        float lean = sprinting ? 0.17F : 0.055F;

        model.body.xRot += lean * movement;
        model.body.yRot += stride * 0.035F * movement;
        model.body.y += (float)Math.abs(Math.sin(phase * 2.0F)) * (sprinting ? 0.35F : 0.12F) * movement;
        model.head.xRot -= lean * 0.16F * movement;
        model.rightArm.xRot += counterStride * (sprinting ? 0.18F : 0.07F) * movement;
        model.leftArm.xRot += stride * (sprinting ? 0.18F : 0.07F) * movement;
        model.rightArm.zRot += stride * 0.035F * movement;
        model.leftArm.zRot -= stride * 0.035F * movement;
    }
}
