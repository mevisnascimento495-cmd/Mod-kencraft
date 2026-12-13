package br.mevis.kencraft.ftb.chunks;

import br.mevis.kencraft.KenCraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

/**
 * Runs minimap refreshes in an isolated client tick subscriber.
 * A map/network issue must not interrupt KenCraft's unrelated client input
 * and animation handlers.
 */
@EventBusSubscriber(modid = KenCraft.MOD_ID, bus = EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class KenCraftFtbMinimapTickHandler {
    private KenCraftFtbMinimapTickHandler() {
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            KenCraftFtbMinimap.tick();
        }
    }
}
