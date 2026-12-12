package br.mevis.kencraft.ftb.chunks;

import br.mevis.kencraft.client.KenCraftFtbMapScreen;
import br.mevis.kencraft.ftb.chunks.KenCraftFtbMinimap;
import net.minecraft.client.Minecraft;

/** Client-only receiver kept separate from the common networking bootstrap. */
public final class KenCraftFtbMapClientHandler {
    private KenCraftFtbMapClientHandler() {
    }

    public static void receive(KenCraftFtbMapNetwork.MapSnapshot snapshot) {
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.execute(() -> {
            KenCraftFtbMinimap.applySnapshot(snapshot);
            if (minecraft.screen instanceof KenCraftFtbMapScreen mapScreen) {
                mapScreen.applySnapshot(snapshot);
            }
        });
    }
}
