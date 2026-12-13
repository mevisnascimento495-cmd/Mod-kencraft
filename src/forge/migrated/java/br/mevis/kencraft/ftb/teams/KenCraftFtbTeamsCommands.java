package br.mevis.kencraft.ftb.teams;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.UUID;

/**
 * Player-facing command surface for the first KenCraft FTB Teams milestone.
 * The data/API layer remains separate so GUI and Chunks integration can use
 * the same saved team records without depending on command handlers.
 */
public final class KenCraftFtbTeamsCommands {
    private KenCraftFtbTeamsCommands() {
    }

    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("ftbteams")
                .then(Commands.literal("list")
                        .executes(context -> list(context.getSource(), null))
                        .then(Commands.argument("team_type", StringArgumentType.word())
                                .suggests((context, builder) -> {
                                    builder.suggest("party");
                                    builder.suggest("server");
                                    return builder.buildFuture();
                                })
                                .executes(context -> list(context.getSource(),
                                        StringArgumentType.getString(context, "team_type")))))
                .then(Commands.literal("info")
                        .executes(context -> info(context.getSource(), null))
                        .then(Commands.argument("team", StringArgumentType.string())
                                .executes(context -> info(context.getSource(),
                                        StringArgumentType.getString(context, "team")))))
                .then(Commands.literal("msg")
                        .then(Commands.argument("message", StringArgumentType.greedyString())
                                .executes(context -> teamMessage(context.getSource(),
                                        StringArgumentType.getString(context, "message")))))
                .then(Commands.literal("party")
                        .then(Commands.literal("create")
                                .then(Commands.argument("name", StringArgumentType.string())
                                        .executes(context -> createParty(context.getSource(),
                                                StringArgumentType.getString(context, "name")))))
                        .then(Commands.literal("invite")
                                .then(Commands.argument("player", EntityArgument.player())
                                        .executes(context -> invite(context.getSource(),
                                                EntityArgument.getPlayer(context, "player")))))
                        .then(Commands.literal("join")
                                .then(Commands.argument("team", StringArgumentType.string())
                                        .executes(context -> join(context.getSource(),
                                                StringArgumentType.getString(context, "team")))))
                        .then(Commands.literal("leave")
                                .executes(context -> leave(context.getSource())))
                        .then(Commands.literal("disband")
                                .executes(context -> disband(context.getSource())))
                        .then(Commands.literal("kick")
                                .then(Commands.argument("player", EntityArgument.player())
                                        .executes(context -> kick(context.getSource(),
                                                EntityArgument.getPlayer(context, "player")))))
                        .then(Commands.literal("promote")
                                .then(Commands.argument("player", EntityArgument.player())
                                        .executes(context -> setMemberRole(context.getSource(),
                                                EntityArgument.getPlayer(context, "player"),
                                                KenCraftFtbTeamsData.TeamRole.OFFICER))))
                        .then(Commands.literal("demote")
                                .then(Commands.argument("player", EntityArgument.player())
                                        .executes(context -> setMemberRole(context.getSource(),
                                                EntityArgument.getPlayer(context, "player"),
                                                KenCraftFtbTeamsData.TeamRole.MEMBER))))
                        .then(Commands.literal("transfer")
                                .then(Commands.argument("player", EntityArgument.player())
                                        .executes(context -> transfer(context.getSource(),
                                                EntityArgument.getPlayer(context, "player")))))
                        .then(Commands.literal("description")
                                .then(Commands.argument("text", StringArgumentType.greedyString())
                                        .executes(context -> description(context.getSource(),
                                                StringArgumentType.getString(context, "text")))))
                        .then(Commands.literal("settings")
                                .then(Commands.literal("public")
                                        .executes(context -> setOpen(context.getSource(), true)))
                                .then(Commands.literal("invite_only")
                                        .executes(context -> setOpen(context.getSource(), false)))))
                .then(Commands.literal("server")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.literal("create")
                                .then(Commands.argument("name", StringArgumentType.string())
                                        .executes(context -> createServerTeam(context.getSource(),
                                                StringArgumentType.getString(context, "name")))))
                        .then(Commands.literal("delete")
                                .then(Commands.argument("team", StringArgumentType.string())
                                        .executes(context -> deleteServerTeam(context.getSource(),
                                                StringArgumentType.getString(context, "team"))))))
                .then(Commands.literal("force-disband")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.argument("team", StringArgumentType.string())
                                .executes(context -> forceDisband(context.getSource(),
                                        StringArgumentType.getString(context, "team"))))));
    }

    private static int list(net.minecraft.commands.CommandSourceStack source, String requestedType) {
        KenCraftFtbTeamsData data = data(source.getServer());
        if (requestedType != null && !requestedType.equalsIgnoreCase("party")
                && !requestedType.equalsIgnoreCase("server")) {
            source.sendFailure(Component.literal("Tipo inválido. Use party ou server."));
            return 0;
        }

        var teams = requestedType == null
                ? data.getTeams()
                : data.getTeams("server".equalsIgnoreCase(requestedType)
                        ? KenCraftFtbTeamsData.TeamType.SERVER
                        : KenCraftFtbTeamsData.TeamType.PARTY);

        if (teams.isEmpty()) {
            source.sendSuccess(() -> Component.literal("Nenhuma equipe registrada."), false);
            return 1;
        }

        source.sendSuccess(() -> Component.literal("Equipes KenCraft FTB (" + teams.size() + "):"), false);
        for (KenCraftFtbTeamsData.Team team : teams) {
            source.sendSuccess(() -> Component.literal(" • " + team.getName()
                    + " [" + team.getType().name().toLowerCase() + "]"
                    + (team.getType() == KenCraftFtbTeamsData.TeamType.PARTY
                    ? " — " + team.getMembers().size() + " membro(s)" : "")), false);
        }
        return teams.size();
    }

    private static int info(net.minecraft.commands.CommandSourceStack source, String requestedName) throws CommandSyntaxException {
        KenCraftFtbTeamsData data = data(source.getServer());
        KenCraftFtbTeamsData.Team team;

        if (requestedName == null) {
            ServerPlayer player = source.getPlayerOrException();
            team = data.getTeamForPlayer(player.getUUID());
        } else {
            team = data.getTeamByName(requestedName);
        }

        if (team == null) {
            source.sendFailure(Component.literal(requestedName == null
                    ? "Você não pertence a uma equipe."
                    : "Equipe não encontrada: " + requestedName));
            return 0;
        }

        String owner = team.getOwnerId() == null ? "Servidor" : playerName(source.getServer(), team.getOwnerId());
        source.sendSuccess(() -> Component.literal("Equipe: " + team.getName()), false);
        source.sendSuccess(() -> Component.literal("Tipo: " + team.getType().name().toLowerCase()), false);
        source.sendSuccess(() -> Component.literal("Líder: " + owner), false);
        source.sendSuccess(() -> Component.literal("Descrição: "
                + (team.getDescription().isBlank() ? "(sem descrição)" : team.getDescription())), false);
        source.sendSuccess(() -> Component.literal("Acesso: "
                + (team.isOpenToJoin() ? "Pública" : "Somente por convite")), false);
        source.sendSuccess(() -> Component.literal("Membros: " + team.getMembers().size()), false);
        String officers = team.getMembers().stream()
                .filter(memberId -> team.getRole(memberId) == KenCraftFtbTeamsData.TeamRole.OFFICER)
                .map(memberId -> playerName(source.getServer(), memberId))
                .collect(java.util.stream.Collectors.joining(", "));
        source.sendSuccess(() -> Component.literal("Oficiais: "
                + (officers.isBlank() ? "(nenhum)" : officers)), false);
        return 1;
    }

    private static int createParty(net.minecraft.commands.CommandSourceStack source, String name) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        if (!KenCraftFtbTeamsData.isValidName(name)) {
            source.sendFailure(Component.literal("O nome deve ter entre 1 e 32 caracteres."));
            return 0;
        }

        KenCraftFtbTeamsData data = data(source.getServer());
        KenCraftFtbTeamsData.Team team = data.createParty(name, player.getUUID());
        if (team == null) {
            source.sendFailure(Component.literal("Você já pertence a uma equipe ou esse nome já está em uso."));
            return 0;
        }

        source.sendSuccess(() -> Component.literal("Equipe criada: " + team.getName()), false);
        return 1;
    }

    private static int invite(net.minecraft.commands.CommandSourceStack source, ServerPlayer target) throws CommandSyntaxException {
        ServerPlayer inviter = source.getPlayerOrException();
        KenCraftFtbTeamsData data = data(source.getServer());
        KenCraftFtbTeamsData.Team team = data.getTeamForPlayer(inviter.getUUID());

        if (team == null || !team.canInvite(inviter.getUUID())) {
            source.sendFailure(Component.literal("Somente o líder ou um oficial pode enviar convites."));
            return 0;
        }
        if (target.getUUID().equals(inviter.getUUID())) {
            source.sendFailure(Component.literal("Você já faz parte da sua equipe."));
            return 0;
        }
        if (data.getTeamForPlayer(target.getUUID()) != null) {
            source.sendFailure(Component.literal("Esse jogador já pertence a uma equipe."));
            return 0;
        }
        if (!data.invite(team, target.getUUID())) {
            source.sendFailure(Component.literal("Esse jogador já possui um convite pendente."));
            return 0;
        }

        target.sendSystemMessage(Component.literal("Você recebeu um convite para a equipe "
                + team.getName() + ". Use /ftbteams party join \"" + team.getName() + "\" para aceitar."));
        source.sendSuccess(() -> Component.literal("Convite enviado para " + target.getGameProfile().getName() + "."), false);
        return 1;
    }

    private static int join(net.minecraft.commands.CommandSourceStack source, String teamName) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        KenCraftFtbTeamsData data = data(source.getServer());
        KenCraftFtbTeamsData.Team team = data.getTeamByName(teamName);

        if (team == null || team.getType() != KenCraftFtbTeamsData.TeamType.PARTY) {
            source.sendFailure(Component.literal("Equipe não encontrada."));
            return 0;
        }
        if (!data.join(team, player.getUUID())) {
            source.sendFailure(Component.literal("Você precisa de um convite válido ou a equipe precisa estar pública; também não pode pertencer a outra equipe."));
            return 0;
        }

        source.sendSuccess(() -> Component.literal("Você entrou na equipe " + team.getName() + "."), false);
        return 1;
    }

    private static int leave(net.minecraft.commands.CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        KenCraftFtbTeamsData data = data(source.getServer());
        KenCraftFtbTeamsData.Team team = data.getTeamForPlayer(player.getUUID());

        if (team == null) {
            source.sendFailure(Component.literal("Você não pertence a uma equipe."));
            return 0;
        }
        if (player.getUUID().equals(team.getOwnerId())) {
            if (team.getMembers().size() == 1) {
                data.deleteTeam(team.getId());
                source.sendSuccess(() -> Component.literal("A equipe foi excluída porque você era seu único membro."), false);
                return 1;
            }
            source.sendFailure(Component.literal("Transfira a liderança antes de sair da equipe."));
            return 0;
        }

        data.removeMember(team, player.getUUID());
        source.sendSuccess(() -> Component.literal("Você saiu da equipe " + team.getName() + "."), false);
        return 1;
    }

    private static int disband(net.minecraft.commands.CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        KenCraftFtbTeamsData data = data(source.getServer());
        KenCraftFtbTeamsData.Team team = data.getTeamForPlayer(player.getUUID());

        if (team == null || !player.getUUID().equals(team.getOwnerId())) {
            source.sendFailure(Component.literal("Somente o líder pode excluir a equipe."));
            return 0;
        }

        data.deleteTeam(team.getId());
        source.sendSuccess(() -> Component.literal("Equipe excluída: " + team.getName()), false);
        return 1;
    }

    private static int kick(net.minecraft.commands.CommandSourceStack source, ServerPlayer target) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        KenCraftFtbTeamsData data = data(source.getServer());
        KenCraftFtbTeamsData.Team team = data.getTeamForPlayer(player.getUUID());

        if (team == null || !team.canKick(player.getUUID(), target.getUUID())) {
            source.sendFailure(Component.literal("Você não possui cargo suficiente para remover esse membro."));
            return 0;
        }

        data.removeMember(team, target.getUUID());
        target.sendSystemMessage(Component.literal("Você foi removido da equipe " + team.getName() + "."));
        source.sendSuccess(() -> Component.literal(target.getGameProfile().getName() + " foi removido da equipe."), false);
        return 1;
    }

    private static int setMemberRole(net.minecraft.commands.CommandSourceStack source, ServerPlayer target,
                                     KenCraftFtbTeamsData.TeamRole role) throws CommandSyntaxException {
        ServerPlayer actor = source.getPlayerOrException();
        KenCraftFtbTeamsData data = data(source.getServer());
        KenCraftFtbTeamsData.Team team = data.getTeamForPlayer(actor.getUUID());

        if (team == null || !actor.getUUID().equals(team.getOwnerId())) {
            source.sendFailure(Component.literal("Somente o líder pode promover ou rebaixar membros."));
            return 0;
        }
        if (actor.getUUID().equals(target.getUUID()) || !team.getMembers().contains(target.getUUID())) {
            source.sendFailure(Component.literal("O jogador informado precisa ser outro membro da sua equipe."));
            return 0;
        }
        if (!data.setRole(team, target.getUUID(), role)) {
            source.sendFailure(Component.literal("O cargo do jogador já está definido dessa forma."));
            return 0;
        }

        target.sendSystemMessage(Component.literal("Seu cargo na equipe " + team.getName()
                + " agora é: " + role.displayName() + "."));
        source.sendSuccess(() -> Component.literal(target.getGameProfile().getName()
                + " agora é " + role.displayName().toLowerCase(java.util.Locale.ROOT) + "."), false);
        return 1;
    }

    private static int transfer(net.minecraft.commands.CommandSourceStack source, ServerPlayer target) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        KenCraftFtbTeamsData data = data(source.getServer());
        KenCraftFtbTeamsData.Team team = data.getTeamForPlayer(player.getUUID());

        if (team == null || !player.getUUID().equals(team.getOwnerId())
                || !team.getMembers().contains(target.getUUID())) {
            source.sendFailure(Component.literal("A liderança só pode ser transferida para um membro da sua equipe."));
            return 0;
        }

        data.transferOwnership(team, target.getUUID());
        target.sendSystemMessage(Component.literal("Você agora é o líder da equipe " + team.getName() + "."));
        source.sendSuccess(() -> Component.literal("Liderança transferida para " + target.getGameProfile().getName() + "."), false);
        return 1;
    }

    private static int description(net.minecraft.commands.CommandSourceStack source, String text) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        KenCraftFtbTeamsData.Team team = data(source.getServer()).getTeamForPlayer(player.getUUID());

        if (team == null || !team.canManageSettings(player.getUUID())) {
            source.sendFailure(Component.literal("Somente o líder ou um oficial pode alterar a descrição."));
            return 0;
        }
        if (!data(source.getServer()).setDescription(team, text)) {
            source.sendFailure(Component.literal("A descrição não mudou ou ultrapassa 256 caracteres."));
            return 0;
        }

        source.sendSuccess(() -> Component.literal("Descrição da equipe atualizada."), false);
        return 1;
    }

    private static int setOpen(net.minecraft.commands.CommandSourceStack source, boolean open) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        KenCraftFtbTeamsData teams = data(source.getServer());
        KenCraftFtbTeamsData.Team team = teams.getTeamForPlayer(player.getUUID());

        if (team == null || !team.canManageSettings(player.getUUID())) {
            source.sendFailure(Component.literal("Somente o líder ou um oficial pode alterar as configurações da equipe."));
            return 0;
        }
        if (!teams.setOpenToJoin(team, open)) {
            source.sendFailure(Component.literal("A equipe já está com essa configuração."));
            return 0;
        }

        source.sendSuccess(() -> Component.literal("A equipe agora está "
                + (open ? "pública." : "disponível somente por convite.")), false);
        return 1;
    }

    private static int teamMessage(net.minecraft.commands.CommandSourceStack source, String message) throws CommandSyntaxException {
        ServerPlayer sender = source.getPlayerOrException();
        KenCraftFtbTeamsData.Team team = data(source.getServer()).getTeamForPlayer(sender.getUUID());

        if (team == null) {
            source.sendFailure(Component.literal("Você não pertence a uma equipe."));
            return 0;
        }
        if (message.isBlank()) {
            source.sendFailure(Component.literal("A mensagem não pode estar vazia."));
            return 0;
        }

        Component formatted = Component.literal("[Equipe " + team.getName() + "] "
                + sender.getGameProfile().getName() + ": " + message);
        for (UUID memberId : team.getMembers()) {
            ServerPlayer member = source.getServer().getPlayerList().getPlayer(memberId);
            if (member != null) {
                member.sendSystemMessage(formatted);
            }
        }
        return 1;
    }

    private static int createServerTeam(net.minecraft.commands.CommandSourceStack source, String name) {
        KenCraftFtbTeamsData.Team team = data(source.getServer()).createServerTeam(name);
        if (team == null) {
            source.sendFailure(Component.literal("Nome inválido ou já utilizado."));
            return 0;
        }

        source.sendSuccess(() -> Component.literal("Equipe de servidor criada: " + team.getName()), true);
        return 1;
    }

    private static int deleteServerTeam(net.minecraft.commands.CommandSourceStack source, String name) {
        KenCraftFtbTeamsData data = data(source.getServer());
        KenCraftFtbTeamsData.Team team = data.getTeamByName(name);
        if (team == null || team.getType() != KenCraftFtbTeamsData.TeamType.SERVER) {
            source.sendFailure(Component.literal("Equipe de servidor não encontrada."));
            return 0;
        }

        data.deleteTeam(team.getId());
        source.sendSuccess(() -> Component.literal("Equipe de servidor excluída: " + team.getName()), true);
        return 1;
    }

    private static int forceDisband(net.minecraft.commands.CommandSourceStack source, String name) {
        KenCraftFtbTeamsData data = data(source.getServer());
        KenCraftFtbTeamsData.Team team = data.getTeamByName(name);
        if (team == null || team.getType() != KenCraftFtbTeamsData.TeamType.PARTY) {
            source.sendFailure(Component.literal("Equipe de jogadores não encontrada."));
            return 0;
        }

        data.deleteTeam(team.getId());
        source.sendSuccess(() -> Component.literal("Equipe desfeita por um administrador: " + team.getName()), true);
        return 1;
    }

    private static KenCraftFtbTeamsData data(MinecraftServer server) {
        return KenCraftFtbTeamsData.get(server);
    }

    private static String playerName(MinecraftServer server, UUID id) {
        ServerPlayer online = server.getPlayerList().getPlayer(id);
        if (online != null) {
            return online.getGameProfile().getName();
        }
        return id.toString();
    }
}
