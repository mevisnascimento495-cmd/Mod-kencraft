package br.mevis.kencraft.forge;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

/**
 * Forge entry point. The first migrated NPC slice is registered here;
 * remaining NeoForge systems are ported in subsequent stages.
 */
@Mod(KenCraftForge.MOD_ID)
public final class KenCraftForge {
    public static final String MOD_ID = "kencraft";

    public KenCraftForge() {
        var modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ForgeEntities.ENTITY_TYPES.register(modBus);
    }
}
