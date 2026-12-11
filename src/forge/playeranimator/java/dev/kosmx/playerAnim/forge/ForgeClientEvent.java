package dev.kosmx.playerAnim.forge;

import br.mevis.kencraft.KenCraft;
import br.mevis.kencraft.client.PlayerKeyframeAnimations;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationRegistry;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.NotNull;

/** Forge 1.21.1 replacement for the upstream NeoForge event entry point. */
@Mod.EventBusSubscriber(
        modid = KenCraft.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.MOD,
        value = Dist.CLIENT
)
public final class ForgeClientEvent {
    private ForgeClientEvent() {
    }

    @SubscribeEvent
    public static void resourceLoadingListener(@NotNull RegisterClientReloadListenersEvent event) {
        event.registerReloadListener((ResourceManagerReloadListener) PlayerAnimationRegistry::resourceLoaderCallback);
        event.registerReloadListener((ResourceManagerReloadListener) PlayerKeyframeAnimations::reload);
    }
}
