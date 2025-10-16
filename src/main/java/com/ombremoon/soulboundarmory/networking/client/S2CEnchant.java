package com.ombremoon.soulboundarmory.networking.client;

import com.ombremoon.soulboundarmory.common.world.capability.SoulboundCapabilityProvider;
import com.ombremoon.soulboundarmory.common.world.component.ItemComponentType;
import com.ombremoon.soulboundarmory.common.world.component.statistics.StatisticType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.function.Supplier;

public class S2CEnchant {
    private final ResourceLocation componentKey;
    private final ResourceLocation enchantment;
    private final int enchantmentLevel;
    private final int enchantmentPoints;

    public S2CEnchant(ResourceLocation componentKey, ResourceLocation enchantment, int enchantmentLevel, int enchantmentPoints) {
        this.componentKey = componentKey;
        this.enchantment = enchantment;
        this.enchantmentLevel = enchantmentLevel;
        this.enchantmentPoints = enchantmentPoints;
    }

    public S2CEnchant(final FriendlyByteBuf buf) {
        this.componentKey = buf.readResourceLocation();
        this.enchantment = buf.readResourceLocation();
        this.enchantmentLevel = buf.readVarInt();
        this.enchantmentPoints = buf.readVarInt();
    }

    public void encode(final FriendlyByteBuf buf) {
        buf.writeResourceLocation(this.componentKey);
        buf.writeResourceLocation(this.enchantment);
        buf.writeVarInt(this.enchantmentLevel);
        buf.writeVarInt(this.enchantmentPoints);
    }

    public static void handle(S2CEnchant packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            Player player = Minecraft.getInstance().player;
            if (player != null) {
                var cap = SoulboundCapabilityProvider.get(player);
                var component = cap.item(ItemComponentType.get(packet.componentKey));
                component.enchant(ForgeRegistries.ENCHANTMENTS.getValue(packet.enchantment), packet.enchantmentLevel);
                component.set(StatisticType.ENCHANTMENT_POINTS, packet.enchantmentPoints);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
