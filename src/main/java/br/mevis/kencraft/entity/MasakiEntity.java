package br.mevis.kencraft.entity;

import br.mevis.kencraft.event.ArfMissionSystem;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;

/** Masaki, Third-Class ARF investigator and mission 6 combat-training opponent. */
public class MasakiEntity extends ArfInvestigatorEntity {
    private boolean trainingCompleted;

    public MasakiEntity(EntityType<? extends ArfInvestigatorEntity> type, Level level) {
        super(type, level);
        setPersistenceRequired();
        setCustomName(net.minecraft.network.chat.Component.literal("Masaki"));
        setCustomNameVisible(true);
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(200.0D);
        setHealth(200.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return ArfInvestigatorEntity.createAttributes()
                .add(Attributes.MAX_HEALTH, 200.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.30D)
                .add(Attributes.FOLLOW_RANGE, 32.0D)
                .add(Attributes.ARMOR, 10.0D)
                .add(Attributes.ATTACK_DAMAGE, 10.0D);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide || trainingCompleted || getHealth() > 50.0F) return;

        trainingCompleted = true;
        String ownerId = getPersistentData().getString("kencraft_masaki_owner");
        if (ownerId.isEmpty()) return;

        ServerPlayer owner = ((net.minecraft.server.level.ServerLevel) level())
                .getServer().getPlayerList().getPlayer(java.util.UUID.fromString(ownerId));
        if (owner != null) {
            ArfMissionSystem.completeMasakiTraining(owner);
            discard();
        }
    }
}
