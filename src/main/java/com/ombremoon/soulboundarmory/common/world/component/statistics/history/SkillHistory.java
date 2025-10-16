package com.ombremoon.soulboundarmory.common.world.component.statistics.history;

import com.ombremoon.soulboundarmory.common.world.component.ItemComponent;
import com.ombremoon.soulboundarmory.common.world.skill.Skill;

public class SkillHistory extends History<SkillRecord> {
    public SkillHistory(ItemComponent<?> component) {
        super(component);
    }

    public void record(Skill skill, int points) {
        this.record(new SkillRecord(this.component, skill, points));
    }

    @Override
    protected SkillRecord skeleton() {
        return new SkillRecord(this.component);
    }
}
