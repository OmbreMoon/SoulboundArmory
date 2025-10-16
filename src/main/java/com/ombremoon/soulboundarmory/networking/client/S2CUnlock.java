package com.ombremoon.soulboundarmory.networking.client;

import com.ombremoon.soulboundarmory.common.world.capability.SoulboundCapabilityProvider;
import com.ombremoon.soulboundarmory.common.world.component.ItemComponentType;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class S2CUnlock {
    private final ResourceLocation componentKey;
    private final ItemStack itemStack;

    public S2CUnlock(ResourceLocation componentKey, ItemStack itemStack) {
        this.componentKey = componentKey;
        this.itemStack = itemStack;
    }

    public S2CUnlock(final FriendlyByteBuf buf) {
        this.componentKey = buf.readResourceLocation();
        this.itemStack = buf.readItem();
    }

    public void encode(final FriendlyByteBuf buf) {
        buf.writeResourceLocation(this.componentKey);
        buf.writeItemStack(this.itemStack, true);
    }

    public static void handle(S2CUnlock packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            Player player = Minecraft.getInstance().player;
            if (player != null) {
                var cap = SoulboundCapabilityProvider.get(player);
                var item = cap.item(ItemComponentType.get(packet.componentKey));
//                cap.animate(true, packet.itemStack);
                item.animate(true, packet.itemStack);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
