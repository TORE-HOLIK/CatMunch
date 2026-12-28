package com.example.catmunch.registry;

import com.example.catmunch.CatMunchMod;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemNameBlockItem;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(CatMunchMod.MOD_ID);

    public static final FoodProperties SWEET_POTATO_FOOD = new FoodProperties.Builder()
            .nutrition(1)
            .saturationModifier(0.3F)
            .build();

    public static final FoodProperties COOKED_SWEET_POTATO_FOOD = new FoodProperties.Builder()
            .nutrition(6)
            .saturationModifier(0.6F)
            .alwaysEdible()
            .build();

    public static final DeferredItem<Item> SWEET_POTATO = ITEMS.register(
            "sweet_potato",
            () -> new ItemNameBlockItem(ModBlocks.SWEET_POTATOES.get(), new Item.Properties().food(SWEET_POTATO_FOOD))
    );

    public static final DeferredItem<Item> COOKED_SWEET_POTATO = ITEMS.register(
            "cooked_sweet_potato",
            () -> new Item(new Item.Properties().food(COOKED_SWEET_POTATO_FOOD))
    );
}
