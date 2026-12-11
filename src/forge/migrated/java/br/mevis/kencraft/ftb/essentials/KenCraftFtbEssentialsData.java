package br.mevis.kencraft.ftb.essentials;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public final class KenCraftFtbEssentialsData extends SavedData {
    private static final String DATA_NAME = "kencraft_ftb_essentials";
    public static final int DEFAULT_HOME_LIMIT = 1;
    private static final Factory<KenCraftFtbEssentialsData> FACTORY = new Factory<>(
            KenCraftFtbEssentialsData::new, KenCraftFtbEssentialsData::load, DataFixTypes.LEVEL);

    private final Map<UUID, Map<String, Location>> homes = new LinkedHashMap<>();
    private final Map<String, Location> warps = new LinkedHashMap<>();
    private final Map<UUID, Deque<Location>> backHistory = new LinkedHashMap<>();
    private final Map<String, Kit> kits = new LinkedHashMap<>();
    private final Map<String, Long> kitCooldowns = new LinkedHashMap<>();
    private Location spawn;

    private KenCraftFtbEssentialsData() {
    }

    public static KenCraftFtbEssentialsData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(FACTORY, DATA_NAME);
    }

    public boolean setHome(UUID playerId, String name, Location location) {
        String key = normalize(name);
        Map<String, Location> playerHomes = homes.computeIfAbsent(playerId, ignored -> new LinkedHashMap<>());
        if (!validName(name) || (!playerHomes.containsKey(key) && playerHomes.size() >= DEFAULT_HOME_LIMIT)) return false;
        playerHomes.put(key, location);
        setDirty();
        return true;
    }

    public Location getHome(UUID playerId, String name) {
        Map<String, Location> playerHomes = homes.get(playerId);
        return playerHomes == null ? null : playerHomes.get(normalize(name));
    }

    public List<String> getHomes(UUID playerId) {
        Map<String, Location> playerHomes = homes.get(playerId);
        if (playerHomes == null) return List.of();
        return playerHomes.keySet().stream().sorted().toList();
    }

    public boolean deleteHome(UUID playerId, String name) {
        Map<String, Location> playerHomes = homes.get(playerId);
        if (playerHomes == null) return false;
        boolean removed = playerHomes.remove(normalize(name)) != null;
        if (playerHomes.isEmpty()) homes.remove(playerId);
        if (removed) setDirty();
        return removed;
    }

    public Location getSpawn() {
        return spawn;
    }

    public void setSpawn(Location location) {
        spawn = location;
        setDirty();
    }

    public boolean setWarp(String name, Location location) {
        if (!validName(name)) return false;
        warps.put(normalize(name), location);
        setDirty();
        return true;
    }

    public Location getWarp(String name) {
        return warps.get(normalize(name));
    }

    public boolean deleteWarp(String name) {
        boolean removed = warps.remove(normalize(name)) != null;
        if (removed) setDirty();
        return removed;
    }

    public List<String> getWarps() {
        return warps.keySet().stream().sorted().toList();
    }

    public void pushBack(UUID playerId, Location location) {
        Deque<Location> history = backHistory.computeIfAbsent(playerId, ignored -> new ArrayDeque<>());
        history.addFirst(location);
        while (history.size() > 10) history.removeLast();
        setDirty();
    }

    public Location popBack(UUID playerId) {
        Deque<Location> history = backHistory.get(playerId);
        if (history == null || history.isEmpty()) return null;
        Location next = history.removeFirst();
        if (history.isEmpty()) backHistory.remove(playerId);
        setDirty();
        return next;
    }

    public boolean createKit(String name, long cooldownSeconds, List<CompoundTag> items) {
        String key = normalize(name);
        if (!validName(name) || items.isEmpty()) return false;
        kits.put(key, new Kit(name.trim(), Math.max(0, cooldownSeconds), false, items));
        setDirty();
        return true;
    }

    public Kit getKit(String name) {
        return kits.get(normalize(name));
    }

    public Collection<Kit> getKits() {
        return kits.values().stream().sorted(Comparator.comparing(Kit::name,
                String.CASE_INSENSITIVE_ORDER)).toList();
    }

    public boolean deleteKit(String name) {
        Kit removed = kits.remove(normalize(name));
        if (removed == null) return false;
        kitCooldowns.keySet().removeIf(key -> key.startsWith(normalize(name) + "|"));
        setDirty();
        return true;
    }

    public boolean setKitCooldown(String name, long cooldownSeconds) {
        Kit kit = getKit(name);
        if (kit == null) return false;
        kit.cooldownSeconds = Math.max(0, cooldownSeconds);
        setDirty();
        return true;
    }

    public boolean setKitAutoGrant(String name, boolean enabled) {
        Kit kit = getKit(name);
        if (kit == null || kit.autoGrant == enabled) return false;
        kit.autoGrant = enabled;
        setDirty();
        return true;
    }

    public boolean canUseKit(String name, UUID playerId) {
        Kit kit = getKit(name);
        if (kit == null) return false;
        long readyAt = kitCooldowns.getOrDefault(normalize(name) + "|" + playerId, 0L);
        return System.currentTimeMillis() >= readyAt;
    }

    public long remainingKitCooldown(String name, UUID playerId) {
        return Math.max(0L, kitCooldowns.getOrDefault(normalize(name) + "|" + playerId, 0L)
                - System.currentTimeMillis());
    }

    public boolean resetKitCooldown(String name, UUID playerId) {
        String key = normalize(name) + "|" + playerId;
        boolean changed = kitCooldowns.remove(key) != null;
        if (changed) setDirty();
        return changed;
    }

    public void markKitUsed(String name, UUID playerId) {
        Kit kit = getKit(name);
        if (kit == null) return;
        kitCooldowns.put(normalize(name) + "|" + playerId,
                System.currentTimeMillis() + kit.cooldownSeconds * 1000L);
        setDirty();
    }

    public List<Kit> getAutoGrantKits() {
        return kits.values().stream().filter(Kit::autoGrant).toList();
    }

    public static boolean validName(String name) {
        return name != null && !name.trim().isEmpty() && name.trim().length() <= 32
                && name.matches("[A-Za-z0-9_ -]+");
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }

    public static Location capture(ServerPlayer player) {
        return new Location(player.serverLevel().dimension().location().toString(),
                player.getX(), player.getY(), player.getZ(), player.getYRot(), player.getXRot());
    }

    private static void writeLocation(CompoundTag tag, String name, Location location) {
        CompoundTag stored = new CompoundTag();
        stored.putString("dimension", location.dimension);
        stored.putDouble("x", location.x);
        stored.putDouble("y", location.y);
        stored.putDouble("z", location.z);
        stored.putFloat("yaw", location.yaw);
        stored.putFloat("pitch", location.pitch);
        tag.put(name, stored);
    }

    private static Location readLocation(CompoundTag tag) {
        return new Location(tag.getString("dimension"), tag.getDouble("x"), tag.getDouble("y"),
                tag.getDouble("z"), tag.getFloat("yaw"), tag.getFloat("pitch"));
    }

    private static KenCraftFtbEssentialsData load(CompoundTag root, HolderLookup.Provider registries) {
        KenCraftFtbEssentialsData data = new KenCraftFtbEssentialsData();
        if (root.contains("spawn", Tag.TAG_COMPOUND)) data.spawn = readLocation(root.getCompound("spawn"));

        ListTag storedHomes = root.getList("homes", Tag.TAG_COMPOUND);
        for (int i = 0; i < storedHomes.size(); i++) {
            CompoundTag tag = storedHomes.getCompound(i);
            try {
                UUID owner = UUID.fromString(tag.getString("owner"));
                data.homes.computeIfAbsent(owner, ignored -> new LinkedHashMap<>())
                        .put(tag.getString("name"), readLocation(tag.getCompound("location")));
            } catch (IllegalArgumentException ignored) {
            }
        }

        ListTag storedWarps = root.getList("warps", Tag.TAG_COMPOUND);
        for (int i = 0; i < storedWarps.size(); i++) {
            CompoundTag tag = storedWarps.getCompound(i);
            data.warps.put(tag.getString("name"), readLocation(tag.getCompound("location")));
        }

        ListTag storedBack = root.getList("back", Tag.TAG_COMPOUND);
        for (int i = 0; i < storedBack.size(); i++) {
            CompoundTag tag = storedBack.getCompound(i);
            try {
                UUID owner = UUID.fromString(tag.getString("owner"));
                data.backHistory.computeIfAbsent(owner, ignored -> new ArrayDeque<>())
                        .addLast(readLocation(tag.getCompound("location")));
            } catch (IllegalArgumentException ignored) {
            }
        }

        ListTag storedKits = root.getList("kits", Tag.TAG_COMPOUND);
        for (int i = 0; i < storedKits.size(); i++) {
            CompoundTag tag = storedKits.getCompound(i);
            List<CompoundTag> items = new ArrayList<>();
            ListTag storedItems = tag.getList("items", Tag.TAG_COMPOUND);
            for (int j = 0; j < storedItems.size(); j++) items.add(storedItems.getCompound(j).copy());
            if (!items.isEmpty()) {
                Kit kit = new Kit(tag.getString("name"), tag.getLong("cooldown"),
                        tag.getBoolean("autogrant"), items);
                data.kits.put(normalize(kit.name), kit);
            }
        }

        ListTag storedCooldowns = root.getList("kit_cooldowns", Tag.TAG_COMPOUND);
        for (int i = 0; i < storedCooldowns.size(); i++) {
            CompoundTag tag = storedCooldowns.getCompound(i);
            data.kitCooldowns.put(tag.getString("key"), tag.getLong("ready_at"));
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag root, HolderLookup.Provider registries) {
        if (spawn != null) writeLocation(root, "spawn", spawn);

        ListTag storedHomes = new ListTag();
        homes.forEach((owner, playerHomes) -> playerHomes.forEach((name, location) -> {
            CompoundTag tag = new CompoundTag();
            tag.putString("owner", owner.toString());
            tag.putString("name", name);
            writeLocation(tag, "location", location);
            storedHomes.add(tag);
        }));
        root.put("homes", storedHomes);

        ListTag storedWarps = new ListTag();
        warps.forEach((name, location) -> {
            CompoundTag tag = new CompoundTag();
            tag.putString("name", name);
            writeLocation(tag, "location", location);
            storedWarps.add(tag);
        });
        root.put("warps", storedWarps);

        ListTag storedBack = new ListTag();
        backHistory.forEach((owner, history) -> history.forEach(location -> {
            CompoundTag tag = new CompoundTag();
            tag.putString("owner", owner.toString());
            writeLocation(tag, "location", location);
            storedBack.add(tag);
        }));
        root.put("back", storedBack);

        ListTag storedKits = new ListTag();
        for (Kit kit : kits.values()) {
            CompoundTag tag = new CompoundTag();
            tag.putString("name", kit.name);
            tag.putLong("cooldown", kit.cooldownSeconds);
            tag.putBoolean("autogrant", kit.autoGrant);
            ListTag items = new ListTag();
            kit.items.forEach(item -> items.add(item.copy()));
            tag.put("items", items);
            storedKits.add(tag);
        }
        root.put("kits", storedKits);

        ListTag storedCooldowns = new ListTag();
        kitCooldowns.forEach((key, readyAt) -> {
            CompoundTag tag = new CompoundTag();
            tag.putString("key", key);
            tag.putLong("ready_at", readyAt);
            storedCooldowns.add(tag);
        });
        root.put("kit_cooldowns", storedCooldowns);
        return root;
    }

    public record Location(String dimension, double x, double y, double z, float yaw, float pitch) {
    }

    public static final class Kit {
        private final String name;
        private long cooldownSeconds;
        private boolean autoGrant;
        private final List<CompoundTag> items;
        private Kit(String name, long cooldownSeconds, boolean autoGrant, List<CompoundTag> items) {
            this.name = name;
            this.cooldownSeconds = cooldownSeconds;
            this.autoGrant = autoGrant;
            this.items = items.stream().map(CompoundTag::copy).toList();
        }
        public String name() { return name; }
        public long cooldownSeconds() { return cooldownSeconds; }
        public boolean autoGrant() { return autoGrant; }
        public List<CompoundTag> items() { return items.stream().map(CompoundTag::copy).toList(); }
    }
}
