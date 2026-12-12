package br.mevis.kencraft.entity;

import br.mevis.kencraft.KenCraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Central registry for all KenCraft entity types. */
public final class KenCraftEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, KenCraft.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<RankDRinkaEntity>> RANK_D_RINKA =
            ENTITY_TYPES.register("rank_d_rinka", () ->
                    EntityType.Builder.of(RankDRinkaEntity::new, MobCategory.MONSTER)
                            .sized(0.6F, 1.8F)
                            .build("kencraft:rank_d_rinka"));

    public static final DeferredHolder<EntityType<?>, EntityType<RankERinkaEntity>> RANK_E_RINKA =
            ENTITY_TYPES.register("rank_e_rinka", () ->
                    EntityType.Builder.of(RankERinkaEntity::new, MobCategory.MONSTER)
                            .sized(0.6F, 1.8F)
                            .build("kencraft:rank_e_rinka"));

    public static final DeferredHolder<EntityType<?>, EntityType<RankCRinkaEntity>> RANK_C_RINKA =
            ENTITY_TYPES.register("rank_c_rinka", () ->
                    EntityType.Builder.of(RankCRinkaEntity::new, MobCategory.MONSTER)
                            .sized(0.7F, 1.9F)
                            .build("kencraft:rank_c_rinka"));

    public static final DeferredHolder<EntityType<?>, EntityType<RinkaHungryEntity>> RINKA_HUNGRY =
            ENTITY_TYPES.register("rinka_hungry", () ->
                    EntityType.Builder.of(RinkaHungryEntity::new, MobCategory.MONSTER)
                            .sized(0.7F, 1.9F)
                            .build("kencraft:rinka_hungry"));

    public static final DeferredHolder<EntityType<?>, EntityType<RinkaRankBAkiraEntity>> RINKA_RANK_B_AKIRA =
            ENTITY_TYPES.register("rinka_rank_b_akira", () ->
                    EntityType.Builder.of(RinkaRankBAkiraEntity::new, MobCategory.MONSTER)
                            .sized(0.7F, 1.9F)
                            .build("kencraft:rinka_rank_b_akira"));

    public static final DeferredHolder<EntityType<?>, EntityType<YasuraEntity>> RINKA_RANK_B_YASURA =
            ENTITY_TYPES.register("rinka_rank_b_yasura", () ->
                    EntityType.Builder.of(YasuraEntity::new, MobCategory.MONSTER)
                            .sized(0.7F, 1.9F)
                            .build("kencraft:rinka_rank_b_yasura"));

    public static final DeferredHolder<EntityType<?>, EntityType<MasakiEntity>> MASAKI =
            ENTITY_TYPES.register("masaki", () ->
                    EntityType.Builder.of(MasakiEntity::new, MobCategory.CREATURE)
                            .sized(0.6F, 1.8F)
                            .build("kencraft:masaki"));

    public static final DeferredHolder<EntityType<?>, EntityType<RishinEntity>> RISHIN =
            ENTITY_TYPES.register("rishin", () ->
                    EntityType.Builder.of(RishinEntity::new, MobCategory.MONSTER)
                            .sized(0.6F, 1.8F)
                            .build("kencraft:rishin"));

    public static final DeferredHolder<EntityType<?>, EntityType<KenkiSenkoEntity>> KENKI_SENKO =
            ENTITY_TYPES.register("kenki_senko", () ->
                    EntityType.Builder.of(KenkiSenkoEntity::new, MobCategory.MONSTER)
                            .sized(0.6F, 1.8F)
                            .build("kencraft:kenki_senko"));

    public static final DeferredHolder<EntityType<?>, EntityType<MitsoEntity>> MITSO =
            ENTITY_TYPES.register("mitso", () ->
                    EntityType.Builder.of(MitsoEntity::new, MobCategory.MONSTER)
                            .sized(0.6F, 1.8F)
                            .build("kencraft:mitso"));

    public static final DeferredHolder<EntityType<?>, EntityType<AodaiEntity>> AODAI =
            ENTITY_TYPES.register("aodai", () ->
                    EntityType.Builder.of(AodaiEntity::new, MobCategory.CREATURE)
                            .sized(0.6F, 1.95F)
                            .build("kencraft:aodai"));

    public static final DeferredHolder<EntityType<?>, EntityType<ArfInvestigatorEntity>> ARF_INVESTIGATOR =
            ENTITY_TYPES.register("arf_investigator", () ->
                    EntityType.Builder.of(ArfInvestigatorEntity::new, MobCategory.CREATURE)
                            .sized(0.6F, 1.8F)
                            .build("kencraft:arf_investigator"));

    public static final DeferredHolder<EntityType<?>, EntityType<ArfGeneralEntity>> ARF_GENERAL =
            ENTITY_TYPES.register("arf_general", () ->
                    EntityType.Builder.of(ArfGeneralEntity::new, MobCategory.CREATURE)
                            .sized(0.6F, 1.8F)
                            .build("kencraft:arf_general"));

    public static final DeferredHolder<EntityType<?>, EntityType<AkioGinshoEntity>> AKIO_GINSHO =
            ENTITY_TYPES.register("akio_ginsho", () ->
                    EntityType.Builder.of(AkioGinshoEntity::new, MobCategory.CREATURE)
                            .sized(0.6F, 1.8F)
                            .build("kencraft:akio_ginsho"));

    public static final DeferredHolder<EntityType<?>, EntityType<OnokiEntity>> ONOKI =
            ENTITY_TYPES.register("onoki", () ->
                    EntityType.Builder.of(OnokiEntity::new, MobCategory.CREATURE)
                            .sized(0.6F, 1.8F)
                            .build("kencraft:onoki"));

    public static final DeferredHolder<EntityType<?>, EntityType<HomareEntity>> SHIN_HOMARE =
            ENTITY_TYPES.register("shin_homare", () ->
                    EntityType.Builder.of(HomareEntity::new, MobCategory.CREATURE)
                            .sized(0.6F, 1.8F)
                            .build("kencraft:shin_homare"));

    public static final DeferredHolder<EntityType<?>, EntityType<HomareEntity>> KAORI_HOMARE =
            ENTITY_TYPES.register("kaori_homare", () ->
                    EntityType.Builder.of(HomareEntity::new, MobCategory.CREATURE)
                            .sized(0.6F, 1.8F)
                            .build("kencraft:kaori_homare"));

    public static final DeferredHolder<EntityType<?>, EntityType<InteriorSpiritEntity>> INTERIOR_SPIRIT =
            ENTITY_TYPES.register("interior_spirit", () ->
                    EntityType.Builder.of(InteriorSpiritEntity::new, MobCategory.MISC)
                            .sized(0.6F, 1.8F)
                            .build("kencraft:interior_spirit"));

    public static final DeferredHolder<EntityType<?>, EntityType<ArtifactShopEntity>> ARTIFACT_SHOP =
            ENTITY_TYPES.register("artifact_shop", () ->
                    EntityType.Builder.of(ArtifactShopEntity::new, MobCategory.CREATURE)
                            .sized(0.6F, 1.8F)
                            .build("kencraft:artifact_shop"));

    private KenCraftEntities() {
    }
}
