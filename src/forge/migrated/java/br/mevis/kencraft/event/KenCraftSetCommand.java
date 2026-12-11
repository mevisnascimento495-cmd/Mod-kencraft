package br.mevis.kencraft.event;

import br.mevis.kencraft.KenCraft;
import br.mevis.kencraft.data.JioAnimationData;
import br.mevis.kencraft.data.KikanAnimationData;
import br.mevis.kencraft.data.KikakogouState;
import br.mevis.kencraft.data.ModAttachments;
import br.mevis.kencraft.data.PlayerData;
import br.mevis.kencraft.data.Race;
import br.mevis.kencraft.data.SpiritualState;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.RegisterCommandsEvent;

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
                .then(statusBranch("status"))
                .then(raceBranch("Race"))
                .then(raceBranch("race"))
                .then(habilityBranch("Hability"))
                .then(habilityBranch("hability"))
                .then(habilityBranch("Habilidade"))
                .then(habilityBranch("habilidade")));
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

    private static com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> raceBranch(String name) {
        return Commands.literal(name)
                .then(Commands.argument("target", EntityArgument.player())
                        .then(Commands.argument("race", StringArgumentType.word())
                                .executes(context -> setRace(
                                        context.getSource(),
                                        EntityArgument.getPlayer(context, "target"),
                                        StringArgumentType.getString(context, "race")
                                ))));
    }

    private static com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> habilityBranch(String name) {
        return Commands.literal(name)
                .then(Commands.argument("target", EntityArgument.player())
                        .then(Commands.argument("ability", StringArgumentType.greedyString())
                                .executes(context -> setHability(
                                        context.getSource(),
                                        EntityArgument.getPlayer(context, "target"),
                                        StringArgumentType.getString(context, "ability")
                                ))));
    }

    private static int setStatus(CommandSourceStack source, ServerPlayer target, String requestedAttribute, int value) {
        PlayerData data = target.getData(ModAttachments.PLAYER_DATA);
        if (!data.hasRace()) {
            source.sendFailure(Component.literal("Não foi possível alterar o status: o jogador ainda não possui uma raça."));
            return 0;
        }

        String key = normalizeStatus(requestedAttribute);
        if (!isAvailableForRace(data.race(), key)) {
            source.sendFailure(Component.literal("O atributo '" + requestedAttribute + "' não está disponível para a raça " + data.race().name() + "."));
            return 0;
        }

        int limit = KenCraftStatusCommand.getStatusLimit(target);
        if (value < PlayerData.MIN_STATUS) {
            source.sendFailure(Component.literal("O valor mínimo permitido para " + displayStatus(key) + " é " + PlayerData.MIN_STATUS + "."));
            return 0;
        }
        if (value > limit) {
            source.sendFailure(Component.literal("Valor recusado: o limite atual de " + displayStatus(key) + " para esse jogador é " + limit + "."));
            return 0;
        }

        int previous = getStatus(data, key);
        if (previous == value) {
            source.sendSuccess(() -> Component.literal(target.getGameProfile().getName()
                    + " já possui " + displayStatus(key) + " em " + value + "/" + limit + "."), false);
            return 1;
        }

        target.setData(ModAttachments.PLAYER_DATA, data.withStatus(key, value));
        target.sendSystemMessage(Component.literal("Seu status " + displayStatus(key)
                + " foi definido para " + value + "/" + limit + " por um operador."));
        source.sendSuccess(() -> Component.literal("KenCraft: " + displayStatus(key) + " de "
                + target.getGameProfile().getName() + " definido de " + previous + " para "
                + value + "/" + limit + "."), true);
        return 1;
    }

    private static int setRace(CommandSourceStack source, ServerPlayer target, String requestedRace) {
        Race newRace = parseRace(requestedRace);
        if (newRace == null) {
            source.sendFailure(Component.literal("Raça inválida. Use: Human, Rinka, Hybrid ou Jashin."));
            return 0;
        }

        PlayerData data = target.getData(ModAttachments.PLAYER_DATA);
        if (data.race() == newRace) {
            source.sendSuccess(() -> Component.literal(target.getGameProfile().getName()
                    + " já possui a raça " + displayRace(newRace) + "."), false);
            return 1;
        }

        Race previousRace = data.race();
        JioSystem.resetForAdministrativeChange(target);
        clearKikanTransientState(target);

        PlayerData updated = data.withRace(newRace);
        if (newRace == Race.RINKA) {
            updated = updated.withJio(0, 0).withJioTechnique("NONE");
            if ("NONE".equalsIgnoreCase(updated.rinkaClass())) {
                updated = updated.withKikanType("NONE");
            }
        } else {
            int newMaxJio = ClanSystem.maxJio(target, updated);
            boolean previouslyHadJio = previousRace == Race.HUMAN
                    || previousRace == Race.HYBRID || previousRace == Race.JASHIN;
            int newCurrentJio = previouslyHadJio ? Math.min(data.jio(), newMaxJio) : newMaxJio;
            updated = updated.withJio(newCurrentJio, newMaxJio);
            if (newRace != Race.HYBRID) {
                updated = updated.withKikanType("NONE");
            }
        }

        target.setData(ModAttachments.PLAYER_DATA, updated);
        source.sendSuccess(() -> Component.literal("KenCraft: raça de " + target.getGameProfile().getName()
                + " alterada de " + displayRace(previousRace) + " para " + displayRace(newRace)
                + ". Estados temporários incompatíveis foram reiniciados."), true);
        target.sendSystemMessage(Component.literal("Sua raça foi alterada para " + displayRace(newRace)
                + " por um operador."));
        return 1;
    }

    private static int setHability(CommandSourceStack source, ServerPlayer target, String requestedAbility) {
        PlayerData data = target.getData(ModAttachments.PLAYER_DATA);
        String input = requestedAbility == null ? "" : requestedAbility.trim();
        String normalizedInput = normalizeAbilityInput(input);

        if (isClearRequest(normalizedInput)) {
            JioSystem.resetForAdministrativeChange(target);
            clearKikanTransientState(target);
            target.setData(ModAttachments.PLAYER_DATA,
                    data.withJioTechnique("NONE").withKikanType("NONE"));
            source.sendSuccess(() -> Component.literal("KenCraft: técnicas Jio e Kikan de "
                    + target.getGameProfile().getName() + " foram removidas."), true);
            target.sendSystemMessage(Component.literal("Suas habilidades Jio e Kikan foram removidas por um operador."));
            return 1;
        }

        String kikan = parseKikan(normalizedInput);
        if (kikan != null) {
            if (!data.canUseKikan()) {
                source.sendFailure(Component.literal("A raça " + displayRace(data.race())
                        + " não permite Kikan. Ela é compatível com Rinka e Hybrid."));
                return 0;
            }
            if (data.race() == Race.RINKA && "NONE".equalsIgnoreCase(data.rinkaClass())) {
                source.sendFailure(Component.literal("O Rinka precisa ter a progressão de classe liberada antes de receber uma Kikan."));
                return 0;
            }

            clearKikanTransientState(target);
            target.setData(ModAttachments.PLAYER_DATA, data.withKikanType(kikan));
            String display = displayKikan(kikan);
            source.sendSuccess(() -> Component.literal("KenCraft: Kikan de "
                    + target.getGameProfile().getName() + " definida para " + display + "."), true);
            target.sendSystemMessage(Component.literal("Sua Kikan foi definida para " + display + " por um operador."));
            return 1;
        }

        String technique = PlayerData.normalizeTechnique(stripTechniquePrefix(input));
        if (!"NONE".equals(technique)) {
            if (!canUseJioTechnique(data)) {
                source.sendFailure(Component.literal("A raça/progressão de " + target.getGameProfile().getName()
                        + " não permite uma técnica Jio. Requisitos: Human com ARF Classe 4 ou superior, Hybrid ou Jashin."));
                return 0;
            }

            JioSystem.resetForAdministrativeChange(target);
            target.setData(ModAttachments.PLAYER_DATA, data.withJioTechnique(technique));
            source.sendSuccess(() -> Component.literal("KenCraft: técnica Jio de "
                    + target.getGameProfile().getName() + " definida para " + technique + "."), true);
            target.sendSystemMessage(Component.literal("Sua técnica Jio foi definida para " + technique + " por um operador."));
            return 1;
        }

        source.sendFailure(Component.literal("Habilidade desconhecida. Use uma técnica Jio válida ou uma Kikan válida. Digite 'nenhuma' para remover as duas."));
        return 0;
    }

    private static String normalizeStatus(String value) {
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

    private static String displayStatus(String key) {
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

    private static Race parseRace(String value) {
        return switch (value.trim().toLowerCase(Locale.ROOT)) {
            case "human", "humano", "humana" -> Race.HUMAN;
            case "rinka" -> Race.RINKA;
            case "hybrid", "hibrido", "híbrido" -> Race.HYBRID;
            case "jashin" -> Race.JASHIN;
            default -> null;
        };
    }

    private static String displayRace(Race race) {
        return switch (race) {
            case HUMAN -> "Human";
            case RINKA -> "Rinka";
            case HYBRID -> "Hybrid";
            case JASHIN -> "Jashin";
            case NONE -> "sem raça";
        };
    }

    private static boolean canUseJioTechnique(PlayerData data) {
        return (data.race() == Race.HUMAN && data.arfClass() >= 4)
                || data.race() == Race.HYBRID || data.race() == Race.JASHIN;
    }

    private static String normalizeAbilityInput(String value) {
        String normalized = value.trim().replace('_', ' ').replaceAll("\\s+", " ")
                .toLowerCase(Locale.ROOT);
        if (normalized.startsWith("kikan ")) normalized = normalized.substring("kikan ".length()).trim();
        return normalized;
    }

    private static String stripTechniquePrefix(String value) {
        String normalized = value.trim();
        String lower = normalized.toLowerCase(Locale.ROOT);
        if (lower.startsWith("tecnica ")) return normalized.substring("tecnica ".length()).trim();
        if (lower.startsWith("técnica ")) return normalized.substring("técnica ".length()).trim();
        if (lower.startsWith("jio ")) return normalized.substring("jio ".length()).trim();
        return normalized;
    }

    private static boolean isClearRequest(String value) {
        return value.equals("none") || value.equals("nenhuma") || value.equals("nenhum")
                || value.equals("limpar") || value.equals("reset") || value.equals("clear");
    }

    private static String parseKikan(String value) {
        return switch (value) {
            case "crocodile", "crocodile tail", "cauda de crocodilo", "crocodilo" -> "CROCODILE_TAIL";
            case "tentacle", "tentaculo", "tentáculo" -> "TENTACLE";
            case "scorpion", "scorpion tail", "cauda de escorpiao", "cauda de escorpião",
                    "escorpiao", "escorpião" -> "SCORPION_TAIL";
            case "butterfly", "butterfly tentacle", "borboleta" -> "BUTTERFLY_TENTACLE";
            case "lizard", "lizard crocodile tail", "lagarto" -> "LIZARD_CROCODILE_TAIL";
            default -> null;
        };
    }

    private static String displayKikan(String kikan) {
        return switch (kikan) {
            case "CROCODILE_TAIL" -> "Cauda de crocodilo";
            case "TENTACLE" -> "Tentáculo";
            case "SCORPION_TAIL" -> "Cauda de escorpião";
            case "BUTTERFLY_TENTACLE" -> "Borboleta";
            case "LIZARD_CROCODILE_TAIL" -> "Lagarto";
            default -> "Nenhuma";
        };
    }

    private static void clearKikanTransientState(ServerPlayer target) {
        target.setData(ModAttachments.KIKAKOGOU_STATE, KikakogouState.DEFAULT);
        target.setData(ModAttachments.KIKAN_ANIMATION, KikanAnimationData.DEFAULT);
        var persistent = target.getPersistentData();
        String[] types = {"crocodile_tail", "tentacle", "scorpion_tail", "butterfly_tentacle", "lizard_crocodile_tail"};
        for (String type : types) {
            persistent.remove("kencraft_kikan_cooldown_basic_" + type + "_z");
            persistent.remove("kencraft_kikan_cooldown_basic_" + type + "_c");
        }
        persistent.remove("kencraft_kikan_cooldown_butterfly_z");
        persistent.remove("kencraft_kikan_cooldown_butterfly_c");
        persistent.remove("kencraft_kikan_cooldown_lizard_z");
        persistent.remove("kencraft_kikan_cooldown_lizard_c");
    }
}
