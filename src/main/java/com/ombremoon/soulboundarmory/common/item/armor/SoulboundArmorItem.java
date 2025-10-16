package com.ombremoon.soulboundarmory.common.item.armor;

import com.ombremoon.soulboundarmory.client.tooltip.ExperienceBarTooltip;
import com.ombremoon.soulboundarmory.common.item.SBAItem;
import com.ombremoon.soulboundarmory.common.world.component.ItemComponent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class SoulboundArmorItem extends ArmorItem implements SBAItem {
    public SoulboundArmorItem(Type pType) {
        super(SoulboundArmorMaterial.SOULBOUND, pType, new Properties());
    }

    @Override
    public @Nullable String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
        return "soulboundarmory:textures/armor/%s_layer_%s.png".formatted(ItemComponent.of((LivingEntity) entity, stack).map((component) -> {
            return component.level() >= 100 ? 100 : (component.level() >= 50 ? 50 : 0);
        }).orElse(0), slot == EquipmentSlot.LEGS ? 2 : 1);
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack pStack) {
        return Optional.of(ExperienceBarTooltip.createTooltip(pStack));
    }
}
