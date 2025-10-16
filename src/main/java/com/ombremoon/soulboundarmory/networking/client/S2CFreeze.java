package com.ombremoon.soulboundarmory.networking.client;

import com.ombremoon.soulboundarmory.common.world.capability.SoulboundCapabilityProvider;
import com.ombremoon.soulboundarmory.common.world.component.ItemComponentType;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class S2CFreeze {
    private final boolean frozen;

    public S2CFreeze(boolean frozen) {
        this.frozen = frozen;
    }

    public S2CFreeze(final FriendlyByteBuf buf) {
        this.frozen = buf.readBoolean();
    }

    public void encode(final FriendlyByteBuf buf) {
        buf.writeBoolean(this.frozen);
    }

    public static void handle(S2CFreeze packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            Player player = Minecraft.getInstance().player;
            if (player != null) {
                var cap = SoulboundCapabilityProvider.get(player);
                var frozen = packet.frozen;
                cap.freeze(player, 0, frozen ? 1 : 0, 0);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
