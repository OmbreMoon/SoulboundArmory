package com.ombremoon.soulboundarmory;

import com.ombremoon.soulboundarmory.common.init.SBAItems;
import com.ombremoon.soulboundarmory.common.init.SBASkills;
import com.ombremoon.soulboundarmory.common.world.skill.Skill;
import com.ombremoon.soulboundarmory.networking.NetworkManager;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(Constants.MOD_ID)
public class SoulboundArmory {

    public SoulboundArmory() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::registerTabItems);
        CommonClass.init(modEventBus);
        MinecraftForge.EVENT_BUS.register(this);

        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, ConfigHandler.COMMON_CONFIG, "sba-common.toml");
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(NetworkManager::registerPackets);
        event.enqueueWork(() -> SBASkills.REGISTRY.get().forEach(Skill::initializeDependencies));
    }


    private void registerTabItems(final BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(SBAItems.SOULBOUND_SWORD);
            event.accept(SBAItems.SOULBOUND_DAGGER);
            event.accept(SBAItems.SOULBOUND_GREATSWORD);
            event.accept(SBAItems.SOULBOUND_BIG_SWORD);
            event.accept(SBAItems.SOULBOUND_HELMET);
            event.accept(SBAItems.SOULBOUND_CHESTPLATE);
            event.accept(SBAItems.SOULBOUND_LEGGINGS);
            event.accept(SBAItems.SOULBOUND_BOOTS);
        }

        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(SBAItems.SOULBOUND_PICKAXE);
            event.accept(SBAItems.SOULBOUND_AXE);
            event.accept(SBAItems.SOULBOUND_SHOVEL);
            event.accept(SBAItems.SOULBOUND_HOE);
        }
    }
}
