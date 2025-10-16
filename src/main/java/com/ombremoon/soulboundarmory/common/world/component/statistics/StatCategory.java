package com.ombremoon.soulboundarmory.common.world.component.statistics;

import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.Nullable;

public enum StatCategory implements StringRepresentable {
    DATUM("datum"),
    ATTRIBUTE("attribute"),
    ENCHANTMENT("enchantment"),
    SKILL("skill");

    public static final StringRepresentable.EnumCodec<StatCategory> CODEC = StringRepresentable.fromEnum(StatCategory::values);
    private final String name;

    StatCategory(String name) {
        this.name = name;
    }

    @Nullable
    public static StatCategory byName(String name) {
        return CODEC.byName(name);
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }
}
