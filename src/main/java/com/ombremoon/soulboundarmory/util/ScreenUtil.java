package com.ombremoon.soulboundarmory.util;

import com.ombremoon.soulboundarmory.CommonClass;
import com.ombremoon.soulboundarmory.client.screen.SoulboundScreen;
import com.ombremoon.soulboundarmory.common.world.capability.SoulboundCapability;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

import java.awt.*;

public class ScreenUtil {
    protected static final ResourceLocation BUTTONS = CommonClass.customLocation("textures/gui/buttons.png");

    public static void openSoulboundScreen(SoulboundCapability capability, int slot, boolean isSoulbound) {
        SoulboundScreen screen = new SoulboundScreen(capability, slot);
        screen.setSoulbound(isSoulbound);
        Minecraft.getInstance().setScreen(screen);
    }

    public static void closeScreen() {
        Minecraft.getInstance().setScreen(null);
    }

    public static void refreshScreen(int slot) {
        if (Minecraft.getInstance().screen instanceof SoulboundScreen screen)
            screen.refresh(slot);
    }

    public static void createPlusMinusButtons(SoulboundScreen screen, GuiGraphics guiGraphics, int x, int y, int mouseX, int mouseY, boolean plusFlag, boolean minusFlag) {
        if (!plusFlag)
            guiGraphics.setColor(0.6F, 0.6F, 0.6F, 1);

        guiGraphics.blit(BUTTONS, x + 64, y - 7, 0, 0, 20, 20, 64, 64);
        guiGraphics.setColor(1, 1, 1, 1);

        if (!minusFlag)
            guiGraphics.setColor(0.6F, 0.6F, 0.6F, 1);

        guiGraphics.blit(BUTTONS, x + 84, y - 7, 20, 0, 20, 20, 64, 64);
        guiGraphics.setColor(1, 1, 1, 1);

        if (screen.isHovering(x + 64, y - 7, 20, 20, mouseX, mouseY) && plusFlag)
            guiGraphics.renderOutline(x + 64, y - 7, 20, 20, Color.WHITE.getRGB());

        if (screen.isHovering(x + 84, y - 7, 20, 20, mouseX, mouseY) && minusFlag)
            guiGraphics.renderOutline(x + 84, y - 7, 20, 20, Color.WHITE.getRGB());
    }
}
