package br.mevis.kencraft.client;

import br.mevis.kencraft.KenCraft;
import dev.kosmx.playerAnim.api.layered.IAnimation;
import dev.kosmx.playerAnim.api.layered.KeyframeAnimationPlayer;
import dev.kosmx.playerAnim.api.layered.ModifierLayer;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationAccess;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationFactory;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationRegistry;
import dev.kosmx.playerAnim.core.data.KeyframeAnimation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/**
 * Client-side bridge between KenCraft and Player Animator.
 *
 * Player Animator layers are created for every client player. Other KenCraft
 * systems can then play or stop a resource from
 * assets/kencraft/player_animations/<name>.json without touching PlayerModel.
 *
 * GeckoLib remains responsible for animated entities, NPCs, Geo models and
 * Kikan/technique models.
 */
@Mod.EventBusSubscriber(
        modid = KenCraft.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.MOD,
        value = Dist.CLIENT
)
public final class PlayerAnimatorIntegration {
    private static final ResourceLocation LAYER_ID =
            ResourceLocation.fromNamespaceAndPath(KenCraft.MOD_ID, "player_animator_layer");

    private PlayerAnimatorIntegration() {}

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> PlayerAnimationFactory.ANIMATION_DATA_FACTORY.registerFactory(
                LAYER_ID,
                42,
                player -> new ModifierLayer<IAnimation>()
        ));
    }

    /**
     * Plays a Player Animator resource on a client-side player.
     *
     * @param player the local or remote client player
     * @param animationId resource id, for example kencraft:greeting
     * @return true when the animation was found and started
     */
    public static boolean play(AbstractClientPlayer player, ResourceLocation animationId) {
        if (player == null || animationId == null) return false;

        ModifierLayer<IAnimation> layer = getLayer(player);
        if (layer == null) return false;

        try {
            var animation = PlayerAnimationRegistry.getAnimation(animationId);
            if (!(animation instanceof KeyframeAnimation keyframeAnimation)) return false;
            layer.setAnimation(new KeyframeAnimationPlayer(keyframeAnimation));
            return true;
        } catch (RuntimeException ignored) {
            // Missing or malformed optional animation resources should not crash the client.
            return false;
        }
    }

    /** Plays a KenCraft animation on the local player. */
    public static boolean playLocal(String animationName) {
        if (animationName == null || animationName.isBlank()) return false;

        Minecraft minecraft = Minecraft.getInstance();
        if (!(minecraft.player instanceof AbstractClientPlayer player)) return false;

        ResourceLocation animationId = ResourceLocation.fromNamespaceAndPath(
                KenCraft.MOD_ID, animationName.trim().toLowerCase(java.util.Locale.ROOT));
        return play(player, animationId);
    }

    /** Clears the current Player Animator layer for the supplied client player. */
    public static boolean stop(AbstractClientPlayer player) {
        if (player == null) return false;

        ModifierLayer<IAnimation> layer = getLayer(player);
        if (layer == null) return false;

        layer.setAnimation(null);
        return true;
    }

    @SuppressWarnings("unchecked")
    private static ModifierLayer<IAnimation> getLayer(AbstractClientPlayer player) {
        Object animation = PlayerAnimationAccess.getPlayerAssociatedData(player).get(LAYER_ID);
        if (animation instanceof ModifierLayer<?> layer) {
            return (ModifierLayer<IAnimation>) layer;
        }
        return null;
    }
}
