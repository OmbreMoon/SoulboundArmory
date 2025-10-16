package com.ombremoon.soulboundarmory.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.ombremoon.soulboundarmory.common.entity.SoulboundDagger;
import com.ombremoon.soulboundarmory.common.init.SBAItems;
import com.ombremoon.soulboundarmory.util.Util;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class SoulboundDaggerRenderer extends EntityRenderer<SoulboundDagger> {
    private final ItemRenderer itemRenderer;

    public SoulboundDaggerRenderer(EntityRendererProvider.Context pContext) {
        super(pContext);
        this.itemRenderer = pContext.getItemRenderer();
    }

    @Override
    public void render(SoulboundDagger pEntity, float pEntityYaw, float pPartialTick, PoseStack pPoseStack, MultiBufferSource pBuffer, int pPackedLight) {
        pPoseStack.pushPose();
        Util.rotate(pPoseStack, Axis.YP, Mth.lerp(pPartialTick, pEntity.yRotO, pEntity.getYRot()) + 90);
        Util.rotate(pPoseStack, Axis.ZP, 45 - Mth.lerp(pPartialTick, pEntity.xRotO, pEntity.getXRot()));

        var shake = pEntity.shakeTime - pPartialTick;

        if (shake > 0) {
            Util.rotate(pPoseStack, Axis.ZP, -Mth.sin(shake * 3) * shake);
        }

        var size = .75F;
        pPoseStack.scale(size, size, size);
        this.itemRenderer.renderStatic(new ItemStack(SBAItems.SOULBOUND_DAGGER.get()), ItemDisplayContext.GROUND, pPackedLight, OverlayTexture.NO_OVERLAY, pPoseStack, pBuffer, pEntity.level(), pEntity.getId());
        pPoseStack.popPose();
        super.render(pEntity, pEntityYaw, pPartialTick, pPoseStack, pBuffer, pPackedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(SoulboundDagger soulboundDagger) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
