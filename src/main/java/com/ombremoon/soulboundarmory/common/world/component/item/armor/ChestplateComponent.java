package com.ombremoon.soulboundarmory.common.world.component.item.armor;

import com.ombremoon.soulboundarmory.common.init.SBAComponentTypes;
import com.ombremoon.soulboundarmory.common.world.capability.SoulboundCapability;
import com.ombremoon.soulboundarmory.common.world.component.ArmorComponent;
import com.ombremoon.soulboundarmory.common.world.component.ItemComponentType;
import com.ombremoon.soulboundarmory.common.world.component.statistics.StatisticType;
import net.minecraft.network.chat.Component;

public class ChestplateComponent extends ArmorComponent<ChestplateComponent> {
    public ChestplateComponent(SoulboundCapability capability) {
        super(capability);
    }

    @Override
    public int getSlot() {
        return 38;
    }

    @Override
    public String modifierSlot() {
        return "chest";
    }

    @Override
    public ItemComponentType<ChestplateComponent> type() {
        return SBAComponentTypes.CHESTPLATE.get();
    }

    @Override
    public Component name() {
        return Component.translatable("gui.soulboundarmory.chestplate");
    }

    @Override
    public double increase(StatisticType type) {
        return type == StatisticType.ARMOR ? 0.10666666666666667 : super.increase(type);
    }
}
