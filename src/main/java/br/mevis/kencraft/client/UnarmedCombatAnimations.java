package br.mevis.kencraft.client;

import br.mevis.kencraft.KenCraft;
import br.mevis.kencraft.data.JioAnimationData;
import br.mevis.kencraft.data.ModAttachments;
import com.zigythebird.playeranim.api.PlayerAnimationAccess;
import com.zigythebird.playeranim.api.PlayerAnimationFactory;
import com.zigythebird.playeranim.animation.PlayerAnimationController;
import com.zigythebird.playeranimcore.enums.PlayState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Client-side, keyframed bare-hand animations.
 *
 * Each empty-hand swing alternates between a punch and a kick. The library
 * handles bone pivots and interpolation so the vanilla player parts stay joined.
 */
public final class UnarmedCombatAnimations {
    private static final ResourceLocation LAYER_ID =
            ResourceLocation.fromNamespaceAndPath(KenCraft.MOD_ID, "unarmed_combat");

    private static final ResourceLocation PUNCH_RIGHT =
            ResourceLocation.fromNamespaceAndPath(KenCraft.MOD_ID, "unarmed_punch_right");
    private static final ResourceLocation PUNCH_LEFT =
            ResourceLocation.fromNamespaceAndPath(KenCraft.MOD_ID, "unarmed_punch_left");
    private static final ResourceLocation KICK_RIGHT =
            ResourceLocation.fromNamespaceAndPath(KenCraft.MOD_ID, "unarmed_kick_right");
    private static final ResourceLocation KICK_LEFT =
            ResourceLocation.fromNamespaceAndPath(KenCraft.MOD_ID, "unarmed_kick_left");

    private static final Map<UUID, SwingState> SWING_STATES = new HashMap<>();
    private static ClientLevel trackedLevel;

    private UnarmedCombatAnimations() {}

    /** Register one animation controller for every client-side player. */
    public static void register() {
        PlayerAnimationFactory.ANIMATION_DATA_FACTORY.registerFactory(
                LAYER_ID,
                1500,
                player -> new PlayerAnimationController(
                        player,
                        (controller, state, animationSetter) -> PlayState.STOP
                )
        );
    }

    /** Detects the beginning of vanilla swings and starts the matching keyframed clip. */
    public static void tick() {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;

        if (level == null) {
            SWING_STATES.clear();
            trackedLevel = null;
            return;
        }

        if (trackedLevel != level) {
            SWING_STATES.clear();
            trackedLevel = level;
        }

        Set<UUID> presentPlayers = new HashSet<>();

        for (Player entity : level.players()) {
            if (!(entity instanceof AbstractClientPlayer player)) continue;

            UUID id = player.getUUID();
            presentPlayers.add(id);

            float progress = player.getAttackAnim(1.0F);
            SwingState state = SWING_STATES.get(id);
            if (state == null) {
                SWING_STATES.put(id, new SwingState(progress));
                continue;
            }

            boolean swingStarted = state.lastProgress <= 0.001F && progress > 0.001F;
            state.lastProgress = progress;

            if (!swingStarted || !canPlayUnarmedAnimation(minecraft, player)) continue;

            Object layer = PlayerAnimationAccess.getPlayerAnimationLayer(player, LAYER_ID);
            if (!(layer instanceof PlayerAnimationController controller)) continue;

            boolean rightHanded = player.getMainArm() == HumanoidArm.RIGHT;
            ResourceLocation animation = state.nextIsKick
                    ? (rightHanded ? KICK_LEFT : KICK_RIGHT)
                    : (rightHanded ? PUNCH_RIGHT : PUNCH_LEFT);

            if (controller.triggerAnimation(animation)) {
                state.nextIsKick = !state.nextIsKick;
            }
        }

        SWING_STATES.keySet().removeIf(id -> !presentPlayers.contains(id));
    }

    private static boolean canPlayUnarmedAnimation(Minecraft minecraft, Player player) {
        if (!player.isAlive() || player.isSpectator() || player.isPassenger() || player.isUsingItem()) {
            return false;
        }
        if (!player.getMainHandItem().isEmpty() || !player.getOffhandItem().isEmpty()) {
            return false;
        }

        JioAnimationData jio = player.getData(ModAttachments.JIO_ANIMATION);
        if (jio != null && jio.activeAt(player.level().getGameTime())) {
            return false;
        }

        return player != minecraft.player
                || (!JioAnimationState.active() && !KikanAnimationState.active());
    }

    private static final class SwingState {
        private float lastProgress;
        private boolean nextIsKick;

        private SwingState(float initialProgress) {
            this.lastProgress = initialProgress;
        }
    }
}
