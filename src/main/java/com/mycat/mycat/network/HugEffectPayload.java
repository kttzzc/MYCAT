package com.mycat.mycat.network;

import com.mycat.mycat.MyCatMod;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.UUID;

/**
 * S2C payload that triggers the PAL hug keyframe animation, particles, and purr sound on clients.
 */
public record HugEffectPayload(UUID catUuid, UUID masterUuid) implements CustomPacketPayload {
    public static final Type<HugEffectPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(MyCatMod.MODID, "hug_effect"));

    public static final StreamCodec<RegistryFriendlyByteBuf, HugEffectPayload> STREAM_CODEC =
            StreamCodec.composite(
                    UUIDUtil.STREAM_CODEC, HugEffectPayload::catUuid,
                    UUIDUtil.STREAM_CODEC, HugEffectPayload::masterUuid,
                    HugEffectPayload::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
