package com.ombremoon.soulboundarmory.common.world.component.item.weapon;

import com.google.common.collect.Multimap;
import com.ombremoon.soulboundarmory.common.init.SBAComponentTypes;
import com.ombremoon.soulboundarmory.common.init.SBAItems;
import com.ombremoon.soulboundarmory.common.init.SBASkills;
import com.ombremoon.soulboundarmory.common.world.capability.SoulboundCapability;
import com.ombremoon.soulboundarmory.common.world.component.ItemComponentType;
import com.ombremoon.soulboundarmory.common.world.component.WeaponComponent;
import com.ombremoon.soulboundarmory.common.world.component.statistics.StatisticType;
import com.ombremoon.soulboundarmory.util.Util2;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;

import java.util.List;
import java.util.stream.Stream;

public class SwordComponent extends WeaponComponent<SwordComponent> {
    public SwordComponent(SoulboundCapability capability) {
        super(capability);

        this.statistics
                .constant(3.0, StatisticType.REACH)
                .min(1.6, StatisticType.ATTACK_SPEED)
                .min(3.0, StatisticType.ATTACK_DAMAGE);

        this.skills.add(SBASkills.CIRCUMSPECTION.get(), SBASkills.PRECISION.get(), SBASkills.NOURISHMENT.get(), SBASkills.FLOCCINAUCINIHILIPILIFICATION.get());
    }

    @Override
    public ItemComponentType<SwordComponent> type() {
        return SBAComponentTypes.SWORD.get();
    }

    @Override
    public Component name() {
        return Component.translatable("gui.soulboundarmory.sword");
    }

    @Override
    public void attributeModifiers(Multimap<Attribute, AttributeModifier> modifiers, EquipmentSlot slot) {
        if (slot == EquipmentSlot.MAINHAND) {
            modifiers.put(Attributes.ATTACK_DAMAGE, this.modifier(Item.BASE_ATTACK_DAMAGE_UUID, StatisticType.ATTACK_DAMAGE));
            modifiers.put(Attributes.ATTACK_SPEED, this.modifier(Item.BASE_ATTACK_SPEED_UUID, StatisticType.ATTACK_SPEED));
        }
    }

    @Override
    public List<StatisticType> screenAttributes() {
        return Util2.add(super.screenAttributes(), StatisticType.EFFICIENCY);
    }

    @Override
    public double increase(StatisticType type) {
        if (type == StatisticType.ATTACK_SPEED) return 0.03;
        if (type == StatisticType.ATTACK_DAMAGE) return 0.07;
        if (type == StatisticType.CRITICAL_HIT_RATE) return 0.015;
        if (type == StatisticType.EFFICIENCY) return 0.04;

        return 0;
    }
}
