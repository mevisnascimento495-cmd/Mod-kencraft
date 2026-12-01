package br.mevis.kencraft.client;

import br.mevis.kencraft.data.ModAttachments;
import br.mevis.kencraft.data.PlayerData;
import br.mevis.kencraft.data.Race;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import java.util.Map;
import java.util.WeakHashMap;

public final class KikanLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final CrocodileKikanGeoRenderer CROCODILE_RENDERER = new CrocodileKikanGeoRenderer();
    private final Map<AbstractClientPlayer, CrocodileKikanAnimatable> crocodileAnimatables = new WeakHashMap<>();
    private final KikanModel model;

    public KikanLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent, EntityModelSet modelSet) {
        super(parent);
        this.model = new KikanModel(modelSet.bakeLayer(KenCraftEntityRenderers.KIKAN_LAYER));
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight,
                       AbstractClientPlayer player, float limbSwing, float limbSwingAmount,
                       float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        PlayerData data = player.getData(ModAttachments.PLAYER_DATA);
        if (data.race() != Race.RINKA || data.kikanType() == null || data.kikanType().isBlank()) {
            return;
        }

        String type = data.kikanType();
        boolean crocodile = "CROCODILE_TAIL".equalsIgnoreCase(type)
                || "LIZARD_CROCODILE_TAIL".equalsIgnoreCase(type);

        if (crocodile) {
            CrocodileKikanAnimatable animatable = crocodileAnimatables.computeIfAbsent(
                    player, ignored -> new CrocodileKikanAnimatable());
            animatable.update(player, player.level().getGameTime() + partialTick);
            poseStack.pushPose();

            // Anchor the Geo tail to the player's actual torso pivot/rotation instead of
            // the entity feet-origin. The legacy KikanModel placed its first tail segment
            // 1.5 model units behind the torso pivot.
            getParentModel().body.translateAndRotate(poseStack);

            // Crocodile Geo coordinates put the first tail pivot at model Y=10, Z=2.
            // The Geo renderer also applies its existing (0.72, 0.24) world offset.
            // Cancel those two offsets here, then retain the legacy 1.5/16-block rear
            // attachment distance. This converts model-space pixels to world units once.
            poseStack.translate(0.0D, -(0.72D + 10.0D / 16.0D),
                    (1.5D / 16.0D) - (0.24D + 2.0D / 16.0D));

            CROCODILE_RENDERER.render(poseStack, animatable, bufferSource, null, null, packedLight, partialTick);
            poseStack.popPose();
            return;
        }

        var kikakogou = player.getData(ModAttachments.KIKAKOGOU_STATE);
        model.setKikakogouActive(kikakogou.active());
        model.setType(type);
        var animation = player.getData(ModAttachments.KIKAN_ANIMATION);
        double animationTime = player.level().getGameTime() + partialTick;
        model.animate(animation.progressAt(animationTime), animation.isHeavy(), animation.key());

        poseStack.pushPose();
        poseStack.translate(0.0D, 0.72D, 0.24D);
        model.renderToBuffer(poseStack, bufferSource.getBuffer(net.minecraft.client.renderer.RenderType.entityCutoutNoCull(
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("kencraft", "textures/entity/kikan.png"))),
                packedLight, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
        poseStack.popPose();
    }
}