package br.mevis.kencraft.ftb.teams;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Persistent server-side data for KenCraft FTB Teams.
 *
 * This data model is intentionally independent of FTB source code. It stores
 * the documented team concepts needed by Teams and by the later Chunks port:
 * team identity/type, owner, members, invitations, allies, visibility,
 * description, colour and chunk-protection preferences.
 */
public final class KenCraftFtbTeamsData extends SavedData {
    private static final String DATA_NAME = "kencraft_ftb_teams";

    private static final Factory<KenCraftFtbTeamsData> FACTORY = new Factory<>(
            KenCraftFtbTeamsData::new,
            KenCraftFtbTeamsData::load,
            DataFixTypes.LEVEL
    );

    private final Map<UUID, Team> teams = new LinkedHashMap<>();

    private KenCraftFtbTeamsData() {
    }

    public static KenCraftFtbTeamsData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(FACTORY, DATA_NAME);
    }

    public Collection<Team> getTeams() {
        return teams.values().stream()
                .sorted(Comparator.comparing(Team::getName, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    public Collection<Team> getTeams(TeamType type) {
        return teams.values().stream()
                .filter(team -> team.getType() == type)
                .sorted(Comparator.comparing(Team::getName, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    public Team getTeam(UUID teamId) {
        return teams.get(teamId);
    }

    public Team getTeamByName(String name) {
        if (name == null) {
            return null;
        }

        String normalized = normalizeName(name);
        return teams.values().stream()
                .filter(team -> normalizeName(team.getName()).equals(normalized))
                .findFirst()
                .orElse(null);
    }

    public Team getTeamForPlayer(UUID playerId) {
        return teams.values().stream()
                .filter(team -> team.getType() == TeamType.PARTY && team.getMembers().contains(playerId))
                .findFirst()
                .orElse(null);
    }

    public Team createParty(String name, UUID ownerId) {
        if (!isValidName(name) || getTeamByName(name) != null || getTeamForPlayer(ownerId) != null) {
            return null;
        }

        Team team = new Team(UUID.randomUUID(), TeamType.PARTY, name.trim(), ownerId);
        team.members.add(ownerId);
        teams.put(team.id, team);
        setDirty();
        return team;
    }

    public Team createServerTeam(String name) {
        if (!isValidName(name) || getTeamByName(name) != null) {
            return null;
        }

        Team team = new Team(UUID.randomUUID(), TeamType.SERVER, name.trim(), null);
        teams.put(team.id, team);
        setDirty();
        return team;
    }

    public boolean deleteTeam(UUID teamId) {
        if (teams.remove(teamId) == null) {
            return false;
        }
        setDirty();
        return true;
    }

    public boolean invite(Team team, UUID playerId) {
        if (team == null || team.type != TeamType.PARTY || team.members.contains(playerId)) {
            return false;
        }

        boolean changed = team.invitations.add(playerId);
        if (changed) {
            setDirty();
        }
        return changed;
    }

    public boolean join(Team team, UUID playerId) {
        if (team == null || team.type != TeamType.PARTY || getTeamForPlayer(playerId) != null) {
            return false;
        }

        if (!team.openToJoin && !team.invitations.contains(playerId)) {
            return false;
        }

        team.invitations.remove(playerId);
        team.members.add(playerId);
        setDirty();
        return true;
    }

    public boolean removeMember(Team team, UUID playerId) {
        if (team == null || team.type != TeamType.PARTY || playerId.equals(team.ownerId)) {
            return false;
        }

        boolean changed = team.members.remove(playerId);
        if (changed) {
            team.invitations.remove(playerId);
            team.roles.remove(playerId);
            setDirty();
        }
        return changed;
    }

    public boolean transferOwnership(Team team, UUID newOwnerId) {
        if (team == null || team.type != TeamType.PARTY || !team.members.contains(newOwnerId)) {
            return false;
        }

        UUID formerOwnerId = team.ownerId;
        team.ownerId = newOwnerId;
        team.roles.remove(formerOwnerId);
        team.roles.remove(newOwnerId);
        setDirty();
        return true;
    }

    public boolean setRole(Team team, UUID memberId, TeamRole role) {
        if (team == null || team.type != TeamType.PARTY || memberId == null || role == null
                || role == TeamRole.OWNER || !team.members.contains(memberId)
                || memberId.equals(team.ownerId)) {
            return false;
        }

        TeamRole currentRole = team.getRole(memberId);
        if (currentRole == role) {
            return false;
        }
        if (role == TeamRole.MEMBER) {
            team.roles.remove(memberId);
        } else {
            team.roles.put(memberId, role);
        }
        setDirty();
        return true;
    }

    public boolean setOpenToJoin(Team team, boolean open) {
        if (team == null || team.type != TeamType.PARTY || team.openToJoin == open) {
            return false;
        }

        team.openToJoin = open;
        setDirty();
        return true;
    }

    public boolean setDescription(Team team, String description) {
        if (team == null || team.type != TeamType.PARTY || description == null) {
            return false;
        }

        String clean = description.trim();
        if (clean.length() > 256 || clean.equals(team.description)) {
            return false;
        }

        team.description = clean;
        setDirty();
        return true;
    }

    public boolean addAlly(Team team, UUID alliedTeamId) {
        if (team == null || team.type != TeamType.PARTY || alliedTeamId.equals(team.id)) {
            return false;
        }

        Team ally = teams.get(alliedTeamId);
        if (ally == null || ally.type != TeamType.PARTY) {
            return false;
        }

        boolean changed = team.allies.add(alliedTeamId);
        boolean reverseChanged = ally.allies.add(team.id);
        if (changed || reverseChanged) {
            setDirty();
        }
        return changed || reverseChanged;
    }

    public boolean removeAlly(Team team, UUID alliedTeamId) {
        if (team == null) {
            return false;
        }

        boolean changed = team.allies.remove(alliedTeamId);
        Team ally = teams.get(alliedTeamId);
        boolean reverseChanged = ally != null && ally.allies.remove(team.id);
        if (changed || reverseChanged) {
            setDirty();
        }
        return changed || reverseChanged;
    }

    public boolean setColor(Team team, int color) {
        if (team == null || team.type != TeamType.PARTY) {
            return false;
        }
        int normalized = color & 0xFFFFFF;
        if (team.color == normalized) {
            return false;
        }
        team.color = normalized;
        setDirty();
        return true;
    }

    public boolean setProtectionRule(Team team, ProtectionRule rule, boolean enabled) {
        if (team == null || team.type != TeamType.PARTY || rule == null) {
            return false;
        }

        boolean current = switch (rule) {
            case MOB_GRIEFING -> team.mobGriefing;
            case BLOCK_BREAKING -> team.blockBreaking;
            case BLOCK_PLACING -> team.blockPlacing;
            case BLOCK_INTERACTION -> team.blockInteraction;
        };
        if (current == enabled) {
            return false;
        }

        switch (rule) {
            case MOB_GRIEFING -> team.mobGriefing = enabled;
            case BLOCK_BREAKING -> team.blockBreaking = enabled;
            case BLOCK_PLACING -> team.blockPlacing = enabled;
            case BLOCK_INTERACTION -> team.blockInteraction = enabled;
        }
        setDirty();
        return true;
    }

    public static boolean isValidName(String name) {
        if (name == null) {
            return false;
        }

        String clean = name.trim();
        return !clean.isEmpty() && clean.length() <= 32;
    }

    private static String normalizeName(String name) {
        return name.trim().toLowerCase(Locale.ROOT);
    }

    private static KenCraftFtbTeamsData load(CompoundTag root, HolderLookup.Provider registries) {
        KenCraftFtbTeamsData data = new KenCraftFtbTeamsData();
        ListTag storedTeams = root.getList("teams", Tag.TAG_COMPOUND);

        for (int i = 0; i < storedTeams.size(); i++) {
            CompoundTag storedTeam = storedTeams.getCompound(i);
            try {
                UUID id = UUID.fromString(storedTeam.getString("id"));
                TeamType type = TeamType.valueOf(storedTeam.getString("type"));
                String name = storedTeam.getString("name");
                UUID owner = storedTeam.contains("owner")
                        ? UUID.fromString(storedTeam.getString("owner"))
                        : null;

                if (!isValidName(name)) {
                    continue;
                }

                Team team = new Team(id, type, name, owner);
                team.description = storedTeam.getString("description");
                team.openToJoin = storedTeam.getBoolean("open_to_join");
                team.color = storedTeam.contains("color") ? storedTeam.getInt("color") : 0xFFFFFF;
                team.mobGriefing = !storedTeam.contains("mob_griefing") || storedTeam.getBoolean("mob_griefing");
                team.blockBreaking = !storedTeam.contains("block_breaking") || storedTeam.getBoolean("block_breaking");
                team.blockPlacing = !storedTeam.contains("block_placing") || storedTeam.getBoolean("block_placing");
                team.blockInteraction = !storedTeam.contains("block_interaction") || storedTeam.getBoolean("block_interaction");

                readUuids(storedTeam, "members", team.members);
                readUuids(storedTeam, "invitations", team.invitations);
                readUuids(storedTeam, "allies", team.allies);
                if (type == TeamType.PARTY && owner != null) {
                    team.members.add(owner);
                }

                ListTag storedRoles = storedTeam.getList("roles", Tag.TAG_COMPOUND);
                for (int roleIndex = 0; roleIndex < storedRoles.size(); roleIndex++) {
                    CompoundTag roleTag = storedRoles.getCompound(roleIndex);
                    try {
                        UUID memberId = UUID.fromString(roleTag.getString("player"));
                        TeamRole role = TeamRole.valueOf(roleTag.getString("role"));
                        if (type == TeamType.PARTY && team.members.contains(memberId)
                                && !memberId.equals(owner) && role == TeamRole.OFFICER) {
                            team.roles.put(memberId, role);
                        }
                    } catch (IllegalArgumentException ignored) {
                        // Ignore invalid role entries without discarding the team.
                    }
                }

                data.teams.put(id, team);
            } catch (IllegalArgumentException ignored) {
                // Ignore malformed entries while preserving every valid team.
            }
        }

        return data;
    }

    @Override
    public CompoundTag save(CompoundTag root, HolderLookup.Provider registries) {
        ListTag storedTeams = new ListTag();

        for (Team team : teams.values()) {
            CompoundTag storedTeam = new CompoundTag();
            storedTeam.putString("id", team.id.toString());
            storedTeam.putString("type", team.type.name());
            storedTeam.putString("name", team.name);
            if (team.ownerId != null) {
                storedTeam.putString("owner", team.ownerId.toString());
            }
            storedTeam.putString("description", team.description);
            storedTeam.putBoolean("open_to_join", team.openToJoin);
            storedTeam.putInt("color", team.color);
            storedTeam.putBoolean("mob_griefing", team.mobGriefing);
            storedTeam.putBoolean("block_breaking", team.blockBreaking);
            storedTeam.putBoolean("block_placing", team.blockPlacing);
            storedTeam.putBoolean("block_interaction", team.blockInteraction);
            writeUuids(storedTeam, "members", team.members);
            writeUuids(storedTeam, "invitations", team.invitations);
            writeUuids(storedTeam, "allies", team.allies);
            ListTag storedRoles = new ListTag();
            for (Map.Entry<UUID, TeamRole> entry : team.roles.entrySet()) {
                CompoundTag roleTag = new CompoundTag();
                roleTag.putString("player", entry.getKey().toString());
                roleTag.putString("role", entry.getValue().name());
                storedRoles.add(roleTag);
            }
            storedTeam.put("roles", storedRoles);
            storedTeams.add(storedTeam);
        }

        root.put("teams", storedTeams);
        return root;
    }

    private static void readUuids(CompoundTag parent, String key, Set<UUID> destination) {
        ListTag values = parent.getList(key, Tag.TAG_STRING);
        for (int i = 0; i < values.size(); i++) {
            try {
                destination.add(UUID.fromString(values.getString(i)));
            } catch (IllegalArgumentException ignored) {
                // Skip invalid UUIDs from older or manually edited world data.
            }
        }
    }

    private static void writeUuids(CompoundTag parent, String key, Collection<UUID> values) {
        ListTag list = new ListTag();
        for (UUID value : values) {
            list.add(StringTag.valueOf(value.toString()));
        }
        parent.put(key, list);
    }

    public enum TeamType {
        PARTY,
        SERVER
    }

    public enum TeamRole {
        OWNER("Líder"),
        OFFICER("Oficial"),
        MEMBER("Membro");

        private final String displayName;

        TeamRole(String displayName) {
            this.displayName = displayName;
        }

        public String displayName() {
            return displayName;
        }
    }

    public enum ProtectionRule {
        MOB_GRIEFING("mob griefing"),
        BLOCK_BREAKING("quebra de blocos"),
        BLOCK_PLACING("colocação de blocos"),
        BLOCK_INTERACTION("interação com blocos");

        private final String displayName;

        ProtectionRule(String displayName) {
            this.displayName = displayName;
        }

        public String displayName() {
            return displayName;
        }
    }

    public static final class Team {
        private final UUID id;
        private final TeamType type;
        private final String name;
        private UUID ownerId;
        private String description = "";
        private boolean openToJoin;
        private int color = 0xFFFFFF;
        private boolean mobGriefing = true;
        private boolean blockBreaking = true;
        private boolean blockPlacing = true;
        private boolean blockInteraction = true;
        private final Set<UUID> members = new LinkedHashSet<>();
        private final Set<UUID> invitations = new LinkedHashSet<>();
        private final Map<UUID, TeamRole> roles = new LinkedHashMap<>();
        private final Set<UUID> allies = new LinkedHashSet<>();

        private Team(UUID id, TeamType type, String name, UUID ownerId) {
            this.id = id;
            this.type = type;
            this.name = name;
            this.ownerId = ownerId;
        }

        public UUID getId() { return id; }
        public TeamType getType() { return type; }
        public String getName() { return name; }
        public UUID getOwnerId() { return ownerId; }
        public TeamRole getRole(UUID playerId) {
            if (playerId != null && playerId.equals(ownerId)) return TeamRole.OWNER;
            return roles.getOrDefault(playerId, TeamRole.MEMBER);
        }
        public boolean canInvite(UUID playerId) {
            return type == TeamType.PARTY && members.contains(playerId)
                    && getRole(playerId) != TeamRole.MEMBER;
        }
        public boolean canManageSettings(UUID playerId) {
            return canInvite(playerId);
        }
        public boolean canManageAlliances(UUID playerId) {
            return canInvite(playerId);
        }
        public boolean canKick(UUID actorId, UUID targetId) {
            if (type != TeamType.PARTY || actorId == null || targetId == null
                    || actorId.equals(targetId) || !members.contains(actorId) || !members.contains(targetId)) {
                return false;
            }
            TeamRole actorRole = getRole(actorId);
            TeamRole targetRole = getRole(targetId);
            return (actorRole == TeamRole.OWNER && targetRole != TeamRole.OWNER)
                    || (actorRole == TeamRole.OFFICER && targetRole == TeamRole.MEMBER);
        }
        public String getDescription() { return description; }
        public boolean isOpenToJoin() { return openToJoin; }
        public int getColor() { return color; }
        public Set<UUID> getMembers() { return Set.copyOf(members); }
        public Set<UUID> getInvitations() { return Set.copyOf(invitations); }
        public Set<UUID> getAllies() { return Set.copyOf(allies); }
        public boolean allowsMobGriefing() { return mobGriefing; }
        public boolean allowsBlockBreaking() { return blockBreaking; }
        public boolean allowsBlockPlacing() { return blockPlacing; }
        public boolean allowsBlockInteraction() { return blockInteraction; }
    }
}
