package br.mevis.kencraft.client;

import br.mevis.kencraft.data.KikanAnimationData;
import br.mevis.kencraft.data.ModAttachments;
import br.mevis.kencraft.data.PlayerData;
import br.mevis.kencraft.data.Race;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public final class KikanSpecialLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final ResourceLocation BUTTERFLY_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("kencraft", "textures/entity/kikan_special.png");
    private static final ResourceLocation LIZARD_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("kencraft", "textures/entity/kikan_lizard.png");
    private final KikanSpecialModel model;

    public KikanSpecialLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent,
                             EntityModelSet modelSet) {
        super(parent);
        this.model = new KikanSpecialModel(modelSet.bakeLayer(KikanSpecialRendererRegistration.SPECIAL_LAYER));
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight,
                       AbstractClientPlayer player, float limbSwing, float limbSwingAmount,
                       float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        PlayerData data = player.getData(ModAttachments.PLAYER_DATA);
        if (data.race() != Race.RINKA || data.kikanType() == null) return;

        boolean butterfly = "BUTTERFLY_TENTACLE".equalsIgnoreCase(data.kikanType());
        boolean lizard = "LIZARD_CROCODILE_TAIL".equalsIgnoreCase(data.kikanType());
        if (!butterfly && !lizard) return;

        boolean active = player.getData(ModAttachments.KIKAKOGOU_STATE).active();
        model.setType(data.kikanType());
        KikanAnimationData animation = player.getData(ModAttachments.KIKAN_ANIMATION);
        double animationTime = player.level().getGameTime() + partialTick;
        model.animate(ageInTicks, limbSwing, limbSwingAmount, active,
                player.isFallFlying() || player.getAbilities().flying,
                animation.key(), animation.progressAt(animationTime));

        poseStack.pushPose();
        if (lizard) {
            // Match the legacy KikanLayer anchor so the redesigned tail occupies the old tail's position.
            poseStack.translate(0.0D, 0.72D, 0.24D);
        } else {
            // Butterfly wings stay attached to the torso at the shoulder-blade position.
            getParentModel().body.translateAndRotate(poseStack);
            poseStack.translate(0.0D, 0.0D, 0.24D);
        }
        ResourceLocation texture = lizard ? LIZARD_TEXTURE : BUTTERFLY_TEXTURE;
        model.renderToBuffer(poseStack,
                bufferSource.getBuffer(RenderType.entityCutoutNoCull(texture)),
                packedLight, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
        poseStack.popPose();
    }
}
