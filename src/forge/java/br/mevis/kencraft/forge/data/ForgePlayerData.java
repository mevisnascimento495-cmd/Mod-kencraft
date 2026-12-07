package br.mevis.kencraft.forge.data;

import br.mevis.kencraft.data.PlayerData;
import com.mojang.serialization.Codec;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.RegisterCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.common.util.NonNullSupplier;
import net.minecraftforge.common.capabilities.CapabilityProvider;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.common.capabilities.Capability;

import net.minecraft.core.Direction;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Forge capability storage for the original KenCraft PlayerData codec.
 * Keeps the data schema shared with the original project; synchronization
 * packets and the remaining progression systems are migrated separately.
 */
@Mod.EventBusSubscriber(modid = "kencraft", bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ForgePlayerData {
    public static final Capability<PlayerData> PLAYER_DATA =
            CapabilityManager.get(new CapabilityToken<>() {});

    private static final ResourceLocation KEY =
            ResourceLocation.fromNamespaceAndPath("kencraft", "player_data");

    private ForgePlayerData() {}

    public static void register(RegisterCapabilitiesEvent event) {
        event.register(PlayerData.class);
    }

    @SubscribeEvent
    public static void attach(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof Player) {
            event.addCapability(KEY, new Provider());
        }
    }

    @SubscribeEvent
    public static void clonePlayer(PlayerEvent.Clone event) {
        event.getOriginal().reviveCaps();
        event.getOriginal().getCapability(PLAYER_DATA).ifPresent(data ->
                event.getEntity().getCapability(PLAYER_DATA).ifPresent(copy -> copy.set(data)));
        event.getOriginal().invalidateCaps();
    }

    public static PlayerData get(Player player) {
        return player.getCapability(PLAYER_DATA).orElse(PlayerData.DEFAULT);
    }

    public static void set(Player player, PlayerData value) {
        player.getCapability(PLAYER_DATA).ifPresent(data -> data.set(value));
    }

    private static final class Provider implements ICapabilitySerializable<CompoundTag> {
        private PlayerData value = PlayerData.DEFAULT;
        private final LazyOptional<PlayerData> optional = LazyOptional.of(() -> new Value());

        @Override
        public <T> LazyOptional<T> getCapability(Capability<T> capability, @Nullable Direction side) {
            return capability == PLAYER_DATA ? optional.cast() : LazyOptional.empty();
        }

        @Override
        public CompoundTag serializeNBT(HolderLookup.Provider registries) {
            return PlayerData.CODEC.encodeStart(NbtOps.INSTANCE, value)
                    .result().filter(CompoundTag.class::isInstance)
                    .map(CompoundTag.class::cast).orElseGet(CompoundTag::new);
        }

        @Override
        public void deserializeNBT(HolderLookup.Provider registries, CompoundTag tag) {
            value = PlayerData.CODEC.parse(NbtOps.INSTANCE, tag).result().orElse(PlayerData.DEFAULT);
        }

        private final class Value extends PlayerDataHolder {
            @Override public PlayerData get() { return value; }
            @Override public void set(PlayerData next) { value = next == null ? PlayerData.DEFAULT : next; }
        }
    }

    private abstract static class PlayerDataHolder {
        abstract PlayerData get();
        abstract void set(PlayerData value);
    }
}
