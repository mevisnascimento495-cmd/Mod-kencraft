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

/** Handles the low-cost resets offered during Onoki's initial conversation. */
@EventBusSubscriber(modid = KenCraft.MOD_ID, bus = EventBusSubscriber.Bus.GAME)
public final class OnokiResetAccessSystem {
    private static final int RESET_COST = 10;

    private OnokiResetAccessSystem() {}

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onChat(ServerChatEvent event) {
        if (event.isCanceled()) return;
        ServerPlayer player = event.getPlayer();
        StoryProgress progress = player.getData(ModAttachments.STORY_PROGRESS);
        if (!progress.onokiChatOpen() || !progress.onokiPath().equals("NONE")) return;

        String message = event.getRawText().trim().toLowerCase(Locale.ROOT);
        if (!message.equals("resetar kikan")
                && !message.equals("resetar técnica jio")
                && !message.equals("resetar tecnica jio")) return;

        event.setCanceled(true);
        if (message.equals("resetar kikan")) {
            OnokiResetService.resetKikan(player, RESET_COST, "Onoki");
        } else {
            OnokiResetService.resetJioTechnique(player, RESET_COST, "Onoki");
        }
    }
}
