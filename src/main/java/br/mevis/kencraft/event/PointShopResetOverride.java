package br.mevis.kencraft.event;

import br.mevis.kencraft.KenCraft;
import br.mevis.kencraft.data.ModAttachments;
import br.mevis.kencraft.data.StoryProgress;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ServerChatEvent;

import java.util.Locale;

/** Routes the post-evolution Onoki shop through the same validated reset service. */
@EventBusSubscriber(modid = KenCraft.MOD_ID, bus = EventBusSubscriber.Bus.GAME)
public final class PointShopResetOverride {
    private static final int RESET_COST = 100;

    private PointShopResetOverride() {}

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onChat(ServerChatEvent event) {
        if (event.isCanceled()) return;
        ServerPlayer player = event.getPlayer();
        StoryProgress progress = player.getData(ModAttachments.STORY_PROGRESS);
        if (!progress.onokiShopOpen()) return;

        String message = event.getRawText().trim().toLowerCase(Locale.ROOT);
        if (message.equals("sair") || message.equals("voltar") || message.equals("cancelar")) {
            event.setCanceled(true);
            player.setData(ModAttachments.STORY_PROGRESS, progress.withShopOpen(false));
            player.sendSystemMessage(net.minecraft.network.chat.Component.literal("Onoki: Loja fechada."));
            return;
        }

        boolean reset;
        if (message.equals("resetar kikan")) {
            event.setCanceled(true);
            reset = OnokiResetService.resetKikan(player, RESET_COST, "Onoki");
        } else if (message.equals("resetar técnica jio") || message.equals("resetar tecnica jio")) {
            event.setCanceled(true);
            reset = OnokiResetService.resetJioTechnique(player, RESET_COST, "Onoki");
        } else {
            return;
        }

        if (reset) {
            player.setData(ModAttachments.STORY_PROGRESS, progress.withShopOpen(false));
        }
    }
}
