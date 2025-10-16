package com.ombremoon.soulboundarmory.common.world.capability;

import com.ombremoon.soulboundarmory.Constants;
import com.ombremoon.soulboundarmory.common.item.SBAItem;
import com.ombremoon.soulboundarmory.common.item.armor.SoulboundArmorItem;
import com.ombremoon.soulboundarmory.common.item.tool.SoulboundToolItem;
import com.ombremoon.soulboundarmory.common.item.weapon.SoulboundMeleeWeapon;
import com.ombremoon.soulboundarmory.common.world.component.ItemComponent;
import com.ombremoon.soulboundarmory.common.world.component.ItemComponentType;
import com.ombremoon.soulboundarmory.common.world.component.item.armor.BootsComponent;
import com.ombremoon.soulboundarmory.common.world.component.item.armor.ChestplateComponent;
import com.ombremoon.soulboundarmory.common.world.component.item.armor.HelmetComponent;
import com.ombremoon.soulboundarmory.common.world.component.item.armor.LeggingsComponent;
import com.ombremoon.soulboundarmory.common.world.component.item.tool.AxeComponent;
import com.ombremoon.soulboundarmory.common.world.component.item.tool.HoeComponent;
import com.ombremoon.soulboundarmory.common.world.component.item.tool.PickaxeComponent;
import com.ombremoon.soulboundarmory.common.world.component.item.tool.ShovelComponent;
import com.ombremoon.soulboundarmory.common.world.component.item.weapon.BigSwordComponent;
import com.ombremoon.soulboundarmory.common.world.component.item.weapon.DaggerComponent;
import com.ombremoon.soulboundarmory.common.world.component.item.weapon.GreatswordComponent;
import com.ombremoon.soulboundarmory.common.world.component.item.weapon.SwordComponent;
import com.ombremoon.soulboundarmory.networking.NetworkManager;
import com.ombremoon.soulboundarmory.util.ItemUtil;
import com.ombremoon.soulboundarmory.util.ScreenUtil;
import com.ombremoon.soulboundarmory.util.Serializable;
import com.ombremoon.soulboundarmory.util.Util;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.Reference2ReferenceLinkedOpenHashMap;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameRules;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

public class SoulboundCapability implements Serializable {
    protected LivingEntity entity;
    private final Map<ItemComponentType<?>, ItemComponent<?>> items = new Reference2ReferenceLinkedOpenHashMap<>();
    private final Map<ItemComponentType<?>, Integer> cachedItems = new Object2IntOpenHashMap<>();
    protected boolean initialized = false;

    protected int tab;
    protected int cooldown;
    protected ItemStack stack;
    protected boolean spawnWithItem;

    static final int MIN = 2;
    static final int MAX = 15;
    static final int END = 20;
    int animationTick = 20;
    boolean forward = true;

    private int freezeTicks;
    private int blockTeleportTicks;

    public SoulboundCapability() {
    }

    public void init(LivingEntity entity) {
        this.entity = entity;

        this.store(new SwordComponent(this));
        this.store(new DaggerComponent(this));
        this.store(new GreatswordComponent(this));
        this.store(new BigSwordComponent(this));
        this.store(new PickaxeComponent(this));
        this.store(new AxeComponent(this));
        this.store(new ShovelComponent(this));
        this.store(new HoeComponent(this));
        this.store(new HelmetComponent(this));
        this.store(new ChestplateComponent(this));
        this.store(new LeggingsComponent(this));
        this.store(new BootsComponent(this));
    }

    public boolean isInitialized() {
        return this.initialized;
    }

    public Player player() {
        return this.entity instanceof Player ? (Player) this.entity : null;
    }

    public List<ItemComponent<?>> components() {
        return this.items.values().stream().toList();
    }

    public Stream<ItemComponent<?>> active() {
        return this.components().stream().filter(item -> item.active);
    }

    public void activate(ItemComponent<?> item, int slot) {
        if (!item.active) {
//            if (item.level() < 100) {
                this.active()
//                        .filter(component ->  component.level() < 100)
                        .forEach(active -> active.active = false);
//            }

            item.active = true;
            this.cooldown = 600;
            if (item.boundSlot == -1) {
                item.boundSlot = slot;
            }

            if (item.isUnlocked()) {
                this.refresh(slot);
            } else {
                item.unlock();
            }

            item.synchronize();
        }

    }

    /**
     @return whether the given item stack matches any of this component's items
     */
    public boolean accepts(ItemStack stack) {
        Item item = stack.getItem();
        if (item instanceof DiggerItem) {
            return item instanceof SoulboundToolItem;
        } else if (item instanceof SwordItem) {
            return item instanceof SoulboundMeleeWeapon;
        } else if (item instanceof ArmorItem) {
            return item instanceof SoulboundArmorItem;
        }
        return false;
    }

    public boolean isSoulbound(ItemStack itemStack) {
        return itemStack.getItem() instanceof SBAItem;
    }

    /**
     @return what the name suggests
     */
    public final boolean isClient() {
        return this.entity.level().isClientSide;
    }

    public ItemStack stack() {
        return this.stack;
    }

    /**
     Find this component's item component of the given type.

     @param type the item component type
     @param <S> the class of the item component
     @return the item component if it exists or null
     */
    @SuppressWarnings("unchecked")
    public <S extends ItemComponent<S>> S item(ItemComponentType<?> type) {
        return (S) this.items.get(type);
    }

    /**
     @return the item component that matches `stack`
     */
    public Optional<ItemComponent<?>> component(ItemStack stack) {
        return this.items.values().stream().filter(component -> component.accepts(stack)).findAny();
    }


    public Optional<ItemComponent<?>> item(ItemStack stack) {
        return this.components().stream().filter(item -> item.accepts(stack)).findAny();
    }
    /**
     @return the item component corresponding to the first held item stack that matches this component
     */
    public Optional<ItemComponent<?>> heldItemComponent() {
        return ItemUtil.handStacks(this.entity).flatMap(stack -> this.component(stack).stream()).findFirst();
    }

    /**
     * Open a GUI for this component if {@code stack} is {@linkplain ItemComponent#canConsume consumable} or this component is {@linkplain #accepts applicable} to it.
     *
     * @param stack the item stack to test
     * @param slot  the index of the inventory slot wherein the stack resides
     */
    public void tryOpenGUI(ItemStack stack, int slot) {
        if (this.accepts(stack) || this.items.values().stream().anyMatch(item -> item.canConsume(stack))) {
            boolean isSoulbound = this.isSoulbound(stack);
            ScreenUtil.openSoulboundScreen(this, slot, isSoulbound);
        }
    }

    /**
     Reinitialize the current screen menu if open.
     */
    public void refresh(int slot) {
        if (this.isClient()) {
            ScreenUtil.refreshScreen(slot);
        } else {
            NetworkManager.refresh((ServerPlayer) this.player(), slot);
        }
    }

    public boolean cannotTeleport() {
        return this.blockTeleportTicks > 0;
    }

    public void blockTeleport(int ticks) {
        this.blockTeleportTicks = ticks;
    }

    public void freeze(Player freezer, float leapForce, int ticks, float damage) {
        if (freezer.level() instanceof ServerLevel level) {
            level.sendParticles(
                    ParticleTypes.ITEM_SNOWBALL,
                    this.entity.getX(),
                    this.entity.getEyeY(),
                    this.entity.getZ(),
                    32, 0.1, 0, 0.1, 2D
            );

            this.entity.playSound(SoundEvents.SNOW_HIT, 1, 1.2F / (this.entity.level().random.nextFloat() / 5 + 0.9F));
            this.entity.extinguishFire();

            entity.hurt(freezer.damageSources().playerAttack(freezer), damage);

            if (entity instanceof Creeper creeper) {
                creeper.setSwellDir(-1);
            }

            this.update(true);
        }

        if (ticks > this.freezeTicks || ticks == 0) {
            this.freezeTicks = ticks;
        }
    }

    public boolean canBeFrozen() {
        return this.entity.isAlive() && (!(this.entity instanceof Player) || this.entity.getServer().isPvpAllowed());
    }

    public boolean isFrozen() {
        return this.freezeTicks > 0 && this.entity.isAlive() && !this.entity.isOnFire();
    }

    public void unfreeze() {
        this.freezeTicks = 0;
        this.update(false);
    }

    public int overlay() {
        return this.isFrozen() ? 0x3EDBFF : 0;
    }

    public boolean animating() {
        return this.forward ? this.animationTick <= 15 : this.animationTick >= 2;
    }

    public void animate(boolean forward, ItemStack previous) {
        this.animationTick = forward ? 0 : 15;
        this.forward = forward;
        if (!forward) {
            this.stack = previous;
        }
    }

    public void tickStart() {
        if (!this.isClient())
            this.updateInventory();

        this.items.values().forEach(ItemComponent::tick);

        if (this.isClient() && this.animating())
            this.animationTick++;
    }

    public void updateInventory() {
        Inventory inventory = this.player().getInventory();

        for (int slot = 0; slot < inventory.getContainerSize(); ++slot) {
            ItemStack stack = inventory.getItem(slot);
            if (this.accepts(stack)) {
                ItemComponent<? extends ItemComponent<?>> item = this.component(stack).get();
                int bs = item.boundSlot != -1 && item.accepts(item.stackInBoundSlot()) ? item.boundSlot : -1;
                if (!this.player().isCreative() && (!item.active && item.canLevelUp() || slot != bs && bs != -1)) {
                    inventory.setItem(slot, item.canLevelUp() ? ItemStack.EMPTY : item.stack());
                } else if (item.active) {
                    if (bs == -1) {
                        bs = item.boundSlot == -1 ? slot : (item.boundSlot = slot);
                    }

                    if (slot == bs) {
                        inventory.setItem(bs, item.stack());
                    }
                } else if (stack == this.player().getMainHandItem()) {
                    this.activate(item, slot);
                }
            }
        }
    }

    public void cacheItem(ItemComponentType<?> item, int slot) {
        this.cachedItems.put(item, slot);
    }

    public Map<ItemComponentType<?>, Integer> getCachedItems() {
        return this.cachedItems;
    }

    /**
     Add an item component to this component.

     @param item the item component
     */
    protected void store(ItemComponent<?> item) {
        this.items.put(item.type(), item);
    }

    /**
     Update item components' item stacks and synchronize them.
     */
    public void spawn() {
        if (!this.isClient()) {
            this.items.values().forEach(component -> {
                component.updateItemStack();
                if (this.cachedItems.containsKey(component.type())) {
                    int slot = this.cachedItems.get(component.type());
                    Inventory inventory = this.player().getInventory();
                    inventory.setItem(slot, component.stack());
                    this.activate(component, slot);
                    this.cachedItems.remove(component.type());
                }
            });
            NetworkManager.syncCap((ServerPlayer) this.entity, this.serializeNBT());
        }

        this.initialized = true;
    }

    public void copy(SoulboundCapability copy) {
        var tag = this.serializeNBT();
        if (!tag.isEmpty())
            copy.deserializeNBT(tag);


        if (!this.player().level().getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY)) {
            this.active()
                    .filter(item -> item.level() > 0)
                    .forEach(item -> copy.player().addItem(item.stack()));
        }
    }

    private void update(boolean frozen) {
        if (this.player() != null)
            NetworkManager.freeze((ServerPlayer) this.player(), frozen);
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        for (var component : this.items.values()) {
            tag.put(component.type().string(), component.serializeNBT());
        }

        /*CompoundTag cache = new CompoundTag();
        for (var entry : this.cachedItems.entrySet()) {
            cache.put(entry.getKey().string(), entry.getKey().serializeNBT());
            cache.putInt("slot", entry.getValue());
        }
        tag.put("cache", cache);*/

        tag.putInt("tab", this.tab);
        tag.putInt("freezeTicks", this.freezeTicks);
        tag.putInt("blockTeleportTicks", this.blockTeleportTicks);
        return tag;
    }

    @Override
    public void deserializeNBT(CompoundTag tag) {
        var type = ItemComponentType.get(tag.getString("item"));

        for (var item : this.items.values()) {
            Util.ifPresent(tag, item.type().string(), item::deserializeNBT);
        }

        /*for (var entry : this.cachedItems.entrySet()) {
            Util.ifPresent(tag, "cache", nbt -> {
                this.cachedItems.put(entry.getKey().deserializeNBT(nbt.get(entry.getKey().type().string()), ))
            });
        }
*/
        this.tab = tag.getInt("tab");
        this.freezeTicks = tag.getInt("freezeTicks");
        this.blockTeleportTicks = tag.getInt("blockTeleportTicks");
    }
}
