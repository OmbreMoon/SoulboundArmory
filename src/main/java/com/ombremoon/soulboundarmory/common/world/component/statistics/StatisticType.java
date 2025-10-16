package com.ombremoon.soulboundarmory.common.world.component.statistics;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

public enum StatisticType implements StringRepresentable {
    ATTRIBUTE_POINTS("attribute_points", StatCategory.DATUM),
    ENCHANTMENT_POINTS("enchantment_points", StatCategory.DATUM),
    XP("xp", StatCategory.DATUM),
    LEVEL("level", StatCategory.DATUM),
    SKILL_POINTS("skill_points", StatCategory.DATUM),
    ATTACK_SPEED("attack_speed", StatCategory.ATTRIBUTE, statistic -> statistic.defaultMax(4)),
    ATTACK_DAMAGE("attack_damage", StatCategory.ATTRIBUTE),
    CRITICAL_HIT_RATE("critical_hit_rate", StatCategory.ATTRIBUTE, statistic -> statistic.defaultMax(4)),
    EFFICIENCY("efficiency", StatCategory.ATTRIBUTE),
    REACH("reach", StatCategory.ATTRIBUTE),
    ARMOR("armor", StatCategory.ATTRIBUTE),
    TOUGHNESS("toughness", StatCategory.ATTRIBUTE),
    KNOCKBACK_RESISTANCE("knockback_resistance", StatCategory.ATTRIBUTE),
    UPGRADE_PROGRESS("upgrade_progress", StatCategory.ATTRIBUTE);

    public static final StringRepresentable.EnumCodec<StatisticType> CODEC = StringRepresentable.fromEnum(StatisticType::values);
    private final String name;
    private final StatCategory category;
    private final Consumer<Statistic> initialize;

    StatisticType(String name, StatCategory category, Consumer<Statistic> initialize) {
        this.name = name;
        this.category = category;
        this.initialize = initialize;
    }

    StatisticType(String name, StatCategory category) {
        this(name, category, statistic -> {});
    }

    @Nullable
    public static StatisticType byName(String name) {
        return CODEC.byName(name);
    }

    public final Statistic instantiate() {
        var statistic = new Statistic(this);
        this.initialize.accept(statistic);

        return statistic;
    }

    public StatCategory category() {
        return this.category;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }

    public MutableComponent tooltip(Object... arguments) {
        return Component.translatable("gui.soulboundarmory." + getSerializedName(), arguments);
    }

    public MutableComponent tooltipWithoutArgs() {
        return Component.translatable("gui.soulboundarmory." + getSerializedName() + "1");
    }
}
