package com.ombremoon.soulboundarmory.common.world.component;

import com.ombremoon.soulboundarmory.common.init.SBAComponentTypes;
import com.ombremoon.soulboundarmory.common.world.capability.SoulboundCapabilityProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;

import java.util.Optional;
import java.util.function.Supplier;

public record ItemComponentType<T extends ItemComponent<T>>(String name, Supplier<? extends Item> item, Supplier<Item> consumableItem, ComponentType type) {

    public static ItemComponentType<?> get(ResourceLocation id) {
        return SBAComponentTypes.REGISTRY.get().getValue(id);
    }

    public static ItemComponentType<?> get(String name) {
        return get(new ResourceLocation(name));
    }

    public ResourceLocation id() {
        return SBAComponentTypes.REGISTRY.get().getKey(this);
    }

    public String string() {
        return this.id().toString();
    }

    public T of(LivingEntity entity) {
        return SoulboundCapabilityProvider.get(entity).item(this);
    }

    public Optional<T> nullable(LivingEntity entity) {
        return Optional.ofNullable(this.of(entity));
    }

    @Override
    public String toString() {
        return "item component type " + this.id();
    }
}
