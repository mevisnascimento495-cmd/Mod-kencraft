package br.mevis.kencraft.client;

import br.mevis.kencraft.forge.data.ForgePlayerData;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;

public final class ForgeClientSync {
    private ForgeClientSync() {}

    public static void receive(int entityId, CompoundTag tag) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) return;
        Entity entity = minecraft.level.getEntity(entityId);
        if (entity == null) return;
        entity.getCapability(ForgePlayerData.DATA).ifPresent(data ->
                data.deserializeNBT(minecraft.level.registryAccess(), tag));
    }
}
