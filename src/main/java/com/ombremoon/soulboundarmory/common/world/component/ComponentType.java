package com.ombremoon.soulboundarmory.common.world.component;

import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.Nullable;

public enum ComponentType implements StringRepresentable {
    TOOL("tool"),
    WEAPON("weapon"),
    ARMOR("armor");

    public static final StringRepresentable.EnumCodec<ComponentType> CODEC = StringRepresentable.fromEnum(ComponentType::values);
    private final String name;

    ComponentType(String name) {
        this.name = name;
    }

    @Nullable
    public static ComponentType byName(String name) {
        return CODEC.byName(name);
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }
}
