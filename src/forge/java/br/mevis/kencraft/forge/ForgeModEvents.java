package br.mevis.kencraft.forge;

import br.mevis.kencraft.forge.entity.ArfInvestigatorEntity;
import br.mevis.kencraft.forge.entity.InteriorSpiritEntity;
import br.mevis.kencraft.forge.entity.RankCRinkaEntity;
import br.mevis.kencraft.forge.entity.RinkaEntity;
import br.mevis.kencraft.forge.entity.RinkaHungryEntity;
import br.mevis.kencraft.forge.entity.RinkaRankBAkiraEntity;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = KenCraftForge.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ForgeModEvents {
    private ForgeModEvents() {
    }

    @SubscribeEvent
    public static void registerEntityAttributes(EntityAttributeCreationEvent event) {
        event.put(ForgeEntities.RINKA.get(), RinkaEntity.createAttributes().build());
        event.put(ForgeEntities.RANK_C_RINKA.get(), RankCRinkaEntity.createAttributes().build());
        event.put(ForgeEntities.RINKA_HUNGRY.get(), RinkaHungryEntity.createAttributes().build());
        event.put(ForgeEntities.RINKA_RANK_B_AKIRA.get(), RinkaRankBAkiraEntity.createAttributes().build());
        event.put(ForgeEntities.RISHIN.get(), RinkaEntity.createAttributes().build());
        event.put(ForgeEntities.ARF_INVESTIGATOR.get(), ArfInvestigatorEntity.createAttributes().build());
        event.put(ForgeEntities.INTERIOR_SPIRIT.get(), InteriorSpiritEntity.createAttributes().build());
    }
}
