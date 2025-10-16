package com.ombremoon.soulboundarmory.common.world.component;

import com.ombremoon.soulboundarmory.common.world.capability.SoulboundCapability;
import com.ombremoon.soulboundarmory.common.world.component.statistics.StatisticType;
import com.ombremoon.soulboundarmory.networking.NetworkManager;
import com.ombremoon.soulboundarmory.util.Util2;
import com.ombremoon.soulboundarmory.util.math.Math2;
import it.unimi.dsi.fastutil.objects.ReferenceArrayList;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public abstract class ArmorComponent<T extends ItemComponent<T>> extends ItemComponent<T> {
    public static final int INITIAL_ARMOR_XP = 16;

    public ArmorComponent(SoulboundCapability capability) {
        super(capability);
        this.statistics.statistics(StatisticType.ARMOR, StatisticType.TOUGHNESS, StatisticType.KNOCKBACK_RESISTANCE);
    }

    public abstract int getSlot();

    @Override
    public void select(int slot) {
        Inventory inventory = this.player.getInventory();
        int newSlot = this.getFirstAvailableSlot(inventory, slot);
        var item = ItemComponent.of(this.player, inventory.getItem(slot));

        if (this.isClient()) {
            NetworkManager.selectItem(this.type().id(), slot);
        }

        if (this.isUnlocked() || this.canConsume(inventory.getItem(slot))) {
            inventory.setItem(newSlot, this.stack());
            if (slot != newSlot || item.isPresent() && item.get().canLevelUp())
                inventory.setItem(slot, ItemStack.EMPTY);

            this.capability.activate(this, newSlot);
            this.animate(true, this.itemStack);
            this.updateInventory(newSlot);
            this.synchronize();
        }
    }

    public int getFirstAvailableSlot(Inventory inventory, int slot) {
        ItemStack stack = inventory.getItem(this.getSlot());
        if (stack.isEmpty()) {
            return this.getSlot();
        } else if (slot > 35 && slot <= 39 && inventory.getFreeSlot() != -1) {
            return inventory.getFreeSlot();
        } else {
            return slot;
        }
    }

    @Override
    public double increase(StatisticType type) {
        return type == StatisticType.TOUGHNESS ? 0.15 : (type == StatisticType.KNOCKBACK_RESISTANCE ? 0.05 : 0.0);
    }

    @Override
    public int levelXP(int level) {
        return this.canLevelUp() ? INITIAL_ARMOR_XP + 3 * Math2.iround(Math.pow(level, 1.25)) : -1;
    }

    @Override
    public void tookDamage(float damage) {
        if (!this.isClient()) {
            this.add(StatisticType.XP, damage);
        }

    }

    @Override
    public List<StatisticType> screenAttributes() {
        return ReferenceArrayList.of(StatisticType.ARMOR, StatisticType.TOUGHNESS, StatisticType.KNOCKBACK_RESISTANCE);
    }

    @Override
    public List<MutableComponent> tooltip() {
        List<StatisticType> tooltip = Util2.list(StatisticType.ARMOR);
        if (this.doubleValue(StatisticType.TOUGHNESS) > 0.0) {
            tooltip.add(StatisticType.TOUGHNESS);
        }

        if (this.doubleValue(StatisticType.KNOCKBACK_RESISTANCE) > 0.0) {
            tooltip.add(StatisticType.KNOCKBACK_RESISTANCE);
        }

        return tooltip.stream().map(this::formatTooltip).toList();
    }
}
