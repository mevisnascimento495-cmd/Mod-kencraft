package br.mevis.kencraft.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

/**
 * Separate, persistent progress for the five human ARF rank trials.
 * These counters are intentionally distinct from Akio's investigation missions.
 */
public record ArfRankProgressData(
        int rankDKills,
        int rankEKills,
        int rankCKills,
        int aodaiKills,
        boolean akiraSpawned,
        boolean akiraDefeated
) {
    public static final ArfRankProgressData DEFAULT =
            new ArfRankProgressData(0, 0, 0, 0, false, false);

    public static final Codec<ArfRankProgressData> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.INT.optionalFieldOf("rankDKills", 0).forGetter(ArfRankProgressData::rankDKills),
            Codec.INT.optionalFieldOf("rankEKills", 0).forGetter(ArfRankProgressData::rankEKills),
            Codec.INT.optionalFieldOf("rankCKills", 0).forGetter(ArfRankProgressData::rankCKills),
            Codec.INT.optionalFieldOf("aodaiKills", 0).forGetter(ArfRankProgressData::aodaiKills),
            Codec.BOOL.optionalFieldOf("akiraSpawned", false).forGetter(ArfRankProgressData::akiraSpawned),
            Codec.BOOL.optionalFieldOf("akiraDefeated", false).forGetter(ArfRankProgressData::akiraDefeated)
    ).apply(i, ArfRankProgressData::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, ArfRankProgressData> STREAM_CODEC =
            StreamCodec.of((buf, value) -> {
                buf.writeVarInt(value.rankDKills());
                buf.writeVarInt(value.rankEKills());
                buf.writeVarInt(value.rankCKills());
                buf.writeVarInt(value.aodaiKills());
                buf.writeBoolean(value.akiraSpawned());
                buf.writeBoolean(value.akiraDefeated());
            }, buf -> new ArfRankProgressData(
                    buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(),
                    buf.readBoolean(), buf.readBoolean()
            ));

    public ArfRankProgressData withRankDKills(int value) {
        return new ArfRankProgressData(Math.max(0, value), rankEKills, rankCKills,
                aodaiKills, akiraSpawned, akiraDefeated);
    }

    public ArfRankProgressData withRankEKills(int value) {
        return new ArfRankProgressData(rankDKills, Math.max(0, value), rankCKills,
                aodaiKills, akiraSpawned, akiraDefeated);
    }

    public ArfRankProgressData withRankCKills(int value) {
        return new ArfRankProgressData(rankDKills, rankEKills, Math.max(0, value),
                aodaiKills, akiraSpawned, akiraDefeated);
    }

    public ArfRankProgressData withAodaiKills(int value) {
        return new ArfRankProgressData(rankDKills, rankEKills, rankCKills,
                Math.max(0, value), akiraSpawned, akiraDefeated);
    }

    public ArfRankProgressData withAkiraSpawned(boolean value) {
        return new ArfRankProgressData(rankDKills, rankEKills, rankCKills,
                aodaiKills, value, akiraDefeated);
    }

    public ArfRankProgressData withAkiraDefeated(boolean value) {
        return new ArfRankProgressData(rankDKills, rankEKills, rankCKills,
                aodaiKills, akiraSpawned, value);
    }

    public boolean recruitmentComplete() {
        return rankDKills >= 3 && rankEKills >= 2;
    }

    public boolean fourthClassComplete() {
        return rankDKills >= 4 && rankEKills >= 5;
    }

    public boolean thirdClassComplete() {
        return rankDKills >= 10 && rankCKills >= 1;
    }

    public boolean secondClassComplete() {
        return rankCKills >= 3 && aodaiKills >= 1;
    }

    public boolean firstClassTargetsComplete() {
        return rankCKills >= 5;
    }
}
