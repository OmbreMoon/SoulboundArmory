package com.ombremoon.soulboundarmory.networking.server;

import com.ombremoon.soulboundarmory.common.world.capability.SoulboundCapabilityProvider;
import com.ombremoon.soulboundarmory.common.world.component.ItemComponentType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class C2SSelectItem {
    private final ResourceLocation componentKey;
    private final int slot;

    public C2SSelectItem(ResourceLocation componentKey, int slot) {
        this.componentKey = componentKey;
        this.slot = slot;
    }

    public C2SSelectItem(final FriendlyByteBuf buf) {
        this.componentKey = buf.readResourceLocation();
        this.slot = buf.readVarInt();
    }

    public void encode(final FriendlyByteBuf buf) {
        buf.writeResourceLocation(this.componentKey);
        buf.writeVarInt(this.slot);
    }

    public static void handle(C2SSelectItem packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            Player player = ctx.get().getSender();
            if (player != null) {
                var cap = SoulboundCapabilityProvider.get(player);
                var item = cap.item(ItemComponentType.get(packet.componentKey));
                item.select(packet.slot);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
