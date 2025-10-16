package com.ombremoon.soulboundarmory.common.world.component.item.tool;

import com.ombremoon.soulboundarmory.common.init.SBAComponentTypes;
import com.ombremoon.soulboundarmory.common.init.SBAItems;
import com.ombremoon.soulboundarmory.common.world.capability.SoulboundCapability;
import com.ombremoon.soulboundarmory.common.world.component.ItemComponentType;
import com.ombremoon.soulboundarmory.common.world.component.ToolComponent;
import com.ombremoon.soulboundarmory.common.world.component.statistics.StatisticType;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.ToolActions;

import java.util.stream.Stream;

public class PickaxeComponent extends ToolComponent<PickaxeComponent> {
    public PickaxeComponent(SoulboundCapability capability) {
        super(capability);

        this.statistics
                .constant(2, StatisticType.ATTACK_DAMAGE)
                .constant(1.2, StatisticType.ATTACK_SPEED);
    }

    @Override
    public ItemComponentType<PickaxeComponent> type() {
        return SBAComponentTypes.PICKAXE.get();
    }

    @Override
    public Component name() {
        return Component.translatable("gui.soulboundarmory.pickaxe");
    }

    @Override
    protected boolean canAbsorb(ItemStack stack) {
        return stack.canPerformAction(ToolActions.PICKAXE_DIG);
    }
}
