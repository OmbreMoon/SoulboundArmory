package com.ombremoon.soulboundarmory.common.world.skill.weapon.dagger;

import com.ombremoon.soulboundarmory.common.init.SBASkills;
import com.ombremoon.soulboundarmory.common.world.skill.Skill;

import java.util.Collections;
import java.util.Set;
import java.util.function.Supplier;

public class SneakReturnSkill extends Skill {
    public SneakReturnSkill() {
        super("sneak_return", 1);
    }

    @Override
    public Set<Supplier<Skill>> dependencies() {
        return Collections.singleton(SBASkills.RETURN);
    }

    @Override
    public int cost(int level) {
        return 1;
    }
}
