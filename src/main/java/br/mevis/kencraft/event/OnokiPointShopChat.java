package br.mevis.kencraft.event;

import br.mevis.kencraft.KenCraft;
import br.mevis.kencraft.data.PlayerData;
import br.mevis.kencraft.data.Race;
import br.mevis.kencraft.data.ModAttachments;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ServerChatEvent;

import java.util.Locale;

/** Handles the menu's explicit point-shop commands on the logical server. */
@EventBusSubscriber(modid = KenCraft.MOD_ID, bus = EventBusSubscriber.Bus.GAME)
public final class OnokiPointShopChat {
    private static final int RESET_COST = 100;

    private OnokiPointShopChat() {}

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onChat(ServerChatEvent event) {
        if (event.isCanceled()) return;
        ServerPlayer player = event.getPlayer();
        String message = event.getRawText().trim().toLowerCase(Locale.ROOT);
        if (!message.startsWith("kencraft loja pontos ")) return;

        event.setCanceled(true);
        String choice = message.substring("kencraft loja pontos ".length()).trim();
        PlayerData data = player.getData(ModAttachments.PLAYER_DATA);
        Race race = data.race();

        if (choice.equals("humano")) {
            if (race != Race.HUMAN && race != Race.HYBRID && race != Race.JASHIN) {
                say(player, "Loja de Pontos: o reset de Técnica Jio está disponível para Humanos, Híbridos e Jashin.");
                return;
            }
            boolean reset = OnokiResetService.resetJioTechnique(player, RESET_COST, "Loja de Pontos");
            closeOnokiShopIfCompleted(player, reset);
            return;
        }

        if (choice.equals("rinka")) {
            if (race != Race.RINKA && race != Race.HYBRID) {
                say(player, "Loja de Pontos: o reset de Kikan está disponível para Rinkas e Híbridos.");
                return;
            }
            boolean reset = OnokiResetService.resetKikan(player, RESET_COST, "Loja de Pontos");
            closeOnokiShopIfCompleted(player, reset);
            return;
        }

        say(player, "Loja de Pontos: escolha Humano ou Rinka.");
    }

    private static void closeOnokiShopIfCompleted(ServerPlayer player, boolean reset) {
        if (!reset) return;
        var progress = player.getData(ModAttachments.STORY_PROGRESS);
        if (progress.onokiShopOpen()) {
            player.setData(ModAttachments.STORY_PROGRESS, progress.withShopOpen(false));
        }
    }

    private static void say(ServerPlayer player, String text) {
        player.sendSystemMessage(Component.literal(text));
    }
}
