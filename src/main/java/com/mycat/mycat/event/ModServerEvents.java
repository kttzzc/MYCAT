package com.mycat.mycat.event;

import com.mycat.mycat.MyCatMod;
import com.mycat.mycat.command.MyCatCommands;
import com.mycat.mycat.data.CatgirlData;
import com.mycat.mycat.logic.CatgirlManager;
import com.mycat.mycat.network.ModNetwork;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = MyCatMod.MODID)
public final class ModServerEvents {
    private ModServerEvents() {}

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        MyCatCommands.register(event.getDispatcher());
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            CatgirlData data = CatgirlManager.getData(player);
            CatgirlManager.updateFreezeAttributes(player, data.isMovementLocked());
            ModNetwork.syncAllOnlineToPlayer(player);
            ModNetwork.syncPlayerToTrackingAndSelf(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        CatgirlManager.clearPlayerCache(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            CatgirlData data = CatgirlManager.getData(player);
            CatgirlManager.updateFreezeAttributes(player, data.isMovementLocked());
            ModNetwork.syncPlayerToTrackingAndSelf(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ModNetwork.syncAllOnlineToPlayer(player);
            ModNetwork.syncPlayerToTrackingAndSelf(player);
        }
    }

    @SubscribeEvent
    public static void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.getEntity() instanceof ServerPlayer viewer && event.getTarget() instanceof ServerPlayer target) {
            ModNetwork.syncPlayerToViewer(target, viewer);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            CatgirlManager.tickServerPlayer(serverPlayer);
        }
    }

    /**
     * Grants the master mild damage resistance (25% reduction) when attacked by their own catgirl.
     */
    @SubscribeEvent
    public static void onLivingDamagePre(LivingDamageEvent.Pre event) {
        if (!(event.getEntity() instanceof ServerPlayer victim)) {
            return;
        }
        if (event.getSource().getEntity() instanceof ServerPlayer attacker) {
            CatgirlData attackerData = CatgirlManager.getData(attacker);
            if (attackerData.catgirl() && attackerData.isMaster(victim.getUUID())) {
                event.setNewDamage(event.getNewDamage() * CatgirlManager.CAT_ATTACK_MASTER_DAMAGE_MULTIPLIER);
            }
        }
    }

    /**
     * If a catgirl kills their own master, immediately break the master-catgirl bond!
     */
    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer victim)) {
            return;
        }
        if (event.getSource().getEntity() instanceof ServerPlayer killer) {
            CatgirlManager.onMasterKilledByCatgirl(victim, killer);
        }
    }

    /**
     * Empty-hand interaction by master on their catgirl:
     * - Right-click: Headpat (close range)
     * - Shift + Right-click: Hug (close range)
     */
    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (event.getHand() != InteractionHand.MAIN_HAND) {
            return;
        }
        if (!(event.getEntity() instanceof ServerPlayer master) || !(event.getTarget() instanceof ServerPlayer cat)) {
            return;
        }
        if (!master.getMainHandItem().isEmpty()) {
            return;
        }
        CatgirlData catData = CatgirlManager.getData(cat);
        if (catData.catgirl() && catData.isMaster(master.getUUID())) {
            if (master.isShiftKeyDown()) {
                CatgirlManager.performHug(master, cat);
            } else {
                CatgirlManager.performHeadpat(master, cat);
            }
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
        }
    }
}
