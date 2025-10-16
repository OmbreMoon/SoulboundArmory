package com.ombremoon.soulboundarmory.common.world.skill.tool;

import com.ombremoon.soulboundarmory.common.world.skill.Skill;

public class CircumspectionSkill extends Skill {
    public CircumspectionSkill() {
        super("circumspection", 1);
    }

    @Override
    public int cost(int level) {
        return 1;
    }
}
