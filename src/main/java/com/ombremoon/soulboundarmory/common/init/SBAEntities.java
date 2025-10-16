package com.ombremoon.soulboundarmory.common.init;

import com.ombremoon.soulboundarmory.Constants;
import com.ombremoon.soulboundarmory.common.entity.SoulboundDagger;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class SBAEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, Constants.MOD_ID);

    public static final RegistryObject<EntityType<SoulboundDagger>> DAGGER = ENTITY_TYPES.register("soulbound_dagger", () ->
            EntityType.Builder.<SoulboundDagger>of(SoulboundDagger::new, MobCategory.MISC)
                    .sized(0.3F, 0.5F)
                    .build("soulbound_dagger"));

    public static void register(IEventBus modEventBus) {
        ENTITY_TYPES.register(modEventBus);
    }
}
