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
        boolean crocodile = "CROCODILE_TAIL".equalsIgnoreCase(type);

        if (crocodile) {
            CrocodileKikanAnimatable animatable = crocodileAnimatables.computeIfAbsent(
                    player, ignored -> new CrocodileKikanAnimatable());
            animatable.update(player, player.level().getGameTime() + partialTick);
            poseStack.pushPose();

            // Attach the Geo tail to the player's torso; GeckoLib applies its local offset.
            getParentModel().body.translateAndRotate(poseStack);

            CROCODILE_RENDERER.render(poseStack, animatable, bufferSource, null, null, packedLight, partialTick);
            poseStack.popPose();
            return;
        }

        // The dedicated special layer renders the redesigned lizard tail.
        // Skip the legacy KikanModel here to prevent both tail models appearing together.
        if ("LIZARD_CROCODILE_TAIL".equalsIgnoreCase(type)) {
            return;
        }

        var kikakogou = player.getData(ModAttachments.KIKAKOGOU_STATE);
        model.setKikakogouActive(kikakogou.active());
        model.setType(type);
        var animation = player.getData(ModAttachments.KIKAN_ANIMATION);
        double animationTime = player.level().getGameTime() + partialTick;
        model.animate(animation.progressAt(animationTime), animation.isHeavy(), animation.key(), ageInTicks, limbSwingAmount);

        poseStack.pushPose();
        poseStack.translate(0.0D, 0.72D, 0.24D);
        model.renderToBuffer(poseStack, bufferSource.getBuffer(net.minecraft.client.renderer.RenderType.entityCutoutNoCull(
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("kencraft", "textures/entity/kikan_rework.png"))),
                packedLight, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
        poseStack.popPose();
    }
}
