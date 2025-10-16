package com.ombremoon.soulboundarmory.common.world.component.item.armor;

import com.ombremoon.soulboundarmory.common.init.SBAComponentTypes;
import com.ombremoon.soulboundarmory.common.world.capability.SoulboundCapability;
import com.ombremoon.soulboundarmory.common.world.component.ArmorComponent;
import com.ombremoon.soulboundarmory.common.world.component.ItemComponentType;
import com.ombremoon.soulboundarmory.common.world.component.statistics.StatisticType;
import net.minecraft.network.chat.Component;

public class BootsComponent extends ArmorComponent<BootsComponent> {
    public BootsComponent(SoulboundCapability capability) {
        super(capability);
    }

    @Override
    public int getSlot() {
        return 36;
    }

    @Override
    public String modifierSlot() {
        return "feet";
    }

    @Override
    public ItemComponentType<BootsComponent> type() {
        return SBAComponentTypes.BOOTS.get();
    }

    @Override
    public double increase(StatisticType type) {
        return type == StatisticType.ARMOR ? 0.04 : super.increase(type);
    }

    @Override
    public Component name() {
        return Component.translatable("gui.soulboundarmory.boots");
    }
}
