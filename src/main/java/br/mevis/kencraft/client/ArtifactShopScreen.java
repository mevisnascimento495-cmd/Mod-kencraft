package br.mevis.kencraft.client;

import br.mevis.kencraft.item.KenCraftItems;
import br.mevis.kencraft.menu.ArtifactShopMenu;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public final class ArtifactShopScreen extends AbstractContainerScreen<ArtifactShopMenu> {
    private static final int WIDTH = 420;
    private static final int HEIGHT = 208;
    private static final int CARD_WIDTH = 78;
    private static final int CARD_GAP = 82;

    public ArtifactShopScreen(ArtifactShopMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        imageWidth = WIDTH;
        imageHeight = HEIGHT;
    }

    @Override
    protected void init() {
        super.init();

        int left = (width - WIDTH) / 2;
        int top = (height - HEIGHT) / 2;

        for (int offer = 0; offer < 5; offer++) {
            int offerId = offer;
            String price = offer == 0 ? "8 esmeraldas" : "5 esmeraldas";
            addRenderableWidget(Button.builder(
                    Component.literal(price),
                    button -> buy(offerId)
            ).bounds(left + 6 + offer * CARD_GAP, top + 130, CARD_WIDTH, 22).build());
        }

        addRenderableWidget(Button.builder(
                Component.literal("Fechar"),
                button -> {
                    Minecraft minecraft = Minecraft.getInstance();
                    if (minecraft.player != null) {
                        minecraft.player.closeContainer();
                    }
                }
        ).bounds(left + (WIDTH - 100) / 2, top + 178, 100, 20).build());
    }

    private void buy(int id) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.gameMode != null) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
        }
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int left = (width - WIDTH) / 2;
        int top = (height - HEIGHT) / 2;

        graphics.fill(0, 0, width, height, 0x99000000);
        graphics.fill(left, top, left + WIDTH, top + HEIGHT, 0xF01B1B22);
        graphics.fill(left + 10, top + 10, left + WIDTH - 10, top + 42, 0xFF3B3023);

        graphics.drawCenteredString(font, Component.literal("LOJA DE ARTEFATOS"),
                width / 2, top + 15, 0xFFFFD66B);
        graphics.drawCenteredString(font, Component.literal("Mercador • itens especiais"),
                width / 2, top + 29, 0xFFD0D5DD);

        drawOffer(graphics, KenCraftItems.KATANA_COMUM.get(), "Katana Comum", left + 6, top);
        drawOffer(graphics, KenCraftItems.SPIRIT_NECKLACE.get(), "Colar do Espírito", left + 6 + CARD_GAP, top);
        drawOffer(graphics, KenCraftItems.VITALITY_RING.get(), "Anel da Vitalidade", left + 6 + CARD_GAP * 2, top);
        drawOffer(graphics, KenCraftItems.PERCEPTION_AMULET.get(), "Amuleto da Percepção", left + 6 + CARD_GAP * 3, top);
        drawOffer(graphics, KenCraftItems.PARADISE_FRAGMENT.get(), "Fragmento do Paraíso", left + 6 + CARD_GAP * 4, top);
    }

    private void drawOffer(GuiGraphics graphics, Item item, String name, int x, int top) {
        graphics.fill(x, top + 48, x + CARD_WIDTH, top + 160, 0xCC11141A);
        graphics.renderItem(new ItemStack(item), x + 31, top + 54);

        List<FormattedCharSequence> lines = font.split(Component.literal(name), CARD_WIDTH - 4);
        int lineCount = Math.min(2, lines.size());
        for (int line = 0; line < lineCount; line++) {
            graphics.drawCenteredString(font, lines.get(line),
                    x + CARD_WIDTH / 2, top + 78 + line * 10, 0xFFFFFFFF);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);
    }
}
