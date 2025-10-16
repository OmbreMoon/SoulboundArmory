package com.ombremoon.soulboundarmory.common.world.component.statistics;

import com.ombremoon.soulboundarmory.common.world.component.ItemComponent;
import com.ombremoon.soulboundarmory.common.world.component.statistics.history.EnchantmentHistory;
import com.ombremoon.soulboundarmory.util.Serializable;
import com.ombremoon.soulboundarmory.util.Util2;
import it.unimi.dsi.fastutil.objects.Reference2IntLinkedOpenHashMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;

import java.util.Iterator;
import java.util.function.Predicate;

public class EnchantmentStorage extends Reference2IntLinkedOpenHashMap<Enchantment> implements Iterable<Enchantment>, Serializable {
    private final EnchantmentHistory history;
    protected final ItemComponent<?> component;

    public EnchantmentStorage(ItemComponent<?> component) {
        this.component = component;
        this.history = new EnchantmentHistory(component);
    }

    @Override
    public @NotNull Iterator<Enchantment> iterator() {
        return this.keySet().iterator();
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        for (var enchantment : this) {
            var level = this.get(enchantment);

            if (level != null) {
                var identifier = ForgeRegistries.ENCHANTMENTS.getKey(enchantment);

                if (identifier != null) {
                    tag.putInt(identifier.toString(), level);
                }
            }
        }

        return tag;
    }

    @Override
    public void deserializeNBT(CompoundTag tag) {
        for (var key : tag.getAllKeys()) {
            var enchantment = ForgeRegistries.ENCHANTMENTS.getValue(new ResourceLocation(key));

            if (this.containsKey(enchantment)) {
                this.put(enchantment, tag.getInt(key));
            }
        }
    }

    public void initialize(Predicate<Enchantment> predicate) {
        ForgeRegistries.ENCHANTMENTS.getValues().stream()
                .filter(enchantment -> enchantment.category.canEnchant(this.component.item())
                        && !enchantment.isCurse()
                        && !Util2.contains(enchantment, Enchantments.UNBREAKING, Enchantments.MENDING))
                .filter(predicate)
                .forEach(enchantment -> this.put(enchantment, 0));
    }

    @Override
    public Integer get(Object enchantment) {
        // Can't use getOrDefault here due to recursion.
        var level = super.get(enchantment);
        return level == null ? 0 : level;
    }

    public void add(Enchantment enchantment, int levels) {
        this.put(enchantment, this.get(enchantment) + levels);
        this.history.record(enchantment, levels);
    }

    public void reset() {
        for (var enchantment : this) {
            this.put(enchantment, 0);
        }
    }
}
