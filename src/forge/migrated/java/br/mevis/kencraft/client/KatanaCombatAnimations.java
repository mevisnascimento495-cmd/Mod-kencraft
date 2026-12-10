package br.mevis.kencraft.client;

import br.mevis.kencraft.data.JioAnimationData;
import br.mevis.kencraft.data.ModAttachments;
import br.mevis.kencraft.item.KenCraftItems;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;

/**
 * Applies a Katana Comum-specific swing pose to the player model.
 * All damage, attack cooldowns and hit detection remain vanilla-controlled.
 */
public final class KatanaCombatAnimations {
    private KatanaCombatAnimations() {
    }

    public static void apply(PlayerModel<?> model, Player player, float ageInTicks) {
        if (model == null || player == null || !player.isAlive()
                || !player.getMainHandItem().is(KenCraftItems.KATANA_COMUM.get())
                || player.isUsingItem() || player.isPassenger()) {
            return;
        }

        long gameTime = player.level().getGameTime();
        JioAnimationData jio = player.getData(ModAttachments.JIO_ANIMATION);
        if (jio != null && jio.activeAt(gameTime)) {
            return;
        }

        if (player.getData(ModAttachments.KIKAN_ANIMATION).activeAt(gameTime)
                || player.getData(ModAttachments.KIKAKOGOU_STATE).active()) {
            return;
        }

        float partialTick = Math.max(0.0F, ageInTicks - player.tickCount);
        float swing = clamp(player.getAttackAnim(partialTick));
        if (swing <= 0.001F) {
            return;
        }

        float preparation = 1.0F - smoothStep(0.04F, 0.30F, swing);
        float cut = smoothStep(0.12F, 0.48F, swing)
                * (1.0F - smoothStep(0.68F, 1.0F, swing));
        float recovery = smoothStep(0.62F, 1.0F, swing);

        boolean rightHanded = player.getMainArm() == HumanoidArm.RIGHT;
        ModelPart weaponArm = rightHanded ? model.rightArm : model.leftArm;

        weaponArm.xRot += 0.25F * preparation - 0.90F * cut + 0.32F * recovery;
        weaponArm.yRot += (rightHanded ? -1.0F : 1.0F)
                * (0.10F * preparation + 0.22F * cut);
        weaponArm.zRot += (rightHanded ? -1.0F : 1.0F)
                * (0.06F * preparation - 0.14F * cut);

        model.body.yRot += (rightHanded ? -1.0F : 1.0F) * 0.13F * cut;
        model.body.xRot -= 0.05F * cut;
    }

    private static float smoothStep(float start, float end, float value) {
        float t = clamp((value - start) / (end - start));
        return t * t * (3.0F - 2.0F * t);
    }

    private static float clamp(float value) {
        return Math.max(0.0F, Math.min(1.0F, value));
    }
}
