package com.ombremoon.soulboundarmory.common.world.capability;

import com.ombremoon.soulboundarmory.CommonClass;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.INBTSerializable;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.common.util.NonNullSupplier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class SoulboundCapabilityProvider implements ICapabilityProvider, INBTSerializable<CompoundTag>, NonNullSupplier<SoulboundCapability> {
    public static final Capability<SoulboundCapability> SOULBOUND_CAPABILITY = CapabilityManager.get(new CapabilityToken<>() {});
    public static final ResourceLocation CAPABILITY_LOCATION = CommonClass.customLocation("soulbound_capability");

    private SoulboundCapability soulboundCapability;
    private final LazyOptional<SoulboundCapability> optional = LazyOptional.of(() -> soulboundCapability);

    public SoulboundCapabilityProvider() {
        this.soulboundCapability = new SoulboundCapability();
    }

    public static SoulboundCapability get(LivingEntity entity) {
        return entity.getCapability(SOULBOUND_CAPABILITY).orElseThrow(NullPointerException::new);
    }

    public static boolean isPresent(LivingEntity entity) {
        return entity.getCapability(SOULBOUND_CAPABILITY).isPresent();
    }

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        return SOULBOUND_CAPABILITY.orEmpty(cap, this.optional);
    }

    @Override
    public CompoundTag serializeNBT() {
        return this.soulboundCapability.serializeNBT();
    }

    @Override
    public void deserializeNBT(CompoundTag nbt) {
        this.soulboundCapability.deserializeNBT(nbt);
    }

    @Override
    public @NotNull SoulboundCapability get() {
        return this.soulboundCapability;
    }

    public boolean hasCap() {
        return this.soulboundCapability != null;
    }
}
