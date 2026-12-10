package br.mevis.kencraft.menu;

import br.mevis.kencraft.item.KenCraftItems;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class ArtifactShopMenu extends AbstractContainerMenu {
    private static final int ITEM_PRICE = 5;
    private static final int KATANA_PRICE = 8;

    public ArtifactShopMenu(int id, Inventory inv) { this(id, inv, KenCraftMenus.ARTIFACT_SHOP.get()); }
    private ArtifactShopMenu(int id, Inventory inv, MenuType<?> type) { super(type, id); }

    @Override public boolean stillValid(Player player) { return true; }
    @Override public ItemStack quickMoveStack(Player player, int index) { return ItemStack.EMPTY; }

    @Override public boolean clickMenuButton(Player player, int id) {
        if (!(player instanceof ServerPlayer sp)) return false;

        ItemStack purchase = switch (id) {
            case 0 -> new ItemStack(KenCraftItems.KATANA_COMUM.get());
            case 1 -> new ItemStack(KenCraftItems.SPIRIT_NECKLACE.get());
            case 2 -> new ItemStack(KenCraftItems.VITALITY_RING.get());
            case 3 -> new ItemStack(KenCraftItems.PERCEPTION_AMULET.get());
            case 4 -> new ItemStack(KenCraftItems.PARADISE_FRAGMENT.get());
            default -> ItemStack.EMPTY;
        };
        if (purchase.isEmpty()) return false;

        int price = id == 0 ? KATANA_PRICE : ITEM_PRICE;
        if (!takeEmeralds(sp, price)) {
            sp.sendSystemMessage(Component.literal("§cVocê precisa de " + price + " esmeraldas."));
            return false;
        }

        String itemName = purchase.getHoverName().getString();
        sp.getInventory().placeItemBackInInventory(purchase);
        sp.sendSystemMessage(Component.literal("§aCompra concluída: " + itemName + "."));
        return true;
    }

    private static boolean takeEmeralds(ServerPlayer player, int amount) {
        int total = 0;
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(Items.EMERALD)) total += stack.getCount();
        }
        if (total < amount) return false;

        int remaining = amount;
        for (int i = 0; i < player.getInventory().items.size() && remaining > 0; i++) {
            ItemStack stack = player.getInventory().items.get(i);
            if (!stack.is(Items.EMERALD)) continue;
            int take = Math.min(remaining, stack.getCount());
            player.getInventory().removeItem(i, take);
            remaining -= take;
        }
        return true;
    }
}
