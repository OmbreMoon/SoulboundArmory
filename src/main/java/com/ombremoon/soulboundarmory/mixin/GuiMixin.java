package com.ombremoon.soulboundarmory.mixin;

import com.ombremoon.soulboundarmory.common.world.component.ItemComponent;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
abstract class GuiMixin {

    @Inject(
            method = {"renderSlot"},
            at = {@At("HEAD")},
            cancellable = true
    )
    void hideSoulboundItemWhileTransforming(GuiGraphics pGuiGraphics, int pX, int pY, float pPartialTick, Player pPlayer, ItemStack pStack, int pSeed, CallbackInfo ci) {
        var optional = ItemComponent.of(pPlayer, pStack);
        if (optional.isPresent()) {
            var item = optional.get();
            if (item.animator.isAnimating())
                ci.cancel();
        }
    }
}
