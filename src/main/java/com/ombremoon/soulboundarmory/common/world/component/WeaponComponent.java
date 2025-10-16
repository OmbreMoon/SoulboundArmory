package com.ombremoon.soulboundarmory.common.world.component;

import com.ombremoon.soulboundarmory.common.init.SBASkills;
import com.ombremoon.soulboundarmory.common.world.capability.SoulboundCapability;
import com.ombremoon.soulboundarmory.common.world.component.statistics.StatisticType;
import com.ombremoon.soulboundarmory.util.EntityUtil;
import com.ombremoon.soulboundarmory.util.Util2;
import it.unimi.dsi.fastutil.objects.ReferenceArrayList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.List;

public abstract class WeaponComponent<T extends ItemComponent<T>> extends ItemComponent<T> {
    public static final double DIFFICULTY_MODIFIER = 0.5;
    public static final double PEACEFUL_MODIFIER = 0;
    public static final double HARDCORE_MODIFIER = 2;
    public static final double PASSIVE_MODIFIER = 0;
    public static final double BABY_MODIFIER = 2;
    public static final double ATTACK_DAMAGE_MODIFIER = 0.35;
    public static final double ATTACK_SPEED_MODIFIER = 0.5;
    public static final double ARMOR_MODIFIER = 0.2;
    public static final int INITIAL_WEAPON_XP = 64;
    protected double criticalHitProgress;

    public WeaponComponent(SoulboundCapability capability) {
        super(capability);

        this.statistics.statistics(StatisticType.EFFICIENCY, StatisticType.CRITICAL_HIT_RATE);
        this.skills.add(SBASkills.ENDER_PULL.get());
    }

    /**
     @return true if the hit is critical
     */
    public boolean hit() {
        this.criticalHitProgress += this.doubleValue(StatisticType.CRITICAL_HIT_RATE);

        if (this.criticalHitProgress >= 1) {
            this.criticalHitProgress--;

            return true;
        }

        return false;
    }

    @Override
    public Item consumableItem() {
        return Items.WOODEN_SWORD;
    }

    @Override
    public int levelXP(int level) {
        return this.canLevelUp()
                ? INITIAL_WEAPON_XP + 3 * (int) Math.round(Math.pow(level, 1.65))
                : -1;
    }

    @Override
    public void killed(LivingEntity entity) {
        if (!this.isClient()) {
            var damage = EntityUtil.attribute(entity, Attributes.ATTACK_DAMAGE);
            var speed = EntityUtil.attribute(entity, Attributes.ATTACK_SPEED);
            var difficulty = this.player().level().getDifficulty().getId();

            var xp = entity.getMaxHealth()
                    * (difficulty == 0 ? PEACEFUL_MODIFIER : difficulty) * DIFFICULTY_MODIFIER
                    * (1 + EntityUtil.attribute(entity, Attributes.ARMOR) * ARMOR_MODIFIER)
                    * (damage <= 0 ? PASSIVE_MODIFIER : 1 + damage * ATTACK_DAMAGE_MODIFIER)
                    * (1 + speed * ATTACK_SPEED_MODIFIER);

/*            if (EntityUtil.isBoss(entity)) {
                xp *= Configuration.Multipliers.boss;
            }*/

            if (this.player().level().getServer().isHardcore()) {
                xp *= HARDCORE_MODIFIER;
            }

            if (damage > 0 && entity.isBaby()) {
                xp *= BABY_MODIFIER;
            }

            this.add(StatisticType.XP, Math.round(xp));
        }
    }

    @Override
    public double attributeTotal(StatisticType attribute) {
        if (attribute == StatisticType.EFFICIENCY && this.statistic(StatisticType.EFFICIENCY).min() == 0) {
            return this.doubleValue(attribute) == 0 ? 0 : super.attributeTotal(attribute) - this.increase(attribute);
        }

        return super.attributeTotal(attribute);
    }

    @Override
    public List<StatisticType> screenAttributes() {
        return ReferenceArrayList.of(StatisticType.ATTACK_DAMAGE, StatisticType.ATTACK_DAMAGE, StatisticType.CRITICAL_HIT_RATE);
    }

    @Override
    public List<MutableComponent> tooltip() {
        List<StatisticType> tooltip = Util2.list(StatisticType.ATTACK_DAMAGE, StatisticType.ATTACK_SPEED);
        if (this.criticalHitRate() > 0.0) {
            tooltip.add(StatisticType.CRITICAL_HIT_RATE);
        }

        if (this.efficiency() > 0.0) {
            tooltip.add(StatisticType.EFFICIENCY);
        }

        return tooltip.stream().map(this::formatTooltip).toList();
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag tag = super.serializeNBT();

        tag.putDouble("criticalHitProgress", this.criticalHitProgress);
        return tag;
    }

    @Override
    public void deserializeNBT(CompoundTag tag) {
        super.deserializeNBT(tag);

        this.criticalHitProgress = tag.getDouble("criticalHitProgress");
    }
}
