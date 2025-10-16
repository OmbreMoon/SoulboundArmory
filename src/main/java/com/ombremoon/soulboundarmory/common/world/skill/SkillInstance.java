package com.ombremoon.soulboundarmory.common.world.skill;

import com.ombremoon.soulboundarmory.common.world.component.statistics.SkillMap;
import com.ombremoon.soulboundarmory.util.Serializable;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import net.minecraft.nbt.CompoundTag;

import java.util.Set;

public final class SkillInstance implements Comparable<SkillInstance>, Serializable {
    public final Set<SkillInstance> dependencies = new ReferenceOpenHashSet<>();
    public final Skill skill;

    private int level;

    public SkillInstance(Skill skill) {
        this.skill = skill;
    }

    public void initializeDependencies(SkillMap storage) {
        this.dependencies.addAll(this.skill.dependencies().stream().map(storage::get).toList());
    }

    public boolean hasDependencies() {
        return this.skill.hasDependencies();
    }

    public int tier() {
        return this.skill.tier();
    }

    public int level() {
        return this.level;
    }

    public boolean dependenciesFulfilled() {
        return this.dependencies.stream().allMatch(SkillInstance::learned);
    }

    public boolean canUpgrade() {
        return this.dependenciesFulfilled() && (this.skill.getMaxLevel() < 1 || this.level < this.skill.getMaxLevel());
    }

    public boolean canUpgrade(int points) {
        return this.canUpgrade() && points >= this.cost();
    }

    public void upgrade() {
        this.level++;
    }

    public void downgrade() {
        this.level--;
    }

    public int cost() {
        return this.skill.cost(this.level + 1);
    }

    public int spentPoints() {
        var points = 0;

        for (var level = this.level; level > 0; level--) {
            points += this.skill.cost(level);
        }

        return points;
    }

    public boolean learned() {
        return this.level > 0;
    }

    @Override
    public int compareTo(SkillInstance other) {
        var tierDifference = this.skill.tier() - other.skill.tier();
        return tierDifference == 0 ? this.level() - other.level() : tierDifference;
    }

/*    public Text name() {
        return this.skill.name();
    }

    public List<? extends StringVisitable> tooltip() {
        return this.skill.tooltip();
    }

    public void render(Widget<?> tab, MatrixStack matrixes) {
        this.skill.render(tab, this.level);
    }*/

    public void reset() {
        this.level = 0;
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("level", this.level);
        return tag;
    }

    @Override
    public void deserializeNBT(CompoundTag tag) {
        this.level = tag.getInt("level");
    }
}
