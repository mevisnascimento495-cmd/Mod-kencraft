package br.mevis.kencraft.ftb.chunks;

import br.mevis.kencraft.ftb.teams.KenCraftFtbTeamsData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class KenCraftFtbChunksProtection {
    private KenCraftFtbChunksProtection() {
    }

    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        if (event.getPlayer().hasPermissions(2)) return;
        KenCraftFtbChunksData chunks = KenCraftFtbChunksData.get(level.getServer());
        if (!chunks.canPlayerModify(level, event.getPos(), event.getPlayer().getUUID(),
                KenCraftFtbTeamsData.get(level.getServer()))) {
            event.setCanceled(true);
            event.getPlayer().displayClientMessage(
                    net.minecraft.network.chat.Component.literal("Este chunk está protegido por KenCraft FTB."), true);
        }
    }

    @SubscribeEvent
    public static void onBlockPlace(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)
                || !(event.getEntity() instanceof ServerPlayer player) || player.hasPermissions(2)) return;
        KenCraftFtbChunksData chunks = KenCraftFtbChunksData.get(level.getServer());
        if (!chunks.canPlayerModify(level, event.getPos(), player.getUUID(),
                KenCraftFtbTeamsData.get(level.getServer()))) {
            event.setCanceled(true);
            player.displayClientMessage(
                    net.minecraft.network.chat.Component.literal("Este chunk está protegido por KenCraft FTB."), true);
        }
    }

    @SubscribeEvent
    public static void onBlockInteract(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getLevel() instanceof ServerLevel level)
                || !(event.getEntity() instanceof ServerPlayer player) || player.hasPermissions(2)) return;
        KenCraftFtbChunksData chunks = KenCraftFtbChunksData.get(level.getServer());
        if (!chunks.canPlayerModify(level, event.getPos(), player.getUUID(),
                KenCraftFtbTeamsData.get(level.getServer()))) {
            event.setCanceled(true);
            player.displayClientMessage(
                    net.minecraft.network.chat.Component.literal("Este chunk está protegido por KenCraft FTB."), true);
        }
    }

    @SubscribeEvent
    public static void onPlayerDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        ServerLevel level = player.serverLevel();
        KenCraftFtbChunksData data = KenCraftFtbChunksData.get(level.getServer());
        String name = "death-" + level.getServer().getTickCount();
        data.addWaypoint(player.getUUID(), name, level, player.getX(), player.getY(), player.getZ(),
                0xFF5555, true);
    }
}
