package br.mevis.kencraft.client;

import br.mevis.kencraft.ftb.chunks.KenCraftFtbMapNetwork;
import br.mevis.kencraft.ftb.chunks.KenCraftFtbMapNetwork.ClaimMarker;
import br.mevis.kencraft.ftb.chunks.KenCraftFtbMapNetwork.MapSnapshot;
import br.mevis.kencraft.ftb.chunks.KenCraftFtbMapNetwork.WaypointMarker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * Fullscreen territory map. It visualizes real server claims and player waypoints;
 * it intentionally does not generate or pretend to display terrain textures.
 */
public final class KenCraftFtbMapScreen extends Screen {
    private static final int BACKGROUND = 0xFF101923;
    private static final int GRID_COLOR = 0x554A657A;
    private static final int PERSONAL_CLAIM_COLOR = 0xB04A90D9;

    private MapSnapshot snapshot;
    private final Map<Long, ClaimMarker> claimsByChunk = new HashMap<>();
    private double centerChunkX;
    private double centerChunkZ;
    private double zoom = 18.0;
    private boolean centerInitialized;
    private boolean dragging;
    private double lastMouseX;
    private double lastMouseY;
    private int selectedChunkX;
    private int selectedChunkZ;
    private Component selectionInfo = Component.literal("Clique em um chunk para ver sua situação.");

    public KenCraftFtbMapScreen() {
        super(Component.translatable("screen.kencraft.ftb_map.title"));
    }

    @Override
    protected void init() {
        super.init();
        if (minecraft != null && minecraft.getConnection() != null) {
            KenCraftFtbMapNetwork.requestMap();
        }
    }

    public void applySnapshot(MapSnapshot snapshot) {
        this.snapshot = snapshot;
        claimsByChunk.clear();
        for (ClaimMarker claim : snapshot.claims()) {
            claimsByChunk.put(chunkKey(claim.chunkX(), claim.chunkZ()), claim);
        }
        if (!centerInitialized) {
            centerChunkX = snapshot.playerChunkX();
            centerChunkZ = snapshot.playerChunkZ();
            selectedChunkX = snapshot.playerChunkX();
            selectedChunkZ = snapshot.playerChunkZ();
            centerInitialized = true;
        }
        updateSelectionInfo();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, 0xEF080E15);
        graphics.fill(8, 8, width - 8, height - 8, BACKGROUND);
        graphics.renderOutline(8, 8, width - 16, height - 16, 0xFF456078);

        graphics.drawString(font, title, 18, 14, 0xFFFFFFFF, true);
        if (snapshot == null) {
            graphics.drawString(font,
                    Component.translatable("screen.kencraft.ftb_map.loading"),
                    18, 34, 0xFFB8C7D5, false);
        } else {
            graphics.drawString(font, Component.literal("Dimensão: " + snapshot.dimension()),
                    18, 32, 0xFF9FB3C8, false);
            graphics.drawString(font, selectionInfo, 18, 44, 0xFFE3EAF0, false);
        }

        int mapLeft = 16;
        int mapTop = 62;
        int mapRight = width - 16;
        int mapBottom = height - 34;
        if (mapRight > mapLeft && mapBottom > mapTop) {
            graphics.fill(mapLeft, mapTop, mapRight, mapBottom, 0xFF0A1119);
            graphics.renderOutline(mapLeft, mapTop, mapRight - mapLeft, mapBottom - mapTop, 0xFF456078);
            if (snapshot != null) drawMapContents(graphics, mapLeft, mapTop, mapRight, mapBottom);
        }

        graphics.drawString(font,
                Component.translatable("screen.kencraft.ftb_map.controls"),
                18, height - 23, 0xFF9FB3C8, false);

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private void drawMapContents(GuiGraphics graphics, int left, int top, int right, int bottom) {
        double middleX = (left + right) / 2.0;
        double middleY = (top + bottom) / 2.0;
        int firstChunkX = (int) Math.floor(centerChunkX - (right - left) / (2.0 * zoom)) - 1;
        int lastChunkX = (int) Math.ceil(centerChunkX + (right - left) / (2.0 * zoom)) + 1;
        int firstChunkZ = (int) Math.floor(centerChunkZ - (bottom - top) / (2.0 * zoom)) - 1;
        int lastChunkZ = (int) Math.ceil(centerChunkZ + (bottom - top) / (2.0 * zoom)) + 1;

        for (int chunkX = firstChunkX; chunkX <= lastChunkX; chunkX++) {
            for (int chunkZ = firstChunkZ; chunkZ <= lastChunkZ; chunkZ++) {
                int tileLeft = (int) Math.floor(middleX + (chunkX - centerChunkX - 0.5) * zoom);
                int tileTop = (int) Math.floor(middleY + (chunkZ - centerChunkZ - 0.5) * zoom);
                int tileRight = (int) Math.ceil(tileLeft + zoom);
                int tileBottom = (int) Math.ceil(tileTop + zoom);
                if (tileRight < left || tileLeft > right || tileBottom < top || tileTop > bottom) continue;

                ClaimMarker claim = claimsByChunk.get(chunkKey(chunkX, chunkZ));
                if (claim != null) {
                    int color = 0xB0000000 | (claim.color() & 0x00FFFFFF);
                    graphics.fill(tileLeft + 1, tileTop + 1, tileRight - 1, tileBottom - 1, color);
                    graphics.renderOutline(tileLeft, tileTop,
                            Math.max(1, tileRight - tileLeft), Math.max(1, tileBottom - tileTop),
                            0xFF000000 | (claim.color() & 0x00FFFFFF));
                    if (claim.forceLoaded()) {
                        graphics.fill(tileRight - 4, tileTop + 1, tileRight - 1, tileTop + 4, 0xFF58D7FF);
                    }
                } else {
                    graphics.renderOutline(tileLeft, tileTop,
                            Math.max(1, tileRight - tileLeft), Math.max(1, tileBottom - tileTop),
                            GRID_COLOR);
                }
            }
        }

        for (WaypointMarker waypoint : snapshot.waypoints()) {
            double markerX = middleX + (waypoint.x() / 16.0 - centerChunkX - 0.5) * zoom;
            double markerY = middleY + (waypoint.z() / 16.0 - centerChunkZ - 0.5) * zoom;
            if (markerX < left + 3 || markerX > right - 3 || markerY < top + 3 || markerY > bottom - 3) {
                continue;
            }
            int color = waypoint.deathPoint() ? 0xFFFF6262
                    : 0xFF000000 | (waypoint.color() & 0x00FFFFFF);
            int x = (int) Math.round(markerX);
            int y = (int) Math.round(markerY);
            graphics.fill(x - 3, y - 3, x + 4, y + 4, color);
            graphics.renderOutline(x - 4, y - 4, 8, 8, 0xFFFFFFFF);
            if (zoom >= 16.0) {
                graphics.drawString(font, waypoint.name(), x + 6, y - 4, 0xFFFFFFFF, true);
            }
        }

        double playerX = middleX;
        double playerY = middleY;
        graphics.fill((int) playerX - 1, (int) playerY - 7,
                (int) playerX + 2, (int) playerY + 8, 0xFFFFFFFF);
        graphics.fill((int) playerX - 7, (int) playerY - 1,
                (int) playerX + 8, (int) playerY + 2, 0xFFFFFFFF);
        graphics.renderOutline((int) playerX - 4, (int) playerY - 4, 8, 8, 0xFF39E0A1);
    }

    private void updateSelectionInfo() {
        ClaimMarker claim = claimsByChunk.get(chunkKey(selectedChunkX, selectedChunkZ));
        if (claim == null) {
            selectionInfo = Component.literal("Chunk [" + selectedChunkX + ", " + selectedChunkZ + "]: livre");
        } else {
            String forced = claim.forceLoaded() ? " | force-load ativo" : "";
            selectionInfo = Component.literal("Chunk [" + selectedChunkX + ", " + selectedChunkZ + "] | "
                    + claim.teamName() + " | Dono: " + claim.ownerName() + forced);
        }
    }

    private static long chunkKey(int x, int z) {
        return ((long) x << 32) ^ (z & 0xFFFFFFFFL);
    }

    private boolean insideMap(double mouseX, double mouseY) {
        return mouseX >= 16 && mouseX <= width - 16
                && mouseY >= 62 && mouseY <= height - 34;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && insideMap(mouseX, mouseY)) {
            double middleX = width / 2.0;
            double middleY = (62 + height - 34) / 2.0;
            selectedChunkX = (int) Math.floor(centerChunkX + 0.5 + (mouseX - middleX) / zoom);
            selectedChunkZ = (int) Math.floor(centerChunkZ + 0.5 + (mouseY - middleY) / zoom);
            updateSelectionInfo();
            dragging = true;
            lastMouseX = mouseX;
            lastMouseY = mouseY;
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (dragging && button == 0) {
            centerChunkX -= (mouseX - lastMouseX) / zoom;
            centerChunkZ -= (mouseY - lastMouseY) / zoom;
            lastMouseX = mouseX;
            lastMouseY = mouseY;
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) dragging = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (insideMap(mouseX, mouseY) && scrollY != 0.0) {
            zoom = Math.max(6.0, Math.min(48.0, zoom * (scrollY > 0 ? 1.15 : 0.87)));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
