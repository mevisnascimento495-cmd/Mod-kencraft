package br.mevis.kencraft.forge;

import br.mevis.kencraft.KenCraft;
import br.mevis.kencraft.entity.RinkaEntity;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = KenCraft.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ForgeModEvents {
    private ForgeModEvents() {}

    @SubscribeEvent
    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(ForgeEntities.RINKA.get(), RinkaEntity.createAttributes().build());
    }
}
