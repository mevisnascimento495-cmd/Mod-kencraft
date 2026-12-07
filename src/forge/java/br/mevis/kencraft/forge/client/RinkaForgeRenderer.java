package br.mevis.kencraft.forge.client;

import br.mevis.kencraft.entity.RinkaEntity;
import net.minecraft.client.model.ZombieModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

/** Temporary vanilla humanoid renderer while the full custom NPC renderers are ported. */
public final class RinkaForgeRenderer extends MobRenderer<RinkaEntity, ZombieModel<RinkaEntity>> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath("kencraft", "textures/entity/rinka.png");

    public RinkaForgeRenderer(EntityRendererProvider.Context context) {
        super(context, new ZombieModel<>(context.bakeLayer(ModelLayers.ZOMBIE)), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(RinkaEntity entity) {
        return TEXTURE;
    }
}
