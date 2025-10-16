package com.ombremoon.soulboundarmory.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

public class KeyBinds {
    public static final String KEY_CATEGORY_SA = "key.categories.soulboundarmory";
    public static final String KEY_OPEN_MENU = "key.soulboundarmory.menu";

    public static final KeyMapping OPEN_MENU = new KeyMapping(KEY_OPEN_MENU, KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, KEY_CATEGORY_SA);

}
