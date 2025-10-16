package com.ombremoon.soulboundarmory.common.world.skill.weapon.sword;

import com.ombremoon.soulboundarmory.common.world.skill.Skill;

public class FloccinaucinihilipilificationSkill extends Skill {
    public FloccinaucinihilipilificationSkill() {
        super("floccinaucinihilipilification", 1);
    }

    @Override
    public int cost(int level) {
        return 10;
    }
}
