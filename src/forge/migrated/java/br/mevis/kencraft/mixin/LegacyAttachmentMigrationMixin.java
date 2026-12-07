package br.mevis.kencraft.mixin;

import br.mevis.kencraft.forge.data.ForgePlayerData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Bridges player saves from NeoForge's attachment storage into the Forge
 * capability provider after Forge has loaded the entity's own capability NBT.
 */
@Mixin(Entity.class)
public abstract class LegacyAttachmentMigrationMixin {
    @Inject(method = "load", at = @At("TAIL"))
    private void kencraft$importLegacyPlayerAttachments(CompoundTag serialized, CallbackInfo ci) {
        if ((Object) this instanceof Player player) {
            ForgePlayerData.migrateLegacyAttachments(player, serialized);
        }
    }
}
