package com.mycat.mycat.network;

import com.mycat.mycat.MyCatMod;
import com.mycat.mycat.data.CatgirlData;
import com.mycat.mycat.data.ModAttachments;
import com.mycat.mycat.logic.CatgirlManager;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = MyCatMod.MODID)
public final class ModNetwork {
    private ModNetwork() {}

    @SubscribeEvent
    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("2");

        registrar.playToClient(
                CatgirlSyncPayload.TYPE,
                CatgirlSyncPayload.STREAM_CODEC,
                ModNetwork::handleCatgirlSync
        );

        registrar.playToClient(
                HeadpatEffectPayload.TYPE,
                HeadpatEffectPayload.STREAM_CODEC,
                ModNetwork::handleHeadpatEffect
        );

        registrar.playToClient(
                HugEffectPayload.TYPE,
                HugEffectPayload.STREAM_CODEC,
                ModNetwork::handleHugEffect
        );

        registrar.playToServer(
                MasterActionPayload.TYPE,
                MasterActionPayload.STREAM_CODEC,
                ModNetwork::handleMasterAction
        );
    }

    private static void handleCatgirlSync(CatgirlSyncPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientPacketHandlers.handleCatgirlSync(payload));
    }

    private static void handleHeadpatEffect(HeadpatEffectPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientPacketHandlers.handleHeadpatEffect(payload));
    }

    private static void handleHugEffect(HugEffectPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientPacketHandlers.handleHugEffect(payload));
    }

    private static void handleMasterAction(MasterActionPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer master)) {
                return;
            }
            var server = master.level().getServer();
            if (server == null) {
                return;
            }
            ServerPlayer cat = server.getPlayerList().getPlayer(payload.targetCatUuid());
            if (cat == null) {
                return;
            }
            switch (payload.actionId()) {
                case MasterActionPayload.ACTION_TOGGLE_FREEZE -> CatgirlManager.toggleFreeze(master, cat);
                case MasterActionPayload.ACTION_SUMMON_CAT -> CatgirlManager.summonCatToMaster(master, cat);
                case MasterActionPayload.ACTION_TP_TO_CAT -> CatgirlManager.teleportMasterToCat(master, cat);
                case MasterActionPayload.ACTION_HEADPAT -> CatgirlManager.performHeadpat(master, cat);
                case MasterActionPayload.ACTION_UNBIND -> CatgirlManager.unbind(master, cat);
                case MasterActionPayload.ACTION_HUG -> CatgirlManager.performHug(master, cat);
                case MasterActionPayload.ACTION_TOGGLE_SIT -> CatgirlManager.toggleSit(master, cat);
                default -> {}
            }
        });
    }

    public static void syncPlayerToTrackingAndSelf(ServerPlayer player) {
        CatgirlData data = player.getData(ModAttachments.CATGIRL_DATA);
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, new CatgirlSyncPayload(player.getUUID(), data));
    }

    public static void syncPlayerToViewer(ServerPlayer target, ServerPlayer viewer) {
        CatgirlData data = target.getData(ModAttachments.CATGIRL_DATA);
        PacketDistributor.sendToPlayer(viewer, new CatgirlSyncPayload(target.getUUID(), data));
    }

    public static void syncAllOnlineToPlayer(ServerPlayer viewer) {
        var server = viewer.level().getServer();
        if (server == null) {
            return;
        }
        for (ServerPlayer other : server.getPlayerList().getPlayers()) {
            syncPlayerToViewer(other, viewer);
        }
    }

    public static void broadcastHeadpatEffect(ServerPlayer cat, ServerPlayer master) {
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(
                cat,
                new HeadpatEffectPayload(cat.getUUID(), master.getUUID())
        );
    }

    public static void broadcastHugEffect(ServerPlayer cat, ServerPlayer master) {
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(
                cat,
                new HugEffectPayload(cat.getUUID(), master.getUUID())
        );
    }
}
