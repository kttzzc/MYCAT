package com.mycat.mycat.network;

import com.mycat.mycat.MyCatMod;
import com.mycat.mycat.data.CatgirlData;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.UUID;

/**
 * S2C payload synchronizing a player's CatgirlData to clients.
 */
public record CatgirlSyncPayload(UUID playerUuid, CatgirlData data) implements CustomPacketPayload {
    public static final Type<CatgirlSyncPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(MyCatMod.MODID, "catgirl_sync"));

    public static final StreamCodec<RegistryFriendlyByteBuf, CatgirlSyncPayload> STREAM_CODEC =
            StreamCodec.composite(
                    UUIDUtil.STREAM_CODEC, CatgirlSyncPayload::playerUuid,
                    CatgirlData.STREAM_CODEC, CatgirlSyncPayload::data,
                    CatgirlSyncPayload::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
