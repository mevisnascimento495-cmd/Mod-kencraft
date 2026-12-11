package br.mevis.kencraft.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/** Rank D Rinka: low-rank hostile NPC with restrained attributes. */
public final class RankDRinkaEntity extends LowRankRinkaEntity {
    public RankDRinkaEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createLowRankAttributes(18.0D, 0.18D, 22.0D);
    }
}
