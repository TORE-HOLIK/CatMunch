package com.example.catmunch.registry;

import com.example.catmunch.CatMunchMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, CatMunchMod.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> CAT_MUNCH_TAB =
            CREATIVE_MODE_TABS.register("cat_munch_tab", () -> CreativeModeTab.builder()
                    .title(Component.translatable("creativetab.catmunch.cat_munch_tab"))
                    .icon(() -> ModItems.COOKED_SWEET_POTATO.get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.SWEET_POTATO.get());
                        output.accept(ModItems.COOKED_SWEET_POTATO.get());
                    })
                    .build());
}
