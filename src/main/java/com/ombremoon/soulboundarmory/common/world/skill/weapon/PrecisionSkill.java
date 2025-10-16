package com.ombremoon.soulboundarmory.common.world.skill.weapon;

import com.ombremoon.soulboundarmory.common.world.skill.Skill;

public class PrecisionSkill extends Skill {
    public PrecisionSkill() {
        super("precision", 1);
    }

    @Override
    public int cost(int level) {
        return 1;
    }
}
