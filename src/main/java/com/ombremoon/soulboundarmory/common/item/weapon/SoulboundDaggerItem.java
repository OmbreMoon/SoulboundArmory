package com.ombremoon.soulboundarmory.common.item.weapon;

import com.ombremoon.soulboundarmory.common.entity.SoulboundDagger;
import com.ombremoon.soulboundarmory.common.init.SBAComponentTypes;
import com.ombremoon.soulboundarmory.common.world.component.statistics.StatisticType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

public class SoulboundDaggerItem extends SoulboundMeleeWeapon {
    private static final int USE_TIME = 1200;
    private static final int THROW_SPEED_FACTOR = 1;

    public SoulboundDaggerItem(Tier pTier, int pAttackDamageModifier, float pAttackSpeedModifier, float reach) {
        super(pTier, pAttackDamageModifier, pAttackSpeedModifier, reach);
    }

    private static double damageRatio(double attackSpeed, int timeLeft) {
        return Math.min(1, attackSpeed * (USE_TIME - timeLeft) / 40F);
    }

    @Override
    public int getUseDuration(ItemStack pStack) {
        return USE_TIME;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack pStack) {
        return UseAnim.SPEAR;
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack pStack, Player pPlayer, LivingEntity pInteractionTarget, InteractionHand pUsedHand) {
        pPlayer.startUsingItem(pUsedHand);
        return InteractionResult.CONSUME;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level pLevel, Player pPlayer, InteractionHand pUsedHand) {
        pPlayer.startUsingItem(pUsedHand);
        return InteractionResultHolder.consume(pPlayer.getItemInHand(pUsedHand));
    }

    @Override
    public void onStopUsing(ItemStack stack, LivingEntity entity, int count) {
        if (entity instanceof ServerPlayer player) {
            var attackSpeed = SBAComponentTypes.DAGGER.get().of(player).attributeTotal(StatisticType.ATTACK_SPEED);
            var damageRatio = damageRatio(attackSpeed, count);
            SoulboundDagger dagger = new SoulboundDagger(player, false, Math.min(2.5, damageRatio * attackSpeed * 0.5), damageRatio);
            dagger.setOwner(player);
            entity.level().addFreshEntity(dagger);

            if (!player.isCreative()) {
                player.getInventory().removeItem(stack);
            }
        }
    }
}
