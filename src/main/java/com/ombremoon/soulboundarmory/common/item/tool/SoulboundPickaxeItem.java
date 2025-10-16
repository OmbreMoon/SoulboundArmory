package com.ombremoon.soulboundarmory.common.item.tool;

import com.ombremoon.soulboundarmory.client.tooltip.ExperienceBarTooltip;
import com.ombremoon.soulboundarmory.common.init.SBAComponentTypes;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.context.UseOnContext;

import java.util.Optional;

public class SoulboundPickaxeItem extends PickaxeItem implements SoulboundToolItem {
    public SoulboundPickaxeItem(Tier pTier, int pAttackDamageModifier, float pAttackSpeedModifier) {
        super(pTier, pAttackDamageModifier, pAttackSpeedModifier, new Properties());
    }

    @Override
    public InteractionResult useOn(UseOnContext pContext) {
        return this.useOnBlock(pContext, super.useOn(pContext), SBAComponentTypes.PICKAXE.get());
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack pStack) {
        return Optional.of(ExperienceBarTooltip.createTooltip(pStack));
    }
}
