package com.ombremoon.soulboundarmory.util;

import com.google.common.collect.ImmutableList;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.stream.Stream;

public class ItemUtil {
    public static Stream<ItemStack> inventory(Player player) {
        return player.getInventory().items.stream();
    }

    public static Stream<ItemStack> handStacks(Entity entity) {
        return Util2.stream(entity.getHandSlots());
    }
    public static Stream<ItemStack> armorStacks(Entity entity) {
        return Util2.stream(entity.getArmorSlots());
    }
    public static Stream<ItemStack> stacks(Player player) {
        Inventory inventory = player.getInventory();
        return Util2.stream(ImmutableList.of(inventory.items, inventory.armor).stream().flatMap(List::stream).toList());
    }
}

