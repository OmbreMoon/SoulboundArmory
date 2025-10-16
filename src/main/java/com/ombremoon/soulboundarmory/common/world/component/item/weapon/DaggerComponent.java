package com.ombremoon.soulboundarmory.common.world.component.item.weapon;

import com.ombremoon.soulboundarmory.common.init.SBAComponentTypes;
import com.ombremoon.soulboundarmory.common.init.SBAItems;
import com.ombremoon.soulboundarmory.common.init.SBASkills;
import com.ombremoon.soulboundarmory.common.world.capability.SoulboundCapability;
import com.ombremoon.soulboundarmory.common.world.component.ItemComponentType;
import com.ombremoon.soulboundarmory.common.world.component.WeaponComponent;
import com.ombremoon.soulboundarmory.common.world.component.statistics.StatisticType;
import com.ombremoon.soulboundarmory.util.Util2;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;

import java.util.List;
import java.util.stream.Stream;

public class DaggerComponent extends WeaponComponent<DaggerComponent> {
    public DaggerComponent(SoulboundCapability capability) {
        super(capability);

        this.statistics
                .constant(2, StatisticType.REACH)
                .min(2, StatisticType.ATTACK_SPEED, StatisticType.ATTACK_DAMAGE);

        this.skills.add(SBASkills.CIRCUMSPECTION.get(), SBASkills.PRECISION.get(), SBASkills.NOURISHMENT.get(), SBASkills.THROWING.get(), SBASkills.SHADOW_CLONE.get(), SBASkills.RETURN.get(), SBASkills.SNEAK_RETURN.get());
    }

    @Override
    public ItemComponentType<DaggerComponent> type() {
        return SBAComponentTypes.DAGGER.get();
    }

    @Override
    public Component name() {
        return Component.translatable("gui.soulboundarmory.dagger");

    }

    @Override
    public List<StatisticType> screenAttributes() {
        return Util2.add(super.screenAttributes(), StatisticType.EFFICIENCY);
    }

    @Override
    public double increase(StatisticType type) {
        if (type == StatisticType.ATTACK_SPEED) return 0.04;
        if (type == StatisticType.ATTACK_DAMAGE) return 0.05;
        if (type == StatisticType.CRITICAL_HIT_RATE) return 0.02;
        if (type == StatisticType.EFFICIENCY) return 0.06;

        return 0;
    }
}
