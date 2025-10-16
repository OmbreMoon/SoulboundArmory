package com.ombremoon.soulboundarmory.common.item.tool;

import com.ombremoon.soulboundarmory.common.item.SBAItem;
import com.ombremoon.soulboundarmory.common.world.component.ItemComponentType;
import com.ombremoon.soulboundarmory.common.world.component.statistics.StatisticType;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;

public interface SoulboundToolItem extends SBAItem {

    default InteractionResult useOnBlock(UseOnContext context, InteractionResult result, ItemComponentType<?> type) {
        if (result.consumesAction()) {
            type.nullable(context.getPlayer()).ifPresent((component) -> {
                component.add(StatisticType.XP, 1.0);
            });
        }

        return result;
    }
}
