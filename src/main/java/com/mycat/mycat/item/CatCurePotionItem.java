package com.mycat.mycat.item;

import com.mycat.mycat.logic.CatgirlManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/**
 * Cat Cure Potion: reverts a catgirl back to normal (unless frozen by their master).
 */
public class CatCurePotionItem extends Item {
    public CatCurePotionItem(Properties properties) {
        super(properties);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        boolean cured = true;
        if (!level.isClientSide() && entity instanceof ServerPlayer serverPlayer) {
            cured = CatgirlManager.cureCatgirl(serverPlayer, false);
        }
        if (cured && entity instanceof Player player) {
            return ItemUtils.createFilledResult(stack, player, new ItemStack(Items.GLASS_BOTTLE));
        }
        return stack;
    }
}
