package com.example.catmunch.registry;

import com.example.catmunch.CatMunchMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.Registries;

public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(Registries.SOUND_EVENT, CatMunchMod.MOD_ID);

    // Optional custom meme munching sound event (drop assets/catmunch/sounds/cat_munch.ogg to use it!)
    public static final DeferredHolder<SoundEvent, SoundEvent> CAT_MUNCH = SOUND_EVENTS.register(
            "cat_munch",
            () -> SoundEvent.createVariableRangeEvent(
                    ResourceLocation.fromNamespaceAndPath(CatMunchMod.MOD_ID, "cat_munch")
            )
    );
}
