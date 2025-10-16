package com.ombremoon.soulboundarmory.networking.client;

import com.ombremoon.soulboundarmory.common.world.capability.SoulboundCapabilityProvider;
import com.ombremoon.soulboundarmory.common.world.component.ItemComponentType;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class S2CSyncItem {
    private final ResourceLocation componentKey;
    private final CompoundTag tag;

    public S2CSyncItem(ResourceLocation componentKey, CompoundTag tag) {
        this.componentKey = componentKey;
        this.tag = tag;
    }

    public S2CSyncItem(final FriendlyByteBuf buf) {
        this.componentKey = buf.readResourceLocation();
        this.tag = buf.readNbt();
    }

    public void encode(final FriendlyByteBuf buf) {
        buf.writeResourceLocation(this.componentKey);
        buf.writeNbt(this.tag);
    }

    public static void handle(S2CSyncItem packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            Player player = Minecraft.getInstance().player;
            if (player != null) {
                var cap = SoulboundCapabilityProvider.get(player);
                var component = cap.item(ItemComponentType.get(packet.componentKey));
                component.deserializeNBT(packet.tag);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
