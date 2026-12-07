package br.mevis.kencraft.forge;

import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** Item registry, including spawn eggs for the migrated NPCs. */
public final class ForgeItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, KenCraftForge.MOD_ID);

    public static final RegistryObject<ForgeSpawnEggItem> RINKA_SPAWN_EGG =
            ITEMS.register("rinka_spawn_egg", () ->
                    new ForgeSpawnEggItem(ForgeEntities.RINKA, 0x241C1C, 0x8B1E2D, new Item.Properties()));

    public static final RegistryObject<ForgeSpawnEggItem> RANK_C_RINKA_SPAWN_EGG =
            ITEMS.register("rank_c_rinka_spawn_egg", () ->
                    new ForgeSpawnEggItem(ForgeEntities.RANK_C_RINKA, 0x160D16, 0xB52B3B, new Item.Properties()));

    public static final RegistryObject<ForgeSpawnEggItem> RINKA_HUNGRY_SPAWN_EGG =
            ITEMS.register("rinka_hungry_spawn_egg", () ->
                    new ForgeSpawnEggItem(ForgeEntities.RINKA_HUNGRY, 0xF2F2F2, 0x1E5A8A, new Item.Properties()));

    public static final RegistryObject<ForgeSpawnEggItem> RINKA_RANK_B_AKIRA_SPAWN_EGG =
            ITEMS.register("rinka_rank_b_akira_spawn_egg", () ->
                    new ForgeSpawnEggItem(ForgeEntities.RINKA_RANK_B_AKIRA, 0x241C1C, 0xA42B37, new Item.Properties()));

    public static final RegistryObject<ForgeSpawnEggItem> RISHIN_SPAWN_EGG =
            ITEMS.register("rishin_spawn_egg", () ->
                    new ForgeSpawnEggItem(ForgeEntities.RISHIN, 0x30261F, 0x566A4A, new Item.Properties()));

    public static final RegistryObject<ForgeSpawnEggItem> ARF_INVESTIGATOR_SPAWN_EGG =
            ITEMS.register("arf_investigator_spawn_egg", () ->
                    new ForgeSpawnEggItem(ForgeEntities.ARF_INVESTIGATOR, 0xF2F2F2, 0x242424, new Item.Properties()));

    public static final RegistryObject<ForgeSpawnEggItem> INTERIOR_SPIRIT_SPAWN_EGG =
            ITEMS.register("interior_spirit_spawn_egg", () ->
                    new ForgeSpawnEggItem(ForgeEntities.INTERIOR_SPIRIT, 0x1B1427, 0x7E4B9F, new Item.Properties()));

    public static void addCreativeTabItems(BuildCreativeModeTabContentsEvent event) {
        if (!CreativeModeTabs.SPAWN_EGGS.equals(event.getTabKey())) {
            return;
        }

        event.accept(RINKA_SPAWN_EGG.get());
        event.accept(RANK_C_RINKA_SPAWN_EGG.get());
        event.accept(RINKA_HUNGRY_SPAWN_EGG.get());
        event.accept(RINKA_RANK_B_AKIRA_SPAWN_EGG.get());
        event.accept(RISHIN_SPAWN_EGG.get());
        event.accept(ARF_INVESTIGATOR_SPAWN_EGG.get());
        event.accept(INTERIOR_SPIRIT_SPAWN_EGG.get());
    }

    private ForgeItems() {
    }
}
