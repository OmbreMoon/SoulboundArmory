package com.ombremoon.soulboundarmory.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.ombremoon.soulboundarmory.common.init.SBAItems;
import com.ombremoon.soulboundarmory.common.world.capability.SoulboundCapabilityProvider;
import com.ombremoon.soulboundarmory.common.world.component.ItemComponent;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public class ItemInHandRendererMixin {

    @Inject(
            method = {"renderArmWithItem"},
            at = {@At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;renderItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V"
            )}
    )
    void blockWithSoulboundSword(AbstractClientPlayer player, float tickDelta, float pitch, InteractionHand hand, float swingProgress, ItemStack item, float equipProgress, PoseStack matrixes, MultiBufferSource vertexConsumers, int light, CallbackInfo info) {
        if ((item.is(SBAItems.SOULBOUND_SWORD.get()) || item.is(SBAItems.SOULBOUND_GREATSWORD.get())) && player.isUsingItem() && player.getUsedItemHand() == hand) {
            HumanoidArm mainArm = player.getMainArm();
            int direction = (hand == InteractionHand.MAIN_HAND ? mainArm : mainArm.getOpposite()) == HumanoidArm.RIGHT ? 1 : -1;
            matrixes.translate((double)direction * -0.08, 0.1, (double)direction * 0.03);
            matrixes.mulPose(Axis.ZP.rotationDegrees((float)(direction * 80)));
            matrixes.mulPose(Axis.YP.rotationDegrees((float) (direction * 90)));
        }

    }

    @Inject(method = "renderArmWithItem", at = @At("HEAD"), cancellable = true)
    void renderArmWithItem(AbstractClientPlayer player, float tickDelta, float pitch, InteractionHand hand, float swingProgress, ItemStack item, float equipProgress, PoseStack matrixes, MultiBufferSource vertexConsumers, int light, CallbackInfo info) {
        var optional = ItemComponent.of(player, item);
        if (optional.isPresent()) {
            var component = optional.get();
            if (component.animator.isAnimating())
                info.cancel();
        }
    }
}
