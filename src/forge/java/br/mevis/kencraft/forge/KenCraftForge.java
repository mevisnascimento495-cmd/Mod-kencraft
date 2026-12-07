package br.mevis.kencraft.forge;

import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.eventbus.api.IEventBus;

/** Main entry point for the official Forge edition of KenCraft. */
@Mod(KenCraftForge.MOD_ID)
public final class KenCraftForge {
    public static final String MOD_ID = "kencraft";

    public KenCraftForge() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();

        ForgeEntities.ENTITY_TYPES.register(modBus);
        ForgeItems.ITEMS.register(modBus);
        modBus.addListener(br.mevis.kencraft.forge.data.ForgePlayerData::register);
        modBus.addListener(ForgeItems::addCreativeTabItems);
    }
}
