package com.ombremoon.soulboundarmory.common.world.skill.tool;

import com.ombremoon.soulboundarmory.common.world.skill.Skill;

public class EnderPullSkill extends Skill {
    public EnderPullSkill() {
        super("ender_pull", 1);
    }

    @Override
    public int cost(int level) {
        return 3;
    }
}
