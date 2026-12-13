package br.mevis.kencraft.ftb.chunks;

import br.mevis.kencraft.KenCraft;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.AddGuiOverlayLayersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.loading.FMLPaths;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * Lightweight FTB Chunks territory minimap.
 *
 * The minimap uses the server-authoritative claim and waypoint snapshot shared
 * with the fullscreen map. It deliberately renders territory data rather than
 * inventing terrain or biome imagery.
 */
@EventBusSubscriber(modid = KenCraft.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class KenCraftFtbMinimap {
    private static final int PANEL_WIDTH = 124;
    private static final int PANEL_HEIGHT = 143;
    private static final int TILE_SIZE = 8;
    private static final int RADIUS = 5;
    private static final int GRID_SIZE = (RADIUS * 2 + 1) * TILE_SIZE;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static final Map<Long, KenCraftFtbMapNetwork.ClaimMarker> CLAIMS_BY_CHUNK = new HashMap<>();
    private static KenCraftFtbMapNetwork.MapSnapshot snapshot;
    private static boolean visible = true;
    private static boolean settingsLoaded;
    private static int refreshTicker;
    private static String lastDimension;

    private KenCraftFtbMinimap() {
    }

    @SubscribeEvent
    public static void addLayers(AddGuiOverlayLayersEvent event) {
        event.getLayeredDraw().add(
                ResourceLocation.fromNamespaceAndPath(KenCraft.MOD_ID, "ftb_chunks_minimap"),
                KenCraftFtbMinimap::render
        );
    }

    /** Refresh the server snapshot on join, dimension changes and periodically. */
    public static void tick() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null || minecraft.getConnection() == null) {
            lastDimension = null;
            refreshTicker = 0;
            return;
        }

        String dimension = minecraft.level.dimension().location().toString();
        if (!dimension.equals(lastDimension)) {
            lastDimension = dimension;
            refreshTicker = 199;
        }

        if (++refreshTicker >= 200) {
            refreshTicker = 0;
            KenCraftFtbMapNetwork.requestMap();
        }
    }

    public static void applySnapshot(KenCraftFtbMapNetwork.MapSnapshot nextSnapshot) {
        snapshot = nextSnapshot;
        CLAIMS_BY_CHUNK.clear();
        for (KenCraftFtbMapNetwork.ClaimMarker claim : nextSnapshot.claims()) {
            CLAIMS_BY_CHUNK.put(chunkKey(claim.chunkX(), claim.chunkZ()), claim);
        }
    }

    public static void toggleVisibility() {
        ensureSettingsLoaded();
        visible = !visible;
        saveSettings();
    }

    public static boolean isVisible() {
        ensureSettingsLoaded();
        return visible;
    }

    private static void render(GuiGraphics graphics, net.minecraft.client.DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!isVisible() || minecraft.player == null || minecraft.level == null
                || minecraft.options.hideGui || minecraft.screen != null) {
            return;
        }

        int screenWidth = minecraft.getWindow().getGuiScaledWidth();
        int left = screenWidth - PANEL_WIDTH - 8;
        int top = 8;
        int right = left + PANEL_WIDTH;
        int bottom = top + PANEL_HEIGHT;

        graphics.fill(left, top, right, bottom, 0xD0101720);
        graphics.fill(left, top, right, top + 2, 0xFF58C7E8);
        graphics.renderOutline(left, top, PANEL_WIDTH, PANEL_HEIGHT, 0xFF456477);
        graphics.drawString(minecraft.font, "FTB CHUNKS", left + 7, top + 6, 0xFF8BE0F4, false);

        int gridLeft = left + (PANEL_WIDTH - GRID_SIZE) / 2;
        int gridTop = top + 23;
        graphics.fill(gridLeft, gridTop, gridLeft + GRID_SIZE, gridTop + GRID_SIZE, 0xFF091018);

        int playerChunkX = minecraft.player.chunkPosition().x;
        int playerChunkZ = minecraft.player.chunkPosition().z;
        boolean hasSnapshot = snapshot != null
                && snapshot.dimension().equals(minecraft.level.dimension().location().toString());

        for (int dz = -RADIUS; dz <= RADIUS; dz++) {
            for (int dx = -RADIUS; dx <= RADIUS; dx++) {
                int chunkX = playerChunkX + dx;
                int chunkZ = playerChunkZ + dz;
                int tileLeft = gridLeft + (dx + RADIUS) * TILE_SIZE;
                int tileTop = gridTop + (dz + RADIUS) * TILE_SIZE;
                int color = 0xFF192632;

                if (hasSnapshot) {
                    KenCraftFtbMapNetwork.ClaimMarker claim = CLAIMS_BY_CHUNK.get(chunkKey(chunkX, chunkZ));
                    if (claim != null) {
                        color = 0xB0000000 | (claim.color() & 0x00FFFFFF);
                    }
                }

                graphics.fill(tileLeft + 1, tileTop + 1,
                        tileLeft + TILE_SIZE - 1, tileTop + TILE_SIZE - 1, color);
                graphics.renderOutline(tileLeft, tileTop, TILE_SIZE, TILE_SIZE, 0x553C5362);
            }
        }

        int centerX = gridLeft + GRID_SIZE / 2;
        int centerY = gridTop + GRID_SIZE / 2;

        if (hasSnapshot) {
            for (KenCraftFtbMapNetwork.WaypointMarker waypoint : snapshot.waypoints()) {
                double markerX = centerX + (waypoint.x() - minecraft.player.getX()) * TILE_SIZE / 16.0;
                double markerY = centerY + (waypoint.z() - minecraft.player.getZ()) * TILE_SIZE / 16.0;
                if (markerX < gridLeft + 2 || markerX > gridLeft + GRID_SIZE - 2
                        || markerY < gridTop + 2 || markerY > gridTop + GRID_SIZE - 2) {
                    continue;
                }

                int markerColor = waypoint.deathPoint() ? 0xFFFF6262
                        : 0xFF000000 | (waypoint.color() & 0x00FFFFFF);
                int x = (int) Math.round(markerX);
                int y = (int) Math.round(markerY);
                graphics.fill(x - 2, y - 2, x + 3, y + 3, markerColor);
                graphics.renderOutline(x - 2, y - 2, 5, 5, 0xFFFFFFFF);
            }
        }

        graphics.fill(centerX - 2, centerY - 2, centerX + 3, centerY + 3, 0xFFFFFFFF);
        double yaw = Math.toRadians(minecraft.player.getYRot());
        int headingX = centerX - (int) Math.round(Math.sin(yaw) * 5.0);
        int headingY = centerY + (int) Math.round(Math.cos(yaw) * 5.0);
        graphics.fill(headingX - 1, headingY - 1, headingX + 2, headingY + 2, 0xFF58E1FF);

        String coords = "X " + minecraft.player.getBlockX() + "  Z " + minecraft.player.getBlockZ();
        graphics.drawCenteredString(minecraft.font, coords,
                left + PANEL_WIDTH / 2, gridTop + GRID_SIZE + 7, 0xFFE0E8EE);
        graphics.drawCenteredString(minecraft.font, hasSnapshot ? "Você" : "Sincronizando...",
                left + PANEL_WIDTH / 2, bottom - 12, 0xFF9FB3C8);
    }

    private static long chunkKey(int x, int z) {
        return ((long) x << 32) ^ (z & 0xFFFFFFFFL);
    }

    private static void ensureSettingsLoaded() {
        if (settingsLoaded) return;
        settingsLoaded = true;
        Path settingsPath = settingsPath();
        if (!Files.exists(settingsPath)) return;

        try {
            JsonObject settings = JsonParser.parseString(
                    Files.readString(settingsPath, StandardCharsets.UTF_8)).getAsJsonObject();
            if (settings.has("ftbMinimapVisible")) {
                visible = settings.get("ftbMinimapVisible").getAsBoolean();
            }
        } catch (Exception exception) {
            System.err.println("[KenCraft] Não foi possível ler kencraft-client.json: "
                    + exception.getMessage());
        }
    }

    private static void saveSettings() {
        JsonObject settings = new JsonObject();
        settings.addProperty("ftbMinimapVisible", visible);
        Path settingsPath = settingsPath();

        try {
            Files.createDirectories(settingsPath.getParent());
            Files.writeString(settingsPath, GSON.toJson(settings), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            System.err.println("[KenCraft] Não foi possível salvar kencraft-client.json: "
                    + exception.getMessage());
        }
    }

    private static Path settingsPath() {
        return FMLPaths.CONFIGDIR.get().resolve("kencraft-client.json");
    }
}
