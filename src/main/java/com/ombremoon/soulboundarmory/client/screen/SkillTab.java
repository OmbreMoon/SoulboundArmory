package com.ombremoon.soulboundarmory.client.screen;

import com.ombremoon.soulboundarmory.common.world.skill.Skill;
import com.ombremoon.soulboundarmory.common.world.skill.SkillInstance;
import it.unimi.dsi.fastutil.objects.ReferenceArrayList;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.awt.*;
import java.util.List;

public class SkillTab extends Tab {
    private static final ResourceLocation WIDGET = new ResourceLocation("textures/gui/advancements/widgets.png");
    private final List<Skill> baseSkills = ReferenceArrayList.of();
    private static final int GAP_X = 10;
    private static final int GAP_Y = 20;

    public SkillTab(SoulboundScreen screen) {
        super(screen);
    }

    @Override
    public void init() {
        this.baseSkills.clear();
        var item = this.screen.item;
        var skills = item.skills();
        this.baseSkills.addAll(skills.stream().map(skillInstance -> skillInstance.skill).filter(skill -> !skill.hasDependencies()).toList());
    }

    @Override
    public void render(GuiGraphics pGuiGraphics, int pX, int pY, int pMouseX, int pMouseY, float pPartialTick) {
        this.renderSkillTree(pGuiGraphics, pMouseX, pMouseY);

        int points =  screen.item.skillPoints();
        if (points > 0)
            pGuiGraphics.drawString(screen.getMinecraft().font, points > 1 ? Component.translatable("gui.soulboundarmory.unspent_points", points) : Component.translatable("gui.soulboundarmory.unspent_point"), pX - 32, screen.height / 2 - 75, Color.WHITE.getRGB());
    }

    private void renderSkillTree(GuiGraphics guiGraphics, double mouseX, double mouseY) {
        int size = this.baseSkills.size();
        double[] widths = new double[size];
        double sumW = 0;
        for (int i = 0; i < size; i++) {
            widths[i] = tierWidth(this.baseSkills.get(i));
            sumW += widths[i];
        }
        sumW += GAP_X * (size - 1);

        double startX = (screen.width - sumW) / 2.0;

        int maxDepth = 0;
        for (Skill skill : this.baseSkills) {
            maxDepth = Math.max(maxDepth, maxDepth(skill));
        }

        double totalH = (maxDepth + 1) * 32 + maxDepth * GAP_Y;
        double startY = (screen.height - totalH) / 2.0;

        double cursor = startX;
        for (int i = 0; i < size; i++) {
            Skill skill = this.baseSkills.get(i);
            renderTree(guiGraphics, skill, cursor, startY, widths[i], mouseX, mouseY);
            cursor += widths[i] + GAP_X;
        }
    }

    private void renderTree(GuiGraphics pGuiGraphics, Skill skill, double pX, double pY, double spanW, double mouseX, double mouseY) {
//        SkillWidget widget = new SkillWidget(skill, screen.getMinecraft());
        skill.x = (int) Math.round(pX + (spanW - 32) / 2.0);
        skill.y = (int) Math.round(pY);

        int hasSkill = screen.item.hasSkill(skill) ? 129 : 155;
        pGuiGraphics.blit(WIDGET, skill.x, skill.y, 32, 32, 1, hasSkill, 24, 24, 256, 256);
        if (screen.isHovering(skill.x, skill.y, 32, 32, mouseX, mouseY)) {
//            widget.drawHover(pGuiGraphics, skill, skill.x, skill.y, 32);
            pGuiGraphics.renderTooltip(screen.getMinecraft().font, skill.getName(), (int) mouseX, (int) mouseY);
        }

        if (skill.dependents().isEmpty()) return;

        double cursor = pX;
        for (Skill s : skill.dependents()) {
            double cw = tierWidth(s);
            renderTree(pGuiGraphics, s, cursor, pY + 32 + GAP_Y, cw, mouseX, mouseY);
            cursor += cw + GAP_X;
        }
    }

    private double tierWidth(Skill skill) {
        if (skill.dependents().isEmpty())
            return 32;

        double width = 0;
        for (Skill s : skill.dependents()) {
            width += tierWidth(s);
        }

        width += 10 * (skill.dependents().size());
        return Math.max(32, width);
    }

    private int maxDepth(Skill skill) {
        if (skill.dependents().isEmpty())
            return 0;

        int depth = 0;
        for (Skill s : skill.dependents()) {
            depth = Math.max(depth, maxDepth(s));
        }

        return 1 + depth;
    }

    @Override
    public Item icon() {
        return Items.PAPER;
    }

    @Override
    public Component title() {
        return Component.translatable("gui.soulboundarmory.skills");
    }

    @Override
    public boolean mouseClicked(double pMouseX, double pMouseY, int pButton) {
        for (SkillInstance instance : screen.item.skills()) {
            Skill skill = instance.skill;
            if (screen.isHovering(skill.x, skill.y, 32, 32, pMouseX, pMouseY)) {
                screen.item.upgrade(instance);
                return true;
            }
        }

        return false;
    }
}
