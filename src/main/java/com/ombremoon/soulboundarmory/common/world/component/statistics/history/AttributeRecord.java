package com.ombremoon.soulboundarmory.common.world.component.statistics.history;

import com.ombremoon.soulboundarmory.common.world.component.ItemComponent;
import com.ombremoon.soulboundarmory.common.world.component.statistics.StatisticType;
import net.minecraft.nbt.CompoundTag;

public class AttributeRecord extends HistoryRecord {
    private StatisticType type;
    private int points;

    public AttributeRecord(ItemComponent<?> component, StatisticType type, int points) {
        super(component);

        this.type = type;
        this.points = points;
    }

    public AttributeRecord(ItemComponent<?> component) {
        super(component);
    }

    @Override
    public boolean revert(int level) {
        var change = this.component.level() - level;
        var deduction = Math.min(this.points, change);
        this.component.add(this.type, -deduction);
        this.points -= deduction;

        return this.points + deduction >= change;
    }

    @Override
    public void pop() {
        this.component.add(this.type, -this.points);
    }

    @Override
    public void deserializeNBT(CompoundTag tag) {
        this.type = StatisticType.byName(tag.getString("attribute"));
        this.points = tag.getInt("points");
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putString(this.type.getSerializedName(), "attribute");
        tag.putInt("points", this.points);
        return tag;
    }
}
