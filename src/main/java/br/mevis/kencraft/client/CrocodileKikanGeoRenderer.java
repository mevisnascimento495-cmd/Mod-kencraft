package br.mevis.kencraft.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoObjectRenderer;

public final class CrocodileKikanGeoRenderer extends GeoObjectRenderer<CrocodileKikanAnimatable> {
    public CrocodileKikanGeoRenderer() {
        super(new CrocodileKikanGeoModel());
    }

    @Override
    public void preRender(PoseStack poseStack, CrocodileKikanAnimatable animatable, BakedGeoModel model,
                          @Nullable MultiBufferSource bufferSource,
                          @Nullable com.mojang.blaze3d.vertex.VertexConsumer buffer,
                          boolean isReRender, float partialTick, int packedLight,
                          int packedOverlay, int colour) {
        // Match the existing player-mounted Kikan anchor, without GeoObjectRenderer's block-center offset.
        poseStack.translate(0.0D, 0.72D, 0.10D);
        poseStack.scale(0.42F, 0.42F, 0.42F);
    }

    @Override
    public RenderType getRenderType(CrocodileKikanAnimatable animatable, ResourceLocation texture,
                                    @Nullable MultiBufferSource bufferSource, float partialTick) {
        return RenderType.entityCutoutNoCull(texture);
    }

    @Override
    public long getInstanceId(CrocodileKikanAnimatable animatable) {
        return System.identityHashCode(animatable);
    }
}