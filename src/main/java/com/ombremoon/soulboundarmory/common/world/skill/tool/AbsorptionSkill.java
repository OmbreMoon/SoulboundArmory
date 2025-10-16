package com.ombremoon.soulboundarmory.common.world.skill.tool;

import com.ombremoon.soulboundarmory.common.world.skill.Skill;

public class AbsorptionSkill extends Skill {
    public AbsorptionSkill() {
        super("absorption", 1);
    }

    @Override
    public int cost(int level) {
        return 1;
    }
}
