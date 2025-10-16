package com.ombremoon.soulboundarmory.common.init;

import com.ombremoon.soulboundarmory.CommonClass;
import com.ombremoon.soulboundarmory.Constants;
import com.ombremoon.soulboundarmory.common.item.armor.SoulboundArmorItem;
import com.ombremoon.soulboundarmory.common.item.tool.SoulboundAxeItem;
import com.ombremoon.soulboundarmory.common.item.tool.SoulboundHoeItem;
import com.ombremoon.soulboundarmory.common.item.tool.SoulboundPickaxeItem;
import com.ombremoon.soulboundarmory.common.item.tool.SoulboundShovelItem;
import com.ombremoon.soulboundarmory.common.item.weapon.SoulboundBigSwordItem;
import com.ombremoon.soulboundarmory.common.item.weapon.SoulboundDaggerItem;
import com.ombremoon.soulboundarmory.common.item.weapon.SoulboundGreatSwordItem;
import com.ombremoon.soulboundarmory.common.item.weapon.SoulboundSwordItem;
import com.ombremoon.soulboundarmory.mixin.TierSortingRegistryMixin;
import it.unimi.dsi.fastutil.objects.Reference2ReferenceOpenHashMap;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.ForgeTier;
import net.minecraftforge.common.TierSortingRegistry;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.List;
import java.util.Map;

public class SBAItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, Constants.MOD_ID);
    private static final Reference2ReferenceOpenHashMap<Tier, Map<TagKey<Block>, Tier>> materials = new Reference2ReferenceOpenHashMap<>();

    public static final Tier BASE = tier(Tiers.WOOD);
    public static final RegistryObject<SoulboundDaggerItem> SOULBOUND_DAGGER = ITEMS.register("soulbound_dagger", () -> new SoulboundDaggerItem(Tiers.IRON, 2, 2, -1));
    public static final RegistryObject<SoulboundSwordItem> SOULBOUND_SWORD = ITEMS.register("soulbound_sword", () -> new SoulboundSwordItem(Tiers.IRON, 3, -2.4F, 0));
    public static final RegistryObject<SoulboundBigSwordItem> SOULBOUND_BIG_SWORD = ITEMS.register("soulbound_big_sword", () -> new SoulboundBigSwordItem(Tiers.IRON, 4, 1, 3));
    public static final RegistryObject<SoulboundGreatSwordItem> SOULBOUND_GREATSWORD = ITEMS.register("soulbound_greatsword", () -> new SoulboundGreatSwordItem(Tiers.IRON, 5, -3.2F, 3));

    public static final RegistryObject<SoulboundPickaxeItem> SOULBOUND_PICKAXE = ITEMS.register("soulbound_pickaxe", () -> new SoulboundPickaxeItem(BASE, 0, -2.4F));
    public static final RegistryObject<SoulboundAxeItem> SOULBOUND_AXE = ITEMS.register("soulbound_axe", () -> new SoulboundAxeItem(BASE, 0, -3.2F));
    public static final RegistryObject<SoulboundShovelItem> SOULBOUND_SHOVEL = ITEMS.register("soulbound_shovel", () -> new SoulboundShovelItem(BASE, 0, -3));
    public static final RegistryObject<SoulboundHoeItem> SOULBOUND_HOE = ITEMS.register("soulbound_hoe", () -> new SoulboundHoeItem(BASE, 0, -3F));

    public static final RegistryObject<SoulboundArmorItem> SOULBOUND_HELMET = ITEMS.register("soulbound_helmet", () -> new SoulboundArmorItem(ArmorItem.Type.HELMET));
    public static final RegistryObject<SoulboundArmorItem> SOULBOUND_CHESTPLATE = ITEMS.register("soulbound_chestplate", () -> new SoulboundArmorItem(ArmorItem.Type.CHESTPLATE));
    public static final RegistryObject<SoulboundArmorItem> SOULBOUND_LEGGINGS = ITEMS.register("soulbound_leggings", () -> new SoulboundArmorItem(ArmorItem.Type.LEGGINGS));
    public static final RegistryObject<SoulboundArmorItem> SOULBOUND_BOOTS = ITEMS.register("soulbound_boots", () -> new SoulboundArmorItem(ArmorItem.Type.BOOTS));

    public synchronized static Tier tier(Tier previous) {
        return materials.computeIfAbsent(previous, p -> new Reference2ReferenceOpenHashMap<>()).computeIfAbsent(previous.getTag(), tag -> {
            var material = TierSortingRegistry.registerTier(
                    new ForgeTier(previous.getLevel(), 0, 1.5F, 0, 0, tag, () -> null),
                    CommonClass.customLocation(TierSortingRegistry.getSortedTiers().contains(previous) ? TierSortingRegistry.getName(previous).toDebugFileName() : "base"),
                    List.of(previous),
                    List.of()
            );

            TierSortingRegistryMixin.invokeRecalculateItemTiers();

            return material;
        });
    }

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }
}
