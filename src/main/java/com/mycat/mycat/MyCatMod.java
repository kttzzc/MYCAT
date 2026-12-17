package com.mycat.mycat;

import com.mojang.logging.LogUtils;
import com.mycat.mycat.data.ModAttachments;
import com.mycat.mycat.item.ModItems;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

@Mod(MyCatMod.MODID)
public class MyCatMod {
    public static final String MODID = "mycat";
    public static final Logger LOGGER = LogUtils.getLogger();

    public MyCatMod(IEventBus modEventBus, ModContainer modContainer) {
        ModAttachments.register(modEventBus);
        ModItems.register(modEventBus);
        LOGGER.info("MyCat mod loaded!");
    }
}
