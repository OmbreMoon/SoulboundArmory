package com.ombremoon.soulboundarmory.client.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;

public abstract class Tab {
    protected final SoulboundScreen screen;

    protected Tab(SoulboundScreen screen) {
        this.screen = screen;
    }

    public abstract void init();

    public abstract void render(GuiGraphics pGuiGraphics, int pX, int pY, int pMouseX, int pMouseY, float pPartialTick);

    public abstract Item icon();

    public abstract Component title();

    public abstract boolean mouseClicked(double pMouseX, double pMouseY, int pButton);
}
