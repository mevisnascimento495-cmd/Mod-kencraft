package br.mevis.kencraft.forge.client;

import br.mevis.kencraft.forge.KenCraftForge;
import br.mevis.kencraft.forge.entity.InteriorSpiritEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/** Uses the original training-dimension texture variants for the Inner Spirit. */
public final class ForgeInteriorSpiritRenderer
        extends MobRenderer<InteriorSpiritEntity, HumanoidModel<InteriorSpiritEntity>> {
    private static final ResourceLocation PARADISE_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(KenCraftForge.MOD_ID,
                    "textures/entity/interior_spirit_paradise.png");
    private static final ResourceLocation KING_OF_LIES_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(KenCraftForge.MOD_ID,
                    "textures/entity/interior_spirit_king_of_lies.png");

    public ForgeInteriorSpiritRenderer(EntityRendererProvider.Context context) {
        super(context,
                new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER)),
                0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(InteriorSpiritEntity entity) {
        return "king_of_lies_training".equals(entity.level().dimension().location().getPath())
                ? KING_OF_LIES_TEXTURE
                : PARADISE_TEXTURE;
    }
}
