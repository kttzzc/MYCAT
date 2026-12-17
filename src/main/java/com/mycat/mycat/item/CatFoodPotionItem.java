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
 * Cat Food Potion: drinking it permanently transforms the player into a catgirl with 3D cat ears and tail.
 */
public class CatFoodPotionItem extends Item {
    public CatFoodPotionItem(Properties properties) {
        super(properties);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide() && entity instanceof ServerPlayer serverPlayer) {
            CatgirlManager.transformIntoCatgirl(serverPlayer);
        }
        if (entity instanceof Player player) {
            return ItemUtils.createFilledResult(stack, player, new ItemStack(Items.GLASS_BOTTLE));
        }
        return super.finishUsingItem(stack, level, entity);
    }
}
