package br.mevis.kencraft.client;

import br.mevis.kencraft.entity.MasakiEntity;
import net.minecraft.client.model.geom.ModelPart;

/** Humanoid NPC model with the existing three-step Kata Kyoka animation. */
public final class MasakiHumanoidModel extends NaturalHumanoidModel<MasakiEntity> {
    public MasakiHumanoidModel(ModelPart root) {
        super(root);
    }

    @Override
    public void setupAnim(MasakiEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        if (!entity.isKataAnimationActive()) return;

        float partialTick = ageInTicks - entity.tickCount;
        float progress = entity.getKataAnimationProgress(partialTick);
        float impact = progress < 0.5F ? progress * 2.0F : (1.0F - progress) * 2.0F;
        JioPlayerAnimator.applyKata(this, entity.getKataAbility(), progress, impact);
    }
}
