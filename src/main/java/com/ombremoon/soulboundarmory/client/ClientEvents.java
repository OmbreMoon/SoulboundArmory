package com.ombremoon.soulboundarmory.client;

import com.ombremoon.soulboundarmory.Constants;
import com.ombremoon.soulboundarmory.client.renderer.SoulboundDaggerRenderer;
import com.ombremoon.soulboundarmory.client.tooltip.ClientExperienceBar;
import com.ombremoon.soulboundarmory.client.tooltip.ExperienceBarTooltip;
import com.ombremoon.soulboundarmory.common.init.SBAEntities;
import com.ombremoon.soulboundarmory.common.item.SBAItem;
import com.ombremoon.soulboundarmory.common.item.armor.SoulboundArmorItem;
import com.ombremoon.soulboundarmory.common.world.capability.SoulboundCapabilityProvider;
import com.ombremoon.soulboundarmory.common.world.component.ArmorComponent;
import com.ombremoon.soulboundarmory.common.world.component.ItemComponent;
import com.ombremoon.soulboundarmory.util.Util;
import it.unimi.dsi.fastutil.objects.ReferenceArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.*;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.stream.IntStream;

public class ClientEvents {

    @Mod.EventBusSubscriber(modid = Constants.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModBusEvents {

        @SubscribeEvent
        public static void onRegisterClientTooltip(RegisterClientTooltipComponentFactoriesEvent event) {
            event.register(ExperienceBarTooltip.class, ClientExperienceBar::new);
        }

        @SubscribeEvent
        public static void registerGUIOverlays(RegisterGuiOverlaysEvent event) {
            event.registerAboveAll("soulbound_unlock", UnlockAnimator.HUD_UNLOCK);
        }

        @SubscribeEvent
        public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(SBAEntities.DAGGER.get(), SoulboundDaggerRenderer::new);
        }

        @SubscribeEvent
        public static void onKeyRegister(RegisterKeyMappingsEvent event) {
            event.register(KeyBinds.OPEN_MENU);
        }

        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            ForgeRegistries.ITEMS.getValues().stream().filter(SBAItem.class::isInstance).forEach(item -> {
                        ItemProperties.register(
                                item,
                                Util.id("animating"),
                                (stack, world, holder, entityID) -> {
                                    if (holder != null) {
                                        var component = ItemComponent.of(holder, stack).orElse(null);
                                        if (component != null && component.animating()) {
                                            return 1;
                                        }
                                    }
                                    return 0;
                                }
                        );

                        ItemProperties.register(
                                item,
                                Util.id("level"),
                                (stack, world, holder, entityID) -> holder != null ? ItemComponent.of(holder, stack).map(ItemComponent::level).orElse(0) : 0
                        );
                    }
            );
        }
    }

    @Mod.EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT)
    public static class ClientModEvents {

        @SubscribeEvent
        public static void onClientTick(TickEvent.ClientTickEvent event) {
            while (KeyBinds.OPEN_MENU.consumeClick()) {
                Player player = Minecraft.getInstance().player;
                if (player != null) {
                    var cap = SoulboundCapabilityProvider.get(player);
                    ItemStack stack = ItemStack.EMPTY;
                    int slot = 0;
                    if (!player.getMainHandItem().isEmpty()) {
                        stack = player.getMainHandItem();
                        slot = player.getInventory().selected;
                    } else if (!player.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) {
                        stack = player.getItemBySlot(EquipmentSlot.HEAD);
                        slot = 39;
                    } else {
                        for (ItemStack armor : player.getArmorSlots()) {
                            if (armor.is(Items.LEATHER_HELMET)) {
                                stack = armor;
                                slot = 39;
                                break;
                            } else if (armor.getItem() instanceof SoulboundArmorItem) {
                                ItemComponent<?> component = ItemComponent.of(player, armor).orElse(null);
                                if (component instanceof ArmorComponent<?> armorComponent) {
                                    stack = armor;
                                    slot = armorComponent.getSlot();
                                    break;
                                }
                            }
                        }
                    }
                    cap.tryOpenGUI(stack, slot);
                }
            }
        }

        @SubscribeEvent
        public static void onItemTooltip(ItemTooltipEvent event) {
            if (event.getEntity() != null) {
                ItemComponent.of(event.getEntity(), event.getItemStack()).ifPresent(component -> {
                    var tooltip = event.getToolTip();
                    var startIndex = 1 + IntStream.range(0, tooltip.size())
                            .filter(index -> tooltip.get(index).getContents() instanceof TranslatableContents translation && translation.getKey().equals("item.modifiers." + component.modifierSlot()))
                            .sum();

                    var prior = new ReferenceArrayList<>(tooltip).subList(0, startIndex);

                    tooltip.clear();
                    tooltip.addAll(prior);
                    tooltip.addAll(component.tooltip());
                });
            }
        }
    }
}
