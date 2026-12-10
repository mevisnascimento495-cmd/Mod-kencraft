package br.mevis.kencraft.client;

import br.mevis.kencraft.item.KenCraftItems;
import br.mevis.kencraft.menu.ArtifactShopMenu;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

public final class ArtifactShopScreen extends AbstractContainerScreen<ArtifactShopMenu> {
    private static final int WIDTH = 440;
    private static final int HEIGHT = 250;
    private static final int[][] ITEM_POSITIONS = {
            {18, 52}, {224, 52},
            {18, 108}, {224, 108},
            {121, 164}
    };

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

        for (int id = 0; id < ITEM_POSITIONS.length; id++) {
            final int purchaseId = id;
            int x = left + ITEM_POSITIONS[id][0] + 38;
            int y = top + ITEM_POSITIONS[id][1] + 27;
            String price = id == 0 ? "Comprar — 8 esmeraldas" : "Comprar — 5 esmeraldas";
            addRenderableWidget(Button.builder(Component.literal(price), b -> buy(purchaseId))
                    .bounds(x, y, 158, 20).build());
        }

        addRenderableWidget(Button.builder(Component.literal("Fechar"),
                b -> Minecraft.getInstance().player.closeContainer())
                .bounds(left + 170, top + 222, 100, 20).build());
    }

    private void buy(int id) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.gameMode != null) mc.gameMode.handleInventoryButtonClick(menu.containerId, id);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partial, int mx, int my) {
        int left = (width - WIDTH) / 2;
        int top = (height - HEIGHT) / 2;
        g.fill(0, 0, width, height, 0x99000000);
        g.fill(left, top, left + WIDTH, top + HEIGHT, 0xF01B1B22);
        g.fill(left + 10, top + 10, left + WIDTH - 10, top + 42, 0xFF3B3023);
        g.drawCenteredString(font, Component.literal("LOJA DE ARTEFATOS"), width / 2, top + 17, 0xFFFFD66B);
        g.drawCenteredString(font, Component.literal("Mercador • itens especiais"), width / 2, top + 30, 0xFFD0D5DD);

        ItemStack[] stock = {
                new ItemStack(KenCraftItems.KATANA_COMUM.get()),
                new ItemStack(KenCraftItems.SPIRIT_NECKLACE.get()),
                new ItemStack(KenCraftItems.VITALITY_RING.get()),
                new ItemStack(KenCraftItems.PERCEPTION_AMULET.get()),
                new ItemStack(KenCraftItems.PARADISE_FRAGMENT.get())
        };

        for (int i = 0; i < stock.length; i++) {
            int x = left + ITEM_POSITIONS[i][0];
            int y = top + ITEM_POSITIONS[i][1];
            g.fill(x, y, x + 198, y + 52, 0xCC11141A);
            g.renderItem(stock[i], x + 10, y + 13);
            g.drawString(font, stock[i].getHoverName(), x + 38, y + 9, 0xFFFFFFFF);
        }
    }

    @Override protected void renderLabels(GuiGraphics g, int mx, int my) {}

    @Override
    public void render(GuiGraphics g, int mx, int my, float partial) {
        renderBackground(g, mx, my, partial);
        super.render(g, mx, my, partial);
    }
}
