package br.mevis.kencraft.client;

import br.mevis.kencraft.KenCraft;
import br.mevis.kencraft.entity.*;
import br.mevis.kencraft.event.SpiritualTrainingSystem;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid=KenCraft.MOD_ID,bus=EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
public final class KenCraftEntityRenderers {
 public static final ModelLayerLocation KIKAN_LAYER=new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(KenCraft.MOD_ID,"kikan"),"main");
 public static final ResourceLocation KIKAN_MODEL_TEXTURE=ResourceLocation.fromNamespaceAndPath(KenCraft.MOD_ID,"textures/entity/kikan_rework.png");
 private static final ResourceLocation LOW_RANK_RINKA_TEXTURE=ResourceLocation.fromNamespaceAndPath(KenCraft.MOD_ID,"textures/entity/rinka.png");
 private static final ResourceLocation RANK_D_RINKA_TEXTURE=ResourceLocation.fromNamespaceAndPath(KenCraft.MOD_ID,"textures/entity/rinka_rank_d.png");
 private static final ResourceLocation RANK_E_RINKA_TEXTURE=ResourceLocation.fromNamespaceAndPath(KenCraft.MOD_ID,"textures/entity/rinka_rank_e.png");
 private static final ResourceLocation RANK_C_RINKA_TEXTURE=ResourceLocation.fromNamespaceAndPath(KenCraft.MOD_ID,"textures/entity/rank_c_rinka.png");
 private static final ResourceLocation RISHIN_TEXTURE=ResourceLocation.fromNamespaceAndPath(KenCraft.MOD_ID,"textures/entity/rishin_generated.png");
 private static final ResourceLocation KENKI_SENKO_TEXTURE=ResourceLocation.fromNamespaceAndPath(KenCraft.MOD_ID,"textures/entity/kenki_senko.png");
 private static final ResourceLocation MITSO_TEXTURE=ResourceLocation.fromNamespaceAndPath(KenCraft.MOD_ID,"textures/entity/mitso.png");
 private static final ResourceLocation AODAI_TEXTURE=ResourceLocation.fromNamespaceAndPath(KenCraft.MOD_ID,"textures/entity/aodai.png");
 private static final ResourceLocation SHOP_TEXTURE=ResourceLocation.fromNamespaceAndPath(KenCraft.MOD_ID,"textures/entity/arf.png");
 private static final ResourceLocation INTERIOR_SPIRIT_PARADISE_TEXTURE=ResourceLocation.fromNamespaceAndPath(KenCraft.MOD_ID,"textures/entity/interior_spirit_paradise.png");
 private static final ResourceLocation INTERIOR_SPIRIT_KING_TEXTURE=ResourceLocation.fromNamespaceAndPath(KenCraft.MOD_ID,"textures/entity/interior_spirit_king_of_lies.png");
 private KenCraftEntityRenderers(){}
 @SubscribeEvent public static void registerRenderers(EntityRenderersEvent.RegisterRenderers e){
  e.registerEntityRenderer(KenCraftEntities.ONOKI.get(),OnokiRenderer::new);
  e.registerEntityRenderer(KenCraftEntities.AKIO_GINSHO.get(),AkioGinshoRenderer::new);
  e.registerEntityRenderer(KenCraftEntities.RANK_D_RINKA.get(),RankDRinkaRenderer::new);
  e.registerEntityRenderer(KenCraftEntities.RANK_E_RINKA.get(),RankERinkaRenderer::new);
  e.registerEntityRenderer(KenCraftEntities.RANK_C_RINKA.get(),RankCRinkaRenderer::new);
  e.registerEntityRenderer(KenCraftEntities.RINKA_HUNGRY.get(),RinkaHungryRenderer::new);
  e.registerEntityRenderer(KenCraftEntities.RINKA_RANK_B_AKIRA.get(),RinkaRankBAkiraRenderer::new);
  e.registerEntityRenderer(KenCraftEntities.RINKA_RANK_B_YASURA.get(),YasuraRenderer::new);
  e.registerEntityRenderer(KenCraftEntities.MASAKI.get(),MasakiRenderer::new);
  e.registerEntityRenderer(KenCraftEntities.RISHIN.get(),RishinRenderer::new);
  e.registerEntityRenderer(KenCraftEntities.KENKI_SENKO.get(),KenkiSenkoRenderer::new);
  e.registerEntityRenderer(KenCraftEntities.MITSO.get(),MitsoRenderer::new);
  e.registerEntityRenderer(KenCraftEntities.AODAI.get(),AodaiRenderer::new);
  e.registerEntityRenderer(KenCraftEntities.INTERIOR_SPIRIT.get(),InteriorSpiritRenderer::new);
  e.registerEntityRenderer(KenCraftEntities.ARTIFACT_SHOP.get(),ArtifactShopRenderer::new);
 }
 @SubscribeEvent public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions e){
  e.registerLayerDefinition(KIKAN_LAYER,KikanModel::createBodyLayer);
  e.registerLayerDefinition(AodaiSnakeModel.LAYER,AodaiSnakeModel::createBodyLayer);
 }
 @SubscribeEvent public static void addPlayerLayers(EntityRenderersEvent.AddLayers e){
  for(PlayerSkin.Model skin:e.getSkins())if(e.getPlayerSkin(skin) instanceof PlayerRenderer pr){pr.addLayer(new KikanLayer(pr,e.getEntityModels()));pr.addLayer(new JioAuraLayer(pr,e.getEntityModels()));}
 }
 private static HumanoidModel<InteriorSpiritEntity> spiritModel(EntityRendererProvider.Context c){return new NaturalHumanoidModel<>(c.bakeLayer(net.minecraft.client.model.geom.ModelLayers.PLAYER));}
 private static final class RankDRinkaRenderer extends HumanoidMobRenderer<RankDRinkaEntity,HumanoidModel<RankDRinkaEntity>>{RankDRinkaRenderer(EntityRendererProvider.Context c){super(c,new NaturalHumanoidModel<>(c.bakeLayer(net.minecraft.client.model.geom.ModelLayers.PLAYER)),.5F);}public ResourceLocation getTextureLocation(RankDRinkaEntity e){return RANK_D_RINKA_TEXTURE;}}
 private static final class RankERinkaRenderer extends HumanoidMobRenderer<RankERinkaEntity,HumanoidModel<RankERinkaEntity>>{RankERinkaRenderer(EntityRendererProvider.Context c){super(c,new NaturalHumanoidModel<>(c.bakeLayer(net.minecraft.client.model.geom.ModelLayers.PLAYER)),.5F);}public ResourceLocation getTextureLocation(RankERinkaEntity e){return RANK_E_RINKA_TEXTURE;}}
 private static final class RankCRinkaRenderer extends HumanoidMobRenderer<RankCRinkaEntity,HumanoidModel<RankCRinkaEntity>>{RankCRinkaRenderer(EntityRendererProvider.Context c){super(c,new NaturalHumanoidModel<>(c.bakeLayer(net.minecraft.client.model.geom.ModelLayers.PLAYER)),.5F);}public ResourceLocation getTextureLocation(RankCRinkaEntity e){return RANK_C_RINKA_TEXTURE;}}
 private static final class RinkaHungryRenderer extends HumanoidMobRenderer<RinkaHungryEntity,HumanoidModel<RinkaHungryEntity>>{
  RinkaHungryRenderer(EntityRendererProvider.Context c){super(c,new NaturalHumanoidModel<>(c.bakeLayer(net.minecraft.client.model.geom.ModelLayers.PLAYER)),.5F);this.model.hat.visible=false;addLayer(new RinkaHungryKikanLayer(this,c.getModelSet()));}
  public ResourceLocation getTextureLocation(RinkaHungryEntity e){return ResourceLocation.fromNamespaceAndPath(KenCraft.MOD_ID,"textures/entity/rinka_hungry.png");}
 }
 private static final class RinkaHungryKikanLayer extends net.minecraft.client.renderer.entity.layers.RenderLayer<RinkaHungryEntity,HumanoidModel<RinkaHungryEntity>>{
  private static final ResourceLocation TEXTURE=KIKAN_MODEL_TEXTURE;
  private final KikanModel model;
  RinkaHungryKikanLayer(net.minecraft.client.renderer.entity.RenderLayerParent<RinkaHungryEntity,HumanoidModel<RinkaHungryEntity>> parent,net.minecraft.client.model.geom.EntityModelSet set){super(parent);model=new KikanModel(set.bakeLayer(KIKAN_LAYER));}
  @Override public void render(com.mojang.blaze3d.vertex.PoseStack poseStack,net.minecraft.client.renderer.MultiBufferSource buffer,int light,RinkaHungryEntity entity,float limbSwing,float limbSwingAmount,float partialTick,float ageInTicks,float netHeadYaw,float headPitch){
   if(!entity.isKikanActive())return;
   model.setKikakogouActive(false);model.setType(entity.getKikanType());model.animate(entity.getKikanAnimationProgress(partialTick),true,entity.getKikanAttackKey());
   poseStack.pushPose();poseStack.translate(0,.72D,.24D);model.renderToBuffer(poseStack,buffer.getBuffer(net.minecraft.client.renderer.RenderType.entityCutoutNoCull(TEXTURE)),light,net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY,0xFFFFFFFF);poseStack.popPose();
  }
 }
 private static final class RinkaRankBAkiraRenderer extends HumanoidMobRenderer<RinkaRankBAkiraEntity,HumanoidModel<RinkaRankBAkiraEntity>>{
  RinkaRankBAkiraRenderer(EntityRendererProvider.Context c){super(c,new NaturalHumanoidModel<>(c.bakeLayer(net.minecraft.client.model.geom.ModelLayers.PLAYER)),.5F);addLayer(new AkiraCrocodileTailLayer(this,c.getModelSet()));}
  public ResourceLocation getTextureLocation(RinkaRankBAkiraEntity e){return ResourceLocation.fromNamespaceAndPath(KenCraft.MOD_ID,"textures/entity/rinka_rank_b_akira.png");}
 }
 private static final class AkiraCrocodileTailLayer extends net.minecraft.client.renderer.entity.layers.RenderLayer<RinkaRankBAkiraEntity,HumanoidModel<RinkaRankBAkiraEntity>>{
  private static final ResourceLocation TEXTURE=KIKAN_MODEL_TEXTURE;
  private final KikanModel model;
  AkiraCrocodileTailLayer(net.minecraft.client.renderer.entity.RenderLayerParent<RinkaRankBAkiraEntity,HumanoidModel<RinkaRankBAkiraEntity>> parent,net.minecraft.client.model.geom.EntityModelSet set){super(parent);model=new KikanModel(set.bakeLayer(KIKAN_LAYER));}
  @Override public void render(com.mojang.blaze3d.vertex.PoseStack poseStack,net.minecraft.client.renderer.MultiBufferSource buffer,int light,RinkaRankBAkiraEntity entity,float limbSwing,float limbSwingAmount,float partialTick,float ageInTicks,float netHeadYaw,float headPitch){
   model.setKikakogouActive(false);model.setType("CROCODILE_TAIL");
   if(entity.getKikanAnimationTicks()>0)model.animate(entity.getKikanAnimationProgress(partialTick),true,entity.getKikanAttackKey());else model.resetPose();
   poseStack.pushPose();poseStack.translate(0,.72D,.24D);model.renderToBuffer(poseStack,buffer.getBuffer(net.minecraft.client.renderer.RenderType.entityCutoutNoCull(TEXTURE)),light,net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY,0xFFFFFFFF);poseStack.popPose();
  }
 }
 private static final class MasakiRenderer extends HumanoidMobRenderer<MasakiEntity,HumanoidModel<MasakiEntity>>{
 MasakiRenderer(EntityRendererProvider.Context c){super(c,new MasakiHumanoidModel(c.bakeLayer(net.minecraft.client.model.geom.ModelLayers.PLAYER)),.5F);addLayer(new MasakiKataAuraLayer(this,c.getModelSet()));}
 public ResourceLocation getTextureLocation(MasakiEntity e){return ResourceLocation.fromNamespaceAndPath(KenCraft.MOD_ID,"textures/entity/masaki.png");}
 }
 private static final class MasakiKataAuraLayer extends net.minecraft.client.renderer.entity.layers.RenderLayer<MasakiEntity,HumanoidModel<MasakiEntity>>{
 private static final ResourceLocation TEXTURE=ResourceLocation.fromNamespaceAndPath(KenCraft.MOD_ID,"textures/entity/masaki.png");
 private final HumanoidModel<MasakiEntity> auraModel;
 MasakiKataAuraLayer(net.minecraft.client.renderer.entity.RenderLayerParent<MasakiEntity,HumanoidModel<MasakiEntity>> parent,net.minecraft.client.model.geom.EntityModelSet set){super(parent);auraModel=new HumanoidModel<>(set.bakeLayer(net.minecraft.client.model.geom.ModelLayers.PLAYER));}
 @Override public void render(com.mojang.blaze3d.vertex.PoseStack poseStack,net.minecraft.client.renderer.MultiBufferSource buffer,int light,MasakiEntity entity,float limbSwing,float limbSwingAmount,float partialTick,float ageInTicks,float netHeadYaw,float headPitch){
 if(!entity.isKataAnimationActive())return;
 getParentModel().copyPropertiesTo(auraModel);
 poseStack.pushPose();poseStack.scale(1.018F,1.018F,1.018F);
 auraModel.renderToBuffer(poseStack,buffer.getBuffer(net.minecraft.client.renderer.RenderType.entityTranslucent(TEXTURE)),light,net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY,0x5580DC91);
 poseStack.popPose();
 }
 }
 private static final class YasuraRenderer extends HumanoidMobRenderer<YasuraEntity,HumanoidModel<YasuraEntity>>{YasuraRenderer(EntityRendererProvider.Context c){super(c,new NaturalHumanoidModel<>(c.bakeLayer(net.minecraft.client.model.geom.ModelLayers.PLAYER)),.5F);}public ResourceLocation getTextureLocation(YasuraEntity e){return ResourceLocation.fromNamespaceAndPath(KenCraft.MOD_ID,"textures/entity/yasura.png");}}
 private static final class RishinRenderer extends HumanoidMobRenderer<RishinEntity,HumanoidModel<RishinEntity>>{RishinRenderer(EntityRendererProvider.Context c){super(c,new NaturalHumanoidModel<>(c.bakeLayer(net.minecraft.client.model.geom.ModelLayers.PLAYER)),.5F);this.model.hat.visible=false;}@Override public void render(RishinEntity entity,float entityYaw,float partialTicks,com.mojang.blaze3d.vertex.PoseStack poseStack,net.minecraft.client.renderer.MultiBufferSource buffer,int packedLight){this.model.hat.visible=false;super.render(entity,entityYaw,partialTicks,poseStack,buffer,packedLight);}public ResourceLocation getTextureLocation(RishinEntity e){return RISHIN_TEXTURE;}}
 private static final class KenkiSenkoRenderer extends HumanoidMobRenderer<KenkiSenkoEntity,HumanoidModel<KenkiSenkoEntity>>{KenkiSenkoRenderer(EntityRendererProvider.Context c){super(c,new NaturalHumanoidModel<>(c.bakeLayer(net.minecraft.client.model.geom.ModelLayers.PLAYER)),.5F);}public ResourceLocation getTextureLocation(KenkiSenkoEntity e){return KENKI_SENKO_TEXTURE;}}
 private static final class MitsoRenderer extends HumanoidMobRenderer<MitsoEntity,HumanoidModel<MitsoEntity>>{MitsoRenderer(EntityRendererProvider.Context c){super(c,new NaturalHumanoidModel<>(c.bakeLayer(net.minecraft.client.model.geom.ModelLayers.PLAYER)),.5F);}public ResourceLocation getTextureLocation(MitsoEntity e){return MITSO_TEXTURE;}}
 private static final class AodaiRenderer extends HumanoidMobRenderer<AodaiEntity,HumanoidModel<AodaiEntity>>{AodaiRenderer(EntityRendererProvider.Context c){super(c,new NaturalHumanoidModel<>(c.bakeLayer(net.minecraft.client.model.geom.ModelLayers.PLAYER)),.5F);this.model.hat.visible=false;addLayer(new AodaiSnakeLayer(this,c));}@Override public void render(AodaiEntity entity,float entityYaw,float partialTicks,com.mojang.blaze3d.vertex.PoseStack poseStack,net.minecraft.client.renderer.MultiBufferSource buffer,int packedLight){this.model.hat.visible=false;super.render(entity,entityYaw,partialTicks,poseStack,buffer,packedLight);}public ResourceLocation getTextureLocation(AodaiEntity e){return AODAI_TEXTURE;}}
 private static final class ArfRenderer extends HumanoidMobRenderer<ArfInvestigatorEntity,HumanoidModel<ArfInvestigatorEntity>>{ArfRenderer(EntityRendererProvider.Context c){super(c,new NaturalHumanoidModel<>(c.bakeLayer(net.minecraft.client.model.geom.ModelLayers.PLAYER)),.5F);}public ResourceLocation getTextureLocation(ArfInvestigatorEntity e){return SHOP_TEXTURE;}}
 private static final class GeneralRenderer extends HumanoidMobRenderer<ArfGeneralEntity,HumanoidModel<ArfGeneralEntity>>{GeneralRenderer(EntityRendererProvider.Context c){super(c,new NaturalHumanoidModel<>(c.bakeLayer(net.minecraft.client.model.geom.ModelLayers.PLAYER)),.5F);}public ResourceLocation getTextureLocation(ArfGeneralEntity e){return SHOP_TEXTURE;}}
 private static final class ArtifactShopRenderer extends HumanoidMobRenderer<ArtifactShopEntity,HumanoidModel<ArtifactShopEntity>>{ArtifactShopRenderer(EntityRendererProvider.Context c){super(c,new NaturalHumanoidModel<>(c.bakeLayer(net.minecraft.client.model.geom.ModelLayers.PLAYER)),.5F);this.model.hat.visible=false;}public ResourceLocation getTextureLocation(ArtifactShopEntity e){return SHOP_TEXTURE;}}
 private static final class InteriorSpiritRenderer extends HumanoidMobRenderer<InteriorSpiritEntity,HumanoidModel<InteriorSpiritEntity>>{InteriorSpiritRenderer(EntityRendererProvider.Context c){super(c,spiritModel(c),.5F);}public ResourceLocation getTextureLocation(InteriorSpiritEntity e){return e.level().dimension()==SpiritualTrainingSystem.KING_TRAINING?INTERIOR_SPIRIT_KING_TEXTURE:INTERIOR_SPIRIT_PARADISE_TEXTURE;}}
}