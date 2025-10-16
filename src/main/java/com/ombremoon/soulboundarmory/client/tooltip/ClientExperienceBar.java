package com.ombremoon.soulboundarmory.client.tooltip;

import com.ombremoon.soulboundarmory.common.world.component.ItemComponent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.resources.ResourceLocation;

public class ClientExperienceBar implements ClientTooltipComponent {
    private static final ResourceLocation EXPERIENCE_BAR = new ResourceLocation("textures/gui/icons.png");
    private final ExperienceBarTooltip experienceBar;
    private final ItemComponent<?> component;
    private final Minecraft minecraft;

    public ClientExperienceBar(ExperienceBarTooltip experienceBar) {
        this.experienceBar = experienceBar;
        this.component = experienceBar.component();
        this.minecraft = Minecraft.getInstance();
    }

    @Override
    public int getHeight() {
        return 5;
    }

    @Override
    public int getWidth(Font font) {
        return font.width(this.component.stack().getDisplayName()) + 8;
    }

    @Override
    public void renderImage(Font pFont, int pX, int pY, GuiGraphics pGuiGraphics) {
        pGuiGraphics.blit(EXPERIENCE_BAR, pX, pY, 0, 64, this.getWidth(pFont), this.getHeight(), 256, 256);

        if (this.component.canLevelUp()) {
            pGuiGraphics.blit(EXPERIENCE_BAR, pX, pY, 0, 69, getScaledRender((float) component.experience(), component.nextLevelXP(), this.getWidth(pFont)), this.getHeight(), 256, 256);
        }

        String s = "" + component.level();
        int i = pX + this.getWidth(pFont) / 2;
        int j = pY + this.getHeight() / 2 - 3;
        pGuiGraphics.drawString(pFont, s, i + 1, j, 0, false);
        pGuiGraphics.drawString(pFont, s, i - 1, j, 0, false);
        pGuiGraphics.drawString(pFont, s, i, j + 1, 0, false);
        pGuiGraphics.drawString(pFont, s, i, j - 1, 0, false);
        pGuiGraphics.drawString(pFont, s, i, j, 8453920, false);
    }

    private int offset() {
        return this.component.level() > 0 ? this.minecraft.font.lineHeight - 2 : 0;
    }

    private static int getScaledRender(float current, int max, int size) {
        return max != 0 && current != 0 ? (int) (current * size / max) : 0;
    }
}
