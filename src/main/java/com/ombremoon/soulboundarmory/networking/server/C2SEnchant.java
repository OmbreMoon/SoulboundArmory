package com.ombremoon.soulboundarmory.networking.server;

import com.ombremoon.soulboundarmory.common.world.capability.SoulboundCapabilityProvider;
import com.ombremoon.soulboundarmory.common.world.component.ItemComponentType;
import com.ombremoon.soulboundarmory.common.world.component.statistics.StatisticType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.function.Supplier;

public class C2SEnchant {
    private final ResourceLocation componentKey;
    private final ResourceLocation enchantment;
    private final boolean enchant;

    public C2SEnchant(ResourceLocation componentKey, ResourceLocation enchantment, boolean enchant) {
        this.componentKey = componentKey;
        this.enchantment = enchantment;
        this.enchant = enchant;
    }

    public C2SEnchant(final FriendlyByteBuf buf) {
        this.componentKey = buf.readResourceLocation();
        this.enchantment = buf.readResourceLocation();
        this.enchant = buf.readBoolean();
    }

    public void encode(final FriendlyByteBuf buf) {
        buf.writeResourceLocation(this.componentKey);
        buf.writeResourceLocation(this.enchantment);
        buf.writeBoolean(this.enchant);
    }

    public static void handle(C2SEnchant packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            Player player = ctx.get().getSender();
            if (player != null) {
                var cap = SoulboundCapabilityProvider.get(player);
                var item = cap.item(ItemComponentType.get(packet.componentKey));
                Enchantment enchantment = ForgeRegistries.ENCHANTMENTS.getValue(packet.enchantment);
                item.addEnchantment(enchantment, packet.enchant ? 1 : -1);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
