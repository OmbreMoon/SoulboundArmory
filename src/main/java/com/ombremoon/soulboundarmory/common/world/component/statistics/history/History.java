package com.ombremoon.soulboundarmory.common.world.component.statistics.history;

import com.ombremoon.soulboundarmory.common.world.component.ItemComponent;
import com.ombremoon.soulboundarmory.util.Serializable;
import com.ombremoon.soulboundarmory.util.Util2;
import it.unimi.dsi.fastutil.objects.ReferenceArrayList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

public abstract class History<T extends HistoryRecord> implements Serializable {
    private final ReferenceArrayList<T> records = new ReferenceArrayList<>();

    protected final ItemComponent<?> component;

    public History(ItemComponent<?> component) {
        this.component = component;
    }

    public void revert(int level) {
        for (var history = this.records.iterator(); history.hasNext(); ) {
            var record = history.next();

            if (record.revert(level)) {
                break;
            }

            history.remove();
        }
    }

    public void pop() {
        if (!this.records.isEmpty()) {
            this.records.pop().pop();
        }
    }

    @Override
    public void deserializeNBT(CompoundTag tag) {
        tag.getList("records", Tag.TAG_COMPOUND).forEach(element -> {
            var record = this.skeleton();
            record.deserializeNBT((CompoundTag) element);
            this.records.add(record);
        });
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        tag.put("records", this.records.stream().map(HistoryRecord::serializeNBT).collect(ListTag::new, ListTag::add, Util2::nul)); // Throws if combiner is null.
        return tag;
    }

    protected abstract T skeleton();

    protected final void record(T record) {
        this.records.add(record);
    }
}
