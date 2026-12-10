package br.mevis.kencraft.client;

import br.mevis.kencraft.KenCraft;
import br.mevis.kencraft.data.ModAttachments;
import br.mevis.kencraft.data.PlayerData;
import br.mevis.kencraft.data.Race;
import br.mevis.kencraft.data.StoryProgress;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.client.event.AddGuiOverlayLayersEvent;
import net.minecraft.client.DeltaTracker;
import net.minecraft.resources.ResourceLocation;

@EventBusSubscriber(modid = KenCraft.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class KenCraftStatusHud {
    private static final int PADDING = 7;
    private static final int LINE_HEIGHT = 13;
    private static final int MIN_WIDTH = 188;
    private static final int BAR_HEIGHT = 4;
    private static final int TOGGLE_SIZE = 18;
    private static boolean hudVisible = true;
    private static int toggleX = 8;
    private static int toggleY = 8;

    private KenCraftStatusHud() {}

    @SubscribeEvent
    public static void addLayers(AddGuiOverlayLayersEvent event) {
        event.getLayeredDraw().add(
                ResourceLocation.fromNamespaceAndPath(KenCraft.MOD_ID, "status_hud"),
                KenCraftStatusHud::render
        );
    }

    private static void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.options.hideGui) {
            return;
        }

        if (!hudVisible) {
            drawToggleButton(graphics, minecraft, 8, 8, false);
            return;
        }

        PlayerData data = minecraft.player.getData(ModAttachments.PLAYER_DATA);
        StoryProgress story = minecraft.player.getData(ModAttachments.STORY_PROGRESS);
        int statusLimit = story.stage() >= 2 ? PlayerData.MAX_STATUS : 20;

        int x = 8;
        int y = 8;
        boolean noRace = data.race() == Race.NONE;
        boolean rinka = data.race() == Race.RINKA;
        boolean hasJio = data.race() == Race.HUMAN || data.race() == Race.HYBRID || data.race() == Race.JASHIN;

        String race = switch (data.race()) {
            case RINKA -> "Rinka";
            case HUMAN -> "Humano";
            case HYBRID -> "Híbrido";
            case JASHIN -> "Jashin";
            case NONE -> "Sem raça";
        };

        int health = (int) Math.ceil(minecraft.player.getHealth());
        int maxHealth = Math.max(1, (int) Math.ceil(minecraft.player.getMaxHealth()));
        int maxJio = data.maxJio();

        String[] names = rinka
                ? new String[]{"Força", "Defesa/Resistência", "Inteligência", "Velocidade", "Genética"}
                : new String[]{"Força", "Vida", "Percepção", "Desenvolvimento espiritual", "Velocidade"};
        int[] values = rinka
                ? new int[]{data.strength(), data.defense(), data.intelligence(), data.speed(), data.genetics()}
                : new int[]{data.strength(), data.life(), data.perception(), data.spiritualDevelopment(), data.speed()};

        int longestLine = minecraft.font.width("Raça: " + race);
        if (noRace) {
            longestLine = Math.max(longestLine, minecraft.font.width("Digite Rinka ou Humano"));
        } else {
            for (int i = 0; i < names.length; i++) {
                String line = names[i] + ": " + values[i] + "/" + statusLimit
                        + " (" + PlayerData.spentPoints(values[i]) + " pontos)";
                longestLine = Math.max(longestLine, minecraft.font.width(line));
            }
        }

        String healthText = "Vida: " + health + "/" + maxHealth;
        longestLine = Math.max(longestLine, minecraft.font.width(healthText));
        if (!noRace && hasJio) {
            longestLine = Math.max(longestLine, minecraft.font.width("Jio: " + data.jio() + "/" + maxJio));
        }
        if (!noRace) {
            longestLine = Math.max(longestLine, minecraft.font.width("XP Mental: " + data.mentalXp()));
            longestLine = Math.max(longestLine, minecraft.font.width("XP Física: " + data.physicalXp()));
        }

        int width = Math.min(minecraft.getWindow().getGuiScaledWidth() - 16,
                Math.max(MIN_WIDTH, longestLine + PADDING * 2));
        int contentHeight = 36;
        contentHeight += noRace ? LINE_HEIGHT : names.length * LINE_HEIGHT;
        contentHeight += 3 + 11 + BAR_HEIGHT + 5;
        if (!noRace && hasJio) {
            contentHeight += 11 + BAR_HEIGHT + 5;
        }
        if (!noRace) {
            contentHeight += LINE_HEIGHT + 9;
        }
        contentHeight += 5;
        int height = contentHeight;

        graphics.fill(x, y, x + width, y + height, 0xB0101018);
        graphics.fill(x, y, x + width, y + 2, 0xFF7AD7FF);
        graphics.drawString(minecraft.font, Component.literal("KenCraft"), x + PADDING, y + 6, 0xFF7AD7FF);
        graphics.drawString(minecraft.font, Component.literal("Raça: " + race), x + PADDING, y + 19, 0xFFFFFFFF);
        graphics.fill(x + PADDING, y + 30, x + width - PADDING, y + 31, 0x665E7182);

        int currentY = y + 36;
        if (noRace) {
            graphics.drawString(minecraft.font, Component.literal("Digite Rinka ou Humano"),
                    x + PADDING, currentY, 0xFFFFD166);
            currentY += LINE_HEIGHT;
        } else {
            for (int i = 0; i < names.length; i++) {
                drawStatus(graphics, minecraft, x, currentY, names[i], values[i], statusLimit);
                currentY += LINE_HEIGHT;
            }
        }

        currentY += 3;
        graphics.drawString(minecraft.font, Component.literal(healthText), x + PADDING, currentY, 0xFFFFFFFF);
        currentY += 11;
        drawBar(graphics, x + PADDING, currentY, width - PADDING * 2,
                (double) health / maxHealth, 0xFFE45B5B);
        currentY += BAR_HEIGHT + 5;

        if (!noRace && hasJio) {
            graphics.drawString(minecraft.font,
                    Component.literal("Jio: " + data.jio() + "/" + maxJio),
                    x + PADDING, currentY, 0xFF7AD7FF);
            currentY += 11;
            drawBar(graphics, x + PADDING, currentY, width - PADDING * 2,
                    maxJio <= 0 ? 0.0D : (double) data.jio() / maxJio, 0xFF55BDEB);
            currentY += BAR_HEIGHT + 5;
        }

        if (!noRace) {
            graphics.drawString(minecraft.font, Component.literal("XP Mental: " + data.mentalXp()),
                    x + PADDING, currentY, 0xFFB8C5D1);
            currentY += LINE_HEIGHT;
            graphics.drawString(minecraft.font, Component.literal("XP Física: " + data.physicalXp()),
                    x + PADDING, currentY, 0xFFB8C5D1);
        }
        drawToggleButton(graphics, minecraft, x + width - TOGGLE_SIZE - 3, y + 3, true);
    }

    public static boolean handleToggleClick(double mouseX, double mouseY) {
        if (mouseX < toggleX || mouseX > toggleX + TOGGLE_SIZE
                || mouseY < toggleY || mouseY > toggleY + TOGGLE_SIZE) {
            return false;
        }

        hudVisible = !hudVisible;
        return true;
    }

    private static void drawToggleButton(GuiGraphics graphics, Minecraft minecraft,
                                         int x, int y, boolean visible) {
        toggleX = x;
        toggleY = y;

        graphics.fill(x, y, x + TOGGLE_SIZE, y + TOGGLE_SIZE, 0xEE101820);
        graphics.fill(x, y, x + TOGGLE_SIZE, y + 1, 0xFF7AD7FF);
        graphics.fill(x, y + TOGGLE_SIZE - 1, x + TOGGLE_SIZE, y + TOGGLE_SIZE, 0xFF7AD7FF);
        graphics.drawCenteredString(
                minecraft.font,
                Component.literal(visible ? "×" : "+"),
                x + TOGGLE_SIZE / 2,
                y + 4,
                0xFFFFFFFF
        );
    }

    private static void drawStatus(GuiGraphics graphics, Minecraft minecraft, int x, int y,
                                   String name, int value, int statusLimit) {
        String text = name + ": " + value + "/" + statusLimit
                + " (" + PlayerData.spentPoints(value) + " pontos)";
        graphics.drawString(minecraft.font, Component.literal(text), x + PADDING, y, 0xFFFFFFFF);
    }

    private static void drawBar(GuiGraphics graphics, int x, int y, int width,
                                double progress, int color) {
        int safeWidth = Math.max(0, width);
        double clampedProgress = Math.max(0.0D, Math.min(1.0D, progress));
        graphics.fill(x, y, x + safeWidth, y + BAR_HEIGHT, 0xFF343B45);
        int filledWidth = (int) Math.round(safeWidth * clampedProgress);
        if (filledWidth > 0) {
            graphics.fill(x, y, x + filledWidth, y + BAR_HEIGHT, color);
        }
    }
}
