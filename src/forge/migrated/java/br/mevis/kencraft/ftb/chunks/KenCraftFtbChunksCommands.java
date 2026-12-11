package br.mevis.kencraft.ftb.chunks;

import br.mevis.kencraft.ftb.teams.KenCraftFtbTeamsData;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.UUID;

public final class KenCraftFtbChunksCommands {
    private KenCraftFtbChunksCommands() {
    }

    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("ftbchunks")
                .then(Commands.literal("claim")
                        .executes(context -> claim(context.getSource(), 0))
                        .then(Commands.argument("radius", IntegerArgumentType.integer(1, 1024))
                                .executes(context -> claim(context.getSource(),
                                        IntegerArgumentType.getInteger(context, "radius")))))
                .then(Commands.literal("unclaim")
                        .executes(context -> unclaim(context.getSource(), 0))
                        .then(Commands.argument("radius", IntegerArgumentType.integer(1, 1024))
                                .executes(context -> unclaim(context.getSource(),
                                        IntegerArgumentType.getInteger(context, "radius")))))
                .then(Commands.literal("unclaim_all")
                        .executes(context -> unclaimAll(context.getSource())))
                .then(Commands.literal("info")
                        .executes(context -> info(context.getSource())))
                .then(Commands.literal("load")
                        .executes(context -> load(context.getSource(), 0, true))
                        .then(Commands.argument("radius", IntegerArgumentType.integer(1, 1024))
                                .executes(context -> load(context.getSource(),
                                        IntegerArgumentType.getInteger(context, "radius"), true))))
                .then(Commands.literal("unload")
                        .executes(context -> load(context.getSource(), 0, false))
                        .then(Commands.argument("radius", IntegerArgumentType.integer(1, 1024))
                                .executes(context -> load(context.getSource(),
                                        IntegerArgumentType.getInteger(context, "radius"), false))))
                .then(Commands.literal("waypoint")
                        .then(Commands.literal("add")
                                .then(Commands.argument("name", StringArgumentType.word())
                                        .executes(context -> waypointAdd(context.getSource(),
                                                StringArgumentType.getString(context, "name")))))
                        .then(Commands.literal("list")
                                .executes(context -> waypointList(context.getSource())))
                        .then(Commands.literal("remove")
                                .then(Commands.argument("name", StringArgumentType.word())
                                        .executes(context -> waypointRemove(context.getSource(),
                                                StringArgumentType.getString(context, "name"))))))
                .then(Commands.literal("admin").requires(source -> source.hasPermission(2))
                        .then(Commands.literal("unclaim_everything")
                                .executes(context -> unclaimEverything(context.getSource())))
                        .then(Commands.literal("waypoint_tp")
                                .then(Commands.argument("player", EntityArgument.player())
                                        .then(Commands.argument("name", StringArgumentType.word())
                                                .executes(context -> adminWaypointTeleport(context.getSource(),
                                                        EntityArgument.getPlayer(context, "player"),
                                                        StringArgumentType.getString(context, "name"))))))));
    }

    private static int claim(net.minecraft.commands.CommandSourceStack source, int radiusBlocks)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        ServerLevel level = player.serverLevel();
        KenCraftFtbTeamsData teams = KenCraftFtbTeamsData.get(source.getServer());
        KenCraftFtbTeamsData.Team team = teams.getTeamForPlayer(player.getUUID());
        UUID teamId = team == null ? null : team.getId();
        KenCraftFtbChunksData data = KenCraftFtbChunksData.get(source.getServer());
        int radius = (radiusBlocks + 15) / 16;
        int changed = 0;
        int already = 0;
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                ChunkPos pos = new ChunkPos(player.blockPosition().getX() >> 4, player.blockPosition().getZ() >> 4);
                ChunkPos target = new ChunkPos(pos.x + x, pos.z + z);
                if (data.getClaim(level, target) != null) {
                    already++;
                    continue;
                }
                int limit = KenCraftFtbChunksData.DEFAULT_CLAIM_LIMIT;
                if (data.countClaims(player.getUUID(), teamId) >= limit) {
                    source.sendFailure(Component.literal("Limite de claims atingido (" + limit + ")."));
                    return changed;
                }
                if (data.claim(level, target, player.getUUID(), teamId)) changed++;
            }
        }
        final int claimed = changed;
        final int occupied = already;
        source.sendSuccess(() -> Component.literal("Chunks reivindicados: " + claimed
                + " | já ocupados: " + occupied + "."), false);
        return changed;
    }

    private static int unclaim(net.minecraft.commands.CommandSourceStack source, int radiusBlocks)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        ServerLevel level = player.serverLevel();
        KenCraftFtbTeamsData teams = KenCraftFtbTeamsData.get(source.getServer());
        KenCraftFtbChunksData data = KenCraftFtbChunksData.get(source.getServer());
        int radius = (radiusBlocks + 15) / 16;
        int changed = 0;
        ChunkPos center = new ChunkPos(player.blockPosition());
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                if (data.unclaim(level, new ChunkPos(center.x + x, center.z + z),
                        player.getUUID(), teams, false)) changed++;
            }
        }
        final int count = changed;
        source.sendSuccess(() -> Component.literal("Claims removidos: " + count + "."), false);
        return changed;
    }

    private static int unclaimAll(net.minecraft.commands.CommandSourceStack source)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        int removed = KenCraftFtbChunksData.get(source.getServer()).unclaimAll(player.getUUID(),
                KenCraftFtbTeamsData.get(source.getServer()), source.getServer());
        source.sendSuccess(() -> Component.literal("Todos os seus claims foram removidos: " + removed + "."), false);
        return removed;
    }

    private static int info(net.minecraft.commands.CommandSourceStack source)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        KenCraftFtbChunksData.Claim claim = KenCraftFtbChunksData.get(source.getServer())
                .getClaim(player.serverLevel(), new ChunkPos(player.blockPosition()));
        if (claim == null) {
            source.sendSuccess(() -> Component.literal("Este chunk não possui claim."), false);
            return 1;
        }
        String owner = source.getServer().getProfileCache()
                .get(claim.ownerId()).map(profile -> profile.getName()).orElse(claim.ownerId().toString());
        source.sendSuccess(() -> Component.literal("Chunk protegido | Dono: " + owner
                + " | Equipe: " + (claim.teamId() == null ? "pessoal" : claim.teamId())
                + " | Carregado: " + (claim.forceLoaded() ? "sim" : "não")), false);
        return 1;
    }

    private static int load(net.minecraft.commands.CommandSourceStack source, int radiusBlocks, boolean forced)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        ServerLevel level = player.serverLevel();
        KenCraftFtbTeamsData teams = KenCraftFtbTeamsData.get(source.getServer());
        KenCraftFtbChunksData data = KenCraftFtbChunksData.get(source.getServer());
        int radius = (radiusBlocks + 15) / 16;
        ChunkPos center = new ChunkPos(player.blockPosition());
        int changed = 0;
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                if (data.setForceLoaded(level, new ChunkPos(center.x + x, center.z + z),
                        player.getUUID(), teams, forced)) changed++;
            }
        }
        final int count = changed;
        source.sendSuccess(() -> Component.literal((forced ? "Chunks carregados: " : "Chunks descarregados: ")
                + count + "."), false);
        return changed;
    }

    private static int waypointAdd(net.minecraft.commands.CommandSourceStack source, String name)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        boolean added = KenCraftFtbChunksData.get(source.getServer()).addWaypoint(player.getUUID(), name,
                player.serverLevel(), player.getX(), player.getY(), player.getZ(), 0x55FFFF, false);
        if (!added) {
            source.sendFailure(Component.literal("Nome inválido ou waypoint já existente."));
            return 0;
        }
        source.sendSuccess(() -> Component.literal("Waypoint salvo: " + name + "."), false);
        return 1;
    }

    private static int waypointList(net.minecraft.commands.CommandSourceStack source)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        var points = KenCraftFtbChunksData.get(source.getServer()).getWaypoints(player.getUUID());
        if (points.isEmpty()) {
            source.sendSuccess(() -> Component.literal("Você não possui waypoints."), false);
            return 0;
        }
        for (var point : points) {
            source.sendSuccess(() -> Component.literal(point.name() + " — " + point.dimension()
                    + " (" + (int) point.x() + ", " + (int) point.y() + ", " + (int) point.z() + ")"
                    + (point.deathPoint() ? " [morte]" : "")), false);
        }
        return points.size();
    }

    private static int waypointRemove(net.minecraft.commands.CommandSourceStack source, String name)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        boolean removed = KenCraftFtbChunksData.get(source.getServer()).removeWaypoint(player.getUUID(), name);
        if (!removed) {
            source.sendFailure(Component.literal("Waypoint não encontrado."));
            return 0;
        }
        source.sendSuccess(() -> Component.literal("Waypoint removido: " + name + "."), false);
        return 1;
    }

    private static int adminWaypointTeleport(net.minecraft.commands.CommandSourceStack source,
                                             ServerPlayer waypointOwner, String name)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        var point = KenCraftFtbChunksData.get(source.getServer())
                .getWaypoint(waypointOwner.getUUID(), name);
        if (point == null) {
            source.sendFailure(Component.literal("Waypoint não encontrado para esse jogador."));
            return 0;
        }
        ResourceLocation dimension = ResourceLocation.tryParse(point.dimension());
        ServerLevel destination = dimension == null ? null
                : source.getServer().getLevel(ResourceKey.create(Registries.DIMENSION, dimension));
        if (destination == null) {
            source.sendFailure(Component.literal("A dimensão desse waypoint não está disponível."));
            return 0;
        }
        ServerPlayer administrator = source.getPlayerOrException();
        administrator.teleportTo(destination, point.x(), point.y(), point.z(), java.util.Set.of(),
                administrator.getYRot(), administrator.getXRot());
        source.sendSuccess(() -> Component.literal("Teleportado até o waypoint " + point.name()
                + " de " + waypointOwner.getGameProfile().getName() + "."), true);
        return 1;
    }

    private static int unclaimEverything(net.minecraft.commands.CommandSourceStack source) {
        int count = KenCraftFtbChunksData.get(source.getServer()).clearAll(source.getServer());
        source.sendSuccess(() -> Component.literal("Claims removidos pelo administrador: " + count + "."), true);
        return count;
    }
}
