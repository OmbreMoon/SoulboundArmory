package com.ombremoon.soulboundarmory.common.world.component.item.weapon;

import com.ombremoon.soulboundarmory.common.init.SBAComponentTypes;
import com.ombremoon.soulboundarmory.common.init.SBAItems;
import com.ombremoon.soulboundarmory.common.init.SBASkills;
import com.ombremoon.soulboundarmory.common.world.capability.SoulboundCapability;
import com.ombremoon.soulboundarmory.common.world.component.ItemComponentType;
import com.ombremoon.soulboundarmory.common.world.component.WeaponComponent;
import com.ombremoon.soulboundarmory.common.world.component.statistics.StatisticType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;

import java.util.stream.Stream;

public class BigSwordComponent extends WeaponComponent<BigSwordComponent> {
    private int chargeDelay;

    public BigSwordComponent(SoulboundCapability capability) {
        super(capability);

        this.statistics
                .min(4.0, StatisticType.ATTACK_DAMAGE)
                .min(1.0, StatisticType.ATTACK_SPEED)
                .min(3.0, StatisticType.REACH);

        this.skills.add(SBASkills.CIRCUMSPECTION.get(), SBASkills.PRECISION.get(), SBASkills.NOURISHMENT.get());
    }

    @Override
    public ItemComponentType<BigSwordComponent> type() {
        return SBAComponentTypes.BIG_SWORD.get();
    }


    @Override
    public Component name() {
        return Component.translatable("gui.soulboundarmory.bigsword");
    }

    @Override
    public double increase(StatisticType type) {
        if (type == StatisticType.ATTACK_DAMAGE) return 0.12;
        if (type == StatisticType.ATTACK_SPEED) return 0.025;
        if (type == StatisticType.CRITICAL_HIT_RATE) return 0.008;
        if (type == StatisticType.EFFICIENCY) return 0.03;

        return 0;
    }

    @Override
    public void tick() {
        super.tick();

        this.chargeDelay--;
    }

    public void charge() {
        this.chargeDelay = 16;
    }

    public boolean canCharge() {
        return this.chargeDelay <= 0;
    }
}
