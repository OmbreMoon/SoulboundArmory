package com.ombremoon.soulboundarmory.client.tooltip;

import com.ombremoon.soulboundarmory.common.world.component.ItemComponent;
import net.minecraft.client.Minecraft;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;

public record ExperienceBarTooltip(ItemComponent<?> component) implements TooltipComponent {

    public static ExperienceBarTooltip createTooltip(ItemStack stack) {
        return new ExperienceBarTooltip(ItemComponent.of(Minecraft.getInstance().player, stack).orElse(null));
    }
}
