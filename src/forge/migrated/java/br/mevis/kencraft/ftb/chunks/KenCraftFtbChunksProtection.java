package br.mevis.kencraft.ftb.chunks;

import br.mevis.kencraft.ftb.teams.KenCraftFtbTeamsData;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.event.entity.EntityMobGriefingEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class KenCraftFtbChunksProtection {
    private KenCraftFtbChunksProtection() {
    }

    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)
                || !(event.getPlayer() instanceof ServerPlayer player)
                || player.hasPermissions(2)) return;

        if (isPlayerDenied(level, event.getPos(), player, KenCraftFtbChunksData.ProtectionAction.BREAK)) {
            event.setCanceled(true);
            notifyDenied(player);
        }
    }

    @SubscribeEvent
    public static void onBlockPlace(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || event.getEntity() == null) return;

        if (event.getEntity() instanceof ServerPlayer player) {
            if (player.hasPermissions(2)) return;
            if (isPlayerDenied(level, event.getPos(), player, KenCraftFtbChunksData.ProtectionAction.PLACE)) {
                event.setCanceled(true);
                notifyDenied(player);
            }
            return;
        }

        if (event.getEntity() instanceof Mob
                && KenCraftFtbChunksData.get(level.getServer()).blocksMobGriefing(
                        level, event.getPos(), KenCraftFtbTeamsData.get(level.getServer()))) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onBlockRightClick(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getLevel() instanceof ServerLevel level)
                || !(event.getEntity() instanceof ServerPlayer player) || player.hasPermissions(2)) return;

        if (isPlayerDenied(level, event.getPos(), player, KenCraftFtbChunksData.ProtectionAction.INTERACT)) {
            event.setCanceled(true);
            notifyDenied(player);
        }
    }

    @SubscribeEvent
    public static void onBlockLeftClick(PlayerInteractEvent.LeftClickBlock event) {
        if (!(event.getLevel() instanceof ServerLevel level)
                || !(event.getEntity() instanceof ServerPlayer player) || player.hasPermissions(2)) return;

        if (isPlayerDenied(level, event.getPos(), player, KenCraftFtbChunksData.ProtectionAction.BREAK)) {
            event.setCanceled(true);
            notifyDenied(player);
        }
    }

    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getLevel() instanceof ServerLevel level)
                || !(event.getEntity() instanceof ServerPlayer player) || player.hasPermissions(2)) return;

        if (isPlayerDenied(level, event.getTarget().blockPosition(), player,
                KenCraftFtbChunksData.ProtectionAction.INTERACT)) {
            event.setCanceled(true);
            notifyDenied(player);
        }
    }

    @SubscribeEvent
    public static void onEntityInteractSpecific(PlayerInteractEvent.EntityInteractSpecific event) {
        if (!(event.getLevel() instanceof ServerLevel level)
                || !(event.getEntity() instanceof ServerPlayer player) || player.hasPermissions(2)) return;

        if (isPlayerDenied(level, event.getTarget().blockPosition(), player,
                KenCraftFtbChunksData.ProtectionAction.INTERACT)) {
            event.setCanceled(true);
            notifyDenied(player);
        }
    }

    @SubscribeEvent
    public static void onMobGriefing(EntityMobGriefingEvent event) {
        Entity entity = event.getEntity();
        if (!(entity.level() instanceof ServerLevel level)) return;

        KenCraftFtbChunksData chunks = KenCraftFtbChunksData.get(level.getServer());
        KenCraftFtbTeamsData teams = KenCraftFtbTeamsData.get(level.getServer());
        if (chunks.blocksMobGriefing(level, entity.blockPosition(), teams)) {
            event.setResult(Event.Result.DENY);
        }
    }

    @SubscribeEvent
    public static void onMobExplosion(ExplosionEvent.Detonate event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;

        Entity directSource = event.getExplosion().getDirectSourceEntity();
        Entity causingEntity = event.getExplosion().getIndirectSourceEntity();
        if (!(directSource instanceof Mob) && !(causingEntity instanceof Mob)) return;

        KenCraftFtbChunksData chunks = KenCraftFtbChunksData.get(level.getServer());
        KenCraftFtbTeamsData teams = KenCraftFtbTeamsData.get(level.getServer());
        event.getAffectedBlocks().removeIf(pos -> chunks.blocksMobGriefing(level, pos, teams));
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

    private static boolean isPlayerDenied(ServerLevel level, BlockPos pos, ServerPlayer player,
                                          KenCraftFtbChunksData.ProtectionAction action) {
        KenCraftFtbChunksData chunks = KenCraftFtbChunksData.get(level.getServer());
        KenCraftFtbTeamsData teams = KenCraftFtbTeamsData.get(level.getServer());
        return !chunks.canPlayerModify(level, pos, player.getUUID(), teams, action);
    }

    private static void notifyDenied(ServerPlayer player) {
        player.displayClientMessage(
                net.minecraft.network.chat.Component.literal("Este chunk está protegido por KenCraft FTB."), true);
    }
}
