package com.mycat.mycat.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.Optional;
import java.util.UUID;

/**
 * Per-player persistent & synced data for the MyCat mod.
 */
public record CatgirlData(
        boolean catgirl,
        Optional<UUID> masterUuid,
        String masterName,
        boolean frozen,
        boolean sitting,
        int colorVariant,
        int headpatTicks,
        int pattingTicks,
        int hugTicks
) {
    public static final int VARIANT_ORANGE = 0;
    public static final int VARIANT_WHITE = 1;
    public static final int VARIANT_BLACK = 2;
    public static final int VARIANT_PINK = 3;
    public static final int VARIANT_CALICO = 4;
    public static final int VARIANT_COUNT = 5;

    public static final CatgirlData DEFAULT = new CatgirlData(
            false,
            Optional.empty(),
            "",
            false,
            false,
            VARIANT_WHITE,
            0,
            0,
            0
    );

    public static final MapCodec<CatgirlData> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.BOOL.optionalFieldOf("catgirl", false).forGetter(CatgirlData::catgirl),
            UUIDUtil.CODEC.optionalFieldOf("master_uuid").forGetter(CatgirlData::masterUuid),
            Codec.STRING.optionalFieldOf("master_name", "").forGetter(CatgirlData::masterName),
            Codec.BOOL.optionalFieldOf("frozen", false).forGetter(CatgirlData::frozen),
            Codec.BOOL.optionalFieldOf("sitting", false).forGetter(CatgirlData::sitting),
            Codec.INT.optionalFieldOf("color_variant", VARIANT_WHITE).forGetter(CatgirlData::colorVariant)
    ).apply(instance, (catgirl, masterUuid, masterName, frozen, sitting, colorVariant) ->
            new CatgirlData(catgirl, masterUuid, masterName, frozen, sitting, clampVariant(colorVariant), 0, 0, 0)
    ));

    public static final StreamCodec<FriendlyByteBuf, CatgirlData> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public CatgirlData decode(FriendlyByteBuf buf) {
            boolean catgirl = buf.readBoolean();
            Optional<UUID> masterUuid = buf.readOptional(UUIDUtil.STREAM_CODEC);
            String masterName = ByteBufCodecs.STRING_UTF8.decode(buf);
            boolean frozen = buf.readBoolean();
            boolean sitting = buf.readBoolean();
            int colorVariant = buf.readVarInt();
            int headpatTicks = buf.readVarInt();
            int pattingTicks = buf.readVarInt();
            int hugTicks = buf.readVarInt();
            return new CatgirlData(
                    catgirl, masterUuid, masterName, frozen, sitting,
                    clampVariant(colorVariant), headpatTicks, pattingTicks, hugTicks
            );
        }

        @Override
        public void encode(FriendlyByteBuf buf, CatgirlData data) {
            buf.writeBoolean(data.catgirl);
            buf.writeOptional(data.masterUuid, UUIDUtil.STREAM_CODEC);
            ByteBufCodecs.STRING_UTF8.encode(buf, data.masterName);
            buf.writeBoolean(data.frozen);
            buf.writeBoolean(data.sitting);
            buf.writeVarInt(data.colorVariant);
            buf.writeVarInt(data.headpatTicks);
            buf.writeVarInt(data.pattingTicks);
            buf.writeVarInt(data.hugTicks);
        }
    };

    public static int clampVariant(int variant) {
        if (variant < 0 || variant >= VARIANT_COUNT) {
            return VARIANT_WHITE;
        }
        return variant;
    }

    public static String variantName(int variant) {
        return switch (clampVariant(variant)) {
            case VARIANT_ORANGE -> "orange";
            case VARIANT_BLACK -> "black";
            case VARIANT_PINK -> "pink";
            case VARIANT_CALICO -> "calico";
            default -> "white";
        };
    }

    public static int variantFromName(String name) {
        return switch (name.toLowerCase()) {
            case "orange", "0" -> VARIANT_ORANGE;
            case "white", "1" -> VARIANT_WHITE;
            case "black", "2" -> VARIANT_BLACK;
            case "pink", "3" -> VARIANT_PINK;
            case "calico", "4" -> VARIANT_CALICO;
            default -> -1;
        };
    }

    public boolean hasMaster() {
        return masterUuid.isPresent();
    }

    public boolean isMaster(UUID uuid) {
        return masterUuid.isPresent() && masterUuid.get().equals(uuid);
    }

    public boolean isMovementLocked() {
        return catgirl && (frozen || sitting);
    }

    public CatgirlData withCatgirl(boolean value) {
        if (!value) {
            return DEFAULT.withColorVariant(this.colorVariant);
        }
        return new CatgirlData(true, masterUuid, masterName, frozen, sitting, colorVariant, headpatTicks, pattingTicks, hugTicks);
    }

    public CatgirlData withMaster(UUID uuid, String name) {
        boolean keepLock = uuid != null && frozen;
        boolean keepSit = uuid != null && sitting;
        return new CatgirlData(catgirl, Optional.ofNullable(uuid), name == null ? "" : name, keepLock, keepSit, colorVariant, headpatTicks, pattingTicks, hugTicks);
    }

    public CatgirlData withoutMaster() {
        return new CatgirlData(catgirl, Optional.empty(), "", false, false, colorVariant, headpatTicks, pattingTicks, hugTicks);
    }

    public CatgirlData withFrozen(boolean value) {
        return new CatgirlData(catgirl, masterUuid, masterName, value, sitting, colorVariant, headpatTicks, pattingTicks, hugTicks);
    }

    public CatgirlData withSitting(boolean value) {
        return new CatgirlData(catgirl, masterUuid, masterName, frozen, value, colorVariant, headpatTicks, pattingTicks, hugTicks);
    }

    public CatgirlData withColorVariant(int variant) {
        return new CatgirlData(catgirl, masterUuid, masterName, frozen, sitting, clampVariant(variant), headpatTicks, pattingTicks, hugTicks);
    }

    public CatgirlData withHeadpatTicks(int ticks) {
        return new CatgirlData(catgirl, masterUuid, masterName, frozen, sitting, colorVariant, Math.max(0, ticks), pattingTicks, hugTicks);
    }

    public CatgirlData withPattingTicks(int ticks) {
        return new CatgirlData(catgirl, masterUuid, masterName, frozen, sitting, colorVariant, headpatTicks, Math.max(0, ticks), hugTicks);
    }

    public CatgirlData withHugTicks(int ticks) {
        return new CatgirlData(catgirl, masterUuid, masterName, frozen, sitting, colorVariant, headpatTicks, pattingTicks, Math.max(0, ticks));
    }
}
