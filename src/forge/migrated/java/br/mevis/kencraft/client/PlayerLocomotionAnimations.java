package br.mevis.kencraft.client;

import br.mevis.kencraft.KenCraft;
import com.zigythebird.playeranim.api.PlayerAnimationAccess;
import com.zigythebird.playeranim.api.PlayerAnimationFactory;
import com.zigythebird.playeranim.animation.PlayerAnimationController;
import com.zigythebird.playeranimcore.enums.PlayState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Low-priority locomotion layer. It supplies looping walk/run cycles while
 * leaving combat and technique layers free to override it.
 */
public final class PlayerLocomotionAnimations {
    private static final ResourceLocation LAYER_ID =
            ResourceLocation.fromNamespaceAndPath(KenCraft.MOD_ID, "locomotion");

    private static final ResourceLocation WALK =
            ResourceLocation.fromNamespaceAndPath(KenCraft.MOD_ID, "player_walk");
    private static final ResourceLocation RUN =
            ResourceLocation.fromNamespaceAndPath(KenCraft.MOD_ID, "player_run");

    private static final double MIN_MOVEMENT_SQUARED = 0.0004D;
    private static final Map<UUID, ResourceLocation> PLAYING = new HashMap<>();
    private static ClientLevel trackedLevel;

    private PlayerLocomotionAnimations() {}

    public static void register() {
        PlayerAnimationFactory.ANIMATION_DATA_FACTORY.registerFactory(
                LAYER_ID,
                5,
                player -> new PlayerAnimationController(
                        player,
                        (controller, state, animationSetter) -> PlayState.STOP
                )
        );
    }

    public static void tick() {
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

        Set<UUID> present = new HashSet<>();
        for (AbstractClientPlayer player : level.players()) {
            UUID id = player.getUUID();
            present.add(id);

            ResourceLocation desired = getDesiredAnimation(player);
            ResourceLocation current = PLAYING.get(id);
            if (desired == null) {
                if (current != null) stop(player);
                PLAYING.remove(id);
                continue;
            }

            if (desired.equals(current)) continue;

            Object layer = PlayerAnimationAccess.getPlayerAnimationLayer(player, LAYER_ID);
            if (!(layer instanceof PlayerAnimationController controller)) continue;

            controller.stopTriggeredAnimation();
            if (controller.triggerAnimation(desired)) {
                PLAYING.put(id, desired);
            } else {
                PLAYING.remove(id);
            }
        }

        PLAYING.keySet().removeIf(id -> !present.contains(id));
    }

    private static ResourceLocation getDesiredAnimation(AbstractClientPlayer player) {
        if (!player.isAlive()
                || !player.onGround()
                || player.isPassenger()
                || player.isCrouching()
                || player.isSwimming()
                || player.isFallFlying()
                || player.isUsingItem()) {
            return null;
        }

        if (player.getDeltaMovement().horizontalDistanceSqr() <= MIN_MOVEMENT_SQUARED) {
            return null;
        }

        return player.isSprinting() ? RUN : WALK;
    }

    private static void stop(AbstractClientPlayer player) {
        Object layer = PlayerAnimationAccess.getPlayerAnimationLayer(player, LAYER_ID);
        if (layer instanceof PlayerAnimationController controller) {
            controller.stopTriggeredAnimation();
        }
    }
}
