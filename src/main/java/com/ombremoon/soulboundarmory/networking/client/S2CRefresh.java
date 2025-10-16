package com.ombremoon.soulboundarmory.networking.client;

import com.ombremoon.soulboundarmory.common.world.capability.SoulboundCapabilityProvider;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class S2CRefresh {
    private final int slot;

    public S2CRefresh(int slot) {
        this.slot = slot;
    }

    public S2CRefresh(final FriendlyByteBuf buf) {
        this.slot = buf.readVarInt();
    }

    public void encode(final FriendlyByteBuf buf) {
        buf.writeVarInt(this.slot);
    }

    public static void handle(S2CRefresh packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            Player player = Minecraft.getInstance().player;
            if (player != null) {
                var cap = SoulboundCapabilityProvider.get(player);
                cap.refresh(packet.slot);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
