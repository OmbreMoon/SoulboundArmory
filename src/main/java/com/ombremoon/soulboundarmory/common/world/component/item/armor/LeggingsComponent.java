package com.ombremoon.soulboundarmory.common.world.component.item.armor;

import com.ombremoon.soulboundarmory.common.init.SBAComponentTypes;
import com.ombremoon.soulboundarmory.common.world.capability.SoulboundCapability;
import com.ombremoon.soulboundarmory.common.world.component.ArmorComponent;
import com.ombremoon.soulboundarmory.common.world.component.ItemComponentType;
import com.ombremoon.soulboundarmory.common.world.component.statistics.StatisticType;
import net.minecraft.network.chat.Component;

public class LeggingsComponent extends ArmorComponent<LeggingsComponent> {
    public LeggingsComponent(SoulboundCapability capability) {
        super(capability);
    }

    @Override
    public int getSlot() {
        return 37;
    }

    @Override
    public String modifierSlot() {
        return "legs";
    }

    @Override
    public ItemComponentType<LeggingsComponent> type() {
        return SBAComponentTypes.LEGGINGS.get();
    }

    @Override
    public Component name() {
        return Component.translatable("gui.soulboundarmory.leggings");
    }

    @Override
    public double increase(StatisticType type) {
        return type == StatisticType.ARMOR ? 0.08 : super.increase(type);
    }
}
