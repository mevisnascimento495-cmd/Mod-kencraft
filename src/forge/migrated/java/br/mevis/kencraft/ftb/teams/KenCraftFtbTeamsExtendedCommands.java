package br.mevis.kencraft.ftb.teams;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class KenCraftFtbTeamsExtendedCommands {
    private KenCraftFtbTeamsExtendedCommands() {
    }

    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("ftbteams")
                .then(Commands.literal("party")
                        .then(Commands.literal("ally")
                                .then(Commands.literal("add")
                                        .then(Commands.argument("team", StringArgumentType.string())
                                                .executes(context -> ally(context.getSource(),
                                                        StringArgumentType.getString(context, "team"), true))))
                                .then(Commands.literal("remove")
                                        .then(Commands.argument("team", StringArgumentType.string())
                                                .executes(context -> ally(context.getSource(),
                                                        StringArgumentType.getString(context, "team"), false)))))
                        .then(Commands.literal("protection")
                                .then(Commands.argument("rule", StringArgumentType.word())
                                        .suggests((context, builder) -> {
                                            builder.suggest("mob_griefing");
                                            builder.suggest("block_breaking");
                                            builder.suggest("block_placing");
                                            builder.suggest("block_interaction");
                                            return builder.buildFuture();
                                        })
                                        .then(Commands.argument("enabled",
                                                com.mojang.brigadier.arguments.BoolArgumentType.bool())
                                                .executes(context -> protection(context.getSource(),
                                                        StringArgumentType.getString(context, "rule"),
                                                        com.mojang.brigadier.arguments.BoolArgumentType.getBool(
                                                                context, "enabled"))))))
                        .then(Commands.literal("color")
                                .then(Commands.argument("hex", StringArgumentType.word())
                                        .executes(context -> color(context.getSource(),
                                                StringArgumentType.getString(context, "hex")))))));
    }

    private static int ally(net.minecraft.commands.CommandSourceStack source, String targetName, boolean add)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        KenCraftFtbTeamsData data = KenCraftFtbTeamsData.get(source.getServer());
        KenCraftFtbTeamsData.Team own = data.getTeamForPlayer(player.getUUID());
        KenCraftFtbTeamsData.Team target = data.getTeamByName(targetName);
        if (own == null || !own.canManageAlliances(player.getUUID())
                || target == null || target == own
                || target.getType() != KenCraftFtbTeamsData.TeamType.PARTY) {
            source.sendFailure(Component.literal("É necessário liderar uma equipe e informar outra equipe de jogadores válida."));
            return 0;
        }
        boolean changed = add ? data.addAlly(own, target.getId()) : data.removeAlly(own, target.getId());
        if (!changed) {
            source.sendFailure(Component.literal(add ? "As equipes já são aliadas ou não foi possível criar a aliança."
                    : "Essas equipes não possuem uma aliança."));
            return 0;
        }
        source.sendSuccess(() -> Component.literal(add
                ? "Aliança bilateral criada entre " + own.getName() + " e " + target.getName() + "."
                : "Aliança removida entre " + own.getName() + " e " + target.getName() + "."), false);
        return 1;
    }

    private static int protection(net.minecraft.commands.CommandSourceStack source, String ruleName,
                                  boolean enabled)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        KenCraftFtbTeamsData data = KenCraftFtbTeamsData.get(source.getServer());
        KenCraftFtbTeamsData.Team team = data.getTeamForPlayer(player.getUUID());
        if (team == null || !team.canManageSettings(player.getUUID())) {
            source.sendFailure(Component.literal("Somente o líder ou um oficial pode alterar a proteção da equipe."));
            return 0;
        }

        KenCraftFtbTeamsData.ProtectionRule rule;
        try {
            rule = KenCraftFtbTeamsData.ProtectionRule.valueOf(ruleName.toUpperCase(java.util.Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            source.sendFailure(Component.literal("Regra inválida. Use mob_griefing, block_breaking, block_placing ou block_interaction."));
            return 0;
        }

        if (!data.setProtectionRule(team, rule, enabled)) {
            source.sendFailure(Component.literal("A regra já está definida com esse valor."));
            return 0;
        }

        source.sendSuccess(() -> Component.literal("Proteção da equipe " + team.getName()
                + ": " + rule.displayName() + " " + (enabled ? "ativada" : "desativada") + "."), false);
        return 1;
    }

    private static int color(net.minecraft.commands.CommandSourceStack source, String hex)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        KenCraftFtbTeamsData data = KenCraftFtbTeamsData.get(source.getServer());
        KenCraftFtbTeamsData.Team team = data.getTeamForPlayer(player.getUUID());
        if (team == null || !team.canManageSettings(player.getUUID())) {
            source.sendFailure(Component.literal("Somente o líder ou um oficial pode alterar a cor da equipe."));
            return 0;
        }
        String normalized = hex.startsWith("#") ? hex.substring(1) : hex;
        if (!normalized.matches("[0-9a-fA-F]{6}")) {
            source.sendFailure(Component.literal("Informe uma cor hexadecimal de seis dígitos, por exemplo #55AAFF."));
            return 0;
        }
        int color;
        try {
            color = Integer.parseInt(normalized, 16);
        } catch (NumberFormatException exception) {
            source.sendFailure(Component.literal("Cor hexadecimal inválida."));
            return 0;
        }
        if (!data.setColor(team, color)) {
            source.sendFailure(Component.literal("A cor já está definida com esse valor."));
            return 0;
        }
        source.sendSuccess(() -> Component.literal("Cor da equipe atualizada para #" + normalized.toUpperCase() + "."), false);
        return 1;
    }
}
