package br.mevis.kencraft.client;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * Reads KenCraft's existing GeckoLib/Bedrock-style clips and applies their
 * keyframes to the vanilla player model. GeckoLib remains the engine for
 * animated Geo models, Kikan parts and 3D technique effects.
 */
public final class PlayerKeyframeAnimations {
    private static final ResourceLocation LOCOMOTION =
            ResourceLocation.fromNamespaceAndPath("kencraft", "player_animations/locomotion.json");
    private static final ResourceLocation UNARMED =
            ResourceLocation.fromNamespaceAndPath("kencraft", "player_animations/unarmed_attacks.json");

    private static final Map<String, Clip> CLIPS = new HashMap<>();
    private static boolean loaded;

    private PlayerKeyframeAnimations() {}

    public static boolean applyLoop(PlayerModel<?> model, String clipName, float phaseRadians, float strength) {
        return applyLoop(model, clipName, phaseRadians, strength, true);
    }

    /**
     * Applies locomotion clips as a pose for the moving limbs instead of adding
     * them on top of the vanilla gait. The old additive approach caused the
     * vanilla and custom leg/arm swings to partially cancel each other.
     */
    public static boolean applyLoop(PlayerModel<?> model, String clipName, float phaseRadians,
                                    float strength, boolean animateArms) {
        Clip clip = getClip(clipName);
        if (clip == null || clip.durationSeconds() <= 0.0F) return false;

        double cycles = phaseRadians / (Math.PI * 2.0D);
        double fraction = cycles - Math.floor(cycles);
        float time = (float)(fraction * clip.durationSeconds());
        float limbScale = clipName.toLowerCase(Locale.ROOT).contains("run") ? 1.22F : 1.35F;
        applyLocomotionClip(model, clip, time, strength, animateArms, limbScale);
        return true;
    }

    private static void applyLocomotionClip(PlayerModel<?> model, Clip clip, float time,
                                             float strength, boolean animateArms, float limbScale) {
        float weight = Math.max(0.0F, Math.min(1.0F, strength));
        if (weight <= 0.0F) return;

        for (Map.Entry<String, BoneTrack> entry : clip.tracks().entrySet()) {
            String bone = entry.getKey().toLowerCase(Locale.ROOT).replace("_", "");
            boolean armBone = "rightarm".equals(bone) || "leftarm".equals(bone);
            boolean legBone = "rightleg".equals(bone) || "leftleg".equals(bone);
            if (armBone && !animateArms) continue;

            ModelPart part = findPart(model, entry.getKey());
            if (part == null) continue;

            boolean bodyBone = "body".equals(bone) || "torso".equals(bone);
            BoneTrack track = entry.getValue();

            if (!track.rotations().isEmpty()) {
                Keyframe value = sample(track.rotations(), time);
                if (armBone || legBone) {
                    // These tracks describe the intended limb pose in degrees.
                    // Blend toward that pose rather than adding it to the opposing
                    // vanilla swing, which made the two animations cancel.
                    part.xRot = lerp(part.xRot, (float)Math.toRadians(value.x() * limbScale), weight);
                    part.yRot = lerp(part.yRot, (float)Math.toRadians(value.y()), weight);
                    part.zRot = lerp(part.zRot, (float)Math.toRadians(value.z()), weight);
                } else {
                    // Keep head look direction and upper-body motion layered over vanilla.
                    float x = bodyBone ? -value.x() : value.x();
                    float y = bodyBone ? -value.y() : value.y();
                    part.xRot += (float)Math.toRadians(x) * weight;
                    part.yRot += (float)Math.toRadians(y) * weight;
                    part.zRot += (float)Math.toRadians(value.z()) * weight;
                }
            }

            if (!track.positions().isEmpty()) {
                Keyframe value = sample(track.positions(), time);
                float x = bodyBone ? -value.x() / 16.0F : value.x();
                part.x += x * weight;
                part.y -= value.y() * weight;
                part.z += value.z() * weight;
            }
        }
    }

    public static boolean apply(PlayerModel<?> model, String clipName, float elapsedSeconds, float strength) {
        Clip clip = getClip(clipName);
        if (clip == null) return false;

        float time = Math.max(0.0F, elapsedSeconds);
        if (clip.loop()) time %= clip.durationSeconds();
        else time = Math.min(time, clip.durationSeconds());

        applyClip(model, clip, time, strength);
        return true;
    }

    public static int durationTicks(String clipName, int fallbackTicks) {
        Clip clip = getClip(clipName);
        return clip == null ? fallbackTicks : Math.max(1, (int)Math.ceil(clip.durationSeconds() * 20.0F));
    }

    private static synchronized Clip getClip(String name) {
        ensureLoaded();
        return CLIPS.get(name.toLowerCase(Locale.ROOT));
    }

    private static void ensureLoaded() {
        if (loaded) return;
        reload(Minecraft.getInstance().getResourceManager());
    }

    /** Rebuilds the clip cache whenever Minecraft reloads resource packs. */
    public static synchronized void reload(ResourceManager manager) {
        CLIPS.clear();
        loadFile(manager, LOCOMOTION);
        loadFile(manager, UNARMED);
        loaded = true;
    }

    private static void loadFile(ResourceManager manager, ResourceLocation location) {
        Optional<Resource> resource = manager.getResource(location);
        if (resource.isEmpty()) return;

        try (InputStreamReader reader = new InputStreamReader(resource.get().open(), StandardCharsets.UTF_8)) {
            JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
            JsonObject animations = root.getAsJsonObject("animations");
            if (animations == null) return;

            for (Map.Entry<String, JsonElement> entry : animations.entrySet()) {
                if (!entry.getValue().isJsonObject()) continue;
                Clip clip = parseClip(entry.getValue().getAsJsonObject());
                if (clip != null) CLIPS.put(entry.getKey().toLowerCase(Locale.ROOT), clip);
            }
        } catch (Exception ignored) {
            // An optional animation file must never prevent the client from loading.
        }
    }

    private static Clip parseClip(JsonObject node) {
        float duration = node.has("animation_length") ? node.get("animation_length").getAsFloat() : 0.0F;
        if (duration <= 0.0F || !node.has("bones") || !node.get("bones").isJsonObject()) return null;

        boolean loop = false;
        if (node.has("loop")) {
            JsonElement loopValue = node.get("loop");
            if (loopValue.isJsonPrimitive() && loopValue.getAsJsonPrimitive().isBoolean()) {
                loop = loopValue.getAsBoolean();
            } else if (loopValue.isJsonPrimitive()) {
                loop = "hold_on_last_frame".equalsIgnoreCase(loopValue.getAsString());
            }
        }

        Map<String, BoneTrack> tracks = new HashMap<>();
        for (Map.Entry<String, JsonElement> entry : node.getAsJsonObject("bones").entrySet()) {
            if (!entry.getValue().isJsonObject()) continue;
            JsonObject bone = entry.getValue().getAsJsonObject();
            List<Keyframe> rotations = readKeyframes(bone.get("rotation"));
            List<Keyframe> positions = readKeyframes(bone.get("position"));
            if (!rotations.isEmpty() || !positions.isEmpty()) {
                tracks.put(entry.getKey(), new BoneTrack(rotations, positions));
            }
        }
        return new Clip(duration, loop, tracks);
    }

    private static List<Keyframe> readKeyframes(JsonElement source) {
        List<Keyframe> result = new ArrayList<>();
        if (source == null || !source.isJsonObject()) return result;

        for (Map.Entry<String, JsonElement> entry : source.getAsJsonObject().entrySet()) {
            try {
                double time = Double.parseDouble(entry.getKey());
                float[] vector = readVector(entry.getValue());
                if (vector != null) result.add(new Keyframe(time, vector[0], vector[1], vector[2]));
            } catch (RuntimeException ignored) {
                // Keep valid frames even if an optional unsupported keyframe is present.
            }
        }
        result.sort(Comparator.comparingDouble(Keyframe::time));
        return result;
    }

    private static float[] readVector(JsonElement element) {
        JsonElement vector = element;
        if (element != null && element.isJsonObject()) {
            JsonObject object = element.getAsJsonObject();
            if (object.has("vector")) vector = object.get("vector");
            else if (object.has("post")) vector = object.get("post");
            else if (object.has("pre")) vector = object.get("pre");
        }
        if (vector == null || !vector.isJsonArray() || vector.getAsJsonArray().size() < 3) return null;
        return new float[] {
                vector.getAsJsonArray().get(0).getAsFloat(),
                vector.getAsJsonArray().get(1).getAsFloat(),
                vector.getAsJsonArray().get(2).getAsFloat()
        };
    }

    private static void applyClip(PlayerModel<?> model, Clip clip, float time, float strength) {
        float weight = Math.max(0.0F, Math.min(1.0F, strength));
        if (weight <= 0.0F) return;

        for (Map.Entry<String, BoneTrack> entry : clip.tracks().entrySet()) {
            ModelPart part = findPart(model, entry.getKey());
            if (part == null) continue;

            String bone = entry.getKey().toLowerCase(Locale.ROOT).replace("_", "");
            boolean globalBodyBone = "body".equals(bone);
            BoneTrack track = entry.getValue();

            if (!track.rotations().isEmpty()) {
                Keyframe value = sample(track.rotations(), time);
                float x = globalBodyBone ? -value.x() : value.x();
                float y = globalBodyBone ? -value.y() : value.y();
                part.xRot += (float)Math.toRadians(x) * weight;
                part.yRot += (float)Math.toRadians(y) * weight;
                part.zRot += (float)Math.toRadians(value.z()) * weight;
            }

            if (!track.positions().isEmpty()) {
                Keyframe value = sample(track.positions(), time);
                float x = globalBodyBone ? -value.x() / 16.0F : value.x();
                part.x += x * weight;
                part.y -= value.y() * weight;
                part.z += value.z() * weight;
            }
        }
    }

    private static ModelPart findPart(PlayerModel<?> model, String name) {
        return switch (name.toLowerCase(Locale.ROOT).replace("_", "")) {
            case "body", "torso" -> model.body;
            case "head" -> model.head;
            case "rightarm" -> model.rightArm;
            case "leftarm" -> model.leftArm;
            case "rightleg" -> model.rightLeg;
            case "leftleg" -> model.leftLeg;
            default -> null;
        };
    }

    private static Keyframe sample(List<Keyframe> frames, float time) {
        if (time <= frames.get(0).time()) return frames.get(0);
        Keyframe last = frames.get(frames.size() - 1);
        if (time >= last.time()) return last;

        for (int i = 1; i < frames.size(); i++) {
            Keyframe next = frames.get(i);
            if (time <= next.time()) {
                Keyframe previous = frames.get(i - 1);
                double span = next.time() - previous.time();
                float alpha = span <= 0.0D ? 1.0F : (float)((time - previous.time()) / span);
                return new Keyframe(time,
                        lerp(previous.x(), next.x(), alpha),
                        lerp(previous.y(), next.y(), alpha),
                        lerp(previous.z(), next.z(), alpha));
            }
        }
        return last;
    }

    private static float lerp(float start, float end, float alpha) {
        return start + (end - start) * alpha;
    }

    private record Clip(float durationSeconds, boolean loop, Map<String, BoneTrack> tracks) {}
    private record BoneTrack(List<Keyframe> rotations, List<Keyframe> positions) {}
    private record Keyframe(double time, float x, float y, float z) {}
}
