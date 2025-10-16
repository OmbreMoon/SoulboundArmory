package com.ombremoon.soulboundarmory.common.world.skill.tool;

import com.ombremoon.soulboundarmory.common.world.skill.Skill;

public class AmbidexteritySkill extends Skill {
    public AmbidexteritySkill() {
        super("ambidexterity", 1);
    }

    @Override
    public int cost(int level) {
        return 5;
    }
}
