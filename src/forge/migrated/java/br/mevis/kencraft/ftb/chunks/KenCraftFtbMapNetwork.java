package br.mevis.kencraft.ftb.chunks;

import br.mevis.kencraft.ftb.teams.KenCraftFtbTeamsData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

/**
 * Server-authoritative map snapshot transport for the KenCraft FTB Chunks map.
 */
public final class KenCraftFtbMapNetwork {
    private static final String PROTOCOL = "1";
    private static final int MAX_CLAIMS = 4096;
    private static final int MAX_WAYPOINTS = 512;

    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            ResourceLocation.fromNamespaceAndPath("kencraft", "ftb_chunks_map"),
            () -> PROTOCOL,
            PROTOCOL::equals,
            PROTOCOL::equals
    );

    private static boolean registered;

    private KenCraftFtbMapNetwork() {
    }

    public static synchronized void register() {
        if (registered) return;

        CHANNEL.registerMessage(0, MapRequestPacket.class,
                MapRequestPacket::encode, MapRequestPacket::decode, MapRequestPacket::handle,
                Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(1, MapDataPacket.class,
                MapDataPacket::encode, MapDataPacket::decode, MapDataPacket::handle,
                Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT));

        registered = true;
    }

    public static void requestMap() {
        if (registered) CHANNEL.sendToServer(new MapRequestPacket());
    }

    private static void sendSnapshot(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null) return;

        KenCraftFtbChunksData chunks = KenCraftFtbChunksData.get(server);
        KenCraftFtbTeamsData teams = KenCraftFtbTeamsData.get(server);
        String dimension = player.serverLevel().dimension().location().toString();
        ChunkPos playerChunk = new ChunkPos(player.blockPosition());

        List<ClaimMarker> claims = chunks.getClaims().stream()
                .filter(claim -> dimension.equals(claim.dimension()))
                .sorted(Comparator.comparingLong(claim ->
                        squaredDistance(claim.chunkX(), claim.chunkZ(), playerChunk.x, playerChunk.z)))
                .limit(MAX_CLAIMS)
                .map(claim -> {
                    KenCraftFtbTeamsData.Team team = claim.teamId() == null
                            ? null : teams.getTeam(claim.teamId());
                    String owner = server.getProfileCache().get(claim.ownerId())
                            .map(profile -> profile.getName())
                            .orElse("Jogador desconhecido");
                    return new ClaimMarker(
                            claim.chunkX(), claim.chunkZ(),
                            team == null ? 0x4A90D9 : team.getColor(),
                            team == null ? "Claim pessoal" : team.getName(),
                            owner, claim.forceLoaded()
                    );
                })
                .toList();

        List<WaypointMarker> waypoints = chunks.getWaypoints(player.getUUID()).stream()
                .filter(point -> dimension.equals(point.dimension()))
                .limit(MAX_WAYPOINTS)
                .map(point -> new WaypointMarker(point.name(), point.x(), point.z(),
                        point.color(), point.deathPoint()))
                .toList();

        MapSnapshot snapshot = new MapSnapshot(dimension, playerChunk.x, playerChunk.z,
                claims, waypoints);
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new MapDataPacket(snapshot));
    }

    private static long squaredDistance(int x1, int z1, int x2, int z2) {
        long dx = (long) x1 - x2;
        long dz = (long) z1 - z2;
        return dx * dx + dz * dz;
    }

    public record MapSnapshot(String dimension, int playerChunkX, int playerChunkZ,
                              List<ClaimMarker> claims, List<WaypointMarker> waypoints) {
        public MapSnapshot {
            claims = List.copyOf(claims);
            waypoints = List.copyOf(waypoints);
        }
    }

    public record ClaimMarker(int chunkX, int chunkZ, int color,
                              String teamName, String ownerName, boolean forceLoaded) {
    }

    public record WaypointMarker(String name, double x, double z, int color, boolean deathPoint) {
    }

    private static final class MapRequestPacket {
        private static void encode(MapRequestPacket packet, FriendlyByteBuf buffer) {
        }

        private static MapRequestPacket decode(FriendlyByteBuf buffer) {
            return new MapRequestPacket();
        }

        private static void handle(MapRequestPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
            NetworkEvent.Context context = contextSupplier.get();
            context.enqueueWork(() -> {
                ServerPlayer player = context.getSender();
                if (player != null) sendSnapshot(player);
            });
            context.setPacketHandled(true);
        }
    }

    private static final class MapDataPacket {
        private final MapSnapshot snapshot;

        private MapDataPacket(MapSnapshot snapshot) {
            this.snapshot = snapshot;
        }

        private static void encode(MapDataPacket packet, FriendlyByteBuf buffer) {
            MapSnapshot data = packet.snapshot;
            buffer.writeUtf(data.dimension(), 128);
            buffer.writeInt(data.playerChunkX());
            buffer.writeInt(data.playerChunkZ());

            buffer.writeVarInt(data.claims().size());
            for (ClaimMarker claim : data.claims()) {
                buffer.writeInt(claim.chunkX());
                buffer.writeInt(claim.chunkZ());
                buffer.writeInt(claim.color());
                buffer.writeUtf(claim.teamName(), 64);
                buffer.writeUtf(claim.ownerName(), 64);
                buffer.writeBoolean(claim.forceLoaded());
            }

            buffer.writeVarInt(data.waypoints().size());
            for (WaypointMarker waypoint : data.waypoints()) {
                buffer.writeUtf(waypoint.name(), 32);
                buffer.writeDouble(waypoint.x());
                buffer.writeDouble(waypoint.z());
                buffer.writeInt(waypoint.color());
                buffer.writeBoolean(waypoint.deathPoint());
            }
        }

        private static MapDataPacket decode(FriendlyByteBuf buffer) {
            String dimension = buffer.readUtf(128);
            int playerChunkX = buffer.readInt();
            int playerChunkZ = buffer.readInt();

            int claimCount = boundedCount(buffer.readVarInt(), MAX_CLAIMS);
            java.util.ArrayList<ClaimMarker> claims = new java.util.ArrayList<>(claimCount);
            for (int i = 0; i < claimCount; i++) {
                claims.add(new ClaimMarker(
                        buffer.readInt(), buffer.readInt(), buffer.readInt(),
                        buffer.readUtf(64), buffer.readUtf(64), buffer.readBoolean()
                ));
            }

            int waypointCount = boundedCount(buffer.readVarInt(), MAX_WAYPOINTS);
            java.util.ArrayList<WaypointMarker> waypoints = new java.util.ArrayList<>(waypointCount);
            for (int i = 0; i < waypointCount; i++) {
                waypoints.add(new WaypointMarker(
                        buffer.readUtf(32), buffer.readDouble(), buffer.readDouble(),
                        buffer.readInt(), buffer.readBoolean()
                ));
            }

            return new MapDataPacket(new MapSnapshot(
                    dimension, playerChunkX, playerChunkZ, claims, waypoints));
        }

        private static int boundedCount(int count, int maximum) {
            if (count < 0 || count > maximum) {
                throw new IllegalArgumentException("Quantidade inválida de marcadores do mapa: " + count);
            }
            return count;
        }

        private static void handle(MapDataPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
            NetworkEvent.Context context = contextSupplier.get();
            context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(
                    Dist.CLIENT, () -> () -> KenCraftFtbMapClientHandler.receive(packet.snapshot)));
            context.setPacketHandled(true);
        }
    }
}
