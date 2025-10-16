package com.ombremoon.soulboundarmory.common.world.component.statistics.history;

import com.ombremoon.soulboundarmory.common.world.component.ItemComponent;
import com.ombremoon.soulboundarmory.util.Serializable;

public abstract class HistoryRecord implements Serializable {
    protected final ItemComponent<?> component;
    protected int level;

    public HistoryRecord(ItemComponent<?> component) {
        this.component = component;
    }

    /**
     Restore the component's state to the minimum extent necessary in order to revert to a target level.

     @param level the target level
     @return whether the component has been fully restored to the required state
     */
    public abstract boolean revert(int level);

    /**
     Undo this record.
     */
    public abstract void pop();
}
