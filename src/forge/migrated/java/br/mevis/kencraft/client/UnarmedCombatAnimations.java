package br.mevis.kencraft.client;

import br.mevis.kencraft.data.JioAnimationData;
import br.mevis.kencraft.data.ModAttachments;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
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

/** Keyframed player combo animations with impact-timed, server-validated hits. */
public final class UnarmedCombatAnimations {
    private static final int COMBO_WINDOW_TICKS = 10;
    private static final int MAX_QUEUED_ANIMATIONS = 6;
    private static final int PUNCH_IMPACT_TICKS = 3;
    private static final int KICK_IMPACT_TICKS = 4;
    private static final int PUNCH_FALLBACK_DURATION = 7;
    private static final int KICK_FALLBACK_DURATION = 8;
    private static final double MAX_HIT_DISTANCE_SQUARED = 12.25D;

    private static final Map<UUID, SwingState> SWING_STATES = new HashMap<>();
    private static final Map<UUID, Deque<AttackClip>> PENDING_ANIMATIONS = new HashMap<>();
    private static final Map<UUID, ActiveAnimation> ACTIVE_ANIMATIONS = new HashMap<>();
    private static final Map<UUID, Integer> PENDING_HITS = new HashMap<>();
    private static ClientLevel trackedLevel;

    private UnarmedCombatAnimations() {}

    public static void handleLocalAttack(Minecraft minecraft) {
        AbstractClientPlayer player = minecraft.player;
        if (player == null || !canPlayUnarmedAnimation(minecraft, player)) return;

        SwingState state = SWING_STATES.computeIfAbsent(
                player.getUUID(), id -> new SwingState(player.getAttackAnim(1.0F)));
        queueNextComboAnimation(player, state);
    }

    public static void tick() {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;

        if (level == null) {
            clearState();
            trackedLevel = null;
            return;
        }

        if (trackedLevel != level) {
            clearState();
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
        ACTIVE_ANIMATIONS.keySet().removeIf(id -> !presentPlayers.contains(id));
        PENDING_HITS.keySet().removeIf(id -> !presentPlayers.contains(id));
    }

    public static boolean isPlaying(Player player) {
        if (player == null) return false;
        ActiveAnimation active = ACTIVE_ANIMATIONS.get(player.getUUID());
        return active != null && elapsedTicks(player, active) < durationTicks(active.clip());
    }

    public static void apply(PlayerModel<?> model, Player player, float ageInTicks) {
        ActiveAnimation active = ACTIVE_ANIMATIONS.get(player.getUUID());
        if (active == null) return;

        float elapsed = elapsedRenderTicks(player, active, ageInTicks);
        int duration = durationTicks(active.clip());
        if (elapsed >= duration) {
            ACTIVE_ANIMATIONS.remove(player.getUUID());
            return;
        }

        if (!canPlayUnarmedAnimation(Minecraft.getInstance(), player)) return;

        float elapsedSeconds = elapsed / 20.0F;
        if (!PlayerKeyframeAnimations.apply(model, active.clip().resourceName(), elapsedSeconds, 1.0F)) {
            applyFallback(model, active.clip(), elapsed / duration);
        }
    }

    private static float elapsedTicks(Player player, ActiveAnimation active) {
        return Math.max(0.0F, (float)(player.level().getGameTime() - active.startTick()));
    }

    private static float elapsedRenderTicks(Player player, ActiveAnimation active, float ageInTicks) {
        float partialTick = Math.max(0.0F, ageInTicks - player.tickCount);
        return elapsedTicks(player, active) + partialTick;
    }

    private static int durationTicks(AttackClip clip) {
        int fallback = clip.kick() ? KICK_FALLBACK_DURATION : PUNCH_FALLBACK_DURATION;
        return PlayerKeyframeAnimations.durationTicks(clip.resourceName(), fallback);
    }

    private static boolean queueNextComboAnimation(AbstractClientPlayer player, SwingState state) {
        long now = player.level().getGameTime();
        if (state.lastComboTick == Long.MIN_VALUE || now - state.lastComboTick > COMBO_WINDOW_TICKS) {
            state.comboStep = 0;
        }

        boolean rightHanded = player.getMainArm() == HumanoidArm.RIGHT;
        AttackClip animation = switch (state.comboStep) {
            case 0, 1 -> rightHanded ? AttackClip.PUNCH_RIGHT : AttackClip.PUNCH_LEFT;
            default -> rightHanded ? AttackClip.KICK_LEFT : AttackClip.KICK_RIGHT;
        };

        if (!queueAnimation(player, animation)) return false;
        state.comboStep = (state.comboStep + 1) % 3;
        state.lastComboTick = now;
        return true;
    }

    private static boolean queueAnimation(AbstractClientPlayer player, AttackClip animation) {
        UUID id = player.getUUID();
        Deque<AttackClip> queue = PENDING_ANIMATIONS.computeIfAbsent(id, ignored -> new ArrayDeque<>());
        if (queue.size() >= MAX_QUEUED_ANIMATIONS) return false;

        ActiveAnimation active = ACTIVE_ANIMATIONS.get(id);
        if (!queue.isEmpty() || (active != null && elapsedTicks(player, active) < durationTicks(active.clip()))) {
            queue.addLast(animation);
            return true;
        }

        startAnimation(player, animation);
        return true;
    }

    private static void advanceQueuedAnimation(AbstractClientPlayer player) {
        UUID id = player.getUUID();
        ActiveAnimation active = ACTIVE_ANIMATIONS.get(id);
        if (active != null && elapsedTicks(player, active) < durationTicks(active.clip())) return;
        if (active != null) ACTIVE_ANIMATIONS.remove(id);

        Deque<AttackClip> queue = PENDING_ANIMATIONS.get(id);
        if (queue == null || queue.isEmpty()) {
            PENDING_ANIMATIONS.remove(id);
            return;
        }

        startAnimation(player, queue.removeFirst());
        if (queue.isEmpty()) PENDING_ANIMATIONS.remove(id);
    }

    private static void startAnimation(AbstractClientPlayer player, AttackClip animation) {
        ACTIVE_ANIMATIONS.put(player.getUUID(),
                new ActiveAnimation(animation, player.level().getGameTime()));
        if (player == Minecraft.getInstance().player) {
            PENDING_HITS.put(player.getUUID(),
                    animation.kick() ? KICK_IMPACT_TICKS : PUNCH_IMPACT_TICKS);
        }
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
        if (jio != null && jio.activeAt(player.level().getGameTime())) return false;

        return player != minecraft.player
                || (!JioAnimationState.active() && !KikanAnimationState.active());
    }

    private static void applyFallback(PlayerModel<?> model, AttackClip clip, float progress) {
        float p = clamp(progress);
        float strike = smoothStep(0.16F, 0.56F, p) * (1.0F - smoothStep(0.68F, 1.0F, p));
        float chamber = 1.0F - smoothStep(0.0F, 0.30F, p);
        float recover = smoothStep(0.62F, 1.0F, p);

        switch (clip) {
            case PUNCH_RIGHT -> {
                model.rightArm.xRot += 0.52F * chamber - 1.62F * strike + 0.22F * recover;
                model.rightArm.yRot -= 0.16F * strike;
                model.leftArm.xRot -= 0.22F * strike;
                model.body.yRot -= 0.16F * strike;
                model.body.xRot -= 0.08F * strike;
                model.rightLeg.xRot -= 0.08F * strike;
            }
            case PUNCH_LEFT -> {
                model.leftArm.xRot += 0.52F * chamber - 1.62F * strike + 0.22F * recover;
                model.leftArm.yRot += 0.16F * strike;
                model.rightArm.xRot -= 0.22F * strike;
                model.body.yRot += 0.16F * strike;
                model.body.xRot -= 0.08F * strike;
                model.leftLeg.xRot -= 0.08F * strike;
            }
            case KICK_RIGHT -> {
                model.rightLeg.xRot += 0.18F * chamber - 1.42F * strike + 0.22F * recover;
                model.leftLeg.xRot += 0.15F * strike;
                model.body.xRot += 0.18F * strike;
                model.body.yRot -= 0.12F * strike;
                model.rightArm.xRot -= 0.34F * strike;
                model.leftArm.xRot += 0.34F * strike;
            }
            case KICK_LEFT -> {
                model.leftLeg.xRot += 0.18F * chamber - 1.42F * strike + 0.22F * recover;
                model.rightLeg.xRot += 0.15F * strike;
                model.body.xRot += 0.18F * strike;
                model.body.yRot += 0.12F * strike;
                model.leftArm.xRot -= 0.34F * strike;
                model.rightArm.xRot += 0.34F * strike;
            }
        }
    }

    private static float smoothStep(float start, float end, float value) {
        float t = clamp((value - start) / (end - start));
        return t * t * (3.0F - 2.0F * t);
    }

    private static float clamp(float value) {
        return Math.max(0.0F, Math.min(1.0F, value));
    }

    private static void clearState() {
        SWING_STATES.clear();
        PENDING_ANIMATIONS.clear();
        ACTIVE_ANIMATIONS.clear();
        PENDING_HITS.clear();
    }

    private enum AttackClip {
        PUNCH_RIGHT("unarmed_punch_right", false),
        PUNCH_LEFT("unarmed_punch_left", false),
        KICK_RIGHT("unarmed_kick_right", true),
        KICK_LEFT("unarmed_kick_left", true);

        private final String resourceName;
        private final boolean kick;

        AttackClip(String resourceName, boolean kick) {
            this.resourceName = resourceName;
            this.kick = kick;
        }

        String resourceName() { return resourceName; }
        boolean kick() { return kick; }
    }

    private record ActiveAnimation(AttackClip clip, long startTick) {}

    private static final class SwingState {
        private float lastProgress;
        private int comboStep;
        private long lastComboTick = Long.MIN_VALUE;

        private SwingState(float initialProgress) {
            this.lastProgress = initialProgress;
        }
    }
}
