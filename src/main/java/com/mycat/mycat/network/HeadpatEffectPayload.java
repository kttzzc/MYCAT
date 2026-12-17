package com.mycat.mycat.network;

import com.mycat.mycat.MyCatMod;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.UUID;

/**
 * S2C payload that plays client-side headpat particles and purr sound.
 */
public record HeadpatEffectPayload(UUID catUuid, UUID masterUuid) implements CustomPacketPayload {
    public static final Type<HeadpatEffectPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(MyCatMod.MODID, "headpat_effect"));

    public static final StreamCodec<RegistryFriendlyByteBuf, HeadpatEffectPayload> STREAM_CODEC =
            StreamCodec.composite(
                    UUIDUtil.STREAM_CODEC, HeadpatEffectPayload::catUuid,
                    UUIDUtil.STREAM_CODEC, HeadpatEffectPayload::masterUuid,
                    HeadpatEffectPayload::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
