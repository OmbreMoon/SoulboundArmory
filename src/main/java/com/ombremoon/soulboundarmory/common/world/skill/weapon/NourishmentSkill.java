package com.ombremoon.soulboundarmory.common.world.skill.weapon;

import com.ombremoon.soulboundarmory.common.world.skill.Skill;

public class NourishmentSkill extends Skill {
    public NourishmentSkill() {
        super("nourishment", 3);
    }

    @Override
    public int cost(int level) {
        return level == 1 ? 3 : level;
    }
}
