package br.mevis.kencraft.event;

import br.mevis.kencraft.KenCraft;
import br.mevis.kencraft.data.ModAttachments;
import br.mevis.kencraft.data.PlayerData;
import br.mevis.kencraft.data.Race;
import br.mevis.kencraft.entity.ArfInvestigatorEntity;
import br.mevis.kencraft.entity.ArfGeneralEntity;
import br.mevis.kencraft.entity.AodaiEntity;
import br.mevis.kencraft.entity.RankCRinkaEntity;
import br.mevis.kencraft.entity.RankERinkaEntity;
import br.mevis.kencraft.entity.RankDRinkaEntity;
import br.mevis.kencraft.entity.RinkaEntity;
import br.mevis.kencraft.entity.OnokiEntity;
import br.mevis.kencraft.entity.RishinEntity;
import br.mevis.kencraft.item.KenCraftItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

@EventBusSubscriber(modid = KenCraft.MOD_ID, bus = EventBusSubscriber.Bus.GAME)
public final class KenCraftNpcRewards {
    private KenCraftNpcRewards() {}

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        LivingEntity victim = event.getEntity();
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)) return;

        PlayerData data = player.getData(ModAttachments.PLAYER_DATA);

        String namespace = BuiltInRegistries.ENTITY_TYPE.getKey(victim.getType()).getNamespace();
        boolean kenCraftEntity = KenCraft.MOD_ID.equals(namespace);
        boolean hostileMonster = kenCraftEntity
                && victim.getType().getCategory() == MobCategory.MONSTER;
        // Combat NPCs also award Mental XP. Passive story/shop NPCs remain excluded.
        // Onoki keeps his dedicated 100 Mental + 100 Physical XP reward.
        boolean combatNpc = kenCraftEntity
                && (victim instanceof AodaiEntity
                || victim instanceof ArfInvestigatorEntity
                || victim instanceof ArfGeneralEntity)
                && !(victim instanceof OnokiEntity);

        if (hostileMonster || combatNpc) {
            boolean physical = victim instanceof RinkaEntity;
            int reward = Math.max(1, Math.min(20, (int) Math.ceil(victim.getMaxHealth() / 15.0D)));
            int mentalXp = data.mentalXp();
            int physicalXp = data.physicalXp();

            if (physical) {
                physicalXp += reward;
                player.sendSystemMessage(Component.literal(victim.getName().getString() + " derrotado: +" + reward + " XP Física."));
            } else {
                mentalXp += reward;
                player.sendSystemMessage(Component.literal(victim.getName().getString() + " derrotado: +" + reward + " XP Mental."));
            }

            data = data.withXp(mentalXp, physicalXp);
            player.setData(ModAttachments.PLAYER_DATA, data);
        }

        if (victim instanceof RankCRinkaEntity
                || victim instanceof RankDRinkaEntity
                || victim instanceof RankERinkaEntity) {
            if (victim instanceof RankCRinkaEntity) {
                // Only Rank C drops the special organ.
                player.spawnAtLocation(KenCraftItems.JINSUIKAKU_RANK_C.get());
                player.sendSystemMessage(Component.literal("O Rinka Rank C derrotado deixou cair uma Jinsuikaku Rank C."));
            }

            if (data.race() == Race.HUMAN && data.arfClass() == 4 && data.arfMissionKills() >= 0) {
                int kills = data.arfMissionKills() + 1;
                player.setData(ModAttachments.PLAYER_DATA, data.withArfMissionKills(kills));
                player.sendSystemMessage(Component.literal("Missão ARF: " + kills + "/3."));
                if (kills >= 3) player.sendSystemMessage(Component.literal("Missão ARF concluída: volte ao General da ARF para sua promoção."));
            }
            return;
        }

        if (victim instanceof RinkaEntity) {
            int nextKills = data.arfMissionKills();
            if (data.race() == Race.HUMAN && data.arfClass() == 0 && data.arfMissionKills() >= 0 && data.arfMissionKills() < 5) nextKills++;
            player.setData(ModAttachments.PLAYER_DATA, data.withArfMissionKills(nextKills));
            if (data.race() == Race.HUMAN && data.arfClass() == 0 && nextKills < 5)
                player.sendSystemMessage(Component.literal("Missão ARF: Rinkas derrotados " + nextKills + "/5."));
            else if (data.race() == Race.HUMAN && data.arfClass() == 0 && nextKills == 5)
                player.sendSystemMessage(Component.literal("Missão ARF concluída: volte ao Investigador ARF General."));
            if (data.race() == Race.RINKA) {
                player.spawnAtLocation(KenCraftItems.JINSUIKAKU.get());
                player.sendSystemMessage(Component.literal("O Rinka derrotado deixou cair uma Jinsuikaku."));
            }
            return;
        }
    }
}
