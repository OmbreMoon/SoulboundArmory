package com.ombremoon.soulboundarmory.common.world.component.item.weapon;

import com.ombremoon.soulboundarmory.common.init.SBAComponentTypes;
import com.ombremoon.soulboundarmory.common.init.SBASkills;
import com.ombremoon.soulboundarmory.common.world.capability.SoulboundCapability;
import com.ombremoon.soulboundarmory.common.world.component.ItemComponentType;
import com.ombremoon.soulboundarmory.common.world.component.WeaponComponent;
import com.ombremoon.soulboundarmory.common.world.component.statistics.StatisticType;
import com.ombremoon.soulboundarmory.util.Util2;
import net.minecraft.network.chat.Component;

import java.util.List;

public class GreatswordComponent extends WeaponComponent<GreatswordComponent> {

    public GreatswordComponent(SoulboundCapability capability) {
        super(capability);

        this.statistics
                .constant(6, StatisticType.REACH)
                .min(0.8, StatisticType.ATTACK_SPEED)
                .min(4.0, StatisticType.ATTACK_DAMAGE);

        this.skills.add(SBASkills.CIRCUMSPECTION.get(), SBASkills.PRECISION.get(), SBASkills.NOURISHMENT.get(), SBASkills.FLOCCINAUCINIHILIPILIFICATION.get(), SBASkills.FREEZING.get());
    }

    @Override
    public ItemComponentType<GreatswordComponent> type() {
        return SBAComponentTypes.GREATSWORD.get();
    }

    @Override
    public Component name() {
        return Component.translatable("gui.soulboundarmory.greatsword");
    }


    @Override
    public List<StatisticType> screenAttributes() {
        return Util2.add(super.screenAttributes(), StatisticType.EFFICIENCY);
    }

    @Override
    public double increase(StatisticType type) {
        if (type == StatisticType.ATTACK_SPEED) return 0.02;
        if (type == StatisticType.ATTACK_DAMAGE) return 0.1;
        if (type == StatisticType.CRITICAL_HIT_RATE) return 0.01;
        if (type == StatisticType.EFFICIENCY) return 0.02;

        return 0;
    }
}
