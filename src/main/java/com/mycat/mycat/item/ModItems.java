package com.mycat.mycat.item;

import com.mycat.mycat.MyCatMod;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.Consumables;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MyCatMod.MODID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MyCatMod.MODID);

    public static final DeferredItem<CatFoodPotionItem> CAT_FOOD_POTION = ITEMS.registerItem(
            "cat_food_potion",
            CatFoodPotionItem::new,
            props -> props.stacksTo(16)
                    .rarity(Rarity.RARE)
                    .component(DataComponents.CONSUMABLE, Consumables.DEFAULT_DRINK)
    );

    public static final DeferredItem<CatCurePotionItem> CAT_CURE_POTION = ITEMS.registerItem(
            "cat_cure_potion",
            CatCurePotionItem::new,
            props -> props.stacksTo(16)
                    .rarity(Rarity.UNCOMMON)
                    .component(DataComponents.CONSUMABLE, Consumables.DEFAULT_DRINK)
    );

    public static final DeferredItem<CatContractItem> CAT_CONTRACT = ITEMS.registerItem(
            "cat_contract",
            CatContractItem::new,
            props -> props.stacksTo(16).rarity(Rarity.UNCOMMON)
    );

    public static final DeferredItem<MasterCollarItem> MASTER_COLLAR = ITEMS.registerItem(
            "master_collar",
            MasterCollarItem::new,
            props -> props.stacksTo(16).rarity(Rarity.EPIC)
    );

    public static final DeferredItem<MasterBellItem> MASTER_BELL = ITEMS.registerItem(
            "master_bell",
            MasterBellItem::new,
            props -> props.stacksTo(1).rarity(Rarity.RARE)
    );

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MYCAT_TAB = CREATIVE_TABS.register(
            "mycat_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.mycat"))
                    .icon(() -> CAT_FOOD_POTION.get().getDefaultInstance())
                    .displayItems((params, output) -> {
                        output.accept(CAT_FOOD_POTION.get());
                        output.accept(CAT_CURE_POTION.get());
                        output.accept(CAT_CONTRACT.get());
                        output.accept(MASTER_COLLAR.get());
                        output.accept(MASTER_BELL.get());
                    })
                    .build()
    );

    private ModItems() {}

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
        CREATIVE_TABS.register(modEventBus);
    }
}
