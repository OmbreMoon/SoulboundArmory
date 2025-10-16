package com.ombremoon.soulboundarmory.common.world.component.statistics.history;

import com.ombremoon.soulboundarmory.common.world.component.ItemComponent;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraftforge.registries.ForgeRegistries;

public final class EnchantmentRecord extends HistoryRecord {
    private Enchantment enchantment;
    private int points;

    public EnchantmentRecord(ItemComponent<?> component, Enchantment enchantment, int points) {
        super(component);

        this.enchantment = enchantment;
        this.points = points;
    }

    public EnchantmentRecord(ItemComponent<?> component) {
        super(component);
    }

    @Override
    public boolean revert(int level) {
        var interval = ItemComponent.LEVEL_PER_ENCHANT;
        var change = this.component.level() / interval - level / interval;
        var deduction = Math.min(this.points, change);
        this.component.addEnchantment(this.enchantment, -deduction);
        this.points -= deduction;

        return this.points + deduction >= change;
    }

    @Override
    public void pop() {
        this.component.addEnchantment(this.enchantment, -this.points);
    }

    @Override
    public void deserializeNBT(CompoundTag tag) {
        tag.putString("enchantment", ForgeRegistries.ENCHANTMENTS.getKey(this.enchantment).toString());
        tag.putInt("points", this.points);
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        this.enchantment = ForgeRegistries.ENCHANTMENTS.getValue(new ResourceLocation(tag.getString("enchantment")));
        this.points = tag.getInt("points");
        return tag;
    }
}
