package com.mycat.mycat.network;

import com.mycat.mycat.MyCatMod;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.UUID;

/**
 * C2S payload sent by a master from the control GUI to control a bound catgirl.
 */
public record MasterActionPayload(UUID targetCatUuid, int actionId) implements CustomPacketPayload {
    public static final int ACTION_TOGGLE_FREEZE = 0;
    public static final int ACTION_SUMMON_CAT = 1;
    public static final int ACTION_TP_TO_CAT = 2;
    public static final int ACTION_HEADPAT = 3;
    public static final int ACTION_UNBIND = 4;
    public static final int ACTION_HUG = 5;
    public static final int ACTION_TOGGLE_SIT = 6;

    public static final Type<MasterActionPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(MyCatMod.MODID, "master_action"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MasterActionPayload> STREAM_CODEC =
            StreamCodec.composite(
                    UUIDUtil.STREAM_CODEC, MasterActionPayload::targetCatUuid,
                    ByteBufCodecs.VAR_INT, MasterActionPayload::actionId,
                    MasterActionPayload::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
