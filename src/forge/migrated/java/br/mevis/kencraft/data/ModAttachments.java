package br.mevis.kencraft.data;

import br.mevis.kencraft.forge.data.ForgePlayerData;
import net.minecraftforge.eventbus.api.IEventBus;

import java.util.List;

/**
 * Stable KenCraft data keys. The original Codec schemas and saved names remain
 * unchanged; ForgePlayerData supplies the capability-backed storage.
 */
public final class ModAttachments {
    private ModAttachments() {}

    public static final ForgePlayerData.Key<PlayerData> PLAYER_DATA =
            new ForgePlayerData.Key<>("player_data", PlayerData.DEFAULT, PlayerData.CODEC, true);
    public static final ForgePlayerData.Key<StoryProgress> STORY_PROGRESS =
            new ForgePlayerData.Key<>("story_progress", StoryProgress.DEFAULT, StoryProgress.CODEC, true);
    public static final ForgePlayerData.Key<JioAnimationData> JIO_ANIMATION =
            new ForgePlayerData.Key<>("jio_animation", JioAnimationData.DEFAULT, JioAnimationData.CODEC, false);
    public static final ForgePlayerData.Key<KikanAnimationData> KIKAN_ANIMATION =
            new ForgePlayerData.Key<>("kikan_animation", KikanAnimationData.DEFAULT, KikanAnimationData.CODEC, false);
    public static final ForgePlayerData.Key<KikakogouState> KIKAKOGOU_STATE =
            new ForgePlayerData.Key<>("kikakogou_state", KikakogouState.DEFAULT, KikakogouState.CODEC, true);
    public static final ForgePlayerData.Key<ClanData> CLAN_DATA =
            new ForgePlayerData.Key<>("clan_data", ClanData.DEFAULT, ClanData.CODEC, true);
    public static final ForgePlayerData.Key<SpiritualState> SPIRITUAL_STATE =
            new ForgePlayerData.Key<>("spiritual_state", SpiritualState.DEFAULT, SpiritualState.CODEC, true);
    public static final ForgePlayerData.Key<TalentData> TALENT_DATA =
            new ForgePlayerData.Key<>("talent_data", TalentData.DEFAULT, TalentData.CODEC, true);
    public static final ForgePlayerData.Key<ArfMissionData> ARF_MISSION =
            new ForgePlayerData.Key<>("arf_mission", ArfMissionData.DEFAULT, ArfMissionData.CODEC, true);

    public static final List<ForgePlayerData.Key<?>> ALL = List.of(
            PLAYER_DATA, STORY_PROGRESS, JIO_ANIMATION, KIKAN_ANIMATION,
            KIKAKOGOU_STATE, CLAN_DATA, SPIRITUAL_STATE, TALENT_DATA, ARF_MISSION);

    public static final AttachmentRegistrar ATTACHMENT_TYPES = new AttachmentRegistrar();

    public static final class AttachmentRegistrar {
        private AttachmentRegistrar() {}
        public void register(IEventBus modEventBus) {
            modEventBus.addListener(ForgePlayerData::registerCapabilities);
            ForgePlayerData.registerNetwork();
        }
    }
}
