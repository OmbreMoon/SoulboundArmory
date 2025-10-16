package com.ombremoon.soulboundarmory.client.screen;

import com.mojang.blaze3d.systems.RenderSystem;
import com.ombremoon.soulboundarmory.common.world.skill.Skill;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.StringSplitter;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;

import java.util.List;

public class SkillWidget {
    private static final ResourceLocation WIDGETS_LOCATION = new ResourceLocation("textures/gui/advancements/widgets.png");
    private static final int[] TEST_SPLIT_OFFSETS = new int[]{0, 10, -10, 25, -25};
    private final Skill skill;
    private final Minecraft minecraft;
    private final FormattedCharSequence title;
    private final List<FormattedCharSequence> description;
    private final int width;
    
    public SkillWidget(Skill skill, Minecraft minecraft) {
        this.skill = skill;
        this.minecraft = minecraft;
        this.title = Language.getInstance().getVisualOrder(minecraft.font.substrByWidth(skill.getName(), 163));
        int j = 29 + minecraft.font.width(this.title);
        this.description = Language.getInstance().getVisualOrder(this.findOptimalLines(ComponentUtils.mergeStyles(skill.getDescription(), Style.EMPTY.withColor(ChatFormatting.WHITE)), 120));

        for (FormattedCharSequence formattedcharsequence : this.description) {
            j = Math.max(j, minecraft.font.width(formattedcharsequence));
        }

        this.width = j + 3 + 5;
    }

    private List<FormattedText> findOptimalLines(Component pComponent, int pMaxWidth) {
        StringSplitter stringsplitter = this.minecraft.font.getSplitter();
        List<FormattedText> list = null;
        float f = Float.MAX_VALUE;

        for(int i : TEST_SPLIT_OFFSETS) {
            List<FormattedText> list1 = stringsplitter.splitLines(pComponent, pMaxWidth - i, Style.EMPTY);
            float f1 = Math.abs(getMaxWidth(stringsplitter, list1) - (float)pMaxWidth);
            if (f1 <= 10.0F) {
                return list1;
            }

            if (f1 < f) {
                f = f1;
                list = list1;
            }
        }

        return list;
    }

    public void drawHover(GuiGraphics pGuiGraphics, Skill skill, int pX, int pY, int pWidth) {
        boolean flag = pWidth + pX + skill.x + 32 + 26 >= this.width;
        boolean flag1 = 113 - pY - skill.y - 26 <= 6 + this.description.size() * 9;
        int k = this.width;
        RenderSystem.enableBlend();
        int l = pY + skill.y;
        int i1;
        if (flag) {
            i1 = pX + skill.x - this.width + 26 + 6;
        } else {
            i1 = pX + skill.x;
        }

        int j1 = 32 + this.description.size() * 9;
        if (!this.description.isEmpty()) {
            if (flag1) {
                pGuiGraphics.blitNineSliced(WIDGETS_LOCATION, i1, l + 26 - j1, 32, j1, 10, 200, 26, 0, 52);
            } else {
                pGuiGraphics.blitNineSliced(WIDGETS_LOCATION, i1, l, 32, j1, 10, 200, 26, 0, 52);
            }
        }

        pGuiGraphics.blit(WIDGETS_LOCATION, i1, l, 0, 0, 0, 26);
        pGuiGraphics.blit(WIDGETS_LOCATION, i1, l, 200 - k, 0, k, 26);
        pGuiGraphics.blit(WIDGETS_LOCATION, pX + skill.x + 3, pY + skill.y, 0, 128, 26, 26);
        if (flag) {
            pGuiGraphics.drawString(this.minecraft.font, this.title, i1 + 5, pY + skill.y + 9, -1);
        } else {
            pGuiGraphics.drawString(this.minecraft.font, this.title, pX + skill.x + 32, pY + skill.y + 9, -1);
        }

        if (flag1) {
            for(int k1 = 0; k1 < this.description.size(); ++k1) {
                pGuiGraphics.drawString(this.minecraft.font, this.description.get(k1), i1 + 5, l + 26 - j1 + 7 + k1 * 9, -5592406, false);
            }
        } else {
            for(int l1 = 0; l1 < this.description.size(); ++l1) {
                pGuiGraphics.drawString(this.minecraft.font, this.description.get(l1), i1 + 5, pY + skill.y + 9 + 17 + l1 * 9, -5592406, false);
            }
        }
    }

    private static float getMaxWidth(StringSplitter pManager, List<FormattedText> pText) {
        return (float)pText.stream().mapToDouble(pManager::stringWidth).max().orElse(0.0D);
    }

}
