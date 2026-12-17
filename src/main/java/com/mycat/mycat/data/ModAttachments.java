package com.mycat.mycat.data;

import com.mycat.mycat.MyCatMod;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public class ModAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, MyCatMod.MODID);

    public static final Supplier<AttachmentType<CatgirlData>> CATGIRL_DATA = ATTACHMENT_TYPES.register(
            "catgirl_data",
            () -> AttachmentType.builder(() -> CatgirlData.DEFAULT)
                    .serialize(CatgirlData.MAP_CODEC)
                    .copyOnDeath()
                    .build()
    );

    public static void register(IEventBus modEventBus) {
        ATTACHMENT_TYPES.register(modEventBus);
    }
}
