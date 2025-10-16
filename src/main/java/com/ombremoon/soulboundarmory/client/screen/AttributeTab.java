package com.ombremoon.soulboundarmory.client.screen;

import com.ombremoon.soulboundarmory.CommonClass;
import com.ombremoon.soulboundarmory.common.world.component.statistics.Statistic;
import com.ombremoon.soulboundarmory.networking.NetworkManager;
import com.ombremoon.soulboundarmory.util.ScreenUtil;
import it.unimi.dsi.fastutil.objects.ReferenceArrayList;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.awt.*;
import java.util.List;

public class AttributeTab extends Tab {
    protected static final ResourceLocation BUTTONS = CommonClass.customLocation("textures/gui/buttons.png");
    private final List<Statistic> attributes = ReferenceArrayList.of();

    public AttributeTab(SoulboundScreen screen) {
        super(screen);
    }

    @Override
    public void init() {
        this.attributes.clear();
        var component = this.screen.item;
        var attributeTypes = component.screenAttributes();
        this.attributes.addAll(attributeTypes.stream().map(component::statistic).toList());
    }

    @Override
    public void render(GuiGraphics pGuiGraphics, int pX, int pY, int pMouseX, int pMouseY, float pPartialTick) {
        int size = this.attributes.size();
        Font font = screen.getMinecraft().font;
        for (int i = 0; i < size; i++) {
            Statistic statistic = this.attributes.get(i);
            int y = screen.placeWidgetY(font.lineHeight, 24, i, size);
            pGuiGraphics.drawString(font, statistic.type.tooltipWithoutArgs().append(screen.item.formatWithoutName(statistic.type)), pX - 96, y, Color.WHITE.getRGB());

            ScreenUtil.createPlusMinusButtons(screen, pGuiGraphics, pX, y, pMouseX, pMouseY, screen.item.attributePoints() > 0 && statistic.belowMax(), statistic.aboveMin());
        }

        int points =  screen.item.attributePoints();
        if (points > 0)
            pGuiGraphics.drawString(font, points > 1 ? Component.translatable("gui.soulboundarmory.unspent_points", points) : Component.translatable("gui.soulboundarmory.unspent_point"), pX - 32, screen.height / 2 - 75, Color.WHITE.getRGB());
    }

    @Override
    public Item icon() {
        return Items.ANVIL;
    }

    @Override
    public Component title() {
        return Component.translatable("gui.soulboundarmory.attributes");
    }

    @Override
    public boolean mouseClicked(double pMouseX, double pMouseY, int pButton) {
        int size = this.attributes.size();
        Font font = screen.getMinecraft().font;
        for (int i = 0; i < size; i++) {
            var stat = this.attributes.get(i);
            int x1 = screen.width / 2 + 64;
            int x2 = screen.width / 2 + 84;
            int y = screen.placeWidgetY(font.lineHeight, 24, i, size);
            if (screen.isHovering(x1, y - 7, 20, 20, pMouseX, pMouseY) && screen.item.attributePoints() > 0 && stat.belowMax()) {
                NetworkManager.addAttribute(screen.item.type().id(), stat.type, 1);
                return true;
            } else if (screen.isHovering(x2, y - 7, 20, 20, pMouseX, pMouseY) && stat.aboveMin()) {
                NetworkManager.addAttribute(screen.item.type().id(), stat.type, -1);
                return true;
            }
        }

        return false;
    }
}
