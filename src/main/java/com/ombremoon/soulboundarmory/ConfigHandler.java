package com.ombremoon.soulboundarmory;

import net.minecraftforge.common.ForgeConfigSpec;

public class ConfigHandler {
    public static final ForgeConfigSpec.Builder COMMON_BUILDER = new ForgeConfigSpec.Builder();
    public static final ForgeConfigSpec COMMON_CONFIG;

    public static final ForgeConfigSpec.BooleanValue RESTORE_ITEM;

    public ConfigHandler() {
    }

    static {
        RESTORE_ITEM = COMMON_BUILDER.define("soulboundarmory.config.restore_item", false);
        COMMON_CONFIG = COMMON_BUILDER.build();
    }
}
