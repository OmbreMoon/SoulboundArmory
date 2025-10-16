package com.ombremoon.soulboundarmory.common.world.component;

import com.ombremoon.soulboundarmory.common.init.SBAItems;
import com.ombremoon.soulboundarmory.common.init.SBASkills;
import com.ombremoon.soulboundarmory.common.world.capability.SoulboundCapability;
import com.ombremoon.soulboundarmory.common.world.component.statistics.Statistic;
import com.ombremoon.soulboundarmory.common.world.component.statistics.StatisticType;
import it.unimi.dsi.fastutil.objects.ReferenceArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.TierSortingRegistry;

import java.util.List;
import java.util.Objects;

public abstract class ToolComponent<T extends ItemComponent<T>> extends ItemComponent<T> {
    public static final int INITIAL_TOOL_XP = 16;
    protected Tier tier = Tiers.WOOD;
    protected Tier nextTier;

    public ToolComponent(SoulboundCapability capability) {
        super(capability);
        this.statistics.statistics(StatisticType.EFFICIENCY)
                .min(2.0, StatisticType.REACH)
                .max(0.0, StatisticType.UPGRADE_PROGRESS);
        this.skills.add(SBASkills.ABSORPTION.get(), SBASkills.CIRCUMSPECTION.get(), SBASkills.ENDER_PULL.get());
    }

    public MutableComponent tierName() {
        return Component.translatable("tool_material.soulboundarmory." + this.tier.toString().toLowerCase());
    }

    public MutableComponent nextTierName() {
        return Component.translatable("tool_material.soulboundarmory." + this.nextTier.toString().toLowerCase());
    }

    public void absorb() {
        var stack = this.player().getOffhandItem();

        if (stack.getItem() instanceof TieredItem tool && this.canAbsorb(stack)) {
            var tiers = TierSortingRegistry.getSortedTiers();

            if (tiers.indexOf(this.nextTier == null ? this.tier : this.nextTier) >= tiers.indexOf(tool.getTier())) {
                this.player().displayClientMessage(Component.translatable("message.soulboundarmory.cannot_absorb_weaker"), true);
            } else {
                if (stack.isDamaged()) {
                    this.player().displayClientMessage(Component.translatable("message.soulboundarmory.cannot_absorb_damaged"), true);
                } else {
                    stack.setCount(0);
                    this.nextTier = tool.getTier();
                    this.statistic(StatisticType.UPGRADE_PROGRESS).max(100);
                    this.synchronize();
                }
            }
        }
    }

    @Override
    public int levelXP(int level) {
        return this.canLevelUp()
                ? INITIAL_TOOL_XP + (int) Math.round(4 * Math.pow(level, 1.25))
                : -1;
    }

    @Override
    public void mined(BlockState state, BlockPos position) {
        if (!this.isClient() && this.itemStack.isCorrectToolForDrops(state)) {
            float hardness = state.getDestroySpeed(this.player.level(), position);
            if (hardness > 0.0F) {
                float delta = Math.min(1.0F, state.getDestroyProgress(this.player, this.player.level(), position));
                float xp = hardness + 2.0F * (1.0F - delta);
                xp = delta == 1.0F ? Math.min(10.0F, xp) : xp;
                this.add(StatisticType.XP, xp);
            }
        }
    }

    @Override
    public Tier tier() {
        return SBAItems.tier(this.tier);
    }

    @Override
    public void addAttribute(StatisticType type, int points) {
        super.addAttribute(type, points);
    }

    @Override
    public void add(StatisticType type, double points) {
        if (type == StatisticType.XP && points > 0.0) {
            Statistic upgrade = this.statistic(StatisticType.UPGRADE_PROGRESS);
            upgrade.add(points);
            if (this.nextTier != null && (double)upgrade.intValue() == upgrade.max()) {
                upgrade.setToMin();
                upgrade.max(100);
                this.tier = this.nextTier;
                this.nextTier = null;
            }
        } else if (type == StatisticType.UPGRADE_PROGRESS) {
            Statistic upgrade = this.statistic(StatisticType.UPGRADE_PROGRESS);
            if (this.nextTier != null && (double)upgrade.intValue() == upgrade.max()) {
                upgrade.setToMin();
                upgrade.max(100);
                this.tier = this.nextTier;
                this.nextTier = null;
            }
        }

        super.add(type, points);
    }

    @Override
    public void reset() {
        super.reset();

        this.nextTier = null;
        this.tier = Tiers.WOOD;

        this.synchronize();
    }

    @Override
    public double increase(StatisticType type) {
        return type == StatisticType.EFFICIENCY ? 0.5 : (type == StatisticType.REACH ? 0.1 : 0.2);
    }

    @Override
    public Component format(StatisticType statistic) {
        if (statistic == StatisticType.UPGRADE_PROGRESS) {
            return this.nextTier == null ? this.tierName() : Component.translatable("gui.soulboundarmory.upgrade_progress", this.formatValue(statistic), Component.translatable("soulboundarmory.tier." + this.nextTier));
        }

        return super.format(statistic);
    }

    public MutableComponent formatTier(Component tier) {
        return Component.translatable("gui.soulboundarmory.tier").append(tier);
    }

    @Override
    public List<StatisticType> screenAttributes() {
        var types = ReferenceArrayList.of(StatisticType.EFFICIENCY, StatisticType.REACH);

        if (this.nextTier != null) {
            types.add(StatisticType.UPGRADE_PROGRESS);
        }

        return types;
    }

    @Override
    public List<MutableComponent> tooltip() {
        return List.of(this.formatTooltip(StatisticType.REACH), this.formatTooltip(StatisticType.EFFICIENCY), this.nextTier == null ? this.formatTier(this.tierName()) : StatisticType.UPGRADE_PROGRESS.tooltip(this.formatValue(StatisticType.UPGRADE_PROGRESS), this.tierName(), this.nextTierName()));
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag tag = super.serializeNBT();

        if (this.tier != null) {
            tag.putString("tier", TierSortingRegistry.getName(this.tier).toString());
        }

        if (this.nextTier != null) {
            tag.putString("nextTier", TierSortingRegistry.getName(this.nextTier).toString());
        }
        return tag;
    }

    @Override
    public void deserializeNBT(CompoundTag tag) {
        super.deserializeNBT(tag);

        this.tier = Objects.requireNonNullElse(TierSortingRegistry.byName(new ResourceLocation(tag.getString("tier"))), this.tier);
        this.nextTier = TierSortingRegistry.byName(new ResourceLocation(tag.getString("nextTier")));
    }

    protected abstract boolean canAbsorb(ItemStack stack);
}
