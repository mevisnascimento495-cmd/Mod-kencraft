package br.mevis.kencraft;

import br.mevis.kencraft.entity.*;
import br.mevis.kencraft.item.KenCraftItems;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;

/** Mod-bus registrations for entity attributes and creative tabs. */
@EventBusSubscriber(modid = KenCraft.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public final class KenCraftModEvents {
    private KenCraftModEvents() {
    }

    @SubscribeEvent
    public static void createAttributes(EntityAttributeCreationEvent event) {
        event.put(KenCraftEntities.RANK_D_RINKA.get(), RankDRinkaEntity.createAttributes().build());
        event.put(KenCraftEntities.RANK_E_RINKA.get(), RankERinkaEntity.createAttributes().build());
        event.put(KenCraftEntities.RANK_C_RINKA.get(), RankCRinkaEntity.createAttributes().build());
        event.put(KenCraftEntities.RINKA_HUNGRY.get(), RinkaHungryEntity.createAttributes().build());
        event.put(KenCraftEntities.RINKA_RANK_B_AKIRA.get(), RinkaRankBAkiraEntity.createAttributes().build());
        event.put(KenCraftEntities.RINKA_RANK_B_YASURA.get(), YasuraEntity.createAttributes().build());
        event.put(KenCraftEntities.MASAKI.get(), MasakiEntity.createAttributes().build());
        event.put(KenCraftEntities.RISHIN.get(), RishinEntity.createAttributes().build());
        event.put(KenCraftEntities.KENKI_SENKO.get(), KenkiSenkoEntity.createAttributes().build());
        event.put(KenCraftEntities.MITSO.get(), MitsoEntity.createAttributes().build());
        event.put(KenCraftEntities.AODAI.get(), AodaiEntity.createAttributes().build());
        event.put(KenCraftEntities.ARF_INVESTIGATOR.get(), ArfInvestigatorEntity.createAttributes().build());
        event.put(KenCraftEntities.ARF_GENERAL.get(), ArfGeneralEntity.createAttributes().build());
        event.put(KenCraftEntities.AKIO_GINSHO.get(), AkioGinshoEntity.createAttributes().build());
        event.put(KenCraftEntities.ONOKI.get(), OnokiEntity.createAttributes().build());
        event.put(KenCraftEntities.SHIN_HOMARE.get(), HomareEntity.createAttributes().build());
        event.put(KenCraftEntities.KAORI_HOMARE.get(), HomareEntity.createAttributes().build());
        event.put(KenCraftEntities.INTERIOR_SPIRIT.get(), InteriorSpiritEntity.createAttributes().build());
        event.put(KenCraftEntities.ARTIFACT_SHOP.get(), ArtifactShopEntity.createAttributes().build());
    }

    @SubscribeEvent
    public static void buildCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (CreativeModeTabs.INGREDIENTS.equals(event.getTabKey())) {
            event.accept(KenCraftItems.JINSUIKAKU.get());
            event.accept(KenCraftItems.JINSUIKAKU_RANK_C.get());
            event.accept(KenCraftItems.SPIRIT_NECKLACE.get());
            event.accept(KenCraftItems.VITALITY_RING.get());
            event.accept(KenCraftItems.PERCEPTION_AMULET.get());
            event.accept(KenCraftItems.PARADISE_FRAGMENT.get());
        }

        if (CreativeModeTabs.SPAWN_EGGS.equals(event.getTabKey())) {
            event.accept(KenCraftItems.RANK_D_RINKA_SPAWN_EGG.get());
            event.accept(KenCraftItems.RANK_E_RINKA_SPAWN_EGG.get());
            event.accept(KenCraftItems.RANK_C_RINKA_SPAWN_EGG.get());
            event.accept(KenCraftItems.RISHIN_SPAWN_EGG.get());
            event.accept(KenCraftItems.AODAI_SPAWN_EGG.get());
            event.accept(KenCraftItems.ARF_INVESTIGATOR_SPAWN_EGG.get());
            event.accept(KenCraftItems.ARF_GENERAL_SPAWN_EGG.get());
            event.accept(KenCraftItems.SHIN_HOMARE_SPAWN_EGG.get());
            event.accept(KenCraftItems.KAORI_HOMARE_SPAWN_EGG.get());
            event.accept(KenCraftItems.AKIO_GINSHO_SPAWN_EGG.get());
            event.accept(KenCraftItems.ONOKI_SPAWN_EGG.get());
            event.accept(KenCraftItems.RINKA_HUNGRY_SPAWN_EGG.get());
            event.accept(KenCraftItems.RINKA_RANK_B_AKIRA_SPAWN_EGG.get());
            event.accept(KenCraftItems.INTERIOR_SPIRIT_SPAWN_EGG.get());
            event.accept(KenCraftItems.ARTIFACT_SHOP_SPAWN_EGG.get());
        }

        if (CreativeModeTabs.COMBAT.equals(event.getTabKey())) {
            event.accept(KenCraftItems.ARF_UNIFORM_CHESTPLATE.get());
            event.accept(KenCraftItems.ARF_UNIFORM_LEGGINGS.get());
        }
    }
}
