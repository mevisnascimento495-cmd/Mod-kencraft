package br.mevis.kencraft.forge;

import br.mevis.kencraft.entity.RinkaEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/** Forge-native entity registry. This is the first migrated NPC slice. */
public final class ForgeEntities {
    public static final String MOD_ID = "kencraft";
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, MOD_ID);

    public static final RegistryObject<EntityType<RinkaEntity>> RINKA =
            ENTITY_TYPES.register("rinka", () ->
                    EntityType.Builder.of(RinkaEntity::new, MobCategory.MONSTER)
                            .sized(0.6F, 1.8F)
                            .build("kencraft:rinka"));

    private ForgeEntities() {}
}
