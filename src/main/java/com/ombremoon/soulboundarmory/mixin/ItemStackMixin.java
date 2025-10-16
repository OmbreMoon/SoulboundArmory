package com.ombremoon.soulboundarmory.mixin;

import com.ombremoon.soulboundarmory.common.init.SBASkills;
import com.ombremoon.soulboundarmory.common.world.component.ItemComponent;
import com.ombremoon.soulboundarmory.common.world.component.ToolComponent;
import com.ombremoon.soulboundarmory.util.Util2;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public class ItemStackMixin {

    @Inject(method = "mineBlock", at = @At("RETURN"))
    private void addXPByEnderPull(Level level, BlockState state, BlockPos pos, Player miner, CallbackInfo info) {
        ItemComponent.of(miner, Util2.cast(this)).ifPresent(component -> component.mined(state, pos));
    }

    @Inject(method = "use", at = @At("RETURN"))
    private void absorbTool(Level level, Player user, InteractionHand hand, CallbackInfoReturnable<InteractionResultHolder<ItemStack>> info) {
        if (hand == InteractionHand.MAIN_HAND && info.getReturnValue().getResult() == InteractionResult.PASS) {
            ItemComponent.of(user, Util2.cast(this)).ifPresent(component -> {
                if (component instanceof ToolComponent<?> tool && tool.hasSkill(SBASkills.ABSORPTION.get())) {
                    tool.absorb();
                }
            });
        }
    }
}
