package br.mevis.kencraft.forge.data;

import br.mevis.kencraft.data.ModAttachments;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import com.mojang.serialization.Codec;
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
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Forge-backed replacement for the original NeoForge data attachments.
 * Each data record keeps its original Mojang Codec and saved field name.
 */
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
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            ResourceLocation.fromNamespaceAndPath("kencraft", "data"),
            () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);
    private static boolean networkRegistered;

    private ForgePlayerData() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.register(Access.class);
    }

    public static void registerNetwork() {
        if (networkRegistered) return;
        CHANNEL.registerMessage(0, SyncPacket.class,
                SyncPacket::encode, SyncPacket::decode, SyncPacket::handle);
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
            if (entity instanceof ServerPlayer player && !player.level().isClientSide()) {
                sync(player);
            }
        });
    }

    private static void sync(ServerPlayer player) {
        if (!networkRegistered) return;
        player.getCapability(DATA).ifPresent(data -> {
            CompoundTag tag = data.serializeNBT(player.registryAccess());
            CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player),
                    new SyncPacket(player.getId(), tag));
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
                .ifPresent(value -> tag.put(key.id(), value));
    }

    private static <T> void decodeKey(CompoundTag tag, Access target,
                                      Key<T> key) {
        Tag value = tag.get(key.id());
        if (value == null) {
            target.set(key, key.defaultValue());
            return;
        }
        key.codec().parse(NbtOps.INSTANCE, value).result()
                .ifPresent(decoded -> target.set(key, decoded));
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
        public <T> LazyOptional<T> getCapability(Capability<T> capability,
                                                 @Nullable Direction side) {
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
            CompoundTag tag = buffer.readNbt();
            return new SyncPacket(buffer.readVarInt(), tag == null ? new CompoundTag() : tag);
        }

        private static void handle(SyncPacket packet,
                                   Supplier<NetworkEvent.Context> contextSupplier) {
            NetworkEvent.Context context = contextSupplier.get();
            context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(
                    Dist.CLIENT, () -> () -> br.mevis.kencraft.client.ForgeClientSync.receive(
                            packet.entityId, packet.data)));
            context.setPacketHandled(true);
        }
    }
}
