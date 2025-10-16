package com.ombremoon.soulboundarmory.common.world.skill.weapon.greatsword;

import com.ombremoon.soulboundarmory.common.init.SBASkills;
import com.ombremoon.soulboundarmory.common.world.skill.Skill;

import java.util.Collections;
import java.util.Set;
import java.util.function.Supplier;

public class FreezingSkill extends Skill {
    public FreezingSkill() {
        super("freezing", 1);
    }

    @Override
    public Set<Supplier<Skill>> dependencies() {
        return Collections.singleton(SBASkills.LEAPING);
    }

    @Override
    public int cost(int level) {
        return 0;
    }
}
