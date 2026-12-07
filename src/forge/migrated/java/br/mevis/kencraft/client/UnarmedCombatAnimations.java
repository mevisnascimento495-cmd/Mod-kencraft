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
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Client-side unarmed combo animations with server-authoritative hit timing.
 * Each queued animation schedules one normal Minecraft entity attack at its
 * impact frame, rather than dealing damage at the original mouse click.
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

    private static final int COMBO_WINDOW_TICKS = 10;
    private static final int MAX_QUEUED_ANIMATIONS = 6;
    private static final int PUNCH_IMPACT_TICKS = 3;
    private static final int KICK_IMPACT_TICKS = 4;
    private static final double MAX_HIT_DISTANCE_SQUARED = 12.25D;

    private static final Map<UUID, SwingState> SWING_STATES = new HashMap<>();
    private static final Map<UUID, Deque<ResourceLocation>> PENDING_ANIMATIONS = new HashMap<>();
    private static final Map<UUID, Integer> PENDING_HITS = new HashMap<>();
    private static ClientLevel trackedLevel;

    private UnarmedCombatAnimations() {}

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

    /** Called for local unarmed attack input after block clicks are filtered. */
    public static void handleLocalAttack(Minecraft minecraft) {
        AbstractClientPlayer player = minecraft.player;
        if (player == null || !canPlayUnarmedAnimation(minecraft, player)) return;

        SwingState state = SWING_STATES.computeIfAbsent(
                player.getUUID(),
                id -> new SwingState(player.getAttackAnim(1.0F))
        );
        queueNextComboAnimation(player, state);
    }

    public static void tick() {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;

        if (level == null) {
            SWING_STATES.clear();
            PENDING_ANIMATIONS.clear();
            PENDING_HITS.clear();
            trackedLevel = null;
            return;
        }

        if (trackedLevel != level) {
            SWING_STATES.clear();
            PENDING_ANIMATIONS.clear();
            PENDING_HITS.clear();
            trackedLevel = level;
        }

        Set<UUID> presentPlayers = new HashSet<>();

        for (Player entity : level.players()) {
            if (!(entity instanceof AbstractClientPlayer player)) continue;

            UUID id = player.getUUID();
            presentPlayers.add(id);

            advanceQueuedAnimation(player);

            float progress = player.getAttackAnim(1.0F);
            SwingState state = SWING_STATES.get(id);
            if (state == null) {
                SWING_STATES.put(id, new SwingState(progress));
            } else if (player != minecraft.player) {
                boolean swingStarted = state.lastProgress <= 0.001F && progress > 0.001F;
                state.lastProgress = progress;
                if (swingStarted && canPlayUnarmedAnimation(minecraft, player)) {
                    queueNextComboAnimation(player, state);
                }
            } else {
                state.lastProgress = progress;
                processPendingHit(minecraft, player);
            }
        }

        SWING_STATES.keySet().removeIf(id -> !presentPlayers.contains(id));
        PENDING_ANIMATIONS.keySet().removeIf(id -> !presentPlayers.contains(id));
        PENDING_HITS.keySet().removeIf(id -> !presentPlayers.contains(id));
    }

    private static boolean queueNextComboAnimation(AbstractClientPlayer player, SwingState state) {
        long now = player.level().getGameTime();
        if (state.lastComboTick == Long.MIN_VALUE
                || now - state.lastComboTick > COMBO_WINDOW_TICKS) {
            state.comboStep = 0;
        }

        boolean rightHanded = player.getMainArm() == HumanoidArm.RIGHT;
        ResourceLocation animation = switch (state.comboStep) {
            case 0, 1 -> rightHanded ? PUNCH_RIGHT : PUNCH_LEFT;
            default -> rightHanded ? KICK_LEFT : KICK_RIGHT;
        };

        if (!queueAnimation(player, animation)) return false;

        state.comboStep = (state.comboStep + 1) % 3;
        state.lastComboTick = now;
        return true;
    }

    private static boolean queueAnimation(AbstractClientPlayer player, ResourceLocation animation) {
        Object layer = PlayerAnimationAccess.getPlayerAnimationLayer(player, LAYER_ID);
        if (!(layer instanceof PlayerAnimationController controller)) return false;

        UUID id = player.getUUID();
        Deque<ResourceLocation> queue =
                PENDING_ANIMATIONS.computeIfAbsent(id, ignored -> new ArrayDeque<>());

        if (queue.size() >= MAX_QUEUED_ANIMATIONS) return false;

        if (!queue.isEmpty() || (controller.isActive() && !controller.hasAnimationFinished())) {
            queue.addLast(animation);
            return true;
        }

        controller.stopTriggeredAnimation();
        if (!controller.triggerAnimation(animation)) return false;
        scheduleImpact(player, animation);
        return true;
    }

    private static void advanceQueuedAnimation(AbstractClientPlayer player) {
        Deque<ResourceLocation> queue = PENDING_ANIMATIONS.get(player.getUUID());
        if (queue == null || queue.isEmpty()) return;

        Object layer = PlayerAnimationAccess.getPlayerAnimationLayer(player, LAYER_ID);
        if (!(layer instanceof PlayerAnimationController controller)) return;

        if (!controller.isActive() || controller.hasAnimationFinished()) {
            ResourceLocation next = queue.removeFirst();
            controller.stopTriggeredAnimation();
            if (controller.triggerAnimation(next)) {
                scheduleImpact(player, next);
            } else {
                queue.clear();
            }
        }

        if (queue.isEmpty()) PENDING_ANIMATIONS.remove(player.getUUID());
    }

    private static void scheduleImpact(AbstractClientPlayer player, ResourceLocation animation) {
        int delay = animation.equals(KICK_LEFT) || animation.equals(KICK_RIGHT)
                ? KICK_IMPACT_TICKS : PUNCH_IMPACT_TICKS;
        PENDING_HITS.put(player.getUUID(), delay);
    }

    private static void processPendingHit(Minecraft minecraft, AbstractClientPlayer player) {
        UUID id = player.getUUID();
        Integer remaining = PENDING_HITS.get(id);
        if (remaining == null) return;

        if (remaining > 1) {
            PENDING_HITS.put(id, remaining - 1);
            return;
        }
        PENDING_HITS.remove(id);

        if (minecraft.gameMode == null || !canPlayUnarmedAnimation(minecraft, player)) return;
        if (!(minecraft.hitResult instanceof EntityHitResult entityHit)) return;
        if (!(entityHit.getEntity() instanceof LivingEntity target)) return;
        if (target == player || !target.isAlive() || !player.hasLineOfSight(target)) return;
        if (player.getEyePosition().distanceToSqr(target.getBoundingBox().getCenter())
                > MAX_HIT_DISTANCE_SQUARED) return;

        // Uses Minecraft's normal attack packet and server-side combat checks.
        minecraft.gameMode.attack(player, target);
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
        private int comboStep;
        private long lastComboTick = Long.MIN_VALUE;

        private SwingState(float initialProgress) {
            this.lastProgress = initialProgress;
        }
    }
}
