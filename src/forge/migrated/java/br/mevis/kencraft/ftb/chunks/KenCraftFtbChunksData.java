package br.mevis.kencraft.ftb.chunks;

import br.mevis.kencraft.ftb.teams.KenCraftFtbTeamsData;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class KenCraftFtbChunksData extends SavedData {
    private static final String DATA_NAME = "kencraft_ftb_chunks";
    public static final int DEFAULT_CLAIM_LIMIT = 100;
    public static final int DEFAULT_FORCE_LOAD_LIMIT = 25;
    private static final Factory<KenCraftFtbChunksData> FACTORY = new Factory<>(
            KenCraftFtbChunksData::new, KenCraftFtbChunksData::load, DataFixTypes.LEVEL);

    private final Map<String, Claim> claims = new LinkedHashMap<>();
    private final Map<String, Waypoint> waypoints = new LinkedHashMap<>();

    private KenCraftFtbChunksData() {
    }

    public static KenCraftFtbChunksData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(FACTORY, DATA_NAME);
    }

    public Collection<Claim> getClaims() {
        return List.copyOf(claims.values());
    }

    public Claim getClaim(ServerLevel level, ChunkPos pos) {
        return claims.get(key(level.dimension().location().toString(), pos.x, pos.z));
    }

    public List<Claim> getClaimsForPlayer(UUID playerId, KenCraftFtbTeamsData teams) {
        UUID playerTeam = teamIdForPlayer(playerId, teams);
        return claims.values().stream()
                .filter(claim -> claim.ownerId.equals(playerId)
                        || (claim.teamId != null && claim.teamId.equals(playerTeam)))
                .sorted(Comparator.comparing(Claim::dimension)
                        .thenComparingInt(Claim::chunkX).thenComparingInt(Claim::chunkZ))
                .toList();
    }

    public boolean claim(ServerLevel level, ChunkPos pos, UUID ownerId, UUID teamId) {
        String key = key(level.dimension().location().toString(), pos.x, pos.z);
        if (claims.containsKey(key)) {
            return false;
        }
        Claim claim = new Claim(level.dimension().location().toString(), pos.x, pos.z, ownerId, teamId, false);
        claims.put(key, claim);
        setDirty();
        return true;
    }

    public boolean unclaim(ServerLevel level, ChunkPos pos, UUID playerId,
                            KenCraftFtbTeamsData teams, boolean administrator) {
        String key = key(level.dimension().location().toString(), pos.x, pos.z);
        Claim claim = claims.get(key);
        if (claim == null || (!administrator && !ownsClaim(claim, playerId, teams))) {
            return false;
        }
        if (claim.forceLoaded) {
            level.setChunkForced(claim.chunkX, claim.chunkZ, false);
        }
        claims.remove(key);
        setDirty();
        return true;
    }

    public int unclaimAll(UUID playerId, KenCraftFtbTeamsData teams, MinecraftServer server) {
        List<Claim> owned = getClaimsForPlayer(playerId, teams);
        for (Claim claim : owned) {
            ServerLevel level = resolveLevel(server, claim.dimension);
            if (level != null && claim.forceLoaded) {
                level.setChunkForced(claim.chunkX, claim.chunkZ, false);
            }
            claims.remove(key(claim.dimension, claim.chunkX, claim.chunkZ));
        }
        if (!owned.isEmpty()) setDirty();
        return owned.size();
    }

    public int clearAll(MinecraftServer server) {
        int count = claims.size();
        for (Claim claim : claims.values()) {
            ServerLevel level = resolveLevel(server, claim.dimension);
            if (level != null && claim.forceLoaded) {
                level.setChunkForced(claim.chunkX, claim.chunkZ, false);
            }
        }
        claims.clear();
        if (count > 0) setDirty();
        return count;
    }

    public int countClaims(UUID ownerId, UUID teamId) {
        return (int) claims.values().stream().filter(claim ->
                teamId != null ? teamId.equals(claim.teamId) : ownerId.equals(claim.ownerId)).count();
    }

    public int countForced(UUID ownerId, UUID teamId) {
        return (int) claims.values().stream().filter(claim -> claim.forceLoaded &&
                (teamId != null ? teamId.equals(claim.teamId) : ownerId.equals(claim.ownerId))).count();
    }

    public boolean setForceLoaded(ServerLevel level, ChunkPos pos, UUID playerId,
                                  KenCraftFtbTeamsData teams, boolean forced) {
        Claim claim = getClaim(level, pos);
        if (claim == null || !ownsClaim(claim, playerId, teams) || claim.forceLoaded == forced) {
            return false;
        }
        if (forced && countForced(playerId, claim.teamId) >= DEFAULT_FORCE_LOAD_LIMIT) {
            return false;
        }
        level.setChunkForced(pos.x, pos.z, forced);
        claim.forceLoaded = forced;
        setDirty();
        return true;
    }

    public boolean canPlayerModify(ServerLevel level, net.minecraft.core.BlockPos pos,
                                   UUID playerId, KenCraftFtbTeamsData teams) {
        return canPlayerModify(level, pos, playerId, teams, ProtectionAction.BREAK);
    }

    public boolean canPlayerModify(ServerLevel level, net.minecraft.core.BlockPos pos,
                                   UUID playerId, KenCraftFtbTeamsData teams, ProtectionAction action) {
        Claim claim = getClaim(level, new ChunkPos(pos));
        if (claim == null) return true;
        if (claim.ownerId.equals(playerId)) return true;

        KenCraftFtbTeamsData.Team playerTeam = teams.getTeamForPlayer(playerId);
        if (claim.teamId == null || playerTeam == null) return false;
        if (claim.teamId.equals(playerTeam.getId())) return true;

        KenCraftFtbTeamsData.Team ownerTeam = teams.getTeam(claim.teamId);
        if (ownerTeam == null || !ownerTeam.getAllies().contains(playerTeam.getId())) return false;

        return switch (action) {
            case BREAK -> ownerTeam.allowsBlockBreaking();
            case PLACE -> ownerTeam.allowsBlockPlacing();
            case INTERACT -> ownerTeam.allowsBlockInteraction();
        };
    }

    public boolean blocksMobGriefing(ServerLevel level, net.minecraft.core.BlockPos pos,
                                     KenCraftFtbTeamsData teams) {
        Claim claim = getClaim(level, new ChunkPos(pos));
        if (claim == null || claim.teamId == null) return false;
        KenCraftFtbTeamsData.Team ownerTeam = teams.getTeam(claim.teamId);
        return ownerTeam != null && !ownerTeam.allowsMobGriefing();
    }

    public enum ProtectionAction {
        BREAK,
        PLACE,
        INTERACT
    }

    public boolean addWaypoint(UUID ownerId, String name, ServerLevel level, double x, double y,
                               double z, int color, boolean deathPoint) {
        String normalized = name.trim().toLowerCase(java.util.Locale.ROOT);
        if (normalized.isEmpty() || normalized.length() > 32) return false;
        String key = ownerId + "|" + normalized;
        if (waypoints.containsKey(key)) return false;
        waypoints.put(key, new Waypoint(ownerId, name.trim(), level.dimension().location().toString(),
                x, y, z, color, deathPoint));
        setDirty();
        return true;
    }

    public Waypoint getWaypoint(UUID ownerId, String name) {
        return waypoints.get(ownerId + "|" + name.trim().toLowerCase(java.util.Locale.ROOT));
    }

    public List<Waypoint> getWaypoints(UUID ownerId) {
        return waypoints.values().stream().filter(point -> point.ownerId.equals(ownerId))
                .sorted(Comparator.comparing(Waypoint::name, String.CASE_INSENSITIVE_ORDER)).toList();
    }

    public boolean removeWaypoint(UUID ownerId, String name) {
        boolean changed = waypoints.remove(ownerId + "|" + name.trim().toLowerCase(java.util.Locale.ROOT)) != null;
        if (changed) setDirty();
        return changed;
    }

    private static UUID teamIdForPlayer(UUID playerId, KenCraftFtbTeamsData teams) {
        KenCraftFtbTeamsData.Team team = teams.getTeamForPlayer(playerId);
        return team == null ? null : team.getId();
    }

    private static boolean ownsClaim(Claim claim, UUID playerId, KenCraftFtbTeamsData teams) {
        if (claim.ownerId.equals(playerId)) return true;
        UUID teamId = teamIdForPlayer(playerId, teams);
        return claim.teamId != null && claim.teamId.equals(teamId);
    }

    private static ServerLevel resolveLevel(MinecraftServer server, String dimension) {
        ResourceLocation location = ResourceLocation.tryParse(dimension);
        if (location == null) return null;
        return server.getLevel(ResourceKey.create(Registries.DIMENSION, location));
    }

    private static String key(String dimension, int x, int z) {
        return dimension + "|" + x + "|" + z;
    }

    private static KenCraftFtbChunksData load(CompoundTag root, HolderLookup.Provider registries) {
        KenCraftFtbChunksData data = new KenCraftFtbChunksData();
        ListTag storedClaims = root.getList("claims", Tag.TAG_COMPOUND);
        for (int i = 0; i < storedClaims.size(); i++) {
            CompoundTag tag = storedClaims.getCompound(i);
            try {
                String dimension = tag.getString("dimension");
                UUID owner = UUID.fromString(tag.getString("owner"));
                UUID team = tag.contains("team") ? UUID.fromString(tag.getString("team")) : null;
                Claim claim = new Claim(dimension, tag.getInt("x"), tag.getInt("z"),
                        owner, team, tag.getBoolean("forced"));
                data.claims.put(key(dimension, claim.chunkX, claim.chunkZ), claim);
            } catch (IllegalArgumentException ignored) {
            }
        }
        ListTag storedWaypoints = root.getList("waypoints", Tag.TAG_COMPOUND);
        for (int i = 0; i < storedWaypoints.size(); i++) {
            CompoundTag tag = storedWaypoints.getCompound(i);
            try {
                Waypoint point = new Waypoint(UUID.fromString(tag.getString("owner")),
                        tag.getString("name"), tag.getString("dimension"),
                        tag.getDouble("x"), tag.getDouble("y"), tag.getDouble("z"),
                        tag.getInt("color"), tag.getBoolean("death"));
                data.waypoints.put(point.ownerId + "|" + point.name.toLowerCase(java.util.Locale.ROOT), point);
            } catch (IllegalArgumentException ignored) {
            }
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag root, HolderLookup.Provider registries) {
        ListTag storedClaims = new ListTag();
        for (Claim claim : claims.values()) {
            CompoundTag tag = new CompoundTag();
            tag.putString("dimension", claim.dimension);
            tag.putInt("x", claim.chunkX);
            tag.putInt("z", claim.chunkZ);
            tag.putString("owner", claim.ownerId.toString());
            if (claim.teamId != null) tag.putString("team", claim.teamId.toString());
            tag.putBoolean("forced", claim.forceLoaded);
            storedClaims.add(tag);
        }
        root.put("claims", storedClaims);

        ListTag storedWaypoints = new ListTag();
        for (Waypoint point : waypoints.values()) {
            CompoundTag tag = new CompoundTag();
            tag.putString("owner", point.ownerId.toString());
            tag.putString("name", point.name);
            tag.putString("dimension", point.dimension);
            tag.putDouble("x", point.x);
            tag.putDouble("y", point.y);
            tag.putDouble("z", point.z);
            tag.putInt("color", point.color);
            tag.putBoolean("death", point.deathPoint);
            storedWaypoints.add(tag);
        }
        root.put("waypoints", storedWaypoints);
        return root;
    }

    public static final class Claim {
        private final String dimension;
        private final int chunkX;
        private final int chunkZ;
        private final UUID ownerId;
        private final UUID teamId;
        private boolean forceLoaded;

        private Claim(String dimension, int chunkX, int chunkZ, UUID ownerId, UUID teamId, boolean forceLoaded) {
            this.dimension = dimension;
            this.chunkX = chunkX;
            this.chunkZ = chunkZ;
            this.ownerId = ownerId;
            this.teamId = teamId;
            this.forceLoaded = forceLoaded;
        }
        public String dimension() { return dimension; }
        public int chunkX() { return chunkX; }
        public int chunkZ() { return chunkZ; }
        public UUID ownerId() { return ownerId; }
        public UUID teamId() { return teamId; }
        public boolean forceLoaded() { return forceLoaded; }
    }

    public record Waypoint(UUID ownerId, String name, String dimension, double x, double y,
                           double z, int color, boolean deathPoint) {
    }
}
