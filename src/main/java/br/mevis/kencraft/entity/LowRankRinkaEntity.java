package br.mevis.kencraft.entity;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/**
 * Shared baseline for the low-rank Rinka NPCs.
 * Their genetics and defense use the same point scale as the Rinka player status system.
 */
public abstract class LowRankRinkaEntity extends RinkaEntity {
    private static final int GENETICS_STATUS = 5;
    private static final int DEFENSE_STATUS = 3;

    protected LowRankRinkaEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    protected static AttributeSupplier.Builder createLowRankAttributes(
            double maxHealth, double movementSpeed, double followRange) {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, maxHealth)
                .add(Attributes.MOVEMENT_SPEED, movementSpeed)
                .add(Attributes.ATTACK_DAMAGE, 3.0D)
                .add(Attributes.FOLLOW_RANGE, followRange)
                .add(Attributes.ARMOR, 0.0D);
    }

    public final int getGeneticsStatus() {
        return GENETICS_STATUS;
    }

    public final int getDefenseStatus() {
        return DEFENSE_STATUS;
    }

    @Override
    protected double getCombatNavigationSpeed() {
        return 0.95D;
    }

    @Override
    protected int getNormalStrikeCooldown() {
        return 11;
    }

    @Override
    protected int getComboStrikeCooldown() {
        return 11;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide || !isAlive() || tickCount % 20 != 0) return;

        // Genetics 5: 0.10 + (5 - 1) * 0.05 = 0.30 health per second.
        if (getHealth() < getMaxHealth()) {
            heal(0.30F);
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        // Defense 3 follows the Rinka status formula: 2.5% incoming damage reduction.
        float reduction = (DEFENSE_STATUS - 1) * 0.0125F;
        return super.hurt(source, amount * (1.0F - reduction));
    }
}
