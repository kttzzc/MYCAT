package com.mycat.mycat.item;

import com.mycat.mycat.client.ClientScreenOpener;
import com.mycat.mycat.logic.CatgirlManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Master Bell:
 * - Right-click in air: open the Master Control GUI.
 * - Right-click on your catgirl: headpat (requires close proximity).
 * - Shift + Right-click on your catgirl: toggle movement lock (freeze/unfreeze).
 */
public class MasterBellItem extends Item {
    public MasterBellItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide()) {
            ClientScreenOpener.openMasterControlScreen();
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (!(target instanceof Player)) {
            return InteractionResult.PASS;
        }
        if (!player.level().isClientSide() && player instanceof ServerPlayer master && target instanceof ServerPlayer cat) {
            if (master.isShiftKeyDown()) {
                CatgirlManager.toggleFreeze(master, cat);
            } else {
                CatgirlManager.performHeadpat(master, cat);
            }
        }
        return InteractionResult.SUCCESS;
    }
}
