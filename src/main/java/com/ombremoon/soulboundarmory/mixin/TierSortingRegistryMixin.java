package com.ombremoon.soulboundarmory.mixin;

import net.minecraftforge.common.TierSortingRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(TierSortingRegistry.class)
public interface TierSortingRegistryMixin {

    @Invoker("recalculateItemTiers")
   static void invokeRecalculateItemTiers() {
        throw new AssertionError();
    }
}
