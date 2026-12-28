package com.example.catmunch.event;

import com.example.catmunch.CatMunchMod;
import com.example.catmunch.registry.ModItems;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

@EventBusSubscriber(modid = CatMunchMod.MOD_ID)
public class CommonEvents {

    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getTarget() instanceof Cat cat)) {
            return;
        }

        ItemStack stack = event.getItemStack();
        if (!stack.is(ModItems.COOKED_SWEET_POTATO.get())) {
            return;
        }

        Player player = event.getEntity();
        Level level = event.getLevel();

        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide()));

        if (!level.isClientSide()) {
            if (!MunchStateManager.isMunching(cat)) {
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                MunchStateManager.startMunch(cat, player);
            }
        }
    }

    @SubscribeEvent
    public static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        if (event.getEntity() instanceof Cat cat && !cat.level().isClientSide()) {
            if (MunchStateManager.isMunching(cat)) {
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public static void onEntityTickPost(EntityTickEvent.Post event) {
        if (event.getEntity() instanceof Cat cat && !cat.level().isClientSide()) {
            MunchStateManager.tickServer(cat);
        }
    }

    @SubscribeEvent
    public static void onEntityLeaveLevel(EntityLeaveLevelEvent event) {
        if (!event.getLevel().isClientSide() && event.getEntity() instanceof Cat cat) {
            MunchStateManager.remove(cat.getUUID());
        }
    }

    // Small survival drop chance for Sweet Potatoes when breaking grass/ferns
    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (!(event.getLevel() instanceof Level level) || level.isClientSide()) {
            return;
        }
        Player player = event.getPlayer();
        if (player != null && player.getAbilities().instabuild) {
            return;
        }
        BlockState state = event.getState();
        if (state.is(Blocks.SHORT_GRASS) || state.is(Blocks.TALL_GRASS) || state.is(Blocks.FERN)) {
            if (level.random.nextFloat() < 0.08F) {
                Block.popResource(level, event.getPos(), new ItemStack(ModItems.SWEET_POTATO.get()));
            }
        }
    }
}
