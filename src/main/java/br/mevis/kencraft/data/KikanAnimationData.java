package br.mevis.kencraft.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/** Server-authoritative Kikan attack animation replicated to every tracking client. */
public record KikanAnimationData(String key, long startTick, int duration) {
    public static final KikanAnimationData DEFAULT = new KikanAnimationData("z", -1L, 0);
    public static final Codec<KikanAnimationData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.optionalFieldOf("key", "z").forGetter(KikanAnimationData::key),
            Codec.LONG.optionalFieldOf("startTick", -1L).forGetter(KikanAnimationData::startTick),
            Codec.INT.optionalFieldOf("duration", 0).forGetter(KikanAnimationData::duration)
    ).apply(instance, KikanAnimationData::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, KikanAnimationData> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, KikanAnimationData::key,
            ByteBufCodecs.VAR_LONG, KikanAnimationData::startTick,
            ByteBufCodecs.VAR_INT, KikanAnimationData::duration,
            KikanAnimationData::new);
    public static KikanAnimationData forAttack(String attackKey, long gameTime) {
        String normalized = "c".equalsIgnoreCase(attackKey) ? "c" : "z";
        return new KikanAnimationData(normalized, gameTime, "c".equals(normalized) ? 32 : 20);
    }
    public boolean isHeavy() { return "c".equalsIgnoreCase(key); }
    public boolean activeAt(double gameTime) {
        return duration > 0 && startTick >= 0L && gameTime >= startTick && gameTime < startTick + duration;
    }
    public float progressAt(double gameTime) {
        if (!activeAt(gameTime)) return 0.0F;
        return (float)Math.max(0.0D, Math.min(1.0D, (gameTime-startTick)/duration));
    }
    public float impactEnvelopeAt(double gameTime) {
        if(!activeAt(gameTime)) return 0.0F;
        float progress=progressAt(gameTime);
        float center=isHeavy()?0.54F:0.50F;
        float halfWidth=isHeavy()?0.24F:0.26F;
        return Math.max(0.0F,1.0F-Math.abs(progress-center)/halfWidth);
    }
}
