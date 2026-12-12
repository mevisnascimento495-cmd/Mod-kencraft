package br.mevis.kencraft.client;

import br.mevis.kencraft.data.JioAnimationData;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.world.entity.player.Player;

/** Keyframe-style evaluator for the server-replicated human Jio animations. */
public final class JioPlayerAnimator {
    private JioPlayerAnimator() {}

    public static void apply(HumanoidModel<?> model, Player player, JioAnimationData state, long gameTime) {
        if (model == null || player == null || state == null || !state.activeAt(gameTime)) return;
        float p = state.progressAt(gameTime);
        float hit = state.impactEnvelopeAt(gameTime);
        int ability = Math.max(0, Math.min(2, state.ability()));
        String technique = state.technique();

        if ("Seishin dan".equalsIgnoreCase(technique)) applySeishin(model, ability, p, hit);
        else if ("Hakai satsu Totetsu: Seimei kui".equalsIgnoreCase(technique)) applyHakai(model, ability, p, hit);
        else if ("Kata kyoka".equalsIgnoreCase(technique)) applyKata(model, ability, p, hit);
        else if ("The Paradise".equalsIgnoreCase(technique)) applyParadise(model, ability, p, hit);
        else if ("The King of Lies".equalsIgnoreCase(technique)) applyKingOfLies(model, ability, p, hit);
    }

    private static void applySeishin(PlayerModel<?> m, int a, float p, float hit) {
        switch (a) {
            case 0 -> {
                // Single Jio shot: draw the elbow back, extend the palm, then absorb recoil.
                float chamber = 1.0F - easeIn(segment(p, 0.00F, 0.24F));
                float extension = easeOut(segment(p, 0.22F, 0.56F));
                float recoil = easeOut(segment(p, 0.62F, 1.00F));
                m.rightArm.xRot += 0.48F * chamber - 1.88F * extension + 0.46F * recoil;
                m.rightArm.yRot += -0.22F * chamber - 0.10F * extension;
                m.rightArm.zRot += 0.12F * extension;
                m.leftArm.xRot += -0.18F * extension;
                m.body.xRot += -0.08F * extension + 0.04F * recoil;
                m.body.yRot += 0.16F * extension + 0.06F * hit;
                m.rightLeg.xRot += -0.10F * extension;
            }
            case 1 -> {
                // Sustained Jio machine-gun: both palms stay forward while alternating bursts travel through the shoulders.
                float raise = easeOut(segment(p, 0.00F, 0.18F));
                float hold = 1.0F - easeIn(segment(p, 0.92F, 1.00F));
                float pulse = (float)Math.sin(p * Math.PI * 18.0F) * 0.13F * raise * hold;
                float roll = (float)Math.sin(p * Math.PI * 9.0F) * 0.07F * raise * hold;
                m.rightArm.xRot += -1.46F * raise - pulse;
                m.leftArm.xRot += -1.46F * raise + pulse;
                m.rightArm.yRot += -0.20F * raise - roll;
                m.leftArm.yRot += 0.20F * raise + roll;
                m.rightArm.zRot += 0.14F * raise;
                m.leftArm.zRot -= 0.14F * raise;
                m.body.yRot += 0.09F * pulse + 0.04F * hit;
                m.body.xRot += -0.04F * raise;
            }
            case 2 -> {
                // Defensive spiritual shell: widen the stance, bring the forearms in, and hold a steady guard.
                float brace = easeOut(segment(p, 0.00F, 0.24F));
                float breathe = (float)Math.sin(p * Math.PI * 2.0F);
                m.rightArm.xRot += -0.58F * brace;
                m.leftArm.xRot += -0.58F * brace;
                m.rightArm.zRot += 0.34F * brace + 0.025F * breathe;
                m.leftArm.zRot -= 0.34F * brace + 0.025F * breathe;
                m.rightLeg.xRot += 0.12F * brace;
                m.leftLeg.xRot += 0.12F * brace;
                m.body.xRot += -0.06F * brace;
                m.body.yRot += 0.025F * breathe;
            }
            default -> { }
        }
    }

    private static void applyHakai(PlayerModel<?> m, int a, float p, float hit) {
        switch (a) {
            case 0 -> {
                // Explosive palm strike: load the shoulder, step into the blow, then recoil from impact.
                float load = 1.0F - easeIn(segment(p, 0.00F, 0.28F));
                float drive = easeInOut(segment(p, 0.24F, 0.58F));
                float recoil = easeOut(segment(p, 0.66F, 1.00F));
                m.rightArm.xRot += 0.92F * load - 2.08F * drive + 0.66F * recoil;
                m.rightArm.yRot += -0.22F * load + 0.05F * hit;
                m.rightArm.zRot += 0.10F * drive;
                m.leftArm.xRot += -0.24F * drive;
                m.body.yRot += -0.22F * load + 0.30F * hit;
                m.body.xRot += -0.14F * drive + 0.07F * recoil;
                m.rightLeg.xRot += -0.20F * drive;
                m.leftLeg.xRot += 0.12F * drive;
            }
            case 1 -> {
                // Rapid alternating barrage: shoulders and torso rotate with each punch, then settle.
                float envelope = easeOut(segment(p, 0.00F, 0.08F)) * (1.0F - easeIn(segment(p, 0.94F, 1.00F)));
                float combo = (float)Math.sin(p * Math.PI * 16.0F) * envelope;
                float side = (float)Math.sin(p * Math.PI * 8.0F);
                m.rightArm.xRot += -0.82F - 1.08F * combo;
                m.leftArm.xRot += -0.82F + 1.08F * combo;
                m.rightArm.yRot += -0.24F * Math.max(0.0F, combo);
                m.leftArm.yRot += 0.24F * Math.max(0.0F, -combo);
                m.rightArm.zRot += 0.12F * combo;
                m.leftArm.zRot -= 0.12F * combo;
                m.body.yRot += 0.19F * side + 0.06F * hit;
                m.body.xRot += -0.05F * Math.abs(combo);
                m.rightLeg.xRot += 0.06F * side;
                m.leftLeg.xRot -= 0.06F * side;
            }
            case 2 -> {
                // Final blow: deep chamber, committed cross, and a full-body follow-through.
                float load = 1.0F - easeIn(segment(p, 0.00F, 0.32F));
                float drive = easeInOut(segment(p, 0.24F, 0.66F));
                float recoil = easeOut(segment(p, 0.78F, 1.00F));
                m.rightArm.xRot += 1.02F * load - 2.20F * drive + 0.62F * recoil;
                m.rightArm.yRot += -0.16F * load;
                m.leftArm.xRot += -0.30F * drive;
                m.body.xRot += -0.16F * drive + 0.05F * recoil;
                m.body.yRot += 0.30F * hit;
                m.rightLeg.xRot += -0.24F * drive;
                m.leftLeg.xRot += 0.16F * drive;
            }
            default -> { }
        }
    }

    public static void applyKata(HumanoidModel<?> m, int a, float p, float hit) {
        switch (a) {
            case 0 -> {
                // Gather spiritual power into a guarded stance before the reinforcement takes hold.
                float brace = easeOut(segment(p, 0.00F, 0.24F));
                float settle = 1.0F - easeIn(segment(p, 0.82F, 1.00F));
                float pose = brace * settle;
                float pulse = (float)Math.sin(p * Math.PI * 4.0F) * 0.035F * pose;
                m.rightArm.xRot += -0.62F * pose - pulse;
                m.leftArm.xRot += -0.62F * pose + pulse;
                m.rightArm.zRot += 0.22F * pose;
                m.leftArm.zRot -= 0.22F * pose;
                m.rightLeg.xRot += -0.12F * pose;
                m.leftLeg.xRot += -0.12F * pose;
                m.body.xRot += -0.07F * pose;
                m.body.yRot += 0.035F * hit;
            }
            case 1 -> {
                // Reach -> close both hands -> hold. The hold remains stable until recovery.
                float reach = easeOut(segment(p, 0.00F, 0.32F));
                float hold = p >= 0.32F && p < 0.78F ? 1.0F : reach;
                float release = easeOut(segment(p, 0.78F, 1.00F));
                float pose = hold * (1.0F - release);
                m.rightArm.xRot += -1.54F * pose;
                m.leftArm.xRot += -1.54F * pose;
                m.rightArm.yRot += -0.24F * pose;
                m.leftArm.yRot += 0.24F * pose;
                m.body.yRot += 0.16F * hit;
            }
            case 2 -> {
                // Three-beat close combat: alternating punches, a turning kick, then a planted recovery.
                float envelope = easeOut(segment(p, 0.00F, 0.08F)) * (1.0F - easeIn(segment(p, 0.88F, 1.00F)));
                float punches = (float)Math.sin(p * Math.PI * 8.0F);
                float kick = easeInOut(segment(p, 0.42F, 0.72F));
                float returnLeg = easeOut(segment(p, 0.76F, 1.00F));
                m.rightArm.xRot += -0.70F - 1.04F * punches * envelope;
                m.leftArm.xRot += -0.70F + 1.04F * punches * envelope;
                m.rightArm.yRot += -0.18F * Math.max(0.0F, punches) * envelope;
                m.leftArm.yRot += 0.18F * Math.max(0.0F, -punches) * envelope;
                m.rightLeg.xRot += 0.18F * envelope + 0.92F * kick - 0.18F * returnLeg;
                m.leftLeg.xRot += -0.12F * envelope - 0.16F * kick;
                m.body.yRot += 0.18F * punches * envelope + 0.22F * kick + 0.05F * hit;
                m.body.xRot += -0.06F * kick - 0.035F * Math.abs(punches) * envelope;
            }
            default -> { }
        }
    }

    private static void applyParadise(PlayerModel<?> m, int a, float p, float hit) {
        switch (a) {
            case 0 -> {
                float open = easeOut(segment(p, 0.00F, 0.25F));
                float release = easeIn(segment(p, 0.84F, 1.00F));
                float pose = open * (1.0F - release);
                m.rightArm.xRot += -0.52F * pose;
                m.leftArm.xRot += -0.52F * pose;
                m.rightArm.zRot += 0.72F * pose;
                m.leftArm.zRot -= 0.72F * pose;
                m.rightArm.yRot += -0.18F * pose;
                m.leftArm.yRot += 0.18F * pose;
                m.body.xRot += -0.06F * pose;
                m.body.yRot += 0.045F * hit;
            }
            case 1 -> {
                float reach = easeInOut(segment(p, 0.04F, 0.34F));
                float release = easeIn(segment(p, 0.78F, 1.00F));
                float pose = reach * (1.0F - release);
                m.rightArm.xRot += -1.22F * pose;
                m.leftArm.xRot += -1.22F * pose;
                m.rightArm.yRot += -0.18F * pose;
                m.leftArm.yRot += 0.18F * pose;
                m.rightArm.zRot += 0.23F * pose;
                m.leftArm.zRot -= 0.23F * pose;
                m.body.xRot += -0.10F * pose;
                m.body.yRot += 0.055F * hit;
            }
            case 2 -> {
                float lift = easeOut(segment(p, 0.00F, 0.18F));
                float lower = easeIn(segment(p, 0.92F, 1.00F));
                float pose = lift * (1.0F - lower);
                float pulse = (float)Math.sin(p * Math.PI * 10.0F) * 0.035F * pose;
                m.rightArm.xRot += -1.58F * pose - pulse;
                m.leftArm.xRot += -1.58F * pose + pulse;
                m.rightArm.zRot += 0.34F * pose;
                m.leftArm.zRot -= 0.34F * pose;
                m.body.xRot += -0.08F * pose;
                m.head.xRot += -0.08F * pose;
                m.body.yRot += 0.035F * hit;
            }
            default -> { }
        }
    }

    private static void applyKingOfLies(PlayerModel<?> m, int a, float p, float hit) {
        switch (a) {
            case 0 -> {
                float settle = easeOut(segment(p, 0.00F, 0.20F));
                float release = easeIn(segment(p, 0.88F, 1.00F));
                float pose = settle * (1.0F - release);
                m.rightArm.xRot += -1.02F * pose;
                m.leftArm.xRot += -1.02F * pose;
                m.rightArm.yRot += -0.34F * pose;
                m.leftArm.yRot += 0.34F * pose;
                m.rightArm.zRot += 0.62F * pose;
                m.leftArm.zRot -= 0.62F * pose;
                m.body.xRot += -0.04F * pose;
                m.body.yRot += 0.035F * hit;
            }
            case 1 -> {
                float point = easeOut(segment(p, 0.00F, 0.34F));
                float recoil = easeOut(segment(p, 0.58F, 1.00F));
                m.rightArm.xRot += -1.52F * point + 0.42F * recoil;
                m.rightArm.yRot += -0.16F * point;
                m.rightArm.zRot += 0.06F * point;
                m.leftArm.xRot += -0.18F * point;
                m.body.yRot += 0.18F * hit;
                m.body.xRot += -0.08F * point + 0.05F * recoil;
            }
            case 2 -> {
                float raise = easeOut(segment(p, 0.00F, 0.30F));
                float execute = easeInOut(segment(p, 0.34F, 0.60F));
                float recover = easeOut(segment(p, 0.78F, 1.00F));
                m.rightArm.xRot += -1.62F * raise + 0.72F * execute + 0.22F * recover;
                m.rightArm.yRot += -0.12F * execute;
                m.rightArm.zRot += 0.08F * raise;
                m.leftArm.xRot += -0.28F * raise;
                m.body.xRot += -0.10F * execute + 0.04F * recover;
                m.body.yRot += 0.16F * hit;
            }
            default -> { }
        }
    }

    private static float segment(float value, float start, float end) {
        if (value <= start) return 0.0F;
        if (value >= end) return 1.0F;
        return (value - start) / (end - start);
    }

    private static float clamp(float value) { return Math.max(0.0F, Math.min(1.0F, value)); }
    private static float easeIn(float x) { x = clamp(x); return x * x; }
    private static float easeOut(float x) { x = clamp(x); float y = 1.0F - x; return 1.0F - y * y; }
    private static float easeInOut(float x) {
        x = clamp(x);
        return x < 0.5F ? 2.0F * x * x : 1.0F - (float)Math.pow(-2.0F * x + 2.0F, 2.0F) / 2.0F;
    }
}
