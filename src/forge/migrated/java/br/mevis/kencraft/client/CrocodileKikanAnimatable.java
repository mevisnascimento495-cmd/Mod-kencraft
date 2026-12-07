package br.mevis.kencraft.client;

import br.mevis.kencraft.data.ModAttachments;

import net.minecraft.client.player.AbstractClientPlayer;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

/** Per-player animation state for the GeckoLib crocodile Kikan overlay. */
public final class CrocodileKikanAnimatable implements GeoAnimatable {
    public static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.kikan_crocodile.idle");
    public static final RawAnimation WALK = RawAnimation.begin().thenLoop("animation.kikan_crocodile.walk");
    public static final RawAnimation RUN = RawAnimation.begin().thenLoop("animation.kikan_crocodile.run");
    public static final RawAnimation ATTACK_Z = RawAnimation.begin().thenPlay("animation.kikan_crocodile.attack_z");
    public static final RawAnimation ATTACK_C = RawAnimation.begin().thenPlay("animation.kikan_crocodile.attack_c");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private int tick;
    private double horizontalSpeed;
    private boolean attacking;
    private boolean heavyAttack;
    private long attackStartTick = Long.MIN_VALUE;
    private boolean restartAttack;

    public void update(AbstractClientPlayer player, double gameTime) {
        this.tick = player.tickCount;
        this.horizontalSpeed = player.getDeltaMovement().horizontalDistance();
        var attack = player.getData(ModAttachments.KIKAN_ANIMATION);
        this.attacking = attack.activeAt(gameTime);
        this.heavyAttack = attack.isHeavy();
        if (this.attacking && attack.startTick() != this.attackStartTick) {
            this.attackStartTick = attack.startTick();
            this.restartAttack = true;
        }
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "crocodile_motion", 3, state -> {
            if (attacking) {
                if (restartAttack) {
                    state.resetCurrentAnimation();
                    restartAttack = false;
                }
                return state.setAndContinue(heavyAttack ? ATTACK_C : ATTACK_Z);
            }
            if (horizontalSpeed < 0.015D) {
                return state.setAndContinue(IDLE);
            }
            if (horizontalSpeed > 0.19D) {
                return state.setAndContinue(RUN);
            }
            return state.setAndContinue(WALK);
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    public double getTick(Object object) {
        return tick;
    }
}