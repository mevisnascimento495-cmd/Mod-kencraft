package br.mevis.kencraft.ftb;

import br.mevis.kencraft.ftb.chunks.KenCraftFtbChunksCommands;
import br.mevis.kencraft.ftb.chunks.KenCraftFtbChunksProtection;
import br.mevis.kencraft.ftb.chunks.KenCraftFtbMapNetwork;
import br.mevis.kencraft.ftb.essentials.KenCraftFtbEssentialsCommands;
import br.mevis.kencraft.ftb.teams.KenCraftFtbTeamsCommands;
import br.mevis.kencraft.ftb.teams.KenCraftFtbTeamsExtendedCommands;
import net.minecraftforge.common.MinecraftForge;

/**
 * Entry point for the KenCraft FTB module.
 *
 * The FTB systems are integrated into the existing KenCraft mod jar. This is
 * intentionally not a second @Mod entry point or a separately loadable mod.
 */
public final class KenCraftFtb {
    public static final String MODULE_ID = "kencraft_ftb";
    public static final String DISPLAY_NAME = "KenCraft FTB";

    private static boolean initialized;

    private KenCraftFtb() {
    }

    public static synchronized void initialize() {
        if (initialized) {
            return;
        }

        MinecraftForge.EVENT_BUS.register(KenCraftFtbTeamsCommands.class);
        MinecraftForge.EVENT_BUS.register(KenCraftFtbTeamsExtendedCommands.class);
        MinecraftForge.EVENT_BUS.register(KenCraftFtbChunksCommands.class);
        MinecraftForge.EVENT_BUS.register(KenCraftFtbChunksProtection.class);
        MinecraftForge.EVENT_BUS.register(KenCraftFtbEssentialsCommands.class);
        KenCraftFtbMapNetwork.register();
        initialized = true;
    }

    public static boolean isInitialized() {
        return initialized;
    }
}
