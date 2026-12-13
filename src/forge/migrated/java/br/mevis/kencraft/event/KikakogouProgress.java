package br.mevis.kencraft.event;

import br.mevis.kencraft.data.KikakogouProgressData;
import br.mevis.kencraft.data.ModAttachments;
import br.mevis.kencraft.data.PlayerData;
import br.mevis.kencraft.data.Race;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class KikakogouProgress {
    // Legacy keys are imported once into the serialized player attachment.
    private static final String MISSION = "kencraft_kikakogou_mission";
    private static final String DEFEATED = "kencraft_kikakogou_aodai_defeated";
    private static final String UNLOCKED = "kencraft_kikakogou_unlocked";

    private KikakogouProgress() {}

    private static KikakogouProgressData get(ServerPlayer player) {
        KikakogouProgressData progress = player.getData(ModAttachments.KIKAKOGOU_PROGRESS);
        var legacy = player.getPersistentData();

        boolean oldMission = legacy.getBoolean(MISSION);
        boolean oldDefeated = legacy.getBoolean(DEFEATED);
        boolean oldUnlocked = legacy.getBoolean(UNLOCKED);
        if (oldMission || oldDefeated || oldUnlocked) {
            progress = new KikakogouProgressData(
                    progress.missionStarted() || oldMission,
                    progress.aodaiDefeated() || oldDefeated,
                    progress.unlocked() || oldUnlocked
            );
            player.setData(ModAttachments.KIKAKOGOU_PROGRESS, progress);
        }

        // Remove the old untracked values only after their state has been imported.
        legacy.remove(MISSION);
        legacy.remove(DEFEATED);
        legacy.remove(UNLOCKED);
        return progress;
    }

    private static void set(ServerPlayer player, KikakogouProgressData progress) {
        player.setData(ModAttachments.KIKAKOGOU_PROGRESS, progress);
    }

    public static boolean supportsKikakogou(PlayerData data) {
        return data.race() == Race.RINKA || data.race() == Race.HYBRID;
    }

    public static boolean isMissionStarted(ServerPlayer player) {
        return get(player).missionStarted();
    }

    public static boolean isAodaiDefeated(ServerPlayer player) {
        return get(player).aodaiDefeated();
    }

    public static boolean isUnlocked(ServerPlayer player) {
        return get(player).unlocked();
    }

    public static void startMission(ServerPlayer player) {
        KikakogouProgressData progress = get(player);
        if (!progress.missionStarted()) {
            set(player, progress.withMissionStarted(true));
        }
    }

    public static void markAodaiDefeated(ServerPlayer player) {
        if (!supportsKikakogou(player.getData(ModAttachments.PLAYER_DATA))
                || !isMissionStarted(player)) {
            return;
        }

        KikakogouProgressData progress = get(player).withAodaiDefeated(true);
        set(player, progress);
        tryUnlock(player, true);
    }

    public static void tryUnlockFromConsumption(ServerPlayer player) {
        tryUnlock(player, true);
    }

    private static boolean tryUnlock(ServerPlayer player, boolean announce) {
        KikakogouProgressData progress = get(player);
        if (progress.unlocked() || !progress.missionStarted() || !progress.aodaiDefeated()) {
            return progress.unlocked();
        }

        PlayerData data = player.getData(ModAttachments.PLAYER_DATA);
        if (!supportsKikakogou(data)
                || data.jinsuikakuConsumed() < 50
                || data.jinsuikakuRankCConsumed() < 30) {
            return false;
        }

        set(player, progress.withUnlocked(true));
        if (announce) {
            player.sendSystemMessage(Component.literal(
                    "Parabéns! Você completou a missão de Aodai e desbloqueou a Kikakogou. Use X para usar a Kikakogou."
            ));
        }
        return true;
    }
}
