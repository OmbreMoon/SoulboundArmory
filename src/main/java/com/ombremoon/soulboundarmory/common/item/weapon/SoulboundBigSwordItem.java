package com.ombremoon.soulboundarmory.common.item.weapon;

import com.ombremoon.soulboundarmory.common.init.SBAComponentTypes;
import com.ombremoon.soulboundarmory.common.world.component.item.weapon.BigSwordComponent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

public class SoulboundBigSwordItem extends SoulboundMeleeWeapon {
    public static final int FLUID_CHARGE_FACTOR = 1;

    public SoulboundBigSwordItem(Tier pTier, int pAttackDamageModifier, float pAttackSpeedModifier, float reach) {
        super(pTier, pAttackDamageModifier, pAttackSpeedModifier, reach);
    }

    @Override
    public int getUseDuration(ItemStack pStack) {
        return 200;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack pStack) {
        return UseAnim.BLOCK;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level pLevel, Player pPlayer, InteractionHand pUsedHand) {
        pPlayer.startUsingItem(pUsedHand);
        return InteractionResultHolder.pass(pPlayer.getItemInHand(pUsedHand));
    }

    @Override
    public void onStopUsing(ItemStack stack, LivingEntity entity, int count) {
        SBAComponentTypes.BIG_SWORD.get().nullable(entity).filter(BigSwordComponent::canCharge).ifPresent(component -> {
            var look = entity.getLookAngle();
            var speed = 1.5;

            if (entity.isInFluidType()) {
                speed *= FLUID_CHARGE_FACTOR;
            }

            entity.push(look.x * speed, 0, look.z * speed);
            component.charge();
        });
    }
}
