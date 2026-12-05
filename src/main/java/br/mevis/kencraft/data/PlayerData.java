package br.mevis.kencraft.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.Locale;

/**
 * Persistent player attributes and progression state.
 *
 * Keep codec field names and the progression stream format compatible with
 * existing player data.
 */
public record PlayerData(
        Race race,
        int jio,
        int maxJio,
        int strength,
        int defense,
        int intelligence,
        int speed,
        int genetics,
        int perception,
        int spiritualDevelopment,
        int life,
        int mentalXp,
        int physicalXp,
        int arfMissionKills,
        int arfClass,
        String rinkaClass,
        int jinsuikakuConsumed,
        int jinsuikakuRankCConsumed,
        String kikanType,
        String jioTechnique,
        int jioAbilitySlot
) {
    public static final int MIN_STATUS = 1;
    public static final int MAX_STATUS = 40;

    public PlayerData {
        race = race == null ? Race.NONE : race;
        maxJio = Math.max(0, maxJio);
        jio = Math.max(0, Math.min(jio, maxJio));
        strength = clampStatus(strength);
        defense = clampStatus(defense);
        intelligence = clampStatus(intelligence);
        speed = clampStatus(speed);
        genetics = clampStatus(genetics);
        perception = clampStatus(perception);
        spiritualDevelopment = clampStatus(spiritualDevelopment);
        life = clampStatus(life);
        mentalXp = Math.max(0, mentalXp);
        physicalXp = Math.max(0, physicalXp);
        arfMissionKills = Math.max(-1, arfMissionKills);
        arfClass = Math.max(0, arfClass);
        rinkaClass = safeText(rinkaClass);
        jinsuikakuConsumed = Math.max(0, jinsuikakuConsumed);
        jinsuikakuRankCConsumed = Math.max(0, jinsuikakuRankCConsumed);
        kikanType = safeText(kikanType);
        jioTechnique = safeText(jioTechnique);
        jioAbilitySlot = Math.max(0, Math.min(2, jioAbilitySlot));
    }

    private static int clampStatus(int value) {
        return Math.max(MIN_STATUS, Math.min(MAX_STATUS, value));
    }

    private static String safeText(String value) {
        return value == null || value.isBlank() ? "NONE" : value.trim();
    }

    private record ProgressionData(
            String rinkaClass,
            int jinsuikakuConsumed,
            int jinsuikakuRankCConsumed,
            String kikanType,
            String jioTechnique,
            int jioAbilitySlot
    ) {
        private static final ProgressionData DEFAULT = new ProgressionData(
                "NONE", 0, 0, "NONE", "NONE", 0
        );

        private static final Codec<ProgressionData> CODEC = RecordCodecBuilder.create(instance ->
                instance.group(
                        Codec.STRING.optionalFieldOf("rinkaClass", "NONE")
                                .forGetter(ProgressionData::rinkaClass),
                        Codec.INT.optionalFieldOf("jinsuikakuConsumed", 0)
                                .forGetter(ProgressionData::jinsuikakuConsumed),
                        Codec.INT.optionalFieldOf("jinsuikakuRankCConsumed", 0)
                                .forGetter(ProgressionData::jinsuikakuRankCConsumed),
                        Codec.STRING.optionalFieldOf("kikanType", "NONE")
                                .forGetter(ProgressionData::kikanType),
                        Codec.STRING.optionalFieldOf("jioTechnique", "NONE")
                                .forGetter(ProgressionData::jioTechnique),
                        Codec.INT.optionalFieldOf("jioAbilitySlot", 0)
                                .forGetter(ProgressionData::jioAbilitySlot)
                ).apply(instance, ProgressionData::new)
        );
    }

    public static final PlayerData DEFAULT = new PlayerData(
            Race.NONE,
            0,
            0,
            MIN_STATUS,
            MIN_STATUS,
            MIN_STATUS,
            MIN_STATUS,
            MIN_STATUS,
            MIN_STATUS,
            MIN_STATUS,
            MIN_STATUS,
            0,
            0,
            -1,
            0,
            "NONE",
            0,
            0,
            "NONE",
            "NONE",
            0
    );

    private static final Codec<Race> RACE_CODEC =
            Codec.STRING.xmap(Race::valueOf, Race::name);

    public static final Codec<PlayerData> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    RACE_CODEC.fieldOf("race").forGetter(PlayerData::race),
                    Codec.INT.fieldOf("jio").forGetter(PlayerData::jio),
                    Codec.INT.fieldOf("maxJio").forGetter(PlayerData::maxJio),
                    Codec.INT.optionalFieldOf("strength", MIN_STATUS)
                            .forGetter(PlayerData::strength),
                    Codec.INT.optionalFieldOf("defense", MIN_STATUS)
                            .forGetter(PlayerData::defense),
                    Codec.INT.optionalFieldOf("intelligence", MIN_STATUS)
                            .forGetter(PlayerData::intelligence),
                    Codec.INT.optionalFieldOf("speed", MIN_STATUS)
                            .forGetter(PlayerData::speed),
                    Codec.INT.optionalFieldOf("genetics", MIN_STATUS)
                            .forGetter(PlayerData::genetics),
                    Codec.INT.optionalFieldOf("perception", MIN_STATUS)
                            .forGetter(PlayerData::perception),
                    Codec.INT.optionalFieldOf("spiritualDevelopment", MIN_STATUS)
                            .forGetter(PlayerData::spiritualDevelopment),
                    Codec.INT.optionalFieldOf("life", MIN_STATUS)
                            .forGetter(PlayerData::life),
                    Codec.INT.optionalFieldOf("mentalXp", 0)
                            .forGetter(PlayerData::mentalXp),
                    Codec.INT.optionalFieldOf("physicalXp", 0)
                            .forGetter(PlayerData::physicalXp),
                    Codec.INT.optionalFieldOf("arfMissionKills", -1)
                            .forGetter(PlayerData::arfMissionKills),
                    Codec.INT.optionalFieldOf("arfClass", 0)
                            .forGetter(PlayerData::arfClass),
                    ProgressionData.CODEC.optionalFieldOf("progression", ProgressionData.DEFAULT)
                            .forGetter(data -> new ProgressionData(
                                    data.rinkaClass(),
                                    data.jinsuikakuConsumed(),
                                    data.jinsuikakuRankCConsumed(),
                                    data.kikanType(),
                                    data.jioTechnique(),
                                    data.jioAbilitySlot()
                            ))
            ).apply(instance, (race, jio, maxJio, strength, defense, intelligence, speed,
                               genetics, perception, spiritual, life, mental, physical,
                               missionKills, arfClass, progression) ->
                    new PlayerData(
                            race,
                            jio,
                            maxJio,
                            strength,
                            defense,
                            intelligence,
                            speed,
                            genetics,
                            perception,
                            spiritual,
                            life,
                            mental,
                            physical,
                            missionKills,
                            arfClass,
                            progression.rinkaClass(),
                            progression.jinsuikakuConsumed(),
                            progression.jinsuikakuRankCConsumed(),
                            progression.kikanType(),
                            normalizeTechnique(progression.jioTechnique()),
                            progression.jioAbilitySlot()
                    )
            )
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, PlayerData> STREAM_CODEC =
            ByteBufCodecs.fromCodecWithRegistries(CODEC);

    public static String normalizeTechnique(String technique) {
        if (technique == null) {
            return "NONE";
        }

        return switch (technique.trim().toLowerCase(Locale.ROOT)) {
            case "seishin dan" -> "Seishin dan";
            case "hakai satsu totetsu: seimei kui" -> "Hakai satsu Totetsu: Seimei kui";
            case "kata kyoka" -> "Kata kyoka";
            case "the paradise" -> "The Paradise";
            case "the king of lies" -> "The King of Lies";
            default -> "NONE";
        };
    }

    @Override
    public String jioTechnique() {
        return normalizeTechnique(jioTechnique);
    }

    public boolean hasRace() {
        return race != Race.NONE;
    }

    public static int spentPoints(int level) {
        return Math.max(0, Math.min(MAX_STATUS, level) - MIN_STATUS);
    }

    /** XP required to raise an attribute from its current value by one point. */
    public static int statusPointCost(int currentLevel) {
        return Math.max(MIN_STATUS, Math.min(MAX_STATUS, currentLevel));
    }

    public double jioMultiplier() {
        return 1.0D + spentPoints(spiritualDevelopment) * 0.03D;
    }

    public double intelligenceCooldownReduction() {
        return Math.min(0.20D, spentPoints(intelligence) * 0.0052D);
    }

    public int calculatedJioMax() {
        return race == Race.HUMAN || race == Race.HYBRID || race == Race.JASHIN
                ? (int) Math.round(100.0D * jioMultiplier())
                : maxJio;
    }

    public int calculatedHumanMaxJio() {
        return calculatedJioMax();
    }

    public static PlayerData forRinka() {
        return new PlayerData(
                Race.RINKA, 0, 0,
                MIN_STATUS, MIN_STATUS, MIN_STATUS, MIN_STATUS,
                MIN_STATUS, MIN_STATUS, MIN_STATUS, MIN_STATUS,
                0, 0, -1, 0, "NONE", 0, 0, "NONE", "NONE", 0
        );
    }

    public static PlayerData forHuman() {
        return new PlayerData(
                Race.HUMAN, 100, 100,
                MIN_STATUS, MIN_STATUS, MIN_STATUS, MIN_STATUS,
                MIN_STATUS, MIN_STATUS, MIN_STATUS, MIN_STATUS,
                0, 0, -1, 0, "NONE", 0, 0, "NONE", "NONE", 0
        );
    }

    public PlayerData withRace(Race newRace) {
        return new PlayerData(
                newRace, jio, maxJio, strength, defense, intelligence, speed,
                genetics, perception, spiritualDevelopment, life, mentalXp,
                physicalXp, arfMissionKills, arfClass, rinkaClass,
                jinsuikakuConsumed, jinsuikakuRankCConsumed, kikanType,
                jioTechnique, jioAbilitySlot
        );
    }

    public PlayerData withStatus(String attribute, int value) {
        int clampedValue = Math.max(MIN_STATUS, Math.min(MAX_STATUS, value));

        return switch (attribute) {
            case "strength" -> copy(clampedValue, defense, intelligence, speed,
                    genetics, perception, spiritualDevelopment, life);
            case "defense" -> copy(strength, clampedValue, intelligence, speed,
                    genetics, perception, spiritualDevelopment, life);
            case "intelligence" -> copy(strength, defense, clampedValue, speed,
                    genetics, perception, spiritualDevelopment, life);
            case "speed" -> copy(strength, defense, intelligence, clampedValue,
                    genetics, perception, spiritualDevelopment, life);
            case "genetics" -> copy(strength, defense, intelligence, speed,
                    clampedValue, perception, spiritualDevelopment, life);
            case "perception" -> copy(strength, defense, intelligence, speed,
                    genetics, clampedValue, spiritualDevelopment, life);
            case "spiritual" -> copy(strength, defense, intelligence, speed,
                    genetics, perception, clampedValue, life);
            case "life" -> copy(strength, defense, intelligence, speed,
                    genetics, perception, spiritualDevelopment, clampedValue);
            default -> this;
        };
    }

    private PlayerData copy(
            int newStrength,
            int newDefense,
            int newIntelligence,
            int newSpeed,
            int newGenetics,
            int newPerception,
            int newSpiritualDevelopment,
            int newLife
    ) {
        return new PlayerData(
                race, jio, maxJio,
                newStrength, newDefense, newIntelligence, newSpeed,
                newGenetics, newPerception, newSpiritualDevelopment, newLife,
                mentalXp, physicalXp, arfMissionKills, arfClass, rinkaClass,
                jinsuikakuConsumed, jinsuikakuRankCConsumed, kikanType,
                jioTechnique, jioAbilitySlot
        );
    }

    public PlayerData withXp(int mental, int physical) {
        return new PlayerData(
                race, jio, maxJio, strength, defense, intelligence, speed,
                genetics, perception, spiritualDevelopment, life,
                Math.max(0, mental), Math.max(0, physical),
                arfMissionKills, arfClass, rinkaClass, jinsuikakuConsumed,
                jinsuikakuRankCConsumed, kikanType, jioTechnique, jioAbilitySlot
        );
    }

    public PlayerData withJio(int current, int maximum) {
        int safeMaximum = Math.max(0, maximum);
        int safeCurrent = Math.max(0, Math.min(current, safeMaximum));
        return new PlayerData(
                race, safeCurrent, safeMaximum,
                strength, defense, intelligence, speed, genetics, perception,
                spiritualDevelopment, life, mentalXp, physicalXp,
                arfMissionKills, arfClass, rinkaClass, jinsuikakuConsumed,
                jinsuikakuRankCConsumed, kikanType, jioTechnique, jioAbilitySlot
        );
    }

    public PlayerData withArfMissionKills(int kills) {
        return new PlayerData(
                race, jio, maxJio, strength, defense, intelligence, speed,
                genetics, perception, spiritualDevelopment, life, mentalXp,
                physicalXp, kills, arfClass, rinkaClass, jinsuikakuConsumed,
                jinsuikakuRankCConsumed, kikanType, jioTechnique, jioAbilitySlot
        );
    }

    public PlayerData withArfClass(int value) {
        return new PlayerData(
                race, jio, maxJio, strength, defense, intelligence, speed,
                genetics, perception, spiritualDevelopment, life, mentalXp,
                physicalXp, arfMissionKills, Math.max(0, value), rinkaClass,
                jinsuikakuConsumed, jinsuikakuRankCConsumed, kikanType,
                jioTechnique, jioAbilitySlot
        );
    }

    public PlayerData withRinkaClass(String value) {
        return new PlayerData(
                race, jio, maxJio, strength, defense, intelligence, speed,
                genetics, perception, spiritualDevelopment, life, mentalXp,
                physicalXp, arfMissionKills, arfClass,
                value == null ? "NONE" : value,
                jinsuikakuConsumed, jinsuikakuRankCConsumed, kikanType,
                jioTechnique, jioAbilitySlot
        );
    }

    public PlayerData withJinsuikakuConsumed(int amount) {
        return new PlayerData(
                race, jio, maxJio, strength, defense, intelligence, speed,
                genetics, perception, spiritualDevelopment, life, mentalXp,
                physicalXp, arfMissionKills, arfClass, rinkaClass,
                Math.max(0, amount), jinsuikakuRankCConsumed, kikanType,
                jioTechnique, jioAbilitySlot
        );
    }

    public PlayerData withJinsuikakuRankCConsumed(int amount) {
        return new PlayerData(
                race, jio, maxJio, strength, defense, intelligence, speed,
                genetics, perception, spiritualDevelopment, life, mentalXp,
                physicalXp, arfMissionKills, arfClass, rinkaClass,
                jinsuikakuConsumed, Math.max(0, amount), kikanType,
                jioTechnique, jioAbilitySlot
        );
    }

    public PlayerData withKikanType(String type) {
        return new PlayerData(
                race, jio, maxJio, strength, defense, intelligence, speed,
                genetics, perception, spiritualDevelopment, life, mentalXp,
                physicalXp, arfMissionKills, arfClass, rinkaClass,
                jinsuikakuConsumed, jinsuikakuRankCConsumed,
                type == null ? "NONE" : type,
                jioTechnique, jioAbilitySlot
        );
    }

    public PlayerData withJioTechnique(String technique) {
        return new PlayerData(
                race, jio, maxJio, strength, defense, intelligence, speed,
                genetics, perception, spiritualDevelopment, life, mentalXp,
                physicalXp, arfMissionKills, arfClass, rinkaClass,
                jinsuikakuConsumed, jinsuikakuRankCConsumed, kikanType,
                normalizeTechnique(technique), 0
        );
    }

    public PlayerData withJioAbilitySlot(int slot) {
        return new PlayerData(
                race, jio, maxJio, strength, defense, intelligence, speed,
                genetics, perception, spiritualDevelopment, life, mentalXp,
                physicalXp, arfMissionKills, arfClass, rinkaClass,
                jinsuikakuConsumed, jinsuikakuRankCConsumed, kikanType,
                jioTechnique, Math.max(0, Math.min(2, slot))
        );
    }

    public boolean canUseKikan() {
        return race == Race.RINKA || race == Race.HYBRID;
    }
}
