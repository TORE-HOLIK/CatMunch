package com.example.catmunch.registry;

import com.example.catmunch.CatMunchMod;
import com.example.catmunch.block.SweetPotatoCropBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(CatMunchMod.MOD_ID);

    public static final DeferredBlock<SweetPotatoCropBlock> SWEET_POTATOES = BLOCKS.register(
            "sweet_potatoes",
            () -> new SweetPotatoCropBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.POTATOES))
    );
}
