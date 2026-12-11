package br.mevis.kencraft.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Locomotion animations for every rendered player, delegated to Player Animator.
 * The dedicated layer is only changed when the desired clip changes, so loops
 * are not restarted every render frame and combat/technique poses retain priority.
 */
public final class PlayerLocomotionAnimations {
    private static final ResourceLocation WALK =
            ResourceLocation.fromNamespaceAndPath("kencraft", "player_walk");
    private static final ResourceLocation RUN =
            ResourceLocation.fromNamespaceAndPath("kencraft", "player_run");

    private static final double MIN_MOVEMENT_SQUARED = 0.0004D;
    private static final Map<UUID, ResourceLocation> PLAYING = new HashMap<>();
    private static ClientLevel trackedLevel;

    private PlayerLocomotionAnimations() {}

    public static void apply(PlayerModel<?> model, Player player,
                             float limbSwing, float limbSwingAmount, float ageInTicks) {
        if (!(player instanceof AbstractClientPlayer clientPlayer)) return;

        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        if (level == null) {
            PLAYING.clear();
            trackedLevel = null;
            return;
        }
        if (trackedLevel != level) {
            PLAYING.clear();
            trackedLevel = level;
        }

        UUID id = player.getUUID();
        ResourceLocation desired = getDesiredAnimation(player, limbSwingAmount);
        ResourceLocation current = PLAYING.get(id);

        if (desired == null) {
            if (current != null) {
                PlayerAnimatorIntegration.stop(clientPlayer);
                PLAYING.remove(id);
            }
            return;
        }
        if (desired.equals(current)) return;

        if (PlayerAnimatorIntegration.play(clientPlayer, desired)) {
            PLAYING.put(id, desired);
        } else {
            PLAYING.remove(id);
        }
    }

    private static ResourceLocation getDesiredAnimation(Player player, float limbSwingAmount) {
        if (!player.isAlive() || !player.onGround() || player.isPassenger()
                || player.isCrouching() || player.isSwimming() || player.isFallFlying()
                || player.isUsingItem()) {
            return null;
        }

        if (player.getDeltaMovement().horizontalDistanceSqr() <= MIN_MOVEMENT_SQUARED
                || limbSwingAmount <= 0.025F) {
            return null;
        }

        long gameTime = player.level().getGameTime();
        var jio = player.getData(br.mevis.kencraft.data.ModAttachments.JIO_ANIMATION);
        if (jio != null && jio.activeAt(gameTime)) return null;
        if (player.getData(br.mevis.kencraft.data.ModAttachments.KIKAN_ANIMATION).activeAt(gameTime)
                || player.getData(br.mevis.kencraft.data.ModAttachments.KIKAKOGOU_STATE).active()) {
            return null;
        }

        Minecraft minecraft = Minecraft.getInstance();
        if (player == minecraft.player
                && (JioAnimationState.active() || KikanAnimationState.active()
                || UnarmedCombatAnimations.isPlaying(player))) {
            return null;
        }
        if (UnarmedCombatAnimations.isPlaying(player)) return null;

        return player.isSprinting() ? RUN : WALK;
    }
}
