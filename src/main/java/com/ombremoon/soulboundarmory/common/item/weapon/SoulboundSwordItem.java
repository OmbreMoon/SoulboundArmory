package com.ombremoon.soulboundarmory.common.item.weapon;

import com.ombremoon.soulboundarmory.common.init.SBAComponentTypes;
import com.ombremoon.soulboundarmory.common.world.capability.SoulboundCapabilityProvider;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.ToolAction;
import net.minecraftforge.common.ToolActions;

public class SoulboundSwordItem extends SoulboundMeleeWeapon {
    public SoulboundSwordItem(Tier pTier, int pAttackDamageModifier, float pAttackSpeedModifier, float reach) {
        super(pTier, pAttackDamageModifier, pAttackSpeedModifier, reach);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack pStack) {
        return UseAnim.BLOCK;
    }

    @Override
    public int getUseDuration(ItemStack pStack) {
        return 72000;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level pLevel, Player pPlayer, InteractionHand pUsedHand) {
        pPlayer.startUsingItem(pUsedHand);
        if (!pLevel.isClientSide) {
            var cap = SoulboundCapabilityProvider.get(pPlayer);
        }
        return InteractionResultHolder.consume(pPlayer.getItemInHand(pUsedHand));
    }

    @Override
    public boolean canPerformAction(ItemStack stack, ToolAction toolAction) {
        return ToolActions.DEFAULT_SHIELD_ACTIONS.contains(toolAction);
    }
}
