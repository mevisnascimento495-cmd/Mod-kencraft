package br.mevis.kencraft.mixin;

import br.mevis.kencraft.client.JioPlayerAnimator;
import br.mevis.kencraft.client.KatanaCombatAnimations;
import br.mevis.kencraft.client.PlayerLocomotionAnimations;
import br.mevis.kencraft.client.UnarmedCombatAnimations;
import br.mevis.kencraft.data.JioAnimationData;
import br.mevis.kencraft.data.ModAttachments;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Applies KenCraft player keyframes and weapon-specific choreography after the vanilla pose. */
@Mixin(PlayerModel.class)
public abstract class PlayerModelMixin<T extends LivingEntity> {

    @Inject(method = "setupAnim", at = @At("TAIL"))
    private void kencraft$applyPlayerAnimations(T entity, float limbSwing, float limbSwingAmount,
                                                 float ageInTicks, float netHeadYaw, float headPitch,
                                                 CallbackInfo ci) {
        if (!(entity instanceof Player player) || !player.isAlive()) return;

        PlayerModel<?> model = (PlayerModel<?>) (Object) this;
        PlayerLocomotionAnimations.apply(model, player, limbSwing, limbSwingAmount, ageInTicks);

        JioAnimationData animation = player.getData(ModAttachments.JIO_ANIMATION);
        JioPlayerAnimator.apply(model, player, animation, player.level().getGameTime());

        UnarmedCombatAnimations.apply(model, player, ageInTicks);
        KatanaCombatAnimations.apply(model, player, ageInTicks);
    }
}
