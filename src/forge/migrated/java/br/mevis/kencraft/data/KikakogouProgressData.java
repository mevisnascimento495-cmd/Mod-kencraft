package br.mevis.kencraft.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/** Persistent unlock progression for the Rinka/Híbrido Kikakogou quest. */
public record KikakogouProgressData(
        boolean missionStarted,
        boolean aodaiDefeated,
        boolean unlocked
) {
    public static final KikakogouProgressData DEFAULT =
            new KikakogouProgressData(false, false, false);

    public static final Codec<KikakogouProgressData> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.BOOL.optionalFieldOf("missionStarted", false)
                            .forGetter(KikakogouProgressData::missionStarted),
                    Codec.BOOL.optionalFieldOf("aodaiDefeated", false)
                            .forGetter(KikakogouProgressData::aodaiDefeated),
                    Codec.BOOL.optionalFieldOf("unlocked", false)
                            .forGetter(KikakogouProgressData::unlocked)
            ).apply(instance, KikakogouProgressData::new)
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, KikakogouProgressData> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.BOOL, KikakogouProgressData::missionStarted,
                    ByteBufCodecs.BOOL, KikakogouProgressData::aodaiDefeated,
                    ByteBufCodecs.BOOL, KikakogouProgressData::unlocked,
                    KikakogouProgressData::new
            );

    public KikakogouProgressData withMissionStarted(boolean value) {
        return new KikakogouProgressData(value, aodaiDefeated, unlocked);
    }

    public KikakogouProgressData withAodaiDefeated(boolean value) {
        return new KikakogouProgressData(missionStarted, value, unlocked);
    }

    public KikakogouProgressData withUnlocked(boolean value) {
        return new KikakogouProgressData(missionStarted, aodaiDefeated, value);
    }
}
