package br.mevis.kencraft.forge.data;

import br.mevis.kencraft.data.ModAttachments;
import com.mojang.serialization.Codec;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.network.CustomPayloadEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.SimpleChannel;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

/** Forge capability storage for all original KenCraft player data records. */
@Mod.EventBusSubscriber(modid = "kencraft", bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ForgePlayerData {
    public record Key<T>(String id, T defaultValue, Codec<T> codec, boolean copyOnDeath) {}

    public interface Access {
        <T> T get(Key<T> key);
        <T> void set(Key<T> key, T value);
        CompoundTag serializeNBT(HolderLookup.Provider registries);
        void deserializeNBT(HolderLookup.Provider registries, CompoundTag tag);
    }

    public static final Capability<Access> DATA =
            CapabilityManager.get(new CapabilityToken<>() {});

    private static final ResourceLocation CAPABILITY_ID =
            ResourceLocation.fromNamespaceAndPath("kencraft", "player_data");
    private static final String PROTOCOL = "1";
    private static final SimpleChannel CHANNEL = ChannelBuilder.named(
            ResourceLocation.fromNamespaceAndPath("kencraft", "data"))
            .networkProtocolVersion(1)
            .simpleChannel();
    private static boolean networkRegistered;

    private ForgePlayerData() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.register(Access.class);
    }

    public static void registerNetwork() {
        if (networkRegistered) return;
        CHANNEL.messageBuilder(SyncPacket.class, 0)
                .direction(PacketFlow.CLIENTBOUND)
                .encoder(SyncPacket::encode)
                .decoder(SyncPacket::decode)
                .consumerMainThread(SyncPacket::handle)
                .add();
        networkRegistered = true;
    }

    @SubscribeEvent
    public static void attach(AttachCapabilitiesEvent<Entity> event) {
        if (!(event.getObject() instanceof Player)) return;
        Provider provider = new Provider();
        event.addCapability(CAPABILITY_ID, provider);
        event.addListener(provider::invalidate);
    }

    @SubscribeEvent
    public static void clonePlayer(PlayerEvent.Clone event) {
        event.getOriginal().reviveCaps();
        event.getOriginal().getCapability(DATA).ifPresent(source ->
                event.getEntity().getCapability(DATA).ifPresent(target ->
                        copy(source, target, event.isWasDeath())));
        event.getOriginal().invalidateCaps();
        if (event.getEntity() instanceof ServerPlayer player) sync(player);
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) sync(player);
    }

    public static <T> T get(Entity entity, Key<T> key) {
        return entity.getCapability(DATA).map(data -> data.get(key)).orElse(key.defaultValue());
    }

    public static <T> void set(Entity entity, Key<T> key, T value) {
        entity.getCapability(DATA).ifPresent(data -> {
            data.set(key, value);
            if (entity instanceof ServerPlayer player && !player.level().isClientSide()) sync(player);
        });
    }

    private static void sync(ServerPlayer player) {
        if (!networkRegistered) return;
        player.getCapability(DATA).ifPresent(data -> {
            CompoundTag snapshot = data.serializeNBT(player.level().registryAccess());
            CHANNEL.send(new SyncPacket(player.getId(), snapshot),
                    PacketDistributor.TRACKING_ENTITY_AND_SELF.with(player));
        });
    }

    private static void copy(Access source, Access target, boolean death) {
        for (Key<?> key : ModAttachments.ALL) copyKey(source, target, key, death);
    }

    private static <T> void copyKey(Access source, Access target, Key<T> key, boolean death) {
        if (!death || key.copyOnDeath()) target.set(key, source.get(key));
    }

    private static <T> void encodeKey(CompoundTag tag, Access source, Key<T> key) {
        key.codec().encodeStart(NbtOps.INSTANCE, source.get(key)).result()
                .ifPresent(encoded -> tag.put(key.id(), encoded));
    }

    private static <T> void decodeKey(CompoundTag tag, Access target, Key<T> key) {
        Tag encoded = tag.get(key.id());
        if (encoded == null) {
            target.set(key, key.defaultValue());
            return;
        }
        key.codec().parse(NbtOps.INSTANCE, encoded).result()
                .ifPresent(decoded -> target.set(key, decoded));
    }

    /**
     * Imports the original NeoForge attachment payload when a player is first
     * loaded by Forge. Existing Forge capability data always takes precedence.
     *
     * NeoForge 1.21.1 stores serializable entity attachments under
     * "neoforge:attachments", keyed by the registered resource location.
     */
    public static void migrateLegacyAttachments(Player player, CompoundTag serializedPlayer) {
        if (player == null || serializedPlayer == null) return;

        final String migrationMarker = "kencraft_legacy_attachments_imported";
        CompoundTag persistentData = player.getPersistentData();
        if (persistentData.getBoolean(migrationMarker)) return;

        CompoundTag forgeCaps = serializedPlayer.getCompound("ForgeCaps");
        if (forgeCaps.contains(CAPABILITY_ID.toString())) {
            persistentData.putBoolean(migrationMarker, true);
            return;
        }

        if (!serializedPlayer.contains("neoforge:attachments")) {
            persistentData.putBoolean(migrationMarker, true);
            return;
        }

        CompoundTag legacyAttachments = serializedPlayer.getCompound("neoforge:attachments");
        if (legacyAttachments.isEmpty()) {
            persistentData.putBoolean(migrationMarker, true);
            return;
        }

        player.getCapability(DATA).ifPresent(access -> {
            int imported = 0;
            for (Key<?> key : ModAttachments.ALL) {
                if (importLegacyKey(legacyAttachments, access, key)) imported++;
            }

            // Mark only after at least one KenCraft record was actually decoded.
            // If no records match, preserve the legacy tag and retry on the next load.
            // The original attachment tag is deliberately left untouched.
            if (imported > 0) {
                persistentData.putBoolean(migrationMarker, true);
            }
        });
    }

    private static <T> boolean importLegacyKey(CompoundTag source, Access target, Key<T> key) {
        String namespacedId = "kencraft:" + key.id();
        Tag encoded = source.get(namespacedId);
        if (encoded == null) encoded = source.get(key.id());
        if (encoded == null) return false;

        var parsed = key.codec().parse(NbtOps.INSTANCE, encoded).result();
        if (parsed.isEmpty()) return false;
        target.set(key, parsed.get());
        return true;
    }

    private static final class Provider implements Access, ICapabilitySerializable<CompoundTag> {
        private final Map<String, Object> values = new HashMap<>();
        private final LazyOptional<Access> optional = LazyOptional.of(() -> this);

        @Override
        @SuppressWarnings("unchecked")
        public <T> T get(Key<T> key) {
            return (T) values.getOrDefault(key.id(), key.defaultValue());
        }

        @Override
        public <T> void set(Key<T> key, T value) {
            values.put(key.id(), value == null ? key.defaultValue() : value);
        }

        @Override
        public <T> LazyOptional<T> getCapability(Capability<T> capability, @Nullable Direction side) {
            return capability == DATA ? optional.cast() : LazyOptional.empty();
        }

        @Override
        public CompoundTag serializeNBT(HolderLookup.Provider registries) {
            CompoundTag tag = new CompoundTag();
            for (Key<?> key : ModAttachments.ALL) encodeUnchecked(tag, this, key);
            return tag;
        }

        @Override
        public void deserializeNBT(HolderLookup.Provider registries, CompoundTag tag) {
            for (Key<?> key : ModAttachments.ALL) decodeUnchecked(tag, this, key);
        }

        private void invalidate() {
            optional.invalidate();
        }
    }

    private static <T> void encodeUnchecked(CompoundTag tag, Access source, Key<T> key) {
        encodeKey(tag, source, key);
    }

    private static <T> void decodeUnchecked(CompoundTag tag, Access target, Key<T> key) {
        decodeKey(tag, target, key);
    }

    private static final class SyncPacket {
        private final int entityId;
        private final CompoundTag data;

        private SyncPacket(int entityId, CompoundTag data) {
            this.entityId = entityId;
            this.data = data;
        }

        private static void encode(SyncPacket packet, FriendlyByteBuf buffer) {
            buffer.writeVarInt(packet.entityId);
            buffer.writeNbt(packet.data);
        }

        private static SyncPacket decode(FriendlyByteBuf buffer) {
            int entityId = buffer.readVarInt();
            CompoundTag tag = buffer.readNbt();
            return new SyncPacket(entityId, tag == null ? new CompoundTag() : tag);
        }

        private static void handle(SyncPacket packet, CustomPayloadEvent.Context context) {
            if (context.isClientSide()) {
                DistExecutor.unsafeRunWhenOn(
                        Dist.CLIENT, () -> () -> br.mevis.kencraft.client.ForgeClientSync.receive(
                                packet.entityId, packet.data));
            }
        }
    }
}
