package br.mevis.kencraft.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

/** Persistent progress for the current story and Onoki quest line. */
public record StoryProgress(
        int stage,
        String onokiPath,
        int onokiRankCKills,
        int onokiJinsuikakuRankC,
        int onokiRishinRinkaKills,
        int onokiArfGeneralKills,
        boolean onokiChatOpen,
        boolean onokiAodaiHeartReady,
        boolean onokiAkioHeartReady,
        boolean onokiMissionReady,
        int onokiEvolutionTicks,
        boolean onokiEvolutionComplete,
        boolean onokiShopOpen,
        int onokiJinsuikakuRankCStart
) {
    public static final StoryProgress DEFAULT = new StoryProgress(
            0, "NONE", 0, 0, 0, 0,
            false, false, false, false, 0, false, false, -1
    );

    public static final Codec<StoryProgress> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.INT.optionalFieldOf("stage", 0).forGetter(StoryProgress::stage),
                    Codec.STRING.optionalFieldOf("onokiPath", "NONE")
                            .forGetter(StoryProgress::onokiPath),
                    Codec.INT.optionalFieldOf("onokiRankCKills", 0)
                            .forGetter(StoryProgress::onokiRankCKills),
                    Codec.INT.optionalFieldOf("onokiJinsuikakuRankC", 0)
                            .forGetter(StoryProgress::onokiJinsuikakuRankC),
                    Codec.INT.optionalFieldOf("onokiRishinRinkaKills", 0)
                            .forGetter(StoryProgress::onokiRishinRinkaKills),
                    Codec.INT.optionalFieldOf("onokiArfGeneralKills", 0)
                            .forGetter(StoryProgress::onokiArfGeneralKills),
                    Codec.BOOL.optionalFieldOf("onokiChatOpen", false)
                            .forGetter(StoryProgress::onokiChatOpen),
                    Codec.BOOL.optionalFieldOf("onokiAodaiHeartReady", false)
                            .forGetter(StoryProgress::onokiAodaiHeartReady),
                    Codec.BOOL.optionalFieldOf("onokiAkioHeartReady", false)
                            .forGetter(StoryProgress::onokiAkioHeartReady),
                    Codec.BOOL.optionalFieldOf("onokiMissionReady", false)
                            .forGetter(StoryProgress::onokiMissionReady),
                    Codec.INT.optionalFieldOf("onokiEvolutionTicks", 0)
                            .forGetter(StoryProgress::onokiEvolutionTicks),
                    Codec.BOOL.optionalFieldOf("onokiEvolutionComplete", false)
                            .forGetter(StoryProgress::onokiEvolutionComplete),
                    Codec.BOOL.optionalFieldOf("onokiShopOpen", false)
                            .forGetter(StoryProgress::onokiShopOpen),
                    Codec.INT.optionalFieldOf("onokiJinsuikakuRankCStart", -1)
                            .forGetter(StoryProgress::onokiJinsuikakuRankCStart)
            ).apply(instance, StoryProgress::new)
    );

    public StoryProgress {
        stage = Math.max(0, stage);
        onokiPath = onokiPath == null || onokiPath.isBlank() ? "NONE" : onokiPath.trim().toUpperCase(java.util.Locale.ROOT);
        onokiRankCKills = Math.max(0, onokiRankCKills);
        onokiJinsuikakuRankC = Math.max(0, onokiJinsuikakuRankC);
        onokiRishinRinkaKills = Math.max(0, onokiRishinRinkaKills);
        onokiArfGeneralKills = Math.max(0, onokiArfGeneralKills);
        onokiEvolutionTicks = Math.max(0, onokiEvolutionTicks);
        onokiJinsuikakuRankCStart = Math.max(-1, onokiJinsuikakuRankCStart);
    }

    public static final StreamCodec<RegistryFriendlyByteBuf, StoryProgress> STREAM_CODEC =
            StreamCodec.of(
                    (buffer, value) -> {
                        buffer.writeVarInt(value.stage());
                        buffer.writeUtf(value.onokiPath(), 16);
                        buffer.writeVarInt(value.onokiRankCKills());
                        buffer.writeVarInt(value.onokiJinsuikakuRankC());
                        buffer.writeVarInt(value.onokiRishinRinkaKills());
                        buffer.writeVarInt(value.onokiArfGeneralKills());
                        buffer.writeBoolean(value.onokiChatOpen());
                        buffer.writeBoolean(value.onokiAodaiHeartReady());
                        buffer.writeBoolean(value.onokiAkioHeartReady());
                        buffer.writeBoolean(value.onokiMissionReady());
                        buffer.writeVarInt(value.onokiEvolutionTicks());
                        buffer.writeBoolean(value.onokiEvolutionComplete());
                        buffer.writeBoolean(value.onokiShopOpen());
                        buffer.writeVarInt(value.onokiJinsuikakuRankCStart());
                    },
                    buffer -> new StoryProgress(
                            buffer.readVarInt(),
                            buffer.readUtf(16),
                            buffer.readVarInt(),
                            buffer.readVarInt(),
                            buffer.readVarInt(),
                            buffer.readVarInt(),
                            buffer.readBoolean(),
                            buffer.readBoolean(),
                            buffer.readBoolean(),
                            buffer.readBoolean(),
                            buffer.readVarInt(),
                            buffer.readBoolean(),
                            buffer.readBoolean(),
                            buffer.readVarInt()
                    )
            );

    public StoryProgress withStage(int value) {
        return copy(
                Math.max(0, value), onokiPath,
                onokiRankCKills, onokiJinsuikakuRankC,
                onokiRishinRinkaKills, onokiArfGeneralKills,
                onokiChatOpen, onokiAodaiHeartReady, onokiAkioHeartReady,
                onokiMissionReady, onokiEvolutionTicks,
                onokiEvolutionComplete, onokiShopOpen
        );
    }

    public StoryProgress startOnokiPath(String path, int currentRankCConsumed) {
        return new StoryProgress(
                stage, path, 0, 0, 0, 0,
                false, false, false, false, 0, false, false,
                Math.max(0, currentRankCConsumed)
        );
    }

    /**
     * Migrates an existing active Onoki path that predates the mission baseline.
     * The lifetime PlayerData counter is preserved; only the quest-local counter
     * is restarted so historical consumptions cannot auto-complete a new objective.
     */
    public StoryProgress migrateLegacyJinsuikakuProgress(int currentRankCConsumed) {
        if ("NONE".equals(onokiPath) || onokiJinsuikakuRankCStart >= 0) return this;
        return new StoryProgress(
                stage, onokiPath, onokiRankCKills, 0,
                onokiRishinRinkaKills, onokiArfGeneralKills,
                onokiChatOpen, onokiAodaiHeartReady, onokiAkioHeartReady,
                onokiMissionReady, onokiEvolutionTicks,
                onokiEvolutionComplete, onokiShopOpen,
                Math.max(0, currentRankCConsumed)
        );
    }

    public StoryProgress withOnokiJinsuikakuRankCStart(int value) {
        return new StoryProgress(
                stage, onokiPath, onokiRankCKills, onokiJinsuikakuRankC,
                onokiRishinRinkaKills, onokiArfGeneralKills,
                onokiChatOpen, onokiAodaiHeartReady, onokiAkioHeartReady,
                onokiMissionReady, onokiEvolutionTicks,
                onokiEvolutionComplete, onokiShopOpen, Math.max(0, value)
        );
    }

    public StoryProgress withOnokiChatOpen(boolean value) {
        return copy(
                stage, onokiPath, onokiRankCKills, onokiJinsuikakuRankC,
                onokiRishinRinkaKills, onokiArfGeneralKills, value,
                onokiAodaiHeartReady, onokiAkioHeartReady,
                onokiMissionReady, onokiEvolutionTicks,
                onokiEvolutionComplete, onokiShopOpen
        );
    }

    public StoryProgress withOnokiRankCKills(int value) {
        return copy(
                stage, onokiPath, Math.max(0, value), onokiJinsuikakuRankC,
                onokiRishinRinkaKills, onokiArfGeneralKills,
                onokiChatOpen, onokiAodaiHeartReady, onokiAkioHeartReady,
                onokiMissionReady, onokiEvolutionTicks,
                onokiEvolutionComplete, onokiShopOpen
        );
    }

    public StoryProgress withOnokiJinsuikakuRankC(int value) {
        return copy(
                stage, onokiPath, onokiRankCKills, Math.max(0, value),
                onokiRishinRinkaKills, onokiArfGeneralKills,
                onokiChatOpen, onokiAodaiHeartReady, onokiAkioHeartReady,
                onokiMissionReady, onokiEvolutionTicks,
                onokiEvolutionComplete, onokiShopOpen
        );
    }

    public StoryProgress withOnokiRishinRinkaKills(int value) {
        return copy(
                stage, onokiPath, onokiRankCKills, onokiJinsuikakuRankC,
                Math.max(0, value), onokiArfGeneralKills,
                onokiChatOpen, onokiAodaiHeartReady, onokiAkioHeartReady,
                onokiMissionReady, onokiEvolutionTicks,
                onokiEvolutionComplete, onokiShopOpen
        );
    }

    public StoryProgress withOnokiArfGeneralKills(int value) {
        return copy(
                stage, onokiPath, onokiRankCKills, onokiJinsuikakuRankC,
                onokiRishinRinkaKills, Math.max(0, value),
                onokiChatOpen, onokiAodaiHeartReady, onokiAkioHeartReady,
                onokiMissionReady, onokiEvolutionTicks,
                onokiEvolutionComplete, onokiShopOpen
        );
    }

    public StoryProgress withOnokiHearts(boolean aodaiReady, boolean akioReady) {
        return copy(
                stage, onokiPath, onokiRankCKills, onokiJinsuikakuRankC,
                onokiRishinRinkaKills, onokiArfGeneralKills,
                onokiChatOpen, aodaiReady, akioReady,
                onokiMissionReady, onokiEvolutionTicks,
                onokiEvolutionComplete, onokiShopOpen
        );
    }

    public StoryProgress startEvolution() {
        return copy(
                stage, onokiPath, onokiRankCKills, onokiJinsuikakuRankC,
                onokiRishinRinkaKills, onokiArfGeneralKills,
                false, onokiAodaiHeartReady, onokiAkioHeartReady,
                true, 400, false, false
        );
    }

    public StoryProgress tickEvolution() {
        return copy(
                stage, onokiPath, onokiRankCKills, onokiJinsuikakuRankC,
                onokiRishinRinkaKills, onokiArfGeneralKills,
                onokiChatOpen, onokiAodaiHeartReady, onokiAkioHeartReady,
                onokiMissionReady, Math.max(0, onokiEvolutionTicks - 1),
                onokiEvolutionComplete, onokiShopOpen
        );
    }

    public StoryProgress finishEvolution() {
        return copy(
                stage, onokiPath, onokiRankCKills, onokiJinsuikakuRankC,
                onokiRishinRinkaKills, onokiArfGeneralKills,
                false, onokiAodaiHeartReady, onokiAkioHeartReady,
                true, 0, true, false
        );
    }

    public StoryProgress withShopOpen(boolean value) {
        return copy(
                stage, onokiPath, onokiRankCKills, onokiJinsuikakuRankC,
                onokiRishinRinkaKills, onokiArfGeneralKills,
                onokiChatOpen, onokiAodaiHeartReady, onokiAkioHeartReady,
                onokiMissionReady, onokiEvolutionTicks,
                onokiEvolutionComplete, value
        );
    }

    private StoryProgress copy(
            int newStage,
            String newOnokiPath,
            int newRankCKills,
            int newJinsuikakuRankC,
            int newRishinRinkaKills,
            int newArfGeneralKills,
            boolean newChatOpen,
            boolean newAodaiHeartReady,
            boolean newAkioHeartReady,
            boolean newMissionReady,
            int newEvolutionTicks,
            boolean newEvolutionComplete,
            boolean newShopOpen
    ) {
        return new StoryProgress(
                newStage,
                newOnokiPath,
                newRankCKills,
                newJinsuikakuRankC,
                newRishinRinkaKills,
                newArfGeneralKills,
                newChatOpen,
                newAodaiHeartReady,
                newAkioHeartReady,
                newMissionReady,
                newEvolutionTicks,
                newEvolutionComplete,
                newShopOpen,
                onokiJinsuikakuRankCStart
        );
    }
}
