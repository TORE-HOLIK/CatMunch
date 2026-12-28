package com.example.catmunch;

import com.example.catmunch.network.ModPayloads;
import com.example.catmunch.registry.ModBlocks;
import com.example.catmunch.registry.ModCreativeTabs;
import com.example.catmunch.registry.ModItems;
import com.example.catmunch.registry.ModSounds;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

@Mod(CatMunchMod.MOD_ID)
public class CatMunchMod {
    public static final String MOD_ID = "catmunch";

    public CatMunchMod(IEventBus modEventBus) {
        ModBlocks.BLOCKS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModSounds.SOUND_EVENTS.register(modEventBus);
        ModCreativeTabs.CREATIVE_MODE_TABS.register(modEventBus);

        modEventBus.addListener(ModPayloads::register);
        modEventBus.addListener(this::addCreative);
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FOOD_AND_DRINKS) {
            event.accept(ModItems.SWEET_POTATO.get());
            event.accept(ModItems.COOKED_SWEET_POTATO.get());
        }
    }
}
