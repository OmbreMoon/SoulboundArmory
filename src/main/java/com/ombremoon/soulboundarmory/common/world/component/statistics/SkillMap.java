package com.ombremoon.soulboundarmory.common.world.component.statistics;

import com.ombremoon.soulboundarmory.common.init.SBASkills;
import com.ombremoon.soulboundarmory.common.world.component.ItemComponent;
import com.ombremoon.soulboundarmory.common.world.component.statistics.history.SkillHistory;
import com.ombremoon.soulboundarmory.common.world.skill.Skill;
import com.ombremoon.soulboundarmory.common.world.skill.SkillInstance;
import com.ombremoon.soulboundarmory.util.Serializable;
import it.unimi.dsi.fastutil.objects.Reference2ObjectLinkedOpenHashMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;

public class SkillMap extends Reference2ObjectLinkedOpenHashMap<Skill, SkillInstance> implements Serializable {
    public SkillHistory history;

    public SkillMap(ItemComponent<?> component) {
        this.history = new SkillHistory(component);
    }

    public void add(Skill... skills) {
        for (var skill : skills) {
            this.put(skill, new SkillInstance(skill));
        }

        this.values().forEach(container -> container.initializeDependencies(this));
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        for (var skill : this.values()) {
            if (skill != null) {
                tag.put(skill.skill.toString(), skill.serializeNBT());
            }
        }

        return tag;
    }

    @Override
    public void deserializeNBT(CompoundTag tag) {
        for (var identifier : tag.getAllKeys()) {
            var skill = this.get(SBASkills.REGISTRY.get().getValue(new ResourceLocation(identifier)));

            if (skill != null) {
                skill.deserializeNBT(tag.getCompound(identifier));
            }
        }
    }
}
