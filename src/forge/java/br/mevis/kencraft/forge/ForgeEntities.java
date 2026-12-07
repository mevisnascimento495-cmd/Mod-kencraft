package br.mevis.kencraft.forge;

import br.mevis.kencraft.forge.entity.ArfInvestigatorEntity;
import br.mevis.kencraft.forge.entity.InteriorSpiritEntity;
import br.mevis.kencraft.forge.entity.RankCRinkaEntity;
import br.mevis.kencraft.forge.entity.RinkaEntity;
import br.mevis.kencraft.forge.entity.RinkaHungryEntity;
import br.mevis.kencraft.forge.entity.RinkaRankBAkiraEntity;
import br.mevis.kencraft.forge.entity.RishinEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/** Forge-native registry for the migrated KenCraft NPCs. */
public final class ForgeEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, KenCraftForge.MOD_ID);

    public static final RegistryObject<EntityType<RinkaEntity>> RINKA =
            ENTITY_TYPES.register("rinka", () ->
                    EntityType.Builder.of(RinkaEntity::new, MobCategory.MONSTER)
                            .sized(0.6F, 1.8F)
                            .build("kencraft:rinka"));

    public static final RegistryObject<EntityType<RankCRinkaEntity>> RANK_C_RINKA =
            ENTITY_TYPES.register("rank_c_rinka", () ->
                    EntityType.Builder.of(RankCRinkaEntity::new, MobCategory.MONSTER)
                            .sized(0.7F, 1.9F)
                            .build("kencraft:rank_c_rinka"));

    public static final RegistryObject<EntityType<RinkaHungryEntity>> RINKA_HUNGRY =
            ENTITY_TYPES.register("rinka_hungry", () ->
                    EntityType.Builder.of(RinkaHungryEntity::new, MobCategory.MONSTER)
                            .sized(0.7F, 1.9F)
                            .build("kencraft:rinka_hungry"));

    public static final RegistryObject<EntityType<RinkaRankBAkiraEntity>> RINKA_RANK_B_AKIRA =
            ENTITY_TYPES.register("rinka_rank_b_akira", () ->
                    EntityType.Builder.of(RinkaRankBAkiraEntity::new, MobCategory.MONSTER)
                            .sized(0.7F, 1.9F)
                            .build("kencraft:rinka_rank_b_akira"));

    public static final RegistryObject<EntityType<RishinEntity>> RISHIN =
            ENTITY_TYPES.register("rishin", () ->
                    EntityType.Builder.of(RishinEntity::new, MobCategory.MONSTER)
                            .sized(0.6F, 1.8F)
                            .build("kencraft:rishin"));

    public static final RegistryObject<EntityType<ArfInvestigatorEntity>> ARF_INVESTIGATOR =
            ENTITY_TYPES.register("arf_investigator", () ->
                    EntityType.Builder.of(ArfInvestigatorEntity::new, MobCategory.CREATURE)
                            .sized(0.6F, 1.8F)
                            .build("kencraft:arf_investigator"));

    public static final RegistryObject<EntityType<InteriorSpiritEntity>> INTERIOR_SPIRIT =
            ENTITY_TYPES.register("interior_spirit", () ->
                    EntityType.Builder.of(InteriorSpiritEntity::new, MobCategory.MISC)
                            .sized(0.6F, 1.8F)
                            .build("kencraft:interior_spirit"));

    private ForgeEntities() {
    }
}
