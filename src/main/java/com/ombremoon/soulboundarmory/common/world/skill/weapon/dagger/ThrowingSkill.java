package com.ombremoon.soulboundarmory.common.world.skill.weapon.dagger;

import com.ombremoon.soulboundarmory.common.world.skill.Skill;

public class ThrowingSkill extends Skill {
    public ThrowingSkill() {
        super("throwing", 1);
    }

    @Override
    public int cost(int level) {
        return 2;
    }
}
