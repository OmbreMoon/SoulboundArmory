package com.ombremoon.soulboundarmory.common.world.component.statistics.history;

import com.ombremoon.soulboundarmory.common.world.component.ItemComponent;
import net.minecraft.world.item.enchantment.Enchantment;

public final class EnchantmentHistory extends History<EnchantmentRecord> {
    public EnchantmentHistory(ItemComponent<?> component) {
        super(component);
    }

    public void record(Enchantment enchantment, int points) {
        this.record(new EnchantmentRecord(this.component, enchantment, points));
    }

    @Override
    protected EnchantmentRecord skeleton() {
        return new EnchantmentRecord(this.component);
    }
}
