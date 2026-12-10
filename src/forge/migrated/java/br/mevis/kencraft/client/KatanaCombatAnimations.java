package br.mevis.kencraft.client;

import br.mevis.kencraft.data.JioAnimationData;
import br.mevis.kencraft.data.ModAttachments;
import br.mevis.kencraft.item.KenCraftItems;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;

/**
 * Katana-only full-body swing pose. This changes presentation only:
 * vanilla item use, hit detection, damage and attack cooldown remain untouched.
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

        // A compact wind-up, diagonal cut and controlled recovery.
        float windUp = 1.0F - smoothStep(0.05F, 0.34F, progress);
        float cut = smoothStep(0.12F, 0.48F, progress)
                * (1.0F - smoothStep(0.68F, 1.0F, progress));
        float recovery = smoothStep(0.62F, 1.0F, progress);

        boolean right = player.getMainArm() == HumanoidArm.RIGHT;
        var weaponArm = right ? model.rightArm : model.leftArm;
        var supportArm = right ? model.leftArm : model.rightArm;

        weaponArm.xRot += 0.28F * windUp - 0.92F * cut + 0.34F * recovery;
        weaponArm.yRot += (right ? -1.0F : 1.0F) * (0.12F * windUp + 0.24F * cut);
        weaponArm.zRot += (right ? -1.0F : 1.0F) * (0.08F * windUp - 0.16F * cut);

        supportArm.xRot -= 0.18F * cut;
        supportArm.zRot += (right ? 1.0F : -1.0F) * 0.10F * cut;

        model.body.yRot += (right ? -1.0F : 1.0F) * 0.14F * cut;
        model.body.xRot -= 0.055F * cut;
    }

    private static float smoothStep(float edge0, float edge1, float value) {
        float t = clamp((value - edge0) / (edge1 - edge0));
        return t * t * (3.0F - 2.0F * t);
    }

    private static float clamp(float value) {
        return Math.max(0.0F, Math.min(1.0F, value));
    }
}
