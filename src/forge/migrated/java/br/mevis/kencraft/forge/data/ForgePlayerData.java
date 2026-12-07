package br.mevis.kencraft.forge.data;

import br.mevis.kencraft.data.PlayerData;
import net.minecraft.core.Direction;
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
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.Nullable;

/** Forge persistence adapter for the original KenCraft PlayerData schema. */
@Mod.EventBusSubscriber(modid = "kencraft", bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ForgePlayerData {
    public interface Access {
        PlayerData get();
        void set(PlayerData value);
    }

    public static final Capability<Access> PLAYER_DATA =
            CapabilityManager.get(new CapabilityToken<>() {});

    private static final ResourceLocation KEY =
            ResourceLocation.fromNamespaceAndPath("kencraft", "player_data");

    private ForgePlayerData() {}

    public static void register(RegisterCapabilitiesEvent event) {
        event.register(Access.class);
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
                event.getEntity().getCapability(PLAYER_DATA).ifPresent(copy -> copy.set(data.get())));
        event.getOriginal().invalidateCaps();
    }

    public static PlayerData get(Player player) {
        return player.getCapability(PLAYER_DATA).map(Access::get).orElse(PlayerData.DEFAULT);
    }

    public static void set(Player player, PlayerData value) {
        player.getCapability(PLAYER_DATA).ifPresent(data -> data.set(value));
    }

    private static final class Provider implements Access, ICapabilitySerializable<CompoundTag> {
        private PlayerData value = PlayerData.DEFAULT;
        private final LazyOptional<Access> optional = LazyOptional.of(() -> this);

        @Override
        public PlayerData get() {
            return value;
        }

        @Override
        public void set(PlayerData value) {
            this.value = value == null ? PlayerData.DEFAULT : value;
        }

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
    }
}
