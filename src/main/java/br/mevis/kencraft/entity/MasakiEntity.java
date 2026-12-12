package br.mevis.kencraft.entity;

import br.mevis.kencraft.event.ArfMissionSystem;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.level.Level;

import java.util.EnumSet;
import java.util.UUID;

/** Masaki, Third-Class ARF investigator and mission 6 Kata Kyoka instructor. */
public class MasakiEntity extends ArfInvestigatorEntity {
    private static final EntityDataAccessor<Integer> KATA_TICKS =
            SynchedEntityData.defineId(MasakiEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> KATA_DURATION =
            SynchedEntityData.defineId(MasakiEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> KATA_ABILITY =
            SynchedEntityData.defineId(MasakiEntity.class, EntityDataSerializers.INT);

    private boolean trainingCompleted;
    private int reinforcementCooldown;
    private int grabCooldown;
    private int comboCooldown;

    public MasakiEntity(EntityType<? extends ArfInvestigatorEntity> type, Level level) {
        super(type, level);
        setPersistenceRequired();
        setCustomName(net.minecraft.network.chat.Component.literal("Masaki"));
        setCustomNameVisible(true);
        setHealth(getMaxHealth());
    }

    public static AttributeSupplier.Builder createAttributes() {
        return ArfInvestigatorEntity.createAttributes()
                .add(Attributes.MAX_HEALTH, 200.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.30D)
                .add(Attributes.FOLLOW_RANGE, 32.0D)
                .add(Attributes.ARMOR, 10.0D)
                .add(Attributes.ATTACK_DAMAGE, 10.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 0.55D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.35D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(KATA_TICKS, 0);
        builder.define(KATA_DURATION, 0);
        builder.define(KATA_ABILITY, 0);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        // Mission Masaki is a sparring opponent: she only targets the player who summoned her.
        targetSelector.addGoal(0, new MissionOwnerTargetGoal(this));
    }

    public boolean isKataAnimationActive() {
        return entityData.get(KATA_TICKS) > 0;
    }

    public int getKataAbility() {
        return entityData.get(KATA_ABILITY);
    }

    public float getKataAnimationProgress(float partialTick) {
        int ticks = entityData.get(KATA_TICKS);
        int duration = entityData.get(KATA_DURATION);
        if (ticks <= 0 || duration <= 0) return 0.0F;
        float elapsed = duration - (ticks - partialTick);
        return Math.max(0.0F, Math.min(1.0F, elapsed / duration));
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) return;

        tickKataCooldowns();
        tickKataAnimation();

        if (trainingCompleted || getHealth() > 50.0F) {
            tickKataCombat();
            return;
        }

        ServerPlayer owner = getMissionOwner();
        if (owner == null) return; // Retry when the mission owner reconnects.
        if (ArfMissionSystem.completeMasakiTraining(owner)) {
            trainingCompleted = true;
            owner.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                    "Masaki: Muito bem! Você alcançou o limite do treinamento. Missão concluída."));
            discard();
        }
    }

    private void tickKataCooldowns() {
        if (reinforcementCooldown > 0) reinforcementCooldown--;
        if (grabCooldown > 0) grabCooldown--;
        if (comboCooldown > 0) comboCooldown--;
    }

    private void tickKataAnimation() {
        int ticks = entityData.get(KATA_TICKS);
        if (ticks <= 0) return;

        int duration = entityData.get(KATA_DURATION);
        int ability = entityData.get(KATA_ABILITY);
        int elapsed = duration - ticks + 1;
        LivingEntity target = getTarget();

        if (ability == 1 && elapsed == 12) {
            executeKataGrab(target);
        } else if (ability == 2 && (elapsed == 9 || elapsed == 21 || elapsed == 33)) {
            executeKataComboHit(target, elapsed == 33);
        }

        entityData.set(KATA_TICKS, Math.max(0, ticks - 1));
    }

    private void tickKataCombat() {
        LivingEntity target = getTarget();
        if (target == null || !target.isAlive() || target.isRemoved()
                || !hasLineOfSight(target) || isKataAnimationActive()) return;

        double distance = distanceToSqr(target);

        // Kata Kyoka ability 1: reinforce the body before exchanging blows.
        if (distance <= 64.0D && reinforcementCooldown <= 0
                && !hasEffect(MobEffects.DAMAGE_BOOST)) {
            startKataAbility(0, 28);
            addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 240, 2, false, true));
            addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 240, 1, false, true));
            addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 240, 1, false, true));
            reinforcementCooldown = 260;
            return;
        }

        // Kata Kyoka ability 2: close-range grab and short restraint.
        if (distance <= 10.5D && grabCooldown <= 0) {
            startKataAbility(1, 28);
            grabCooldown = 120;
            comboCooldown = Math.max(comboCooldown, 35);
            return;
        }

        // Kata Kyoka ability 3: alternating punches followed by a turning kick.
        if (distance <= 20.25D && comboCooldown <= 0) {
            startKataAbility(2, 42);
            comboCooldown = 170;
            grabCooldown = Math.max(grabCooldown, 35);
        }
    }

    private void startKataAbility(int ability, int duration) {
        entityData.set(KATA_ABILITY, ability);
        entityData.set(KATA_DURATION, duration);
        entityData.set(KATA_TICKS, duration);
        swing(InteractionHand.MAIN_HAND);
    }

    private void executeKataGrab(LivingEntity target) {
        if (!isValidTechniqueTarget(target) || distanceToSqr(target) > 12.25D) return;
        target.hurt(damageSources().mobAttack(this), 6.0F);
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 36, 3, false, true));
        target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 30, 0, false, true));
        target.setDeltaMovement(0.0D, target.getDeltaMovement().y, 0.0D);
        target.hurtMarked = true;
    }

    private void executeKataComboHit(LivingEntity target, boolean finishingHit) {
        if (!isValidTechniqueTarget(target) || distanceToSqr(target) > 20.25D) return;
        swing(InteractionHand.MAIN_HAND);
        target.hurt(damageSources().mobAttack(this), finishingHit ? 7.0F : 5.0F);
        if (finishingHit) {
            target.setDeltaMovement(target.getDeltaMovement().add(getLookAngle().scale(0.34D)));
            target.hurtMarked = true;
        }
    }

    private boolean isValidTechniqueTarget(LivingEntity target) {
        return target != null && target.isAlive() && !target.isRemoved() && target == getMissionOwner();
    }

    private ServerPlayer getMissionOwner() {
        if (!(level() instanceof ServerLevel serverLevel)) return null;
        String ownerId = getPersistentData().getString("kencraft_masaki_owner");
        if (ownerId.isEmpty()) return null;
        try {
            return serverLevel.getServer().getPlayerList().getPlayer(UUID.fromString(ownerId));
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    private static final class MissionOwnerTargetGoal extends Goal {
        private final MasakiEntity masaki;
        private ServerPlayer owner;

        private MissionOwnerTargetGoal(MasakiEntity masaki) {
            this.masaki = masaki;
            setFlags(EnumSet.of(Flag.TARGET));
        }

        @Override
        public boolean canUse() {
            owner = masaki.getMissionOwner();
            return isAvailableOwner();
        }

        @Override
        public boolean canContinueToUse() {
            owner = masaki.getMissionOwner();
            return isAvailableOwner();
        }

        @Override
        public void start() {
            masaki.setTarget(owner);
        }

        @Override
        public void tick() {
            if (owner != null && masaki.getTarget() != owner) masaki.setTarget(owner);
        }

        @Override
        public void stop() {
            if (masaki.getTarget() == owner) masaki.setTarget(null);
            owner = null;
        }

        private boolean isAvailableOwner() {
            return owner != null && owner.isAlive() && !owner.isSpectator()
                    && owner.level() == masaki.level()
                    && masaki.distanceToSqr(owner) <= 32.0D * 32.0D;
        }
    }
}
