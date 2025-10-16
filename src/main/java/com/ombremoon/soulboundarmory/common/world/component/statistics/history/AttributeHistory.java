package com.ombremoon.soulboundarmory.common.world.component.statistics.history;

import com.ombremoon.soulboundarmory.common.world.component.ItemComponent;
import com.ombremoon.soulboundarmory.common.world.component.statistics.StatisticType;

public class AttributeHistory extends History<AttributeRecord> {
    public AttributeHistory(ItemComponent<?> component) {
        super(component);
    }

    public void record(StatisticType attribute, int points) {
        this.record(new AttributeRecord(this.component, attribute, points));
    }

    @Override
    protected AttributeRecord skeleton() {
        return new AttributeRecord(this.component);
    }
}
