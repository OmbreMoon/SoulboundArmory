package com.ombremoon.soulboundarmory.common.init;

import com.ombremoon.soulboundarmory.CommonClass;
import com.ombremoon.soulboundarmory.Constants;
import com.ombremoon.soulboundarmory.common.world.component.ComponentType;
import com.ombremoon.soulboundarmory.common.world.component.ItemComponentType;
import com.ombremoon.soulboundarmory.common.world.component.item.armor.BootsComponent;
import com.ombremoon.soulboundarmory.common.world.component.item.armor.ChestplateComponent;
import com.ombremoon.soulboundarmory.common.world.component.item.armor.HelmetComponent;
import com.ombremoon.soulboundarmory.common.world.component.item.armor.LeggingsComponent;
import com.ombremoon.soulboundarmory.common.world.component.item.tool.AxeComponent;
import com.ombremoon.soulboundarmory.common.world.component.item.tool.HoeComponent;
import com.ombremoon.soulboundarmory.common.world.component.item.tool.PickaxeComponent;
import com.ombremoon.soulboundarmory.common.world.component.item.tool.ShovelComponent;
import com.ombremoon.soulboundarmory.common.world.component.item.weapon.*;
import net.minecraft.world.item.Items;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.RegistryBuilder;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

public class SBAComponentTypes {
    public static final DeferredRegister<ItemComponentType<?>> COMPONENT_TYPES = DeferredRegister.create(CommonClass.customLocation("component_type"), Constants.MOD_ID);
    public static final Supplier<IForgeRegistry<ItemComponentType<?>>> REGISTRY = COMPONENT_TYPES.makeRegistry(RegistryBuilder::new);

    public static final RegistryObject<ItemComponentType<SwordComponent>> SWORD = COMPONENT_TYPES.register("sword", () -> new ItemComponentType<>("sword", SBAItems.SOULBOUND_SWORD, () -> Items.WOODEN_SWORD, ComponentType.WEAPON));
    public static final RegistryObject<ItemComponentType<DaggerComponent>> DAGGER = COMPONENT_TYPES.register("dagger", () -> new ItemComponentType<>("dagger", SBAItems.SOULBOUND_DAGGER, () -> Items.WOODEN_SWORD, ComponentType.WEAPON));
    public static final RegistryObject<ItemComponentType<GreatswordComponent>> GREATSWORD = COMPONENT_TYPES.register("greatsword", () -> new ItemComponentType<>("greatsword", SBAItems.SOULBOUND_GREATSWORD, () -> Items.WOODEN_SWORD, ComponentType.WEAPON));
    public static final RegistryObject<ItemComponentType<BigSwordComponent>> BIG_SWORD = COMPONENT_TYPES.register("big_sword", () -> new ItemComponentType<>("big_sword", SBAItems.SOULBOUND_BIG_SWORD, () -> Items.WOODEN_SWORD, ComponentType.WEAPON));

    public static final RegistryObject<ItemComponentType<PickaxeComponent>> PICKAXE = COMPONENT_TYPES.register("pickaxe", () -> new ItemComponentType<>("pickaxe", SBAItems.SOULBOUND_PICKAXE, () -> Items.WOODEN_PICKAXE, ComponentType.TOOL));
    public static final RegistryObject<ItemComponentType<AxeComponent>> AXE = COMPONENT_TYPES.register("axe", () -> new ItemComponentType<>("axe", SBAItems.SOULBOUND_AXE, () -> Items.WOODEN_PICKAXE, ComponentType.TOOL));
    public static final RegistryObject<ItemComponentType<ShovelComponent>> SHOVEL = COMPONENT_TYPES.register("shovel", () -> new ItemComponentType<>("shovel", SBAItems.SOULBOUND_SHOVEL, () -> Items.WOODEN_PICKAXE, ComponentType.TOOL));
    public static final RegistryObject<ItemComponentType<HoeComponent>> HOE = COMPONENT_TYPES.register("hoe", () -> new ItemComponentType<>("hoe", SBAItems.SOULBOUND_HOE, () -> Items.WOODEN_PICKAXE, ComponentType.TOOL));

    public static final RegistryObject<ItemComponentType<HelmetComponent>> HELMET = COMPONENT_TYPES.register("helmet", () -> new ItemComponentType<>("helmet", SBAItems.SOULBOUND_HELMET, () -> Items.LEATHER_HELMET, ComponentType.ARMOR));
    public static final RegistryObject<ItemComponentType<ChestplateComponent>> CHESTPLATE = COMPONENT_TYPES.register("chestplate", () -> new ItemComponentType<>("chestplate", SBAItems.SOULBOUND_CHESTPLATE, () -> Items.LEATHER_HELMET, ComponentType.ARMOR));
    public static final RegistryObject<ItemComponentType<LeggingsComponent>> LEGGINGS = COMPONENT_TYPES.register("leggings", () -> new ItemComponentType<>("leggings", SBAItems.SOULBOUND_LEGGINGS, () -> Items.LEATHER_HELMET, ComponentType.ARMOR));
    public static final RegistryObject<ItemComponentType<BootsComponent>> BOOTS = COMPONENT_TYPES.register("boots", () -> new ItemComponentType<>("boots", SBAItems.SOULBOUND_BOOTS, () -> Items.LEATHER_HELMET, ComponentType.ARMOR));

    public static void register(IEventBus modEventBus) {
        COMPONENT_TYPES.register(modEventBus);
    }
}
