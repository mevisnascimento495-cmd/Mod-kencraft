package br.mevis.kencraft.event;

import br.mevis.kencraft.KenCraft;
import br.mevis.kencraft.data.ModAttachments;
import br.mevis.kencraft.data.PlayerData;
import br.mevis.kencraft.data.Race;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Locale;

@Mod.EventBusSubscriber(modid = KenCraft.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class KenCraftSetCommand {
    private KenCraftSetCommand() {}

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        registerRoot(event.getDispatcher(), "Set");
        registerRoot(event.getDispatcher(), "set");
    }

    private static void registerRoot(CommandDispatcher<CommandSourceStack> dispatcher, String rootName) {
        dispatcher.register(Commands.literal(rootName)
                .requires(source -> source.hasPermission(2))
                .then(statusBranch("Status"))
                .then(statusBranch("status")));
    }

    private static com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> statusBranch(String name) {
        return Commands.literal(name)
                .then(Commands.argument("target", EntityArgument.player())
                        .then(Commands.argument("attribute", StringArgumentType.word())
                                .then(Commands.argument("value", IntegerArgumentType.integer())
                                        .executes(context -> setStatus(
                                                context.getSource(),
                                                EntityArgument.getPlayer(context, "target"),
                                                StringArgumentType.getString(context, "attribute"),
                                                IntegerArgumentType.getInteger(context, "value")
                                        )))));
    }

    private static int setStatus(CommandSourceStack source, ServerPlayer target, String requestedAttribute, int value) {
        PlayerData data = target.getData(ModAttachments.PLAYER_DATA);
        if (!data.hasRace()) {
            source.sendFailure(Component.literal("Não foi possível alterar o status: o jogador ainda não possui uma raça."));
            return 0;
        }

        String key = normalize(requestedAttribute);
        if (!isAvailableForRace(data.race(), key)) {
            source.sendFailure(Component.literal("O atributo '" + requestedAttribute + "' não está disponível para a raça " + data.race().name() + "."));
            return 0;
        }

        int limit = KenCraftStatusCommand.getStatusLimit(target);
        if (value < PlayerData.MIN_STATUS) {
            source.sendFailure(Component.literal("O valor mínimo permitido para " + displayName(key) + " é " + PlayerData.MIN_STATUS + "."));
            return 0;
        }
        if (value > limit) {
            source.sendFailure(Component.literal("Valor recusado: o limite atual de " + displayName(key) + " para esse jogador é " + limit + "."));
            return 0;
        }

        int previous = getStatus(data, key);
        if (previous == value) {
            source.sendSuccess(() -> Component.literal(target.getGameProfile().getName()
                    + " já possui " + displayName(key) + " em " + value + "/" + limit + "."), false);
            return 1;
        }

        target.setData(ModAttachments.PLAYER_DATA, data.withStatus(key, value));
        target.sendSystemMessage(Component.literal("Seu status " + displayName(key)
                + " foi definido para " + value + "/" + limit + " por um operador."));
        source.sendSuccess(() -> Component.literal("KenCraft: " + displayName(key) + " de "
                + target.getGameProfile().getName() + " definido de " + previous + " para "
                + value + "/" + limit + "."), true);
        return 1;
    }

    private static String normalize(String value) {
        return switch (value.trim().toLowerCase(Locale.ROOT)) {
            case "forca", "força", "strength" -> "strength";
            case "defesa", "resistencia", "resistência", "defense" -> "defense";
            case "inteligencia", "inteligência", "intelligence" -> "intelligence";
            case "velocidade", "speed" -> "speed";
            case "genetica", "genética", "genetics" -> "genetics";
            case "percepcao", "percepção", "perception" -> "perception";
            case "espiritual", "desenvolvimentoespiritual", "desenvolvimento_espiritual", "spiritual" -> "spiritual";
            case "vida", "life" -> "life";
            default -> "";
        };
    }

    private static boolean isAvailableForRace(Race race, String key) {
        if (race == Race.RINKA) {
            return key.equals("strength") || key.equals("defense")
                    || key.equals("intelligence") || key.equals("speed")
                    || key.equals("genetics");
        }
        if (race == Race.HUMAN || race == Race.HYBRID || race == Race.JASHIN) {
            return key.equals("strength") || key.equals("life")
                    || key.equals("perception") || key.equals("spiritual")
                    || key.equals("speed");
        }
        return false;
    }

    private static int getStatus(PlayerData data, String key) {
        return switch (key) {
            case "strength" -> data.strength();
            case "defense" -> data.defense();
            case "intelligence" -> data.intelligence();
            case "speed" -> data.speed();
            case "genetics" -> data.genetics();
            case "perception" -> data.perception();
            case "spiritual" -> data.spiritualDevelopment();
            case "life" -> data.life();
            default -> 0;
        };
    }

    private static String displayName(String key) {
        return switch (key) {
            case "strength" -> "Força";
            case "defense" -> "Defesa/Resistência";
            case "intelligence" -> "Inteligência";
            case "speed" -> "Velocidade";
            case "genetics" -> "Genética";
            case "perception" -> "Percepção";
            case "spiritual" -> "Desenvolvimento espiritual";
            case "life" -> "Vida";
            default -> key;
        };
    }
}
