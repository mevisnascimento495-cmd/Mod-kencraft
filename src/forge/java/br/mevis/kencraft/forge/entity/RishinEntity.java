package br.mevis.kencraft.forge.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/** Rishin: a hostile Rinka belonging to the secret organization used in ARF missions. */
public final class RishinEntity extends RinkaEntity {
    public RishinEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        setPersistenceRequired();
    }
}
