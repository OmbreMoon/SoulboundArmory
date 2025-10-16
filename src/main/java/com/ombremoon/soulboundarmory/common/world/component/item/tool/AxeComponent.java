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

public class AxeComponent extends ToolComponent<AxeComponent> {
    public AxeComponent(SoulboundCapability capability) {
        super(capability);

        this.statistics
                .constant(6.0, StatisticType.ATTACK_DAMAGE)
                .constant(0.8, StatisticType.ATTACK_SPEED);
    }

    @Override
    public ItemComponentType<AxeComponent> type() {
        return SBAComponentTypes.AXE.get();
    }

    @Override
    public Component name() {
        return Component.translatable("gui.soulboundarmory.axe");
    }

    @Override
    protected boolean canAbsorb(ItemStack stack) {
        return stack.canPerformAction(ToolActions.AXE_DIG);
    }
}
