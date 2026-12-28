package com.example.catmunch.client;

import com.example.catmunch.CatMunchMod;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.Cat;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;

@EventBusSubscriber(modid = CatMunchMod.MOD_ID, value = Dist.CLIENT)
public class ClientEvents {
    // Original 10x11 (110 frames) sprite sheet ported from SweetPotatoCat.mcaddon (kucingcilembu.png)
    private static final ResourceLocation SPRITE_SHEET = ResourceLocation.fromNamespaceAndPath(
            CatMunchMod.MOD_ID,
            "textures/entity/cat_munch/kucingcilembu_sheet.png"
    );
    private static final int SHEET_COLS = 10;
    private static final int SHEET_ROWS = 11;
    private static final int TOTAL_FRAMES = 110;
    private static final float ANIMATION_FPS = 30.0F;

    // Preserves original frame aspect ratio (374x552 ~= 0.6775) at Bedrock billboard scale (~1.42 blocks tall)
    private static final float HALF_WIDTH = 0.48F;
    private static final float HEIGHT = 1.42F;

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && !mc.isPaused()) {
            ClientMunchTracker.tickAll();
        }
    }

    @SubscribeEvent
    public static void onClientLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientMunchTracker.clear();
    }

    @SubscribeEvent
    public static void onRenderLivingPre(RenderLivingEvent.Pre<?, ?> event) {
        if (!(event.getEntity() instanceof Cat cat)) {
            return;
        }

        ClientMunchTracker.State state = ClientMunchTracker.get(cat.getId());
        if (state == null) {
            return;
        }

        // Hide the blocky vanilla cat model (vanilla shadow underneath remains)
        event.setCanceled(true);

        float partialTick = event.getPartialTick();
        float elapsedTicks = (state.totalTicks - state.remainingTicks) + partialTick;
        float elapsedSeconds = Math.max(0.0F, elapsedTicks / 20.0F);
        int frameIndex = Mth.clamp((int) Math.floor(elapsedSeconds * ANIMATION_FPS), 0, TOTAL_FRAMES - 1);

        int col = frameIndex % SHEET_COLS;
        int row = frameIndex / SHEET_COLS;

        // Tiny inset inside each cell avoids inter-frame UV bleeding on bilinear filtering
        float pad = 0.002F;
        float u0 = (col + pad) / (float) SHEET_COLS;
        float u1 = (col + 1.0F - pad) / (float) SHEET_COLS;
        float v0 = (row + pad) / (float) SHEET_ROWS;
        float v1 = (row + 1.0F - pad) / (float) SHEET_ROWS;

        PoseStack poseStack = event.getPoseStack();
        MultiBufferSource buffer = event.getMultiBufferSource();
        int packedLight = event.getPackedLight();

        poseStack.pushPose();

        // Upright Y-axis billboard always facing the camera (rotate_y mode from Bedrock particle)
        Camera camera = Minecraft.getInstance().gameRenderer.getMainCamera();
        double catX = Mth.lerp(partialTick, cat.xo, cat.getX());
        double catZ = Mth.lerp(partialTick, cat.zo, cat.getZ());
        double dx = camera.getPosition().x - catX;
        double dz = camera.getPosition().z - catZ;
        float yawDeg = (float) (Math.atan2(dx, dz) * (180.0 / Math.PI));
        poseStack.mulPose(Axis.YP.rotationDegrees(yawDeg));

        // Gentle pop-in transition on frame 0..2; preserve original meme proportions afterwards
        float popIn = Math.min(1.0F, elapsedTicks / 2.5F);
        float popScale = 0.85F + 0.15F * popIn;
        float baseScale = cat.isBaby() ? 0.62F : 1.0F;
        poseStack.scale(baseScale * popScale, baseScale * popScale, 1.0F);

        VertexConsumer vc = buffer.getBuffer(RenderType.entityCutoutNoCull(SPRITE_SHEET));
        PoseStack.Pose pose = poseStack.last();

        addVertex(vc, pose, -HALF_WIDTH, 0.0F,   0.0F, u0, v1, packedLight);
        addVertex(vc, pose,  HALF_WIDTH, 0.0F,   0.0F, u1, v1, packedLight);
        addVertex(vc, pose,  HALF_WIDTH, HEIGHT, 0.0F, u1, v0, packedLight);
        addVertex(vc, pose, -HALF_WIDTH, HEIGHT, 0.0F, u0, v0, packedLight);

        poseStack.popPose();
    }

    private static void addVertex(VertexConsumer vc, PoseStack.Pose pose,
                                  float x, float y, float z, float u, float v, int light) {
        vc.addVertex(pose.pose(), x, y, z)
                .setColor(255, 255, 255, 255)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(pose, 0.0F, 0.0F, 1.0F);
    }
}
