package br.mevis.kencraft.event;

import br.mevis.kencraft.data.KikakogouState;
import br.mevis.kencraft.data.ModAttachments;
import br.mevis.kencraft.data.PlayerData;
import br.mevis.kencraft.data.Race;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/** Shared server-authoritative validation and execution for Onoki's reset services. */
public final class OnokiResetService {
    private OnokiResetService() {}

    public static boolean resetKikan(ServerPlayer player, int cost, String source) {
        PlayerData data = player.getData(ModAttachments.PLAYER_DATA);
        if (data.race() != Race.RINKA && data.race() != Race.HYBRID) {
            tell(player, source, "o reset de Kikan está disponível apenas para Rinkas e Híbridos.");
            return false;
        }
        if (data.kikanType() == null || data.kikanType().isBlank()
                || "NONE".equalsIgnoreCase(data.kikanType())) {
            tell(player, source, "você ainda não possui uma Kikan para resetar.");
            return false;
        }
        if (cost < 0 || data.physicalXp() < cost) {
            tell(player, source, "você precisa de " + cost + " XP físico. Saldo atual: " + data.physicalXp() + ".");
            return false;
        }

        player.setData(ModAttachments.PLAYER_DATA,
                data.withXp(data.mentalXp(), data.physicalXp() - cost).withKikanType("NONE"));
        player.setData(ModAttachments.KIKAKOGOU_STATE, KikakogouState.DEFAULT);
        player.setData(ModAttachments.KIKAN_ANIMATION, br.mevis.kencraft.data.KikanAnimationData.DEFAULT);
        tell(player, source, "Kikan resetada com sucesso. Custo: " + cost + " XP físico.");
        return true;
    }

    public static boolean resetJioTechnique(ServerPlayer player, int cost, String source) {
        PlayerData data = player.getData(ModAttachments.PLAYER_DATA);
        if (data.race() != Race.HUMAN && data.race() != Race.HYBRID && data.race() != Race.JASHIN) {
            tell(player, source, "o reset de Técnica Jio está disponível apenas para Humanos, Híbridos e Jashin.");
            return false;
        }
        String technique = PlayerData.normalizeTechnique(data.jioTechnique());
        if ("NONE".equals(technique)) {
            tell(player, source, "você ainda não possui uma Técnica Jio para resetar.");
            return false;
        }
        if (cost < 0 || data.mentalXp() < cost) {
            tell(player, source, "você precisa de " + cost + " XP mental. Saldo atual: " + data.mentalXp() + ".");
            return false;
        }

        SpiritualTrainingSystem.cancelTrainingForTechniqueReset(player);
        JioSystem.clearTechniqueState(player);
        player.setData(ModAttachments.PLAYER_DATA,
                data.withXp(data.mentalXp() - cost, data.physicalXp()).withJioTechnique("NONE"));
        tell(player, source, "Técnica Jio resetada com sucesso. Custo: " + cost + " XP mental.");
        return true;
    }

    private static void tell(ServerPlayer player, String source, String message) {
        player.sendSystemMessage(Component.literal(source + ": " + message));
    }
}
