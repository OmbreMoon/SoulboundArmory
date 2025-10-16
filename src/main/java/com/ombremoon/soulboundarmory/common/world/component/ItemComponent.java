package com.ombremoon.soulboundarmory.common.world.component;

import com.google.common.collect.LinkedHashMultimap;
import com.google.common.collect.Multimap;
import com.ombremoon.soulboundarmory.Constants;
import com.ombremoon.soulboundarmory.client.UnlockAnimator;
import com.ombremoon.soulboundarmory.common.entity.SoulboundDagger;
import com.ombremoon.soulboundarmory.common.entity.SoulboundLightning;
import com.ombremoon.soulboundarmory.common.init.SBAComponentTypes;
import com.ombremoon.soulboundarmory.common.init.SBAItems;
import com.ombremoon.soulboundarmory.common.init.SBASkills;
import com.ombremoon.soulboundarmory.common.world.capability.SoulboundCapability;
import com.ombremoon.soulboundarmory.common.world.capability.SoulboundCapabilityProvider;
import com.ombremoon.soulboundarmory.common.world.component.statistics.*;
import com.ombremoon.soulboundarmory.common.world.skill.Skill;
import com.ombremoon.soulboundarmory.common.world.skill.SkillInstance;
import com.ombremoon.soulboundarmory.networking.NetworkManager;
import com.ombremoon.soulboundarmory.util.ItemUtil;
import com.ombremoon.soulboundarmory.util.ScreenUtil;
import com.ombremoon.soulboundarmory.util.Serializable;
import com.ombremoon.soulboundarmory.util.math.Math2;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.registries.ForgeRegistries;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

public abstract class ItemComponent<T extends ItemComponent<T>> implements TooltipComponent, Serializable {
    protected static final NumberFormat statisticFormat = DecimalFormat.getInstance();

    public static final int MAX_LEVEL = 100;
    public static final int LEVEL_PER_ENCHANT = 10;
    public static final int LEVEL_PER_SKILL_POINT = 5;
    protected final SoulboundCapability capability;
    protected final Player player;

    public final UnlockAnimator animator = new UnlockAnimator();
    public final EnchantmentStorage enchantments = new EnchantmentStorage(this);
    protected final Statistics statistics = new Statistics(this);
    protected final SkillMap skills = new SkillMap(this);
    protected ItemStack itemStack;
    protected boolean unlocked;
    public boolean active;
    public int boundSlot = -1;
    public boolean shouldSpawn;

    int animationTick = 20;
    boolean forward = true;

    public ItemComponent(SoulboundCapability capability) {
        this.capability = capability;
        this.player = capability.player();
        this.statistics.statistics(StatisticType.XP, StatisticType.LEVEL, StatisticType.SKILL_POINTS, StatisticType.ATTRIBUTE_POINTS, StatisticType.ENCHANTMENT_POINTS);
        this.enchantments.initialize(enchantment -> Stream.of("soulbound", "holding", "smelt").noneMatch(enchantment.getDescriptionId().toLowerCase()::contains));
    }

    public Player player() {
        return this.player;
    }

    /**
     @return the component attached to `entity` that matches `stack`
     */
    public static Optional<ItemComponent<?>> of(LivingEntity entity, ItemStack stack) {
        return SoulboundCapabilityProvider.isPresent(entity) ? SoulboundCapabilityProvider.get(entity).components().stream().filter(item -> item.accepts(stack)).findAny() : Optional.empty();
    }

    /**
     Find the first component that matches an item held by an entity.

     @return the component
     */
    public static Optional<ItemComponent<?>> fromHands(LivingEntity entity) {
        if (entity == null) {
            return Optional.empty();
        }

        var components = SoulboundCapabilityProvider.get(entity).components();

        for (var stack : entity.getHandSlots()) {
            for (var component : components) {
                if (component.accepts(stack)) {
                    return Optional.of(component);
                }
            }
        }

        return Optional.empty();
    }

    public static Optional<ItemComponent<?>> fromMainHand(LivingEntity entity) {
        return of(entity, entity.getMainHandItem());
    }

    /**
     Find the item component corresponding to the weapon that an attacker used.

     @param source the source of the damage that the attacker inflicted
     @return an {@link Optional} containing the item component if it has been found
     */
    public static Optional<? extends ItemComponent<?>> fromAttacker(LivingEntity target, DamageSource source) {
        var entity = source.getDirectEntity();

        if (entity instanceof Player player) {
            return fromHands(player).filter(WeaponComponent.class::isInstance);
        }

        var attacker = source.getEntity();

        if (attacker == null) {
            attacker = target.getLastAttacker();
        }

        return entity instanceof SoulboundDagger ? SBAComponentTypes.DAGGER.get().nullable((LivingEntity) attacker)
                : entity instanceof SoulboundLightning ? SBAComponentTypes.SWORD.get().nullable((LivingEntity) attacker)
                : Optional.empty();
    }

    /**
     @return the type of this item
     */
    public abstract ItemComponentType<T> type();

    /**
     @return the name of this item without a "soulbound" prefix
     */
    public abstract Component name();

    /**
     @param type
     @return the increase in `statistic` per point
     */
    public abstract double increase(StatisticType type);

    /**
     @param level a level
     @return the XP required in order to reach level `level` from the previous level
     */
    public abstract int levelXP(int level);

    /**
     @return a list of attributes for display on the attribute tab for this item
     */
    public abstract List<StatisticType> screenAttributes();

    /**
     @return the tooltip for stacks of this item
     */
    public abstract List<MutableComponent> tooltip();

    public void killed(LivingEntity entity) {}

    public void mined(BlockState state, BlockPos position) {}

    public void tookDamage(float damage) {
    }

    public final boolean isClient() {
        return this.player.level().isClientSide;
    }

    /**
     @return the item that corresponds to this component
     */
    public Item item() {
        return this.type().item().get();
    }

    /**
     @return the item that may be consumed in order to unlock this item
     */
    public Item consumableItem() {
        return this.type().consumableItem().get();
    }

    public String modifierSlot() {
        return "mainhand";
    }

    /**
     @return the item stack in the bound slot
     @throws IndexOutOfBoundsException if no slot is bound.
     */
    public final ItemStack stackInBoundSlot() {
        return this.player().getInventory().getItem(this.boundSlot);
    }

    public final int level() {
        return this.intValue(StatisticType.LEVEL);
    }

    public final double experience() {
        return this.doubleValue(StatisticType.XP);
    }

    public final int attributePoints() {
        return this.intValue(StatisticType.ATTRIBUTE_POINTS);
    }

    public final int enchantmentPoints() {
        return this.intValue(StatisticType.ENCHANTMENT_POINTS);
    }

    public final int skillPoints() {
        return this.intValue(StatisticType.SKILL_POINTS);
    }

    public final double attackDamage() {
        return this.doubleValue(StatisticType.ATTACK_DAMAGE);
    }

    public final double attackSpeed() {
        return this.doubleValue(StatisticType.ATTACK_SPEED);
    }

    public final double criticalHitRate() {
        return this.doubleValue(StatisticType.CRITICAL_HIT_RATE);
    }

    public final double efficiency() {
        return this.doubleValue(StatisticType.EFFICIENCY);
    }

    public int maxLevel() {
        return MAX_LEVEL;
    }

    /**
     @return this item's current tool material
     */
    public Tier tier() {
        return SBAItems.BASE;
    }

    public int totalXP(int level) {
        var total = 0;

        for (; level > 0; level--) {
            total += this.levelXP(level);
        }

        return total;
    }

    /**
     Determine whether a given item stack matches this component.

     @param stack the item stack
     @return whether `stack` matches this component
     */
    public boolean accepts(ItemStack stack) {
        return stack.getItem() == this.item();
    }

    /**
     @return whether the given item stack may be consumed in order to unlock this item
     */
    public boolean canConsume(ItemStack stack) {
        return this.consumableItem() == stack.getItem();
    }

    /**
     @return whether the user has permanently unlocked this item
     */
    public boolean isUnlocked() {
        return this.unlocked;
    }

    public void unlock() {
        if (!this.unlocked) {
            this.unlocked = true;

            if (this.isClient()) {
                Player player = this.player();
                ScreenUtil.closeScreen();
                this.animator.displayItemActivation(this.stack());
                player.level().playLocalSound(player.getX(), player.getY(), player.getZ(), SoundEvents.TOTEM_USE, player.getSoundSource(), 1.0F, 1.0F, false);
            } else {
                NetworkManager.unlock((ServerPlayer) this.player(), this.type().id(), this.itemStack);
            }
        }
    }

    public void select(int slot) {
        if (this.isClient()) {
            NetworkManager.selectItem(this.type().id(), slot);
            this.animator.displayItemActivation(this.stack());
            player.level().playLocalSound(player.getX(), player.getY(), player.getZ(), SoundEvents.TOTEM_USE, player.getSoundSource(), 1.0F, 1.0F, false);
        }

        Inventory inventory = this.player.getInventory();
        if (this.isUnlocked() || this.canConsume(inventory.getItem(slot))) {
            inventory.setItem(slot, this.stack());
            this.capability.activate(this, slot);
            this.animate(true, this.itemStack);
            this.updateInventory(slot);
            this.synchronize();
        }
    }

    /**
     @return this component's instance of a statistic type if it is present or null
     */
    public Statistic statistic(StatisticType statistic) {
        return this.statistics.get(statistic);
    }

    /**
     Calculate the total value of an attribute with all relevant enchantments applied.

     @param attribute the type of the attribute
     @return the total value of the attribute
     */
    public double attributeTotal(StatisticType attribute) {
        var doubleValue = this.doubleValue(attribute);

        if (attribute == StatisticType.ATTACK_DAMAGE) {
            for (var entry : this.enchantments.reference2IntEntrySet()) {
                var enchantment = entry.getKey();

                if (entry.getIntValue() > 0) {
                    doubleValue += enchantment.getDamageBonus(this.enchantment(enchantment), MobType.UNDEFINED);
                }
            }
        } else if (attribute == StatisticType.EFFICIENCY) {
            var efficiency = this.enchantment(Enchantments.BLOCK_EFFICIENCY);
            doubleValue += this.tier().getSpeed() + Mth.square(efficiency);

            if (efficiency > 0) {
                doubleValue++;
            }
        }

        return doubleValue;
    }

    /**
     Calculate the value of an attribute relative to its base value.

     @param attribute the type of the attribute
     @return the relative value of the attribute
     */
    public double attributeRelative(StatisticType attribute) {
        if (attribute == StatisticType.ATTACK_SPEED) return this.attackSpeed() - 4;
        if (attribute == StatisticType.ATTACK_DAMAGE) return this.attackDamage() - 1;
        if (attribute == StatisticType.REACH) return this.doubleValue(StatisticType.REACH) - 3;
        if (attribute == StatisticType.EFFICIENCY) return this.efficiency() - this.tier().getSpeed();

        return this.doubleValue(attribute);
    }

    /**
     @return the integral value of a statistic if it is present or 0
     */
    public int intValue(StatisticType type) {
        var statistic = this.statistic(type);
        return statistic == null ? 0 : statistic.intValue();
    }

    /**
     @return the float value of a statistic if it is present or 0
     */
    public float floatValue(StatisticType type) {
        var statistic = this.statistic(type);
        return statistic == null ? 0 : statistic.floatValue();
    }

    /**
     @return the double value of a statistic if it is present or 0
     */
    public double doubleValue(StatisticType type) {
        var statistic = this.statistic(type);
        return statistic == null ? 0 : statistic.doubleValue();
    }

    /**
     Increase a statistic with special handling for experience points and level and synchronize.
     If the item leveled up and levelup messages are enabled, then send a message.

     @param type the type of the statistic
     @param amount the amount to add
     */
    public void add(StatisticType type, double amount) {
        var leveledUp = false;

        if (type == StatisticType.XP) {
            var statistic = this.statistic(StatisticType.XP);
            statistic.add(amount);

            if (statistic.greaterThan(this.nextLevelXP()) && this.canLevelUp()) {
                var nextLevelXP = this.nextLevelXP();

                this.add(StatisticType.LEVEL, 1);
                this.add(StatisticType.XP, -nextLevelXP);

                leveledUp = true;
            }

            if (statistic.lessThan(0)) {
                this.add(StatisticType.LEVEL, -1);
                this.add(StatisticType.XP, this.levelXP(this.level() - 1));
            }
        } else if (type == StatisticType.LEVEL) {
            var sign = Math2.signum(amount);

            for (var i = 0; i < Math.abs(amount); i++) {
                this.levelUp(sign);
            }
        } else {
            this.statistics.add(type, amount);
        }

        this.updateItemStack();
        this.synchronize();

        if (leveledUp /*&& Components.config.of(this.player).levelupNotifications*/) {
            this.player.displayClientMessage(Component.translatable("message.soulboundarmory.levelup", this.itemStack.getDisplayName(), this.level()), true);
        }
    }

    /**
     Add points to an attribute.

     @param type the type of the attribute.
     @param points the number of points to add; will be clamped in order to not exceed the attribute's bounds and available attribute points.
     */
    public void addAttribute(StatisticType type, int points) {
        Statistic attributePoints = this.statistic(StatisticType.ATTRIBUTE_POINTS);
        Statistic attribute = this.statistic(type);
        BigDecimal bigPoints = BigDecimal.valueOf(points);
        BigDecimal bigIncrease = BigDecimal.valueOf(this.increase(type));
        BigDecimal change = bigIncrease.multiply(bigPoints);
        BigDecimal maxChange;
        if (points > 0) {
            maxChange = BigDecimal.valueOf(attribute.max()).subtract(attribute.value());
            if (maxChange.compareTo(change) < 0) {
                change = maxChange;
                points = change.divide(bigIncrease, RoundingMode.UP).intValue();
            }

            if (points > attributePoints.intValue()) {
                change = bigIncrease.multiply(attributePoints.value());
                points = attributePoints.intValue();
            }
        } else {
            maxChange = BigDecimal.valueOf(attribute.min()).subtract(attribute.value());
            if (maxChange.compareTo(change) > 0) {
                change = maxChange;
                points = change.divide(bigIncrease, RoundingMode.UP).intValue();
            }
        }

        if (change.compareTo(BigDecimal.ZERO) != 0) {
            if (points <= 0) {
                this.add(StatisticType.LEVEL, points);
            } else {
                this.statistics.history.record(type, points);
            }

            attributePoints.add(-points);
            attribute.add(change);
            this.updateItemStack();
            this.synchronize();
        }
    }

    /**
     Set the value of a statistic and synchronize.
     */
    public void set(StatisticType statistic, Number value) {
        this.statistics.put(statistic, value);
        this.synchronize();
    }

    /**
     @return whether this item can level up further, taking the configuration into account
     */
    public boolean canLevelUp() {
        return this.level() < MAX_LEVEL;
    }

    /**
     Increment the level and add attribute, enchantment and skill points.

     @param sign 1 if leveling up; -1 if leveling down
     */
    public void levelUp(int sign) {
        var level = this.statistic(StatisticType.LEVEL);
        level.add(sign);


        if (sign > 0) {
            if (level.intValue() % LEVEL_PER_ENCHANT == 0) {
                this.add(StatisticType.ENCHANTMENT_POINTS, sign);
            }

            if (level.intValue() % LEVEL_PER_ENCHANT == 0) {
                this.add(StatisticType.SKILL_POINTS, sign);
            }

            this.add(StatisticType.ATTRIBUTE_POINTS, sign);
        }
    }

    /**
     @return the XP required in order to reach the next level
     */
    public int nextLevelXP() {
        return this.levelXP(this.level());
    }

    public Collection<SkillInstance> skills() {
        return this.skills.values();
    }

    public SkillInstance skill(Skill skill) {
        return this.skills.get(skill);
    }

    public SkillInstance skill(ResourceLocation location) {
        return this.skill(SBASkills.REGISTRY.get().getValue(location));
    }

    public boolean hasSkill(Skill skill) {
        var container = this.skill(skill);
        return container != null && container.learned();
    }

    public boolean hasSkill(Skill skill, int level) {
        var container = this.skill(skill);
        return container != null && container.learned() && container.level() >= level;
    }

    /**
     Learn or upgrade a skill.
     */
    public void upgrade(SkillInstance skill) {
        if (this.isClient()) {
            NetworkManager.upgradeSkill(this.type().id(), skill.skill.location());
        } else if (skill.canUpgrade(this.skillPoints())) {
            this.add(StatisticType.SKILL_POINTS, -skill.cost());
            skill.upgrade();
            this.synchronize();
        }
    }

    public void enchant(Enchantment enchantment, int enchantmentLevel) {
        this.enchantments.put(enchantment, enchantmentLevel);
    }

    /**
     @return the current level of `enchantment`
     */
    public int enchantment(Enchantment enchantment) {
        return this.enchantments.get(enchantment);
    }

    /**
     Add levels to an enchantment.

     @param enchantment the enchantment
     @param levels the number of levels to add
     */
    public void addEnchantment(Enchantment enchantment, int levels) {
        Statistic enchantmentPoints = this.statistic(StatisticType.ENCHANTMENT_POINTS);
        int current = this.enchantment(enchantment);
        if (levels > 0) {
            levels = Math.min(levels, enchantmentPoints.intValue());
        } else if (levels < 0) {
            levels = Math.max(levels, -current);
        }

        int change = Math.max(0, current + levels) - current;
        this.enchantments.add(enchantment, change);
        if (change <= 0) {
            this.add(StatisticType.LEVEL, LEVEL_PER_ENCHANT * change);
        }

        enchantmentPoints.add(-change);

        this.updateItemStack();
        NetworkManager.addEnchantment((ServerPlayer) this.player, this.type().id(), ForgeRegistries.ENCHANTMENTS.getKey(enchantment), current + change, enchantmentPoints.intValue());
    }

    /**
     Reset all of this item's statistics in a category.

     @param category the category to reset
     */
    public void reset(StatCategory category) {
        if (category == StatCategory.DATUM) {
            this.statistics.reset(StatCategory.DATUM);
        } else if (category == StatCategory.ATTRIBUTE) {
            for (var attribute : this.statistics.get(StatCategory.ATTRIBUTE).values()) {
                this.add(attribute.type, Integer.MIN_VALUE);
                attribute.reset();
            }
        } else if (category == StatCategory.ENCHANTMENT) {
            for (var enchantment : this.enchantments) {
                this.addEnchantment(enchantment, Integer.MIN_VALUE);
            }
        } else if (category == StatCategory.SKILL) {
            this.skills.values().forEach(skill -> {
                if (/*Configuration.freeRestoration*/true) {
                    this.statistic(StatisticType.SKILL_POINTS).add(skill.spentPoints());
                } else {
                    this.add(StatisticType.LEVEL, LEVEL_PER_SKILL_POINT * -skill.spentPoints());
                }

                skill.reset();
            });
        }

        this.synchronize();
    }

    /**
     {@linkplain #reset(StatCategory) Reset} all statistic categories and lock this item.
     */
    public void reset() {
        var level = this.level();

        for (var category : StatCategory.values()) {
            this.reset(category);
        }

        if (/*Configuration.freeRestoration*/true) {
            this.set(StatisticType.ATTRIBUTE_POINTS, level);
        }

        this.unlocked = false;
        this.synchronize();
    }

    /**
     @return whether an item stack in any of the player's hands matches this component
     */
    public boolean isItemEquipped() {
        return ItemUtil.stacks(this.player).anyMatch(this::accepts);
    }

    /**
     Scan the inventory and clean it up.
     <br>
     - If the player is not in creative mode,
     then remove their item stacks that do not correspond to this component or are not in the slot specified by `slot`.
     <br>
     - If `slot` is -1, a matching item stack is encountered and the bound slot does not match `slot`, then bind that slot.
     <br>
     - If a matching item stack is encountered and it does not equal {@link #itemStack}, then replace it by a copy thereof.

     @param slot the slot wherefrom to not remove
     */
    public void updateInventory(int slot) {
        var inventory = this.player.getInventory();
        var itemStacks = ItemUtil.inventory(this.player).toList().listIterator();

        while (itemStacks.hasNext()) {
            var stack = itemStacks.next();

            if (this.capability.accepts(stack)) {
                if (this.accepts(stack)) {
                    if (slot == -1) {
                        slot = itemStacks.previousIndex();

                    } else if (itemStacks.previousIndex() != slot) {
                        inventory.removeItem(stack);

                        continue;
                    }

                    if (!stack.equals(this.itemStack, false)) {
                        inventory.setItem(slot, this.stack());
                    }
                } else if (!this.player.isCreative()) {
                    inventory.removeItem(stack);
                }
            }
        }
    }

    /**
     Put attribute modifiers into the given map for a new stack of this item.

     @param modifiers the map into which to put the modifiers
     */
    public void attributeModifiers(Multimap<Attribute, AttributeModifier> modifiers, EquipmentSlot slot) {
        if (slot == EquipmentSlot.MAINHAND) {
            modifiers.put(Attributes.ATTACK_SPEED, this.modifier(Item.BASE_ATTACK_SPEED_UUID, StatisticType.ATTACK_SPEED));
            modifiers.put(Attributes.ATTACK_DAMAGE, this.modifier(Item.BASE_ATTACK_DAMAGE_UUID, StatisticType.ATTACK_DAMAGE));
            modifiers.put(ForgeMod.ENTITY_REACH.get(), this.modifier(Constants.REACH_UUID, StatisticType.REACH));
            modifiers.put(ForgeMod.BLOCK_REACH.get(), this.modifier(Constants.REACH_UUID, StatisticType.REACH));
        } else if (slot.isArmor()) {
            for (var type : ArmorItem.Type.values()) {
                if (type.getSlot() == slot) {
                    UUID uuid = ArmorItem.ARMOR_MODIFIER_UUID_PER_TYPE.get(type);
                    modifiers.put(Attributes.ARMOR, this.modifier(uuid, StatisticType.ARMOR));
                    modifiers.put(Attributes.ARMOR_TOUGHNESS, this.modifier(uuid, StatisticType.TOUGHNESS));
                    modifiers.put(Attributes.KNOCKBACK_RESISTANCE, this.modifier(uuid, StatisticType.KNOCKBACK_RESISTANCE));
                }
            }
        }
    }

    /**
     @return the attribute modifiers for new stacks of this item
     */
    public final Multimap<Attribute, AttributeModifier> attributeModifiers(EquipmentSlot slot) {
        var modifiers = LinkedHashMultimap.<Attribute, AttributeModifier>create();
        this.attributeModifiers(modifiers, slot);

        return modifiers;
    }

    public Component format(StatisticType statistic) {
        return Component.literal("%s: %s".formatted(statistic.getSerializedName(), this.formatValue(statistic)));
    }

    public Component formatWithoutName(StatisticType statistic) {
        return statistic == StatisticType.CRITICAL_HIT_RATE ? Component.literal("%s%%".formatted(this.formatPercentage(statistic))) : Component.literal("%s".formatted(this.formatValue(statistic)));
    }


    public void synchronize() {
        if (!this.isClient())
            NetworkManager.syncItem((ServerPlayer) this.player, this.type().id(), this.serializeNBT());
    }

    /**
     @return a copy of the current item stack
     */
    public ItemStack stack() {
        return this.itemStack.copy();
    }

    /**
     Replace the current itme stack by a {@linkplain #newItemStack new item stack}.
     */
    public void updateItemStack() {
        this.itemStack = this.newItemStack();
    }

    public boolean animating() {
        return this.forward ? this.animationTick <= 15 : this.animationTick >= 2;
    }

    public void animate(boolean forward, ItemStack previous) {
        this.animationTick = forward ? 0 : 15;
        this.forward = forward;
    }

    /**
     Invoked every tick.
     */
    public void tick() {
        if (this.isClient()) {
            if (this.animating())
                this.animationTick++;

            this.animator.tick();
        }
    }

    /**
     @return a new item stack with all statistics applied
     */
    protected ItemStack newItemStack() {
        this.itemStack = this.item().getDefaultInstance();
        EquipmentSlot slot = this.itemStack.getItem() instanceof ArmorItem armor ? armor.getEquipmentSlot() : EquipmentSlot.MAINHAND;
        var attributeModifiers = this.attributeModifiers(slot);

        if (this.itemStack.getItem() instanceof ArmorItem armor)
            slot = armor.getType().getSlot();

        for (var attribute : attributeModifiers.keySet()) {
            for (var modifier : attributeModifiers.get(attribute)) {
                this.itemStack.addAttributeModifier(attribute, modifier, slot);
            }
        }

        this.enchantments.forEach((enchantment, level) -> {
            if (level > 0) {
                this.itemStack.enchant(enchantment, level);
            }
        });

        return this.itemStack;
    }

    /**
     Format the value of a statistic of a given type.

     @param statistic the statistic type
     @return the formatted value
     */
    protected String formatValue(StatisticType statistic) {
        if (statistic == StatisticType.UPGRADE_PROGRESS || statistic == StatisticType.CRITICAL_HIT_RATE) {
            return this.formatPercentage(statistic);
        }

        return statisticFormat.format(this.attributeTotal(statistic));
    }

    protected String formatPercentage(StatisticType statistic) {
        return Integer.toString((int) (this.floatValue(statistic) * 100));
    }

    protected MutableComponent formatTooltip(StatisticType statistic) {
        return statistic.tooltip(this.formatValue(statistic));
    }

    /**
     @return an addition attribute modifier with the given UUID and whose value is the relative value of the given statistic type
     */
    protected final AttributeModifier modifier(UUID attribute, StatisticType statistic) {
        return new AttributeModifier(attribute, "Soulbound Modifier", this.attributeRelative(statistic), AttributeModifier.Operation.ADDITION);
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        tag.put("statistics", this.statistics.serializeNBT());
        tag.put("enchantments", this.enchantments.serializeNBT());
        tag.put("skills", this.skills.serializeNBT());
        tag.putBoolean("unlocked", this.unlocked);
        return tag;
    }

    @Override
    public void deserializeNBT(CompoundTag tag) {
        this.statistics.deserializeNBT(tag.getCompound("statistics"));
        this.enchantments.deserializeNBT(tag.getCompound("enchantments"));
        this.skills.deserializeNBT(tag.getCompound("skills"));
        this.unlocked = tag.getBoolean("unlocked");

        this.updateItemStack();
    }
}
