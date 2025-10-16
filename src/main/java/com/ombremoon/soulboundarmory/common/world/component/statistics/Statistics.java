package com.ombremoon.soulboundarmory.common.world.component.statistics;

import com.ombremoon.soulboundarmory.common.world.component.ItemComponent;
import com.ombremoon.soulboundarmory.common.world.component.statistics.history.AttributeHistory;
import com.ombremoon.soulboundarmory.util.Serializable;
import it.unimi.dsi.fastutil.objects.Reference2ReferenceOpenHashMap;
import net.minecraft.nbt.CompoundTag;

import java.util.Iterator;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Stream;

public class Statistics extends Reference2ReferenceOpenHashMap<StatCategory, Map<StatisticType, Statistic>> implements Serializable, Iterable<Statistic> {
    public final AttributeHistory history;

    public Statistics(ItemComponent<?> component) {
        this.history = new AttributeHistory(component);
    }

    public Statistic get(StatisticType type) {
        return this.get(type.category()).get(type);
    }

    public void put(StatisticType type, Number value) {
        this.get(type).value(value);
    }

    public void add(StatisticType type, Number value) {
        var statistic = this.get(type);

        if (statistic != null) {
            statistic.add(value);
        }
    }

    public int size(StatCategory category) {
        return this.get(category).size();
    }

    public void reset() {
        for (var category : this.keySet()) {
            this.reset(category);
        }
    }

    public void reset(StatCategory category) {
        this.get(category).values().forEach(Statistic::reset);
    }

    public Statistics statistics(StatisticType... types) {
        Stream.of(types).forEach(this::obtain);

        return this;
    }

    public Statistics statistic(StatisticType type, Consumer<Statistic> initialize) {
        initialize.accept(this.obtain(type));

        return this;
    }

    public Statistics min(double min, StatisticType... types) {
        Stream.of(types).forEach(type -> this.obtain(type).min(min));

        return this;
    }

    public Statistics max(double max, StatisticType... types) {
        Stream.of(types).forEach(type -> this.obtain(type).defaultMax(max));

        return this;
    }

    public Statistics constant(double value, StatisticType... types) {
        return this.min(value, types).max(value, types);
    }

    public CompoundTag serialize(StatCategory category) {
        var tag = new CompoundTag();

        for (var statistic : this.get(category).values()) {
            tag.put(statistic.type.getSerializedName(), statistic.serializeNBT());
        }

        return tag;
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        for (var category : this.keySet()) {
            tag.put(category.getSerializedName(), this.serialize(category));
        }

        return tag;
    }

    @Override
    public void deserializeNBT(CompoundTag tag) {
        for (var key : tag.getAllKeys()) {
            this.deserialize(tag.getCompound(key), StatCategory.byName(key));
        }
    }

    @Override
    public Iterator<Statistic> iterator() {
        return this.values().stream().flatMap(category -> category.values().stream()).iterator();
    }

    private Statistic obtain(StatisticType type) {
        return this.computeIfAbsent(type.category(), category -> new Reference2ReferenceOpenHashMap<>()).computeIfAbsent(type, StatisticType::instantiate);
    }

    private void deserialize(CompoundTag tag, StatCategory category) {
        if (category != null) {
            for (var identifier : tag.getAllKeys()) {
                var statistic = this.get(StatisticType.byName(identifier));

                if (statistic != null) {
                    statistic.deserializeNBT(tag.getCompound(identifier));
                }
            }
        }
    }
}
