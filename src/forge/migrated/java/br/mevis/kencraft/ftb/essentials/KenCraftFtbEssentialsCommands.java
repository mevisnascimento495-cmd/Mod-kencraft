package br.mevis.kencraft.ftb.essentials;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class KenCraftFtbEssentialsCommands {
    private static final Map<UUID, TeleportRequest> REQUESTS = new HashMap<>();

    private KenCraftFtbEssentialsCommands() {
    }

    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("sethome")
                .executes(context -> setHome(context.getSource(), "home"))
                .then(Commands.argument("name", StringArgumentType.word())
                        .executes(context -> setHome(context.getSource(),
                                StringArgumentType.getString(context, "name")))));

        event.getDispatcher().register(Commands.literal("home")
                .executes(context -> home(context.getSource(), "home"))
                .then(Commands.argument("name", StringArgumentType.word())
                        .executes(context -> home(context.getSource(),
                                StringArgumentType.getString(context, "name")))));

        event.getDispatcher().register(Commands.literal("delhome")
                .executes(context -> delHome(context.getSource(), "home"))
                .then(Commands.argument("name", StringArgumentType.word())
                        .executes(context -> delHome(context.getSource(),
                                StringArgumentType.getString(context, "name")))));

        event.getDispatcher().register(Commands.literal("listhomes")
                .executes(context -> listHomes(context.getSource())));

        event.getDispatcher().register(Commands.literal("tpa")
                .then(Commands.argument("player", EntityArgument.player())
                        .executes(context -> sendTpa(context.getSource(),
                                EntityArgument.getPlayer(context, "player"), false))));

        event.getDispatcher().register(Commands.literal("tpahere")
                .then(Commands.argument("player", EntityArgument.player())
                        .executes(context -> sendTpa(context.getSource(),
                                EntityArgument.getPlayer(context, "player"), true))));

        event.getDispatcher().register(Commands.literal("tpaccept")
                .executes(context -> answerTpa(context.getSource(), true)));

        event.getDispatcher().register(Commands.literal("tpdeny")
                .executes(context -> answerTpa(context.getSource(), false)));

        event.getDispatcher().register(Commands.literal("back")
                .executes(context -> back(context.getSource())));

        event.getDispatcher().register(Commands.literal("spawn")
                .executes(context -> spawn(context.getSource())));

        event.getDispatcher().register(Commands.literal("setspawn").requires(source -> source.hasPermission(2))
                .executes(context -> setSpawn(context.getSource())));

        event.getDispatcher().register(Commands.literal("rtp")
                .executes(context -> randomTeleport(context.getSource(), 5000))
                .then(Commands.argument("radius", IntegerArgumentType.integer(128, 30000))
                        .executes(context -> randomTeleport(context.getSource(),
                                IntegerArgumentType.getInteger(context, "radius")))));

        event.getDispatcher().register(Commands.literal("warp")
                .then(Commands.argument("name", StringArgumentType.word())
                        .executes(context -> warp(context.getSource(),
                                StringArgumentType.getString(context, "name")))));

        event.getDispatcher().register(Commands.literal("setwarp").requires(source -> source.hasPermission(2))
                .then(Commands.argument("name", StringArgumentType.word())
                        .executes(context -> setWarp(context.getSource(),
                                StringArgumentType.getString(context, "name")))));

        event.getDispatcher().register(Commands.literal("delwarp").requires(source -> source.hasPermission(2))
                .then(Commands.argument("name", StringArgumentType.word())
                        .executes(context -> delWarp(context.getSource(),
                                StringArgumentType.getString(context, "name")))));

        event.getDispatcher().register(Commands.literal("listwarps")
                .executes(context -> listWarps(context.getSource())));

        event.getDispatcher().register(Commands.literal("kit").requires(source -> source.hasPermission(2))
                .then(Commands.literal("list").executes(context -> listKits(context.getSource())))
                .then(Commands.literal("show")
                        .then(Commands.argument("name", StringArgumentType.word())
                                .executes(context -> showKit(context.getSource(),
                                        StringArgumentType.getString(context, "name")))))
                .then(Commands.literal("give")
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("name", StringArgumentType.word())
                                        .executes(context -> giveKit(context.getSource(),
                                                EntityArgument.getPlayer(context, "player"),
                                                StringArgumentType.getString(context, "name"), true)))))
                .then(Commands.literal("delete")
                        .then(Commands.argument("name", StringArgumentType.word())
                                .executes(context -> deleteKit(context.getSource(),
                                        StringArgumentType.getString(context, "name")))))
                .then(Commands.literal("create_from_player_inv")
                        .then(Commands.argument("name", StringArgumentType.word())
                                .executes(context -> createKit(context.getSource(),
                                        StringArgumentType.getString(context, "name"), 0))
                                .then(Commands.argument("cooldown", IntegerArgumentType.integer(0, 604800))
                                        .executes(context -> createKit(context.getSource(),
                                                StringArgumentType.getString(context, "name"),
                                                IntegerArgumentType.getInteger(context, "cooldown"))))))
                .then(Commands.literal("cooldown")
                        .then(Commands.argument("name", StringArgumentType.word())
                                .then(Commands.argument("seconds", IntegerArgumentType.integer(0, 604800))
                                        .executes(context -> setKitCooldown(context.getSource(),
                                                StringArgumentType.getString(context, "name"),
                                                IntegerArgumentType.getInteger(context, "seconds"))))))
                .then(Commands.literal("set_autogrant")
                        .then(Commands.argument("name", StringArgumentType.word())
                                .then(Commands.argument("enabled", com.mojang.brigadier.arguments.BoolArgumentType.bool())
                                        .executes(context -> setKitAutoGrant(context.getSource(),
                                                StringArgumentType.getString(context, "name"),
                                                com.mojang.brigadier.arguments.BoolArgumentType.getBool(context, "enabled"))))))
                .then(Commands.literal("reset_cooldown")
                        .then(Commands.argument("name", StringArgumentType.word())
                                .then(Commands.argument("player", EntityArgument.player())
                                        .executes(context -> resetKitCooldown(context.getSource(),
                                                StringArgumentType.getString(context, "name"),
                                                EntityArgument.getPlayer(context, "player")))))));
    }

    private static int setHome(net.minecraft.commands.CommandSourceStack source, String name)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        KenCraftFtbEssentialsData data = KenCraftFtbEssentialsData.get(source.getServer());
        if (!KenCraftFtbEssentialsData.validName(name)) {
            source.sendFailure(Component.literal("Nome de home inválido."));
            return 0;
        }
        if (!data.setHome(player.getUUID(), name, KenCraftFtbEssentialsData.capture(player))) {
            source.sendFailure(Component.literal("Limite de homes atingido (" +
                    KenCraftFtbEssentialsData.DEFAULT_HOME_LIMIT + ") ou nome inválido."));
            return 0;
        }
        source.sendSuccess(() -> Component.literal("Home salva: " + name + "."), false);
        return 1;
    }

    private static int home(net.minecraft.commands.CommandSourceStack source, String name)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        KenCraftFtbEssentialsData data = KenCraftFtbEssentialsData.get(source.getServer());
        KenCraftFtbEssentialsData.Location destination = data.getHome(player.getUUID(), name);
        if (destination == null) {
            source.sendFailure(Component.literal("Home não encontrada: " + name + "."));
            return 0;
        }
        return teleport(source, player, destination, true, "Você foi para a home " + name + ".");
    }

    private static int delHome(net.minecraft.commands.CommandSourceStack source, String name)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        boolean removed = KenCraftFtbEssentialsData.get(source.getServer()).deleteHome(player.getUUID(), name);
        if (!removed) {
            source.sendFailure(Component.literal("Home não encontrada: " + name + "."));
            return 0;
        }
        source.sendSuccess(() -> Component.literal("Home removida: " + name + "."), false);
        return 1;
    }

    private static int listHomes(net.minecraft.commands.CommandSourceStack source)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        List<String> homes = KenCraftFtbEssentialsData.get(source.getServer()).getHomes(player.getUUID());
        source.sendSuccess(() -> Component.literal(homes.isEmpty()
                ? "Você não possui homes." : "Suas homes: " + String.join(", ", homes)), false);
        return homes.size();
    }

    private static int sendTpa(net.minecraft.commands.CommandSourceStack source, ServerPlayer target,
                               boolean bringTargetHere)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer requester = source.getPlayerOrException();
        if (requester == target) {
            source.sendFailure(Component.literal("Você não pode enviar uma solicitação para si mesmo."));
            return 0;
        }
        REQUESTS.put(target.getUUID(), new TeleportRequest(requester.getUUID(), bringTargetHere,
                source.getServer().getTickCount() + 1200));
        target.sendSystemMessage(Component.literal(requester.getGameProfile().getName()
                + (bringTargetHere ? " quer que você se teleporte até ele." : " quer se teleportar até você.")
                + " Use /tpaccept ou /tpdeny."));
        source.sendSuccess(() -> Component.literal("Solicitação de teleporte enviada para "
                + target.getGameProfile().getName() + "."), false);
        return 1;
    }

    private static int answerTpa(net.minecraft.commands.CommandSourceStack source, boolean accept)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer target = source.getPlayerOrException();
        TeleportRequest request = REQUESTS.remove(target.getUUID());
        if (request == null || request.expiresAt < source.getServer().getTickCount()) {
            source.sendFailure(Component.literal("Você não possui uma solicitação de teleporte válida."));
            return 0;
        }
        ServerPlayer requester = source.getServer().getPlayerList().getPlayer(request.requester);
        if (requester == null) {
            source.sendFailure(Component.literal("O jogador que enviou a solicitação não está mais online."));
            return 0;
        }
        if (!accept) {
            requester.sendSystemMessage(Component.literal("Sua solicitação de teleporte foi recusada."));
            source.sendSuccess(() -> Component.literal("Solicitação recusada."), false);
            return 1;
        }
        ServerPlayer movingPlayer = request.bringTargetHere ? target : requester;
        ServerPlayer destinationPlayer = request.bringTargetHere ? requester : target;
        int result = teleport(source, movingPlayer, KenCraftFtbEssentialsData.capture(destinationPlayer),
                true, "Solicitação aceita. Teleporte concluído.");
        if (result > 0) requester.sendSystemMessage(Component.literal("Sua solicitação de teleporte foi aceita."));
        return result;
    }

    private static int back(net.minecraft.commands.CommandSourceStack source)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        KenCraftFtbEssentialsData.Location location =
                KenCraftFtbEssentialsData.get(source.getServer()).popBack(player.getUUID());
        if (location == null) {
            source.sendFailure(Component.literal("Não há histórico de teleporte disponível."));
            return 0;
        }
        return teleport(source, player, location, false, "Você voltou à localização anterior.");
    }

    private static int spawn(net.minecraft.commands.CommandSourceStack source)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        KenCraftFtbEssentialsData data = KenCraftFtbEssentialsData.get(source.getServer());
        KenCraftFtbEssentialsData.Location destination = data.getSpawn();
        if (destination == null) {
            ServerLevel level = source.getServer().overworld();
            BlockPos pos = level.getSharedSpawnPos();
            destination = new KenCraftFtbEssentialsData.Location(level.dimension().location().toString(),
                    pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0, 0);
        }
        return teleport(source, player, destination, true, "Você foi teleportado para o spawn.");
    }

    private static int setSpawn(net.minecraft.commands.CommandSourceStack source)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        KenCraftFtbEssentialsData.get(source.getServer()).setSpawn(KenCraftFtbEssentialsData.capture(player));
        source.sendSuccess(() -> Component.literal("Spawn do servidor atualizado."), true);
        return 1;
    }

    private static int randomTeleport(net.minecraft.commands.CommandSourceStack source, int radius)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        ServerLevel level = player.serverLevel();
        RandomSource random = level.getRandom();
        for (int attempt = 0; attempt < 32; attempt++) {
            int x = random.nextInt(radius * 2 + 1) - radius;
            int z = random.nextInt(radius * 2 + 1) - radius;
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            BlockPos feet = new BlockPos(x, y, z);
            if (level.getBlockState(feet).getFluidState().isEmpty()
                    && level.getBlockState(feet.above()).getFluidState().isEmpty()
                    && level.getBlockState(feet.below()).isSolid()) {
                KenCraftFtbEssentialsData.Location destination = new KenCraftFtbEssentialsData.Location(
                        level.dimension().location().toString(), x + 0.5, y, z + 0.5,
                        player.getYRot(), player.getXRot());
                return teleport(source, player, destination, true, "Teleporte aleatório concluído.");
            }
        }
        source.sendFailure(Component.literal("Não foi encontrado um local seguro. Tente novamente."));
        return 0;
    }

    private static int warp(net.minecraft.commands.CommandSourceStack source, String name)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        KenCraftFtbEssentialsData.Location destination =
                KenCraftFtbEssentialsData.get(source.getServer()).getWarp(name);
        if (destination == null) {
            source.sendFailure(Component.literal("Warp não encontrada: " + name + "."));
            return 0;
        }
        return teleport(source, player, destination, true, "Você foi para a warp " + name + ".");
    }

    private static int setWarp(net.minecraft.commands.CommandSourceStack source, String name)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        boolean saved = KenCraftFtbEssentialsData.get(source.getServer()).setWarp(name,
                KenCraftFtbEssentialsData.capture(player));
        if (!saved) {
            source.sendFailure(Component.literal("Nome de warp inválido."));
            return 0;
        }
        source.sendSuccess(() -> Component.literal("Warp criada/atualizada: " + name + "."), true);
        return 1;
    }

    private static int delWarp(net.minecraft.commands.CommandSourceStack source, String name) {
        boolean removed = KenCraftFtbEssentialsData.get(source.getServer()).deleteWarp(name);
        if (!removed) {
            source.sendFailure(Component.literal("Warp não encontrada."));
            return 0;
        }
        source.sendSuccess(() -> Component.literal("Warp removida: " + name + "."), true);
        return 1;
    }

    private static int listWarps(net.minecraft.commands.CommandSourceStack source) {
        List<String> warps = KenCraftFtbEssentialsData.get(source.getServer()).getWarps();
        source.sendSuccess(() -> Component.literal(warps.isEmpty()
                ? "Não existem warps." : "Warps: " + String.join(", ", warps)), false);
        return warps.size();
    }

    private static int createKit(net.minecraft.commands.CommandSourceStack source, String name, int cooldown)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        List<CompoundTag> items = new ArrayList<>();
        for (ItemStack stack : player.getInventory().items) {
            if (!stack.isEmpty()) {
                Tag encoded = stack.save(source.getServer().registryAccess());
                if (encoded instanceof CompoundTag compound) items.add(compound.copy());
            }
        }
        for (ItemStack stack : player.getInventory().armor) {
            if (!stack.isEmpty()) {
                Tag encoded = stack.save(source.getServer().registryAccess());
                if (encoded instanceof CompoundTag compound) items.add(compound.copy());
            }
        }
        for (ItemStack stack : player.getInventory().offhand) {
            if (!stack.isEmpty()) {
                Tag encoded = stack.save(source.getServer().registryAccess());
                if (encoded instanceof CompoundTag compound) items.add(compound.copy());
            }
        }
        boolean created = KenCraftFtbEssentialsData.get(source.getServer()).createKit(name, cooldown, items);
        if (!created) {
            source.sendFailure(Component.literal("Não foi possível criar o kit. Verifique o nome e se há itens no inventário."));
            return 0;
        }
        source.sendSuccess(() -> Component.literal("Kit criado: " + name + " (" + items.size() + " pilhas)."), true);
        return 1;
    }

    private static int listKits(net.minecraft.commands.CommandSourceStack source) {
        var kits = KenCraftFtbEssentialsData.get(source.getServer()).getKits();
        source.sendSuccess(() -> Component.literal(kits.isEmpty() ? "Nenhum kit cadastrado."
                : "Kits: " + kits.stream().map(KenCraftFtbEssentialsData.Kit::name)
                .collect(java.util.stream.Collectors.joining(", "))), false);
        return kits.size();
    }

    private static int showKit(net.minecraft.commands.CommandSourceStack source, String name) {
        KenCraftFtbEssentialsData.Kit kit = KenCraftFtbEssentialsData.get(source.getServer()).getKit(name);
        if (kit == null) {
            source.sendFailure(Component.literal("Kit não encontrado."));
            return 0;
        }
        source.sendSuccess(() -> Component.literal("Kit " + kit.name() + ": " + kit.items().size()
                + " pilhas | cooldown " + kit.cooldownSeconds() + "s | autogrant " + kit.autoGrant()), false);
        return 1;
    }

    private static int giveKit(net.minecraft.commands.CommandSourceStack source, ServerPlayer target,
                               String name, boolean admin)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        KenCraftFtbEssentialsData data = KenCraftFtbEssentialsData.get(source.getServer());
        KenCraftFtbEssentialsData.Kit kit = data.getKit(name);
        if (kit == null) {
            source.sendFailure(Component.literal("Kit não encontrado."));
            return 0;
        }
        if (!admin && !data.canUseKit(name, target.getUUID())) {
            source.sendFailure(Component.literal("O kit ainda está em cooldown."));
            return 0;
        }
        int delivered = 0;
        for (CompoundTag tag : kit.items()) {
            ItemStack stack = ItemStack.parseOptional(source.getServer().registryAccess(), tag);
            if (!stack.isEmpty()) {
                if (!target.getInventory().add(stack)) target.drop(stack, false);
                delivered++;
            }
        }
        if (!admin) data.markKitUsed(name, target.getUUID());
        target.sendSystemMessage(Component.literal("Kit recebido: " + kit.name() + "."));
        final int deliveredCount = delivered;
        source.sendSuccess(() -> Component.literal("Kit " + kit.name() + " entregue para "
                + target.getGameProfile().getName() + " (" + deliveredCount + " pilhas)."), true);
        return delivered;
    }

    private static int deleteKit(net.minecraft.commands.CommandSourceStack source, String name) {
        boolean removed = KenCraftFtbEssentialsData.get(source.getServer()).deleteKit(name);
        if (!removed) {
            source.sendFailure(Component.literal("Kit não encontrado."));
            return 0;
        }
        source.sendSuccess(() -> Component.literal("Kit removido: " + name + "."), true);
        return 1;
    }

    private static int setKitCooldown(net.minecraft.commands.CommandSourceStack source, String name, int seconds) {
        boolean changed = KenCraftFtbEssentialsData.get(source.getServer()).setKitCooldown(name, seconds);
        if (!changed) {
            source.sendFailure(Component.literal("Kit não encontrado."));
            return 0;
        }
        source.sendSuccess(() -> Component.literal("Cooldown do kit atualizado para " + seconds + "s."), true);
        return 1;
    }

    private static int setKitAutoGrant(net.minecraft.commands.CommandSourceStack source, String name, boolean enabled) {
        boolean changed = KenCraftFtbEssentialsData.get(source.getServer()).setKitAutoGrant(name, enabled);
        if (!changed) {
            source.sendFailure(Component.literal("Kit não encontrado ou configuração já definida."));
            return 0;
        }
        source.sendSuccess(() -> Component.literal("Autogrant " + (enabled ? "ativado" : "desativado")
                + " para " + name + "."), true);
        return 1;
    }

    private static int resetKitCooldown(net.minecraft.commands.CommandSourceStack source, String name,
                                        ServerPlayer target) {
        KenCraftFtbEssentialsData data = KenCraftFtbEssentialsData.get(source.getServer());
        if (data.getKit(name) == null) {
            source.sendFailure(Component.literal("Kit não encontrado."));
            return 0;
        }
        data.resetKitCooldown(name, target.getUUID());
        source.sendSuccess(() -> Component.literal("Cooldown removido para " + target.getGameProfile().getName() + "."), true);
        return 1;
    }

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        KenCraftFtbEssentialsData data = KenCraftFtbEssentialsData.get(player.getServer());
        for (KenCraftFtbEssentialsData.Kit kit : data.getAutoGrantKits()) {
            if (data.canUseKit(kit.name(), player.getUUID())) {
                for (CompoundTag tag : kit.items()) {
                    ItemStack stack = ItemStack.parseOptional(player.getServer().registryAccess(), tag);
                    if (!stack.isEmpty() && !player.getInventory().add(stack)) player.drop(stack, false);
                }
                data.markKitUsed(kit.name(), player.getUUID());
            }
        }
    }

    private static int teleport(net.minecraft.commands.CommandSourceStack source, ServerPlayer player,
                                KenCraftFtbEssentialsData.Location destination, boolean addBack,
                                String message) {
        ResourceLocation id = ResourceLocation.tryParse(destination.dimension());
        if (id == null) {
            source.sendFailure(Component.literal("Dimensão de destino inválida."));
            return 0;
        }
        ServerLevel targetLevel = source.getServer().getLevel(ResourceKey.create(Registries.DIMENSION, id));
        if (targetLevel == null) {
            source.sendFailure(Component.literal("A dimensão de destino não está disponível."));
            return 0;
        }
        if (addBack) {
            KenCraftFtbEssentialsData.get(source.getServer()).pushBack(player.getUUID(),
                    KenCraftFtbEssentialsData.capture(player));
        }
        player.teleportTo(targetLevel, destination.x(), destination.y(), destination.z(),
                Set.of(), destination.yaw(), destination.pitch());
        player.sendSystemMessage(Component.literal(message));
        return 1;
    }

    private record TeleportRequest(UUID requester, boolean bringTargetHere, long expiresAt) {
    }
}
