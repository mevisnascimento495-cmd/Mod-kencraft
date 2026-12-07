package br.mevis.kencraft.forge.client;

import br.mevis.kencraft.forge.ForgeEntities;
import br.mevis.kencraft.forge.KenCraftForge;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(
        modid = KenCraftForge.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.MOD,
        value = Dist.CLIENT
)
public final class ForgeClientEvents {
    private static final ResourceLocation RINKA_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(KenCraftForge.MOD_ID, "textures/entity/rinka.png");
    private static final ResourceLocation RINKA_HUNGRY_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(KenCraftForge.MOD_ID, "textures/entity/rinka_hungry.png");
    private static final ResourceLocation RINKA_AKIRA_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(KenCraftForge.MOD_ID, "textures/entity/rinka_rank_b_akira.png");
    private static final ResourceLocation RISHIN_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(KenCraftForge.MOD_ID, "textures/entity/rishin_generated.png");
    private static final ResourceLocation ARF_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(KenCraftForge.MOD_ID, "textures/entity/arf.png");

    private ForgeClientEvents() {
    }

    @SubscribeEvent
    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ForgeEntities.RINKA.get(),
                context -> new ForgeHumanoidRenderer<>(context, RINKA_TEXTURE));
        event.registerEntityRenderer(ForgeEntities.RANK_C_RINKA.get(),
                context -> new ForgeHumanoidRenderer<>(context, RINKA_TEXTURE));
        event.registerEntityRenderer(ForgeEntities.RINKA_HUNGRY.get(),
                context -> new ForgeHumanoidRenderer<>(context, RINKA_HUNGRY_TEXTURE));
        event.registerEntityRenderer(ForgeEntities.RINKA_RANK_B_AKIRA.get(),
                context -> new ForgeHumanoidRenderer<>(context, RINKA_AKIRA_TEXTURE));
        event.registerEntityRenderer(ForgeEntities.RISHIN.get(),
                context -> new ForgeHumanoidRenderer<>(context, RISHIN_TEXTURE));
        event.registerEntityRenderer(ForgeEntities.ARF_INVESTIGATOR.get(),
                context -> new ForgeHumanoidRenderer<>(context, ARF_TEXTURE));
        event.registerEntityRenderer(ForgeEntities.INTERIOR_SPIRIT.get(),
                ForgeInteriorSpiritRenderer::new);
    }
}
