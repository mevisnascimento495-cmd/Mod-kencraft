package br.mevis.kencraft;

import br.mevis.kencraft.data.ModAttachments;
import br.mevis.kencraft.entity.KenCraftEntities;
import br.mevis.kencraft.event.ChatSelectionHandler;
import br.mevis.kencraft.event.KenCraftEffects;
import br.mevis.kencraft.event.KenCraftGameEvents;
import br.mevis.kencraft.event.KenCraftNpcSpawn;
import br.mevis.kencraft.event.PlayerLoginHandler;
import br.mevis.kencraft.item.KenCraftItems;
import br.mevis.kencraft.menu.KenCraftMenus;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;

@Mod(KenCraft.MOD_ID)
public class KenCraft {
 public static final String MOD_ID="kencraft";
 public KenCraft(IEventBus modEventBus){
  ModAttachments.ATTACHMENT_TYPES.register(modEventBus);KenCraftEntities.ENTITY_TYPES.register(modEventBus);KenCraftItems.ARMOR_MATERIALS.register(modEventBus);KenCraftItems.ITEMS.register(modEventBus);KenCraftEffects.EFFECTS.register(modEventBus);KenCraftMenus.MENUS.register(modEventBus);
  NeoForge.EVENT_BUS.register(PlayerLoginHandler.class);NeoForge.EVENT_BUS.register(ChatSelectionHandler.class);NeoForge.EVENT_BUS.register(KenCraftGameEvents.class);
 }
 

}