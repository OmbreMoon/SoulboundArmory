package com.ombremoon.soulboundarmory.client.screen;

import com.ombremoon.soulboundarmory.common.init.SBAItems;
import com.ombremoon.soulboundarmory.common.world.component.ArmorComponent;
import com.ombremoon.soulboundarmory.common.world.component.ItemComponent;
import it.unimi.dsi.fastutil.objects.ReferenceArrayList;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.awt.*;
import java.util.List;

public class SelectionTab extends Tab {
    protected static final ResourceLocation WIDGETS = new ResourceLocation("textures/gui/advancements/widgets.png");
    private final List<ItemComponent<?>> components = new ReferenceArrayList<>();

    public SelectionTab(SoulboundScreen screen) {
        super(screen);
    }

    @Override
    public void init() {
        this.components.clear();
        this.components.addAll(screen.capability.components().stream()
            .filter(item -> item.type().type() == screen.type && item.isUnlocked() || item.canConsume(screen.stack) && !screen.isSoulbound)
            .toList());
    }

    @Override
    public void render(GuiGraphics pGuiGraphics, int pX, int pY, int pMouseX, int pMouseY, float pPartialTick) {
        int size = this.components.size();
        for (int i = 0; i < size; i++) {
            var item = this.components.get(i);
            int x = screen.placeWidgetX(64, 4, i, size);
            int y = screen.height / 2 - 32;

            if (item.active && !item.isItemEquipped() || item.isItemEquipped())
                pGuiGraphics.setColor(0.6F, 0.6F, 0, 1);

            int yOffset = screen.isSoulbound || item.isUnlocked() ? 128 : 154;
            pGuiGraphics.blit(WIDGETS, x, y, 64, 64, 26, yOffset, 26, 26, 256, 256);
            pGuiGraphics.setColor(1, 1, 1, 1);
            ItemStack itemStack = new ItemStack(item.item());
            screen.renderItem(pGuiGraphics, itemStack, x + 23, y + 23, 32.0F);
            if (screen.isHovering(x, y, 64, 64, pMouseX, pMouseY)) {
                if (!item.active && !item.isItemEquipped())
                    pGuiGraphics.renderOutline(x, y, 64, 64, Color.WHITE.getRGB());

                pGuiGraphics.renderTooltip(screen.getMinecraft().font, Screen.getTooltipFromItem(screen.getMinecraft(), itemStack), itemStack.getTooltipImage(), pMouseX, pMouseY);
            }
        }

        pGuiGraphics.drawString(screen.getMinecraft().font, Component.literal("CHOOSE YOUR DESIRED FORM"), pX - 64, 55, Color.WHITE.getRGB());
    }

    @Override
    public Item icon() {
        return SBAItems.SOULBOUND_GREATSWORD.get();
    }

    @Override
    public Component title() {
        return Component.translatable("gui.soulboundarmory.selection");
    }

    @Override
    public boolean mouseClicked(double pMouseX, double pMouseY, int pButton) {
        int size = this.components.size();
        for (int i = 0; i < size; i++) {
            var item = this.components.get(i);
            int x = screen.placeWidgetX(64, 4, i, size);
            int y = screen.height / 2 - 32;
            if (screen.isHovering(x, y, 64, 64, pMouseX, pMouseY) && (!item.active && !item.isItemEquipped())) {
                item.select(screen.slot);

                if (!screen.isSoulbound)
                    screen.setSoulbound(true);

                return true;
            }
        }
        return false;
    }
}
