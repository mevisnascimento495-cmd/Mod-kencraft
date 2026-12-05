package br.mevis.kencraft.item;

import br.mevis.kencraft.data.ModAttachments;
import br.mevis.kencraft.data.PlayerData;
import br.mevis.kencraft.data.Race;
import br.mevis.kencraft.event.KikakogouProgress;
import br.mevis.kencraft.event.OnokiMissionSystem;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Rank C organ used by all established player races and by Onoki's evolution trials. */
public final class JinsuikakuRankCItem extends Item {
    public JinsuikakuRankCItem(Properties properties) { super(properties); }

    private static boolean canConsume(Race race) {
        return race == Race.HUMAN || race == Race.RINKA || race == Race.HYBRID || race == Race.JASHIN;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        Race race = player.getData(ModAttachments.PLAYER_DATA).race();
        if (!canConsume(race)) {
            player.sendSystemMessage(Component.literal("Você precisa possuir uma raça para consumir uma Jinsuikaku Rank C."));
            return InteractionResultHolder.fail(stack);
        }
        return super.use(level, player, hand);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (entity instanceof Player player && !level.isClientSide) {
            PlayerData data = player.getData(ModAttachments.PLAYER_DATA);
            if (canConsume(data.race())) {
                int consumed = data.jinsuikakuRankCConsumed() + 1;
                if (data.race() == Race.RINKA) {
                    String oldClass = data.rinkaClass();
                    String newClass = rankClassForConsumed(consumed, oldClass);
                    player.setData(ModAttachments.PLAYER_DATA,
                            data.withJinsuikakuRankCConsumed(consumed).withRinkaClass(newClass));
                    if (!newClass.equals(oldClass)) {
                        player.sendSystemMessage(Component.literal(
                                "Você ganhou um aumento na sua classe, aumentando seu perigo, classe " + newClass));
                        if ("A".equals(newClass)) {
                            player.sendSystemMessage(Component.literal(
                                    "Você atingiu a Classe A. Já pode evoluir sua Kikan para uma Kikakogou."));
                        }
                    } else {
                        player.sendSystemMessage(Component.literal("Jinsuikaku Rank C devorada: " + consumed + "."));
                    }
                } else {
                    player.setData(ModAttachments.PLAYER_DATA, data.withJinsuikakuRankCConsumed(consumed));
                    player.sendSystemMessage(Component.literal("Jinsuikaku Rank C devorada. Seu corpo absorveu os nutrientes."));
                }
                if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
                    OnokiMissionSystem.onRankCConsumed(serverPlayer);
                    KikakogouProgress.tryUnlockFromConsumption(serverPlayer);
                }
            }
        }
        return super.finishUsingItem(stack, level, entity);
    }

    private static String rankClassForConsumed(int consumed, String current) {
        if (consumed >= 15) return "A";
        if (consumed >= 5) return "B";
        return current == null || "NONE".equals(current) ? "C" : current;
    }
}
