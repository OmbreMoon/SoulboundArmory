package com.ombremoon.soulboundarmory.common.world.skill;

import com.ombremoon.soulboundarmory.CommonClass;
import com.ombremoon.soulboundarmory.common.init.SBASkills;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import net.minecraft.Util;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.RegisterEvent;

import java.awt.*;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

public abstract class Skill {
    private final int maxLevel;
    protected final ResourceLocation location;
    private final Set<Skill> dependents = new ObjectOpenHashSet<>();
    private String nameID;
    private String descriptionID;
    public int x;
    public int y;

    private int tier = -1;

    public Skill(ResourceLocation location, int maxLevel) {
        this.location = new ResourceLocation(location.getNamespace(), "%s".formatted(location.getPath()));
        this.maxLevel = maxLevel;
    }

    public Skill(String path, int maxLevel) {
        this(CommonClass.customLocation(path), maxLevel);
    }

    public Skill(String path) {
        this(path, -1);
    }

    /**
     @param level the next level; 1 is the level reached after unlocking; never <= 0.
     @return the cost of unlocking or upgrading this skill; never < 0
     */
    public abstract int cost(int level);

    /**
     @return whether this skill has multiple levels
     */
    public final boolean isTiered() {
        return this.maxLevel != 1;
    }

    /**
     A skill's tier is the number of levels of dependencies that it has.

     @return this skill's tier
     */
    public final int tier() {
        return this.tier;
    }

    public ResourceLocation location() {
        return SBASkills.REGISTRY.get().getKey(this);
    }

    public int getMaxLevel() {
        return this.maxLevel;
    }

    public Set<Supplier<Skill>> dependencies() {
        return Collections.emptySet();
    }

    public boolean hasDependencies() {
        return !this.dependencies().isEmpty();
    }

    public Set<Skill> dependents() {
        return this.dependents;
    }

    public String getNameId() {
        return this.getOrCreateNameId();
    }

    public String getDescriptionId() {
        return this.getOrCreateDescriptionId();
    }

    public MutableComponent getName() {
        return Component.translatable(this.getNameId());
    }

    public MutableComponent getDescription() {
        return Component.translatable(this.getDescriptionId());
    }
    protected String getOrCreateNameId() {
        if (this.nameID == null) {
            this.nameID = Util.makeDescriptionId("skill", this.location());
        }
        return this.nameID;
    }

    protected String getOrCreateDescriptionId() {
        if (this.descriptionID == null) {
            this.descriptionID = Util.makeDescriptionId("skill.description", this.location());
        }
        return this.descriptionID;
    }

    public List<FormattedCharSequence> tooltip() {
        return null;
    }


    @Override
    public String toString() {
        return this.location.toString();
    }

    /**
     Register dependencies for this skill.
     Must be invoked <b>after</b> all skills are initialized.
     */
    public void initializeDependencies() {
        if (this.tier == -1) {
            this.tier = this.hasDependencies() ? 1 : 0;

            for (var dependency : this.dependencies()) {
                dependency.get().initializeDependencies();
                this.tier = Math.max(this.tier, dependency.get().tier() + 1);
                dependency.get().dependents.add(this);
            }
        }
    }
/*
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void initializeDependencies(RegisterEvent event) {
        event.register(SBASkills.REGISTRY.get().getRegistryKey(), helper -> SBASkills.REGISTRY.get().forEach(Skill::initializeDependencies));
    }*/
}
