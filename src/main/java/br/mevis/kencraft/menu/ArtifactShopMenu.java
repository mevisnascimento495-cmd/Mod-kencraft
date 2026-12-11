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
    private static final int ARTIFACT_PRICE = 5;

    public ArtifactShopMenu(int id, Inventory inv) {
        this(id, inv, KenCraftMenus.ARTIFACT_SHOP.get());
    }

    private ArtifactShopMenu(int id, Inventory inv, MenuType<?> type) {
        super(type, id);
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return false;
        }

        ItemStack artifact = switch (id) {
            case 0 -> new ItemStack(KenCraftItems.SPIRIT_NECKLACE.get());
            case 1 -> new ItemStack(KenCraftItems.VITALITY_RING.get());
            case 2 -> new ItemStack(KenCraftItems.PERCEPTION_AMULET.get());
            case 3 -> new ItemStack(KenCraftItems.PARADISE_FRAGMENT.get());
            default -> ItemStack.EMPTY;
        };

        if (artifact.isEmpty()) {
            return false;
        }

        if (!takeEmeralds(serverPlayer, ARTIFACT_PRICE)) {
            serverPlayer.sendSystemMessage(Component.literal(
                    "§cVocê precisa de " + ARTIFACT_PRICE + " esmeraldas."
            ));
            return false;
        }

        serverPlayer.getInventory().placeItemBackInInventory(artifact);
        serverPlayer.sendSystemMessage(Component.literal(
                "§aCompra concluída: " + artifact.getHoverName().getString() + "."
        ));
        return true;
    }

    private static boolean takeEmeralds(ServerPlayer player, int amount) {
        int total = 0;
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(Items.EMERALD)) {
                total += stack.getCount();
            }
        }

        if (total < amount) {
            return false;
        }

        int remaining = amount;
        for (int i = 0; i < player.getInventory().items.size() && remaining > 0; i++) {
            ItemStack stack = player.getInventory().items.get(i);
            if (!stack.is(Items.EMERALD)) {
                continue;
            }

            int take = Math.min(remaining, stack.getCount());
            player.getInventory().removeItem(i, take);
            remaining -= take;
        }

        return true;
    }
}
