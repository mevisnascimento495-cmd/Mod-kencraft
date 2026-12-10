package br.mevis.kencraft.client;

import br.mevis.kencraft.KenCraft;
import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.InputEvent;
import org.lwjgl.glfw.GLFW;

/** Handles clicks on the small status-HUD visibility control. */
@EventBusSubscriber(modid = KenCraft.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class KenCraftHudToggleInput {
    private KenCraftHudToggleInput() {
    }

    @SubscribeEvent
    public static void onMouseButton(InputEvent.MouseButton.Pre event) {
        if (event.getButton() != GLFW.GLFW_MOUSE_BUTTON_LEFT
                || event.getAction() != GLFW.GLFW_PRESS) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.options.hideGui) {
            return;
        }

        Window window = minecraft.getWindow();
        if (window.getWidth() <= 0 || window.getHeight() <= 0) {
            return;
        }

        double mouseX = minecraft.mouseHandler.xpos()
                * window.getGuiScaledWidth() / (double) window.getWidth();
        double mouseY = minecraft.mouseHandler.ypos()
                * window.getGuiScaledHeight() / (double) window.getHeight();

        if (KenCraftStatusHud.handleToggleClick(mouseX, mouseY)) {
            event.setCanceled(true);
        }
    }
}
