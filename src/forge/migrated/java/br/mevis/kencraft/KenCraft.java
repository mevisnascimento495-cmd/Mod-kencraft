package br.mevis.kencraft;

import br.mevis.kencraft.data.ModAttachments;
import br.mevis.kencraft.entity.KenCraftEntities;
import br.mevis.kencraft.event.ChatSelectionHandler;
import br.mevis.kencraft.event.KenCraftEffects;
import br.mevis.kencraft.event.KenCraftGameEvents;
import br.mevis.kencraft.event.PlayerLoginHandler;
import br.mevis.kencraft.forge.data.ForgePlayerData;
import br.mevis.kencraft.ftb.KenCraftFtb;
import br.mevis.kencraft.item.KenCraftItems;
import br.mevis.kencraft.menu.KenCraftMenus;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(KenCraft.MOD_ID)
public final class KenCraft {
    public static final String MOD_ID = "kencraft";

    public KenCraft() {
        var modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModAttachments.ATTACHMENT_TYPES.register(modEventBus);
        KenCraftEntities.ENTITY_TYPES.register(modEventBus);
        KenCraftItems.ARMOR_MATERIALS.register(modEventBus);
        KenCraftItems.ITEMS.register(modEventBus);
        KenCraftEffects.EFFECTS.register(modEventBus);
        KenCraftMenus.MENUS.register(modEventBus);

        MinecraftForge.EVENT_BUS.register(ForgePlayerData.class);
        MinecraftForge.EVENT_BUS.register(PlayerLoginHandler.class);
        MinecraftForge.EVENT_BUS.register(ChatSelectionHandler.class);
        MinecraftForge.EVENT_BUS.register(KenCraftGameEvents.class);

        KenCraftFtb.initialize();
    }
}
