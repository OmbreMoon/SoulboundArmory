package com.ombremoon.soulboundarmory.common.world.skill.weapon.dagger;

import com.ombremoon.soulboundarmory.common.init.SBASkills;
import com.ombremoon.soulboundarmory.common.world.skill.Skill;

import java.util.Collections;
import java.util.Set;
import java.util.function.Supplier;

public class ShadowCloneSkill extends Skill {
    public ShadowCloneSkill() {
        super("shadow_clone", 1);
    }

    @Override
    public Set<Supplier<Skill>> dependencies() {
        return Collections.singleton(SBASkills.THROWING);
    }

    @Override
    public int cost(int level) {
        return 2;
    }
}
