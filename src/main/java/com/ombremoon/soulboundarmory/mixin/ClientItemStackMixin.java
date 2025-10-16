package com.ombremoon.soulboundarmory.mixin;

import com.ombremoon.soulboundarmory.common.world.component.ItemComponent;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public class ClientItemStackMixin {

    @Inject(
            method = {"hasFoil"},
            at = {@At("HEAD")},
            cancellable = true
    )
    private void disableGlint(CallbackInfoReturnable<Boolean> info) {
        if (ItemComponent.of(Minecraft.getInstance().player, (ItemStack) (Object) this).isPresent()) {
            info.setReturnValue(false);
        }
    }
}
