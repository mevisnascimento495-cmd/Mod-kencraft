package br.mevis.kencraft.client;

import br.mevis.kencraft.data.JioAnimationData;
import br.mevis.kencraft.data.ModAttachments;
import br.mevis.kencraft.item.KenCraftItems;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;

/**
 * Adds a Katana Comum swing pose after the vanilla player pose.
 * Combat calculations, attack cooldown and damage are left to Minecraft.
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
        if (jio != null && jio.activeAt(gameTime)) return;

        if (player.getData(ModAttachments.KIKAN_ANIMATION).activeAt(gameTime)
                || player.getData(ModAttachments.KIKAKOGOU_STATE).active()) {
            return;
        }

        float partialTick = Math.max(0.0F, ageInTicks - player.tickCount);
        float progress = clamp(player.getAttackAnim(partialTick));
        if (progress <= 0.001F) return;

        float windUp = 1.0F - smoothStep(0.04F, 0.30F, progress);
        float strike = smoothStep(0.12F, 0.46F, progress)
                * (1.0F - smoothStep(0.66F, 0.96F, progress));
        float recovery = smoothStep(0.62F, 1.0F, progress);

        boolean rightHanded = player.getMainArm() == HumanoidArm.RIGHT;
        ModelPart weaponArm = rightHanded ? model.rightArm : model.leftArm;

        weaponArm.xRot += 0.24F * windUp - 0.88F * strike + 0.30F * recovery;
        weaponArm.yRot += (rightHanded ? -1.0F : 1.0F)
                * (0.10F * windUp + 0.20F * strike);
        weaponArm.zRot += (rightHanded ? -1.0F : 1.0F)
                * (0.06F * windUp - 0.13F * strike);

        model.body.yRot += (rightHanded ? -1.0F : 1.0F) * 0.12F * strike;
        model.body.xRot -= 0.045F * strike;
    }

    private static float smoothStep(float start, float end, float value) {
        float t = clamp((value - start) / (end - start));
        return t * t * (3.0F - 2.0F * t);
    }

    private static float clamp(float value) {
        return Math.max(0.0F, Math.min(1.0F, value));
    }
}
