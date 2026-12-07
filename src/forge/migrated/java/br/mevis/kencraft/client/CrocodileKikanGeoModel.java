package br.mevis.kencraft.client;

import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public final class CrocodileKikanGeoModel extends GeoModel<CrocodileKikanAnimatable> {
    private static final ResourceLocation MODEL = ResourceLocation.fromNamespaceAndPath("kencraft", "geo/kikan_crocodile.geo.json");
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("kencraft", "textures/entity/kikan_crocodile.png");
    private static final ResourceLocation ANIMATIONS = ResourceLocation.fromNamespaceAndPath("kencraft", "animations/kikan_crocodile.animation.json");

    @Override
    public ResourceLocation getModelResource(CrocodileKikanAnimatable animatable) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(CrocodileKikanAnimatable animatable) {
        return TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(CrocodileKikanAnimatable animatable) {
        return ANIMATIONS;
    }
}