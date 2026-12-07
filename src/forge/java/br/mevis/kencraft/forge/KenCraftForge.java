package br.mevis.kencraft.forge;

import net.minecraftforge.fml.common.Mod;

/**
 * Minimal Forge entry point for the isolated 1.21.1 port.
 * Gameplay systems are intentionally not wired in until their NeoForge APIs
 * have been migrated to Forge equivalents.
 */
@Mod(KenCraftForge.MOD_ID)
public final class KenCraftForge {
    public static final String MOD_ID = "kencraft";

    public KenCraftForge() {
        // Forge bootstrap only. No NeoForge classes are referenced here.
    }
}
