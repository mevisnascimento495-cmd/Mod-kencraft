package br.mevis.kencraft.entity;

import br.mevis.kencraft.data.ArfRankProgressData;
import br.mevis.kencraft.data.ModAttachments;
import br.mevis.kencraft.data.PlayerData;
import br.mevis.kencraft.data.Race;
import br.mevis.kencraft.event.ArfRankMissionSystem;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class ArfGeneralEntity extends PathfinderMob {
    public ArfGeneralEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 40.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.22D)
                .add(Attributes.FOLLOW_RANGE, 24.0D)
                .add(Attributes.ARMOR, 6.0D)
                .add(Attributes.ATTACK_DAMAGE, 6.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new CombatCycleGoal(this, 0.95D));
        this.goalSelector.addGoal(7, new RandomStrollGoal(this, 0.6D));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, RinkaEntity.class, true));
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) return;

        LivingEntity target = getTarget();
        if (target == null) return;
        if (!target.isAlive() || target.isRemoved()) {
            setTarget(null);
            return;
        }

        double followRange = getAttributeValue(Attributes.FOLLOW_RANGE);
        if (distanceToSqr(target) > followRange * followRange * 2.25D) {
            setTarget(null);
            return;
        }

        if (target instanceof RinkaEntity && tickCount % 10 == 0) {
            for (ArfInvestigatorEntity investigator : level().getEntitiesOfClass(
                    ArfInvestigatorEntity.class, getBoundingBox().inflate(16.0D),
                    entity -> entity.isAlive())) {
                investigator.setTarget(target);
            }
        }
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        if (player.level().isClientSide) return InteractionResult.SUCCESS;

        PlayerData data = player.getData(ModAttachments.PLAYER_DATA);
        if (data.race() != Race.HUMAN) {
            player.sendSystemMessage(Component.literal(
                    "General ARF: Você não pertence à ARF. Saia daqui antes que eu considere você uma ameaça."));
            this.setTarget(player);
            return InteractionResult.CONSUME;
        }

        ArfRankProgressData progress = player.getData(ModAttachments.ARF_RANK_PROGRESS);
        switch (data.arfClass()) {
            case 0 -> handleRecruitment(player, data, progress);
            case 4 -> handleFourthClass(player, data, progress);
            case 3 -> handleThirdClass(player, data, progress);
            case 2 -> handleSecondClass(player, data, progress);
            case 1 -> handleFirstClass(player, data, progress);
            default -> player.sendSystemMessage(Component.literal(
                    "General ARF: não foi possível identificar sua patente atual."));
        }
        return InteractionResult.CONSUME;
    }

    private static void handleRecruitment(Player player, PlayerData data, ArfRankProgressData progress) {
        if (data.arfMissionKills() < 0) {
            player.setData(ModAttachments.PLAYER_DATA, data.withArfMissionKills(0));
            player.sendSystemMessage(Component.literal(
                    "Para entrar na ARF, derrote 3 Rinkas Rank D e 2 Rinkas Rank E. Depois volte para receber sua patente."));
            return;
        }
        if (progress.recruitmentComplete()) {
            promote(player, data, 4,
                    "Você cumpriu o recrutamento: 3 Rinkas Rank D e 2 Rank E. Agora é Investigador de Quarta Classe.");
            return;
        }
        player.sendSystemMessage(Component.literal("Recrutamento ARF — Rank D: "
                + progress.rankDKills() + "/3 | Rank E: " + progress.rankEKills() + "/2."));
    }

    private static void handleFourthClass(Player player, PlayerData data, ArfRankProgressData progress) {
        if (progress.fourthClassComplete()) {
            promote(player, data, 3,
                    "Missão concluída: 4 Rinkas Rank D e 5 Rank E derrotados. Promoção para Terceira Classe!");
            return;
        }
        player.sendSystemMessage(Component.literal("Missão da Quarta Classe — derrote 4 Rinkas Rank D e 5 Rank E."));
        player.sendSystemMessage(Component.literal("Progresso — Rank D: " + progress.rankDKills()
                + "/4 | Rank E: " + progress.rankEKills() + "/5."));
    }

    private static void handleThirdClass(Player player, PlayerData data, ArfRankProgressData progress) {
        if (progress.thirdClassComplete()) {
            promote(player, data, 2,
                    "Missão concluída: 10 Rinkas Rank D e 1 Rank C derrotados. Promoção para Segunda Classe!");
            return;
        }
        player.sendSystemMessage(Component.literal("Missão da Terceira Classe — derrote 10 Rinkas Rank D e 1 Rinka Rank C."));
        player.sendSystemMessage(Component.literal("Progresso — Rank D: " + progress.rankDKills()
                + "/10 | Rank C: " + progress.rankCKills() + "/1."));
    }

    private static void handleSecondClass(Player player, PlayerData data, ArfRankProgressData progress) {
        if (progress.secondClassComplete()) {
            promote(player, data, 1,
                    "Missão concluída: 3 Rinkas Rank C e Aodai derrotados. Promoção para Primeira Classe!");
            return;
        }
        player.sendSystemMessage(Component.literal("Missão da Segunda Classe — derrote 3 Rinkas Rank C e 1 Aodai."));
        player.sendSystemMessage(Component.literal("Progresso — Rank C: " + progress.rankCKills()
                + "/3 | Aodai: " + progress.aodaiKills() + "/1."));
    }

    private static void handleFirstClass(Player player, PlayerData data, ArfRankProgressData progress) {
        if (progress.akiraDefeated()) {
            player.sendSystemMessage(Component.literal("Missão 5/5 concluída! Akira foi derrotado."));
            player.sendSystemMessage(Component.literal("Você concluiu a progressão de patentes da ARF e mantém a Primeira Classe."));
            return;
        }
        if (progress.firstClassTargetsComplete()) {
            if (player instanceof ServerPlayer serverPlayer) {
                ArfRankMissionSystem.trySpawnAkira(serverPlayer);
            }
            player.sendSystemMessage(Component.literal("Os 5 Rinkas Rank C foram derrotados. Akira deve aparecer em até 20 blocos de você."));
            player.sendSystemMessage(Component.literal("Derrote Akira e volte ao General para concluir a progressão da ARF."));
            return;
        }
        player.sendSystemMessage(Component.literal("Missão da Primeira Classe — derrote 5 Rinkas Rank C."));
        player.sendSystemMessage(Component.literal("Progresso — Rank C: " + progress.rankCKills() + "/5."));
    }

    private static void promote(Player player, PlayerData data, int newRank, String message) {
        player.setData(ModAttachments.PLAYER_DATA, data.withArfClass(newRank).withArfMissionKills(0));
        player.setData(ModAttachments.ARF_RANK_PROGRESS, ArfRankProgressData.DEFAULT);
        player.sendSystemMessage(Component.literal(message));
        if (newRank == 4) {
            player.sendSystemMessage(Component.literal("Próxima missão: 4 Rinkas Rank D e 5 Rinkas Rank E."));
        } else if (newRank == 3) {
            player.sendSystemMessage(Component.literal("Próxima missão: 10 Rinkas Rank D e 1 Rinka Rank C."));
        } else if (newRank == 2) {
            player.sendSystemMessage(Component.literal("Próxima missão: 3 Rinkas Rank C e 1 Aodai."));
        } else if (newRank == 1) {
            player.sendSystemMessage(Component.literal("Missão 5/5: derrote 5 Rinkas Rank C. Depois disso, Akira aparecerá a até 20 blocos."));
        }
    }

    public static String rankName(int rank) {
        return switch (rank) {
            case 4 -> "Quarta Classe";
            case 3 -> "Terceira Classe";
            case 2 -> "Segunda Classe";
            case 1 -> "Primeira Classe (Rank 1)";
            default -> "Sem Rank";
        };
    }
}
