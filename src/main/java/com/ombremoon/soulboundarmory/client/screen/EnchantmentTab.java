package com.ombremoon.soulboundarmory.client.screen;

import com.ombremoon.soulboundarmory.Constants;
import com.ombremoon.soulboundarmory.networking.NetworkManager;
import com.ombremoon.soulboundarmory.util.ScreenUtil;
import it.unimi.dsi.fastutil.objects.ReferenceArrayList;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraftforge.registries.ForgeRegistries;

import java.awt.*;
import java.util.List;

public class EnchantmentTab extends Tab {
    private final List<Enchantment> enchantments = ReferenceArrayList.of();

    public EnchantmentTab(SoulboundScreen screen) {
        super(screen);
    }

    @Override
    public void init() {
        this.enchantments.clear();
        var item = this.screen.item;
        var enchantments = item.enchantments;
        this.enchantments.addAll(enchantments.keySet().stream().toList());
    }

    @Override
    public void render(GuiGraphics pGuiGraphics, int pX, int pY, int pMouseX, int pMouseY, float pPartialTick) {
        int size = this.enchantments.size();
        Font font = screen.getMinecraft().font;
        for (int i = 0; i < size; i++) {
            Enchantment enchantment = this.enchantments.get(i);
            int level = screen.item.enchantment(enchantment);
            int y = screen.placeWidgetY(font.lineHeight, 15, i, size);
            pGuiGraphics.drawString(font, this.getFullname(enchantment, level), pX - 96, y, Color.GRAY.getRGB());

            boolean plusFlag = screen.item.enchantmentPoints() > 0;
            boolean minusFlag = screen.item.enchantment(enchantment) > 0;

            ScreenUtil.createPlusMinusButtons(screen, pGuiGraphics, pX, y, pMouseX, pMouseY, plusFlag, minusFlag);
        }

        int points =  screen.item.enchantmentPoints();
        if (points > 0)
            pGuiGraphics.drawString(font, points > 1 ? Component.translatable("gui.soulboundarmory.unspent_points", points) : Component.translatable("gui.soulboundarmory.unspent_point"), pX - 32, screen.height - 35, Color.WHITE.getRGB());
    }

    public Component getFullname(Enchantment enchantment, int pLevel) {
        MutableComponent mutablecomponent = Component.translatable(enchantment.getDescriptionId());
        if (enchantment.isCurse()) {
            mutablecomponent.withStyle(ChatFormatting.RED);
        } else {
            mutablecomponent.withStyle(ChatFormatting.GRAY);
        }

        if (pLevel != 1 || enchantment.getMaxLevel() != 1) {
            if (pLevel >= 1) {
                mutablecomponent.append(CommonComponents.SPACE).append(Component.translatable("enchantment.level." + pLevel));
            } else {
                mutablecomponent.append(CommonComponents.SPACE).append(Component.literal("N"));
            }
        }

        return mutablecomponent;
    }

    @Override
    public Item icon() {
        return Items.ENCHANTING_TABLE;
    }

    @Override
    public Component title() {
        return Component.translatable("gui.soulboundarmory.enchantments");
    }

    @Override
    public boolean mouseClicked(double pMouseX, double pMouseY, int pButton) {
        int size = this.enchantments.size();
        Font font = screen.getMinecraft().font;
        for (int i = 0; i < size; i++) {
            var enchantment = this.enchantments.get(i);
            ResourceLocation location = ForgeRegistries.ENCHANTMENTS.getKey(enchantment);
            int x1 = screen.width / 2 + 64;
            int x2 = screen.width / 2 + 84;
            int y = screen.placeWidgetY(font.lineHeight, 15, i, size);
            if (screen.isHovering(x1, y - 7, 20, 20, pMouseX, pMouseY) && screen.item.enchantmentPoints() > 0) {
                NetworkManager.enchant(screen.item.type().id(), location, true);
                return true;
            } else if (screen.isHovering(x2, y - 7, 20, 20, pMouseX, pMouseY) && screen.item.enchantment(enchantment) > 0) {
                NetworkManager.enchant(screen.item.type().id(), location, false);
                return true;
            }
        }
        return false;
    }
}
