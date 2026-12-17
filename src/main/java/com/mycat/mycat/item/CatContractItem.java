package com.mycat.mycat.item;

import com.mycat.mycat.logic.CatgirlManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Catgirl Contract: a catgirl right-clicks another player to voluntarily acknowledge them as master.
 */
public class CatContractItem extends Item {
    public CatContractItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (!(target instanceof Player)) {
            return InteractionResult.PASS;
        }
        if (!player.level().isClientSide() && player instanceof ServerPlayer cat && target instanceof ServerPlayer master) {
            boolean success = CatgirlManager.bindVoluntary(cat, master);
            if (success && !cat.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }
        return InteractionResult.SUCCESS;
    }
}
