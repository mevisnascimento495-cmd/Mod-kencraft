package br.mevis.kencraft.event;

import br.mevis.kencraft.KenCraft;
import br.mevis.kencraft.data.ArfRankProgressData;
import br.mevis.kencraft.data.ModAttachments;
import br.mevis.kencraft.data.PlayerData;
import br.mevis.kencraft.data.Race;
import br.mevis.kencraft.entity.AodaiEntity;
import br.mevis.kencraft.entity.RankCRinkaEntity;
import br.mevis.kencraft.entity.RankDRinkaEntity;
import br.mevis.kencraft.entity.RankERinkaEntity;
import br.mevis.kencraft.entity.RinkaRankBAkiraEntity;
import br.mevis.kencraft.entity.KenCraftEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

/**
 * Tracks the five human ARF rank trials independently from Akio's investigation missions.
 * All counters are persistent player data and therefore survive death/respawn.
 */
@EventBusSubscriber(modid = KenCraft.MOD_ID, bus = EventBusSubscriber.Bus.GAME)
public final class ArfRankMissionSystem {
    private static final String AKIRA_MISSION_TAG = "kencraft_arf_rank_mission_akira";
    private static final String AKIRA_OWNER_TAG = "kencraft_arf_rank_mission_owner";

    private ArfRankMissionSystem() {}

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)) return;

        Entity victim = event.getEntity();
        PlayerData playerData = player.getData(ModAttachments.PLAYER_DATA);
        if (playerData.race() != Race.HUMAN) return;

        ArfRankProgressData progress = player.getData(ModAttachments.ARF_RANK_PROGRESS);
        boolean changed = false;
        int arfClass = playerData.arfClass();
        // Recruitment only starts after the player accepts the General's assignment.
        if (arfClass == 0 && playerData.arfMissionKills() < 0) return;

        if (arfClass == 0) {
            if (victim instanceof RankDRinkaEntity && progress.rankDKills() < 3) {
                progress = progress.withRankDKills(progress.rankDKills() + 1);
                player.sendSystemMessage(Component.literal("Recrutamento ARF — Rinkas Rank D: "
                        + progress.rankDKills() + "/3 | Rank E: " + progress.rankEKills() + "/2."));
                changed = true;
            } else if (victim instanceof RankERinkaEntity && progress.rankEKills() < 2) {
                progress = progress.withRankEKills(progress.rankEKills() + 1);
                player.sendSystemMessage(Component.literal("Recrutamento ARF — Rinkas Rank D: "
                        + progress.rankDKills() + "/3 | Rank E: " + progress.rankEKills() + "/2."));
                changed = true;
            }
            if (changed && progress.recruitmentComplete()) {
                player.sendSystemMessage(Component.literal("Recrutamento concluído! Derrotei os alvos necessários. Volte ao General da ARF."));
            }
        } else if (arfClass == 4) {
            if (victim instanceof RankDRinkaEntity && progress.rankDKills() < 4) {
                progress = progress.withRankDKills(progress.rankDKills() + 1);
                changed = true;
            } else if (victim instanceof RankERinkaEntity && progress.rankEKills() < 5) {
                progress = progress.withRankEKills(progress.rankEKills() + 1);
                changed = true;
            }
            if (changed) {
                player.sendSystemMessage(Component.literal("Quarta Classe — Rank D: " + progress.rankDKills()
                        + "/4 | Rank E: " + progress.rankEKills() + "/5."));
                if (progress.fourthClassComplete()) {
                    player.sendSystemMessage(Component.literal("Missão da Quarta Classe concluída! Volte ao General da ARF para sua promoção."));
                }
            }
        } else if (arfClass == 3) {
            if (victim instanceof RankDRinkaEntity && progress.rankDKills() < 10) {
                progress = progress.withRankDKills(progress.rankDKills() + 1);
                changed = true;
            } else if (victim instanceof RankCRinkaEntity && progress.rankCKills() < 1) {
                progress = progress.withRankCKills(progress.rankCKills() + 1);
                changed = true;
            }
            if (changed) {
                player.sendSystemMessage(Component.literal("Terceira Classe — Rank D: " + progress.rankDKills()
                        + "/10 | Rank C: " + progress.rankCKills() + "/1."));
                if (progress.thirdClassComplete()) {
                    player.sendSystemMessage(Component.literal("Missão da Terceira Classe concluída! Volte ao General da ARF para sua promoção."));
                }
            }
        } else if (arfClass == 2) {
            if (victim instanceof RankCRinkaEntity && progress.rankCKills() < 3) {
                progress = progress.withRankCKills(progress.rankCKills() + 1);
                changed = true;
            } else if (victim instanceof AodaiEntity && progress.aodaiKills() < 1) {
                progress = progress.withAodaiKills(progress.aodaiKills() + 1);
                changed = true;
            }
            if (changed) {
                player.sendSystemMessage(Component.literal("Segunda Classe — Rank C: " + progress.rankCKills()
                        + "/3 | Aodai: " + progress.aodaiKills() + "/1."));
                if (progress.secondClassComplete()) {
                    player.sendSystemMessage(Component.literal("Missão da Segunda Classe concluída! Volte ao General da ARF para sua promoção."));
                }
            }
        } else if (arfClass == 1) {
            if (victim instanceof RankCRinkaEntity && progress.rankCKills() < 5) {
                progress = progress.withRankCKills(progress.rankCKills() + 1);
                changed = true;
                player.sendSystemMessage(Component.literal("Primeira Classe — Rinkas Rank C: "
                        + progress.rankCKills() + "/5."));
                if (progress.firstClassTargetsComplete() && !progress.akiraSpawned() && !progress.akiraDefeated()) {
                    player.setData(ModAttachments.ARF_RANK_PROGRESS, progress);
                    trySpawnAkira(player);
                    return;
                }
            }

            if (victim instanceof RinkaRankBAkiraEntity
                    && victim.getPersistentData().getBoolean(AKIRA_MISSION_TAG)
                    && player.getUUID().toString().equals(victim.getPersistentData().getString(AKIRA_OWNER_TAG))
                    && !progress.akiraDefeated()) {
                progress = progress.withAkiraDefeated(true);
                changed = true;
                player.sendSystemMessage(Component.literal("Rinka Rank B — Akira derrotado! Volte ao General para confirmar a conclusão da carreira da ARF."));
            }
        }

        if (changed) player.setData(ModAttachments.ARF_RANK_PROGRESS, progress);
    }

    /**
     * The fifth Rank C kill calls this automatically. The General can also call it
     * again if no safe surface within 20 blocks was available on the first attempt.
     */
    public static boolean trySpawnAkira(ServerPlayer player) {
        PlayerData playerData = player.getData(ModAttachments.PLAYER_DATA);
        ArfRankProgressData progress = player.getData(ModAttachments.ARF_RANK_PROGRESS);
        if (playerData.race() != Race.HUMAN || playerData.arfClass() != 1
                || !progress.firstClassTargetsComplete() || progress.akiraDefeated()) {
            return false;
        }
        if (hasOwnedAkiraNearby(player)) {
            player.setData(ModAttachments.ARF_RANK_PROGRESS, progress.withAkiraSpawned(true));
            return true;
        }
        if (progress.akiraSpawned()) return true;

        ServerLevel level = player.serverLevel();
        RinkaRankBAkiraEntity akira = KenCraftEntities.RINKA_RANK_B_AKIRA.get().create(level);
        if (akira == null) {
            player.sendSystemMessage(Component.literal("Não foi possível convocar Akira. Fale novamente com o General para tentar outra vez."));
            return false;
        }

        for (int attempt = 0; attempt < 40; attempt++) {
            double angle = player.getRandom().nextDouble() * Math.PI * 2.0D;
            double distance = 10.0D + player.getRandom().nextDouble() * 10.0D;
            int x = player.blockPosition().getX() + (int) Math.round(Math.cos(angle) * distance);
            int z = player.blockPosition().getZ() + (int) Math.round(Math.sin(angle) * distance);
            int dx = x - player.blockPosition().getX();
            int dz = z - player.blockPosition().getZ();
            if (dx * dx + dz * dz > 20 * 20) continue;

            BlockPos columnProbe = new BlockPos(x, player.blockPosition().getY(), z);
            if (!level.hasChunkAt(columnProbe)) continue;
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockPos spawnPos = new BlockPos(x, y, z);
            double verticalDelta = (y + 0.5D) - player.getY();
            if ((double) dx * dx + (double) dz * dz + verticalDelta * verticalDelta > 20.0D * 20.0D) {
                continue;
            }

            if (!level.getFluidState(spawnPos).isEmpty()
                    || !level.getBlockState(spawnPos.below()).blocksMotion()) {
                continue;
            }

            akira.moveTo(x + 0.5D, y, z + 0.5D, player.getYRot(), 0.0F);
            if (!level.noCollision(akira)) continue;

            akira.getPersistentData().putBoolean(AKIRA_MISSION_TAG, true);
            akira.getPersistentData().putString(AKIRA_OWNER_TAG, player.getUUID().toString());
            if (level.addFreshEntity(akira)) {
                player.setData(ModAttachments.ARF_RANK_PROGRESS, progress.withAkiraSpawned(true));
                player.sendSystemMessage(Component.literal("Os cinco Rinkas Rank C foram derrotados. Akira apareceu a até 20 blocos de distância!"));
                return true;
            }
        }

        akira.discard();
        player.sendSystemMessage(Component.literal("Não foi possível encontrar um local seguro para Akira em até 20 blocos. Fale novamente com o General para tentar outra vez."));
        return false;
    }

    private static boolean hasOwnedAkiraNearby(ServerPlayer player) {
        Vec3 center = player.position();
        return player.serverLevel().getEntitiesOfClass(
                RinkaRankBAkiraEntity.class,
                player.getBoundingBox().inflate(24.0D),
                entity -> entity.getPersistentData().getBoolean(AKIRA_MISSION_TAG)
                        && player.getUUID().toString().equals(entity.getPersistentData().getString(AKIRA_OWNER_TAG))
        ).stream().anyMatch(entity -> entity.distanceToSqr(center) <= 24.0D * 24.0D);
    }
}
