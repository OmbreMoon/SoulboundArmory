package com.ombremoon.soulboundarmory.common.world.component.statistics.history;

import com.ombremoon.soulboundarmory.common.init.SBASkills;
import com.ombremoon.soulboundarmory.common.world.component.ItemComponent;
import com.ombremoon.soulboundarmory.common.world.component.statistics.StatisticType;
import com.ombremoon.soulboundarmory.common.world.skill.Skill;
import com.ombremoon.soulboundarmory.common.world.skill.SkillInstance;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;

public class SkillRecord extends HistoryRecord {
    public static final int LEVELS_PER_SKILL = 5;
    private Skill skill;
    private int points;

    public SkillRecord(ItemComponent<?> component, Skill skill, int points) {
        super(component);

        this.skill = skill;
        this.points = points;
    }

    public SkillRecord(ItemComponent<?> component) {
        super(component);
    }

    @Override
    public boolean revert(int level) {
        var interval = LEVELS_PER_SKILL;
        var change = this.component.level() / interval - level / interval;
        var deduction = Math.min(this.points, change);

        if (deduction > 0) {
            this.component.add(StatisticType.SKILL_POINTS, -deduction);
            this.skill().downgrade();
            this.points -= deduction;

            return this.points + deduction >= change;
        }

        return true;
    }

    @Override
    public void pop() {
        this.component.skill(this.skill).downgrade();
        this.component.add(StatisticType.SKILL_POINTS, -this.points);
    }

    @Override
    public void deserializeNBT(CompoundTag tag) {
        this.skill = SBASkills.REGISTRY.get().getValue(new ResourceLocation(tag.getString("skill")));
        this.points = tag.getInt("points");
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putString("skill", this.skill.toString());
        tag.putInt("points", this.points);
        return tag;
    }

    private SkillInstance skill() {
        return this.component.skill(this.skill);
    }
}
