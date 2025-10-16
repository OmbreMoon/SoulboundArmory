package com.ombremoon.soulboundarmory.common.world.skill.weapon.greatsword;

import com.ombremoon.soulboundarmory.common.world.skill.Skill;

public class LeapingSkill extends Skill {
    public LeapingSkill() {
        super("leaping", 1);
    }

    @Override
    public int cost(int level) {
        return 3;
    }
}
