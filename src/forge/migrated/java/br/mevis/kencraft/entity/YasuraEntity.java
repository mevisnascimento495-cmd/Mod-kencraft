package br.mevis.kencraft.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/** Yasura: a Rank B Rinka and the final opponent of ARF mission 7. */
public class YasuraEntity extends RinkaEntity {
    private final ServerBossEvent bossEvent = new ServerBossEvent(
            net.minecraft.network.chat.Component.literal("Rinka Rank B — Yasura"),
            BossEvent.BossBarColor.PINK, BossEvent.BossBarOverlay.PROGRESS);

    public YasuraEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        setPersistenceRequired();
        setCustomName(net.minecraft.network.chat.Component.literal("Rinka Rank B — Yasura"));
        setCustomNameVisible(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 300.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.35D)
                .add(Attributes.ATTACK_DAMAGE, 17.0D)
                .add(Attributes.FOLLOW_RANGE, 36.0D)
                .add(Attributes.ARMOR, 15.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6D);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) return;

        bossEvent.setProgress(Math.max(0.0F, Math.min(1.0F, getHealth() / getMaxHealth())));
        java.util.Set<ServerPlayer> nearby = new java.util.HashSet<>();
        for (ServerPlayer player : ((ServerLevel) level()).players()) {
            if (player.distanceToSqr(this) <= 64.0D * 64.0D) {
                nearby.add(player);
                bossEvent.addPlayer(player);
            }
        }
        for (ServerPlayer tracked : new java.util.ArrayList<>(bossEvent.getPlayers())) {
            if (!nearby.contains(tracked)) bossEvent.removePlayer(tracked);
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        bossEvent.removeAllPlayers();
        super.remove(reason);
    }
}
