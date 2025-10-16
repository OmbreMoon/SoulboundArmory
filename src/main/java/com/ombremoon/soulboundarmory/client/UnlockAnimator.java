package com.ombremoon.soulboundarmory.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.ombremoon.soulboundarmory.common.world.capability.SoulboundCapabilityProvider;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderBuffers;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

public class UnlockAnimator {
    private final RandomSource random = RandomSource.create();
    private final Minecraft minecraft = Minecraft.getInstance();
    private final RenderBuffers renderBuffers;
    private ItemStack activationItem;
    private int itemActivationTicks;
    private float itemActivationOffX;
    private float itemActivationOffY;

    public UnlockAnimator() {
        this.renderBuffers = this.minecraft.renderBuffers();
    }

    public static final IGuiOverlay HUD_UNLOCK = ((gui, guiGraphics, partialTick, screenWidth, screenHeight) -> {
        Minecraft minecraft = gui.getMinecraft();
        Player player = minecraft.player;
        if (player != null) {
            if (SoulboundCapabilityProvider.isPresent(player)) {
                var cap = SoulboundCapabilityProvider.get(player);
                cap.components().forEach(component -> component.animator.renderItemActivationAnimation(minecraft.getWindow().getGuiScaledWidth(), minecraft.getWindow().getGuiScaledHeight(), partialTick));
            }
        }
    });

    public void tick() {
        if (this.itemActivationTicks > 0) {
            --this.itemActivationTicks;
            if (this.itemActivationTicks == 0) {
                this.activationItem = null;
            }
        }
    }

    public void displayItemActivation(ItemStack pStack) {
        this.activationItem = pStack;
        this.itemActivationTicks = 40;
        this.itemActivationOffX = this.random.nextFloat() * 2.0F - 1.0F;
        this.itemActivationOffY = this.random.nextFloat() * 2.0F - 1.0F;
    }

    public void renderItemActivationAnimation(int pWidthsp, int pHeightScaled, float pPartialTicks) {
        if (this.activationItem != null && this.itemActivationTicks > 0/* && this.minecraft.options.getCameraType() == CameraType.FIRST_PERSON*/) {
            int i = 40 - this.itemActivationTicks;
            float f = ((float)i + pPartialTicks) / 40.0F;
            float f1 = f * f;
            float f2 = f * f1;
            float f3 = 10.25F * f2 * f1 - 24.95F * f1 * f1 + 25.5F * f2 - 13.8F * f1 + 4.0F * f;
            float f4 = f3 * (float)Math.PI;
            float f5 = this.itemActivationOffX * (float)(pWidthsp / 4);
            float f6 = this.itemActivationOffY * (float)(pHeightScaled / 4);
            RenderSystem.enableDepthTest();
            RenderSystem.disableCull();
            PoseStack posestack = new PoseStack();
            posestack.pushPose();
            posestack.translate((float)(pWidthsp / 2) + f5 * Mth.abs(Mth.sin(f4 * 2.0F)), (float)(pHeightScaled / 2) + f6 * Mth.abs(Mth.sin(f4 * 2.0F)), -50.0F);
            float f7 = 50.0F + 175.0F * Mth.abs(Mth.cos(f4 * 0.75F));
            posestack.scale(f7, -f7, f7);
            posestack.mulPose(Axis.YP.rotationDegrees(900.0F * Mth.abs(Mth.sin(f4))));
            posestack.mulPose(Axis.XP.rotationDegrees(6.0F * Mth.cos(f * 8.0F)));
            posestack.mulPose(Axis.ZP.rotationDegrees(6.0F * Mth.cos(f * 8.0F)));
            MultiBufferSource.BufferSource multibuffersource$buffersource = this.renderBuffers.bufferSource();
            this.minecraft.getItemRenderer().renderStatic(this.activationItem, ItemDisplayContext.FIXED, 15728880, OverlayTexture.NO_OVERLAY, posestack, multibuffersource$buffersource, this.minecraft.level, 0);
            posestack.popPose();
            multibuffersource$buffersource.endBatch();
            RenderSystem.enableCull();
            RenderSystem.disableDepthTest();
        }
    }

    public boolean isAnimating() {
        return this.activationItem != null;
    }
}
