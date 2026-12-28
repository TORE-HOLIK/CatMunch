package com.example.catmunch.event;

import com.example.catmunch.network.StartMunchPayload;
import com.example.catmunch.registry.ModItems;
import com.example.catmunch.registry.ModSounds;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class MunchStateManager {
    // Matches SweetPotatoCat.mcaddon active_time = 3.7s (74 server ticks at 20 TPS)
    public static final int MUNCH_DURATION_TICKS = 74;
    // Set true after placing assets/catmunch/sounds/cat_munch.ogg (no audio is bundled in SweetPotatoCat.mcaddon)
    private static final boolean USE_CUSTOM_OGG_SOUND = false;

    private static final Map<UUID, MunchData> ACTIVE_CATS = new ConcurrentHashMap<>();

    public static class MunchData {
        public final UUID feederUuid;
        public final int totalTicks;
        public int remainingTicks;

        public MunchData(UUID feederUuid, int durationTicks) {
            this.feederUuid = feederUuid;
            this.totalTicks = durationTicks;
            this.remainingTicks = durationTicks;
        }
    }

    public static boolean isMunching(Cat cat) {
        return ACTIVE_CATS.containsKey(cat.getUUID());
    }

    public static void startMunch(Cat cat, Player feeder) {
        MunchData data = new MunchData(feeder.getUUID(), MUNCH_DURATION_TICKS);
        ACTIVE_CATS.put(cat.getUUID(), data);
        cat.getNavigation().stop();

        if (!cat.level().isClientSide()) {
            if (USE_CUSTOM_OGG_SOUND) {
                cat.level().playSound(null, cat.getX(), cat.getY(), cat.getZ(),
                        ModSounds.CAT_MUNCH.get(),
                        SoundSource.NEUTRAL, 0.9F, 1.0F);
            } else {
                cat.level().playSound(null, cat.getX(), cat.getY(), cat.getZ(),
                        SoundEvents.CAT_PURREOW, SoundSource.NEUTRAL, 0.55F, 1.15F);
            }

            StartMunchPayload payload = new StartMunchPayload(cat.getId(), MUNCH_DURATION_TICKS, feeder.getId());
            PacketDistributor.sendToPlayersTrackingEntity(cat, payload);
        }
    }

    public static void remove(UUID uuid) {
        ACTIVE_CATS.remove(uuid);
    }

    public static void tickServer(Cat cat) {
        MunchData data = ACTIVE_CATS.get(cat.getUUID());
        if (data == null || !(cat.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        if (!cat.isAlive()) {
            ACTIVE_CATS.remove(cat.getUUID());
            return;
        }

        int elapsed = data.totalTicks - data.remainingTicks;
        data.remainingTicks--;

        // Freeze horizontal movement so the cat stands still while munching
        cat.getNavigation().stop();
        Vec3 vel = cat.getDeltaMovement();
        cat.setDeltaMovement(0.0, Math.min(vel.y, 0.0), 0.0);

        // Turn cat toward the player who fed it
        Player feeder = serverLevel.getPlayerByUUID(data.feederUuid);
        double offsetX = 0.0;
        double offsetZ = 0.0;
        if (feeder != null && feeder.isAlive()) {
            double dx = feeder.getX() - cat.getX();
            double dz = feeder.getZ() - cat.getZ();
            float targetYaw = (float) (Mth.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0F;
            cat.setYRot(targetYaw);
            cat.yBodyRot = targetYaw;
            cat.yHeadRot = targetYaw;
            cat.getLookControl().setLookAt(feeder, 30.0F, 30.0F);

            double dist = Math.sqrt(dx * dx + dz * dz);
            if (dist > 0.01) {
                offsetX = (dx / dist) * 0.22;
                offsetZ = (dz / dist) * 0.22;
            }
        }

        // Periodic crunching sound + sweet potato crumb particles
        if (!USE_CUSTOM_OGG_SOUND && elapsed > 0 && elapsed % 9 == 0) {
            float pitch = 0.90F + serverLevel.random.nextFloat() * 0.25F;
            serverLevel.playSound(null, cat.getX(), cat.getY(), cat.getZ(),
                    SoundEvents.GENERIC_EAT, SoundSource.NEUTRAL, 0.70F, pitch);
            if (elapsed % 18 == 0) {
                serverLevel.playSound(null, cat.getX(), cat.getY(), cat.getZ(),
                        SoundEvents.CAT_EAT, SoundSource.NEUTRAL, 0.65F, 1.0F + serverLevel.random.nextFloat() * 0.15F);
            }
        }

        if (elapsed > 0 && elapsed % 6 == 0) {
            double height = cat.isBaby() ? 0.42 : 0.70;
            serverLevel.sendParticles(
                    new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(ModItems.COOKED_SWEET_POTATO.get())),
                    cat.getX() + offsetX,
                    cat.getY() + height,
                    cat.getZ() + offsetZ,
                    3, 0.08, 0.05, 0.08, 0.04
            );
        }

        // Finish munching!
        if (data.remainingTicks <= 0) {
            ACTIVE_CATS.remove(cat.getUUID());
            cat.heal(4.0F);
            serverLevel.playSound(null, cat.getX(), cat.getY(), cat.getZ(),
                    SoundEvents.CAT_PURREOW, SoundSource.NEUTRAL, 0.65F, 1.12F);
            serverLevel.sendParticles(
                    ParticleTypes.HEART,
                    cat.getX(), cat.getY() + 1.1, cat.getZ(),
                    5, 0.25, 0.20, 0.25, 0.02
            );
        }
    }
}
