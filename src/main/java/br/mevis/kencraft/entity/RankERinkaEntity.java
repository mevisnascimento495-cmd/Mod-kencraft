package br.mevis.kencraft.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/** Rank E Rinka: the weakest standard Rinka rank. */
public final class RankERinkaEntity extends LowRankRinkaEntity {
    public RankERinkaEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createLowRankAttributes(16.0D, 0.16D, 20.0D);
    }

    @Override
    protected double getCombatNavigationSpeed() {
        return 0.85D;
    }
}
