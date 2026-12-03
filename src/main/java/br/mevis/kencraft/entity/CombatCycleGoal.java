package br.mevis.kencraft.entity;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.EnumSet;

/**
 * Combat rhythm for hostile humanoid NPCs: a short opening sprint, three
 * ordinary strikes, a three-hit combo, then a five-second recovery.
 */
public final class CombatCycleGoal extends Goal {
    private static final int OPENING_SPRINT_TICKS = 200;
    private static final int RECOVERY_TICKS = 100;
    private static final int NORMAL_STRIKES = 3;
    private static final int COMBO_STRIKES = 3;

    private final Mob mob;
    private final double walkSpeed;
    private int sprintTicks;
    private int recoveryTicks;
    private int strikeCooldown;
    private int strikesCompleted;

    public CombatCycleGoal(Mob mob, double walkSpeed) {
        this.mob = mob;
        this.walkSpeed = walkSpeed;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        LivingEntity target = mob.getTarget();
        return target != null && target.isAlive() && !target.isRemoved();
    }

    @Override
    public boolean canContinueToUse() {
        return canUse();
    }

    @Override
    public void start() {
        sprintTicks = OPENING_SPRINT_TICKS;
        recoveryTicks = 0;
        strikeCooldown = 0;
        strikesCompleted = 0;
    }

    @Override
    public void stop() {
        mob.getNavigation().stop();
        mob.setSprinting(false);
    }

    @Override
    public void tick() {
        LivingEntity target = mob.getTarget();
        if (target == null || !target.isAlive() || target.isRemoved()) {
            mob.getNavigation().stop();
            mob.setSprinting(false);
            return;
        }

        mob.getLookControl().setLookAt(target, 30.0F, 30.0F);
        if (sprintTicks > 0) {
            sprintTicks--;
            mob.setSprinting(true);
        } else {
            mob.setSprinting(false);
        }

        if (recoveryTicks > 0) {
            recoveryTicks--;
            mob.getNavigation().stop();
            return;
        }

        double reach = mob.getBbWidth() + target.getBbWidth() + 1.0D;
        if (mob.distanceToSqr(target) > reach * reach || !mob.hasLineOfSight(target)) {
            mob.getNavigation().moveTo(target, walkSpeed * (sprintTicks > 0 ? 1.35D : 1.0D));
            return;
        }

        mob.getNavigation().stop();
        if (strikeCooldown > 0) {
            strikeCooldown--;
            return;
        }

        // Each swing triggers the humanoid NPC's visible attack animation.
        mob.swing(InteractionHand.MAIN_HAND);
        mob.doHurtTarget(target);
        strikesCompleted++;

        if (strikesCompleted < NORMAL_STRIKES) {
            strikeCooldown = 8;
        } else if (strikesCompleted < NORMAL_STRIKES + COMBO_STRIKES) {
            strikeCooldown = 5;
        } else {
            strikesCompleted = 0;
            recoveryTicks = RECOVERY_TICKS;
            strikeCooldown = 0;
        }
    }
}
