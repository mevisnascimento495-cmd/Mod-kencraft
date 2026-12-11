package br.mevis.kencraft.ftb;

import br.mevis.kencraft.ftb.teams.KenCraftFtbTeamsCommands;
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
        initialized = true;
    }

    public static boolean isInitialized() {
        return initialized;
    }
}
