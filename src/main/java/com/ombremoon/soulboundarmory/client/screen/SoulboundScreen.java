package com.ombremoon.soulboundarmory.client.screen;

import com.mojang.blaze3d.platform.Lighting;
import com.ombremoon.soulboundarmory.Constants;
import com.ombremoon.soulboundarmory.common.world.capability.SoulboundCapability;
import com.ombremoon.soulboundarmory.common.world.component.ComponentType;
import com.ombremoon.soulboundarmory.common.world.component.ItemComponent;
import it.unimi.dsi.fastutil.objects.ReferenceArrayList;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

import java.awt.*;
import java.util.List;

public class SoulboundScreen extends Screen {
    protected static final ResourceLocation TABS = new ResourceLocation("textures/gui/checkbox.png");
    protected final SoulboundCapability capability;
    protected int slot;
    protected boolean isSoulbound;
    protected ItemStack stack;

    private final List<Tab> tabs = ReferenceArrayList.of();
    protected ItemComponent<?> item;
    protected ComponentType type;
    private Tab tab;

    private Minecraft minecraft;
    private Player player;
    private int leftPos;
    private int topPos;

    public SoulboundScreen(SoulboundCapability capability, int slot) {
        super(Component.literal(""));
        this.capability = capability;
        this.slot = slot;
        this.minecraft = Minecraft.getInstance();
        this.player = this.minecraft.player;
    }

    @Override
    protected void init() {
        this.stack = this.player.getInventory().getItem(this.slot);
        this.item = ItemComponent.of(this.player, this.stack).orElse(null);
        if (this.item != null)
            this.type = this.item.type().type();

        if (this.tabs.isEmpty()) {
            var tabs = ReferenceArrayList.of(new SelectionTab(this), new AttributeTab(this), new EnchantmentTab(this), new SkillTab(this));
            this.tabs.addAll(tabs);
        }

        this.tab = this.tab != null ? this.tab : this.tabs.get(0);
        this.tab.init();
        this.leftPos = this.width / 2;
        this.topPos = this.height / 2;
    }

    @Override
    public boolean mouseClicked(double pMouseX, double pMouseY, int pButton) {
        if (this.tab.mouseClicked(pMouseX, pMouseY, pButton)) {
            this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            return true;
        }

        int size = this.tabs.size();
        for (int i = 0; i < size; i ++) {
            Tab tab = this.tabs.get(i);
            int x = this.placeWidgetX(32, 16, i, size);
            int y = this.topPos - 120;
            if (isHovering(x, y, 32, 32, pMouseX, pMouseY)) {
                tab.init();
                this.tab = tab;
                this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
                return true;
            }
        }

        return false;
    }

    @Override
    public void render(GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
        super.render(pGuiGraphics, pMouseX, pMouseY, pPartialTick);
        this.tab.render(pGuiGraphics, this.leftPos, this.topPos, pMouseX, pMouseY, pPartialTick);

        if (this.isSoulbound)
            this.renderTabs(pGuiGraphics, pMouseX, pMouseY, pPartialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    public void setSoulbound(boolean isSoulbound) {
        this.isSoulbound = isSoulbound;
    }

    private void renderTabs(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        int size = this.tabs.size();
        for (int i = 0; i < size; i ++) {
            Tab tab = this.tabs.get(i);
            int x = this.placeWidgetX(32, 16, i, size);
            int y = this.topPos - 120;

            if (this.tab.icon() == tab.icon())
                guiGraphics.setColor(0.6F, 0.6F, 0.6F, 1);

            guiGraphics.blit(TABS, x, y, 32, 32, 0, 0, 20, 20, 64, 64);
            guiGraphics.setColor(1, 1, 1, 1);

            if (this.tab.icon() != tab.icon() && this.isHovering(x, y, 32, 32, mouseX, mouseY))
                guiGraphics.renderOutline(x, y, 32, 32, Color.WHITE.getRGB());

            this.renderItem(guiGraphics, new ItemStack(tab.icon()), x + 8, y + 8, 24);

            if (this.isHovering(x, y, 32, 32, mouseX, mouseY))
                guiGraphics.renderTooltip(font, tab.title(), mouseX, mouseY);
        }
    }

    public int placeWidgetX(int widgetWidth, int gap, int index, int count) {
        int stripW = count * widgetWidth + (count - 1) * gap;
        int stripX = (this.width - stripW) / 2;
        return stripX + index * (widgetWidth + gap);
    }

    public int placeWidgetY(int widgetHeight, int gap, int index, int count) {
        int stripH = count * widgetHeight + (count - 1) * gap;
        int stripY = (this.height - stripH) / 2;
        return stripY + index * (widgetHeight + gap);
    }

    public boolean isHovering(int pX, int pY, int pWidth, int pHeight, double pMouseX, double pMouseY) {
        double d0 = pMouseX - (double) pX;
        double d1 = pMouseY - (double) pY;
        return d0 >= 0 && d1 >= 0 && d0 < pWidth && d1 < pHeight;
    }

    public void refresh(int slot) {
        this.slot = slot;
        this.init();
        this.tabs.forEach(Tab::init);
    }

    protected void renderItem(GuiGraphics guiGraphics, ItemStack pStack, int pX, int pY, float scale) {
        this.renderItem(guiGraphics, this.player, this.player.level(), pStack, pX, pY, scale, 0, 0);
    }

    protected void renderItem(GuiGraphics guiGraphics, @Nullable LivingEntity pEntity, @Nullable Level pLevel, ItemStack pStack, int pX, int pY, float scale) {
        this.renderItem(guiGraphics, pEntity, pLevel, pStack, pX, pY, scale, 0, 0);
    }

    private void renderItem(GuiGraphics guiGraphics, @Nullable LivingEntity pEntity, @Nullable Level pLevel, ItemStack pStack, int pX, int pY, float scale, int pSeed, int p_281995_) {
        if (!pStack.isEmpty()) {
            BakedModel bakedmodel = this.minecraft.getItemRenderer().getModel(pStack, pLevel, pEntity, pSeed);
            guiGraphics.pose().pushPose();
            guiGraphics.pose().translate((float)(pX + 8), (float)(pY + 8), (float)(150 + (bakedmodel.isGui3d() ? p_281995_ : 0)));

            try {
                guiGraphics.pose().mulPoseMatrix((new Matrix4f()).scaling(1.0F, -1.0F, 1.0F));
                guiGraphics.pose().scale(scale, scale, scale);
                boolean flag = !bakedmodel.usesBlockLight();
                if (flag) {
                    Lighting.setupForFlatItems();
                }

                this.minecraft.getItemRenderer().render(pStack, ItemDisplayContext.GUI, false, guiGraphics.pose(), guiGraphics.bufferSource(), 15728880, OverlayTexture.NO_OVERLAY, bakedmodel);
                guiGraphics.flush();
                if (flag) {
                    Lighting.setupFor3DItems();
                }
            } catch (Throwable throwable) {
                CrashReport crashreport = CrashReport.forThrowable(throwable, "Rendering item");
                CrashReportCategory crashreportcategory = crashreport.addCategory("Item being rendered");
                crashreportcategory.setDetail("Item Type", () -> {
                    return String.valueOf((Object)pStack.getItem());
                });
                crashreportcategory.setDetail("Registry Name", () -> String.valueOf(net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(pStack.getItem())));
                crashreportcategory.setDetail("Item Damage", () -> {
                    return String.valueOf(pStack.getDamageValue());
                });
                crashreportcategory.setDetail("Item NBT", () -> {
                    return String.valueOf((Object)pStack.getTag());
                });
                crashreportcategory.setDetail("Item Foil", () -> {
                    return String.valueOf(pStack.hasFoil());
                });
                throw new ReportedException(crashreport);
            }

            guiGraphics.pose().popPose();
        }
    }
}
